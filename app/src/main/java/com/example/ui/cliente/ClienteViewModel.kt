package com.example.ui.cliente

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Billetera
import com.example.data.Cliente
import com.example.data.Comercio
import com.example.data.FidelizaRepository
import com.example.data.Premio
import com.example.data.SessionStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClienteUiState(
    val isConfigured: Boolean = true,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val cliente: Cliente? = null,
    val comerciosActivos: List<Comercio> = emptyList(),
    val comercioSeleccionado: Comercio? = null,
    val billetera: Billetera? = null,
    val premiosActivos: List<Premio> = emptyList(),
    val error: String? = null,
    val infoMessage: String? = null,
)

class ClienteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FidelizaRepository()
    private val sessionStore = SessionStore(application.applicationContext)

    private val _uiState = MutableStateFlow(
        ClienteUiState(isConfigured = repository.isConfigured)
    )
    val uiState: StateFlow<ClienteUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = sessionStore.loadSavedCliente()
            if (saved != null && repository.isConfigured) {
                _uiState.update { it.copy(cliente = saved) }
                cargarDatosComercios(saved)
            }
        }
    }

    fun ingresar(nombre: String, telefono: String) {
        val cleanPhone = telefono.filter { it.isDigit() || it == '+' }.trim()
        val cleanName = nombre.trim()
        if (cleanPhone.length < 6) {
            _uiState.update { it.copy(error = "Ingresá un número de teléfono válido.") }
            return
        }
        if (cleanName.isBlank()) {
            _uiState.update { it.copy(error = "Ingresá tu nombre para crear o recuperar tu tarjeta.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoMessage = null) }
            repository.ingresarOCrearCliente(cleanName, cleanPhone)
                .onSuccess { cliente ->
                    sessionStore.saveCliente(cliente)
                    _uiState.update {
                        it.copy(
                            cliente = cliente,
                            isLoading = false,
                            infoMessage = "¡Hola ${cliente.nombre}! Tu tarjeta está lista.",
                        )
                    }
                    cargarDatosComercios(cliente)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.message) }
                }
        }
    }

    fun cargarDatosComercios(cliente: Cliente? = _uiState.value.cliente) {
        if (cliente == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            repository.fetchComerciosActivos()
                .onSuccess { comercios ->
                    val savedComercioId = sessionStore.loadUltimoComercio()
                    val currentId = _uiState.value.comercioSeleccionado?.id
                    val selected = comercios.firstOrNull { it.id == currentId }
                        ?: comercios.firstOrNull { it.id == savedComercioId }
                        ?: comercios.firstOrNull()
                    _uiState.update {
                        it.copy(
                            comerciosActivos = comercios,
                            comercioSeleccionado = selected,
                            isRefreshing = false,
                        )
                    }
                    if (selected != null) {
                        seleccionarComercio(selected, persist = false)
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isRefreshing = false, error = err.message) }
                }
        }
    }

    fun seleccionarComercio(comercio: Comercio, persist: Boolean = true) {
        val cliente = _uiState.value.cliente ?: return
        viewModelScope.launch {
            if (persist) {
                sessionStore.saveUltimoComercio(comercio.id)
            }
            _uiState.update {
                it.copy(
                    comercioSeleccionado = comercio,
                    isRefreshing = true,
                    error = null,
                )
            }
            val billeteraResult = repository.obtenerOCrearBilletera(cliente.id, comercio.id)
            val premiosResult = repository.fetchPremios(comercio.id, soloActivos = true)

            _uiState.update { state ->
                state.copy(
                    billetera = billeteraResult.getOrNull(),
                    premiosActivos = premiosResult.getOrDefault(emptyList()),
                    isRefreshing = false,
                    error = billeteraResult.exceptionOrNull()?.message
                        ?: premiosResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun refrescar() {
        val cliente = _uiState.value.cliente ?: return
        val comercio = _uiState.value.comercioSeleccionado
        if (comercio != null) {
            cargarDatosComercios(cliente)
        } else {
            cargarDatosComercios(cliente)
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            sessionStore.clearCliente()
            _uiState.update {
                ClienteUiState(isConfigured = repository.isConfigured)
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, infoMessage = null) }
    }
}
