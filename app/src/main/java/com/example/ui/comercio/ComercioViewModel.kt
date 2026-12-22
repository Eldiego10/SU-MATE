package com.example.ui.comercio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Billetera
import com.example.data.Cliente
import com.example.data.Comercio
import com.example.data.ComprobanteWhatsApp
import com.example.data.FidelizaRepository
import com.example.data.Movimiento
import com.example.data.Premio
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ComercioTab { ESCANEAR, PREMIOS, MOVIMIENTOS }

data class ComercioUiState(
    val isConfigured: Boolean = true,
    val isLoading: Boolean = false,
    val isWorking: Boolean = false,
    val comerciosActivos: List<Comercio> = emptyList(),
    val comercioLoginSeleccionado: Comercio? = null,
    val comercioAutenticado: Comercio? = null,
    val tabActual: ComercioTab = ComercioTab.ESCANEAR,

    // Escanear / Clientes
    val searchQuery: String = "",
    val searchResults: List<Cliente> = emptyList(),
    val clienteSeleccionado: Cliente? = null,
    val billeteraCliente: Billetera? = null,
    val montoCompraText: String = "",
    val ultimoComprobante: ComprobanteWhatsApp? = null,

    // Premios
    val premiosComercio: List<Premio> = emptyList(),

    // Movimientos
    val movimientos: List<Movimiento> = emptyList(),
    val clientesMap: Map<String, Cliente> = emptyMap(),

    val error: String? = null,
    val successMessage: String? = null,
)

class ComercioViewModel(
    private val repository: FidelizaRepository = FidelizaRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ComercioUiState(isConfigured = repository.isConfigured)
    )
    val uiState: StateFlow<ComercioUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        cargarComerciosActivos()
    }

    fun cargarComerciosActivos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.fetchComerciosActivos()
                .onSuccess { lista ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            comerciosActivos = lista,
                            comercioLoginSeleccionado = lista.firstOrNull {
                                it.id == state.comercioLoginSeleccionado?.id
                            } ?: lista.firstOrNull(),
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.message) }
                }
        }
    }

    fun seleccionarComercioLogin(comercio: Comercio) {
        _uiState.update { it.copy(comercioLoginSeleccionado = comercio, error = null) }
    }

    fun ingresarComercio(clave: String) {
        val comercio = _uiState.value.comercioLoginSeleccionado
        if (comercio == null) {
            _uiState.update { it.copy(error = "Elegí tu comercio de la lista.") }
            return
        }
        val cleanClave = clave.trim()
        if (cleanClave.isEmpty()) {
            _uiState.update { it.copy(error = "Ingresá tu clave de administrador.") }
            return
        }
        if (cleanClave != comercio.claveAdmin.trim()) {
            _uiState.update { it.copy(error = "La clave ingresada no coincide con este comercio.") }
            return
        }
        _uiState.update {
            it.copy(
                comercioAutenticado = comercio,
                tabActual = ComercioTab.ESCANEAR,
                error = null,
                successMessage = null,
            )
        }
        cargarDatosComercioAutenticado(comercio)
    }

    fun cerrarSesion() {
        _uiState.update {
            it.copy(
                comercioAutenticado = null,
                clienteSeleccionado = null,
                billeteraCliente = null,
                montoCompraText = "",
                ultimoComprobante = null,
                searchQuery = "",
                searchResults = emptyList(),
                error = null,
                successMessage = null,
            )
        }
        cargarComerciosActivos()
    }

    fun cambiarTab(tab: ComercioTab) {
        _uiState.update { it.copy(tabActual = tab, error = null) }
        val comercio = _uiState.value.comercioAutenticado ?: return
        when (tab) {
            ComercioTab.PREMIOS -> cargarPremios(comercio.id)
            ComercioTab.MOVIMIENTOS -> cargarMovimientos(comercio.id)
            ComercioTab.ESCANEAR -> cargarPremios(comercio.id)
        }
    }

    private fun cargarDatosComercioAutenticado(comercio: Comercio) {
        cargarPremios(comercio.id)
        cargarMovimientos(comercio.id)
        buscarClientes("")
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(250)
            buscarClientes(query)
        }
    }

    private fun buscarClientes(query: String) {
        viewModelScope.launch {
            repository.buscarClientes(query)
                .onSuccess { list ->
                    _uiState.update { it.copy(searchResults = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                }
        }
    }

    fun onQrEscaneado(rawClienteId: String) {
        val comercio = _uiState.value.comercioAutenticado ?: return
        val cleanId = rawClienteId.trim()
        if (cleanId.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null, successMessage = null) }
            repository.buscarClientePorId(cleanId)
                .onSuccess { cliente ->
                    if (cliente != null) {
                        seleccionarCliente(cliente, comercio)
                    } else {
                        _uiState.update {
                            it.copy(
                                isWorking = false,
                                error = "No encontramos un cliente con el QR leído ($cleanId).",
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isWorking = false, error = err.message) }
                }
        }
    }

    fun seleccionarCliente(
        cliente: Cliente,
        comercioOverride: Comercio? = null,
    ) {
        val comercio = comercioOverride ?: _uiState.value.comercioAutenticado ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isWorking = true,
                    clienteSeleccionado = cliente,
                    ultimoComprobante = null,
                    error = null,
                    successMessage = null,
                )
            }
            repository.obtenerOCrearBilletera(cliente.id, comercio.id)
                .onSuccess { billetera ->
                    _uiState.update {
                        it.copy(
                            isWorking = false,
                            billeteraCliente = billetera,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isWorking = false, error = err.message) }
                }
        }
    }

    fun limpiarClienteSeleccionado() {
        _uiState.update {
            it.copy(
                clienteSeleccionado = null,
                billeteraCliente = null,
                montoCompraText = "",
                ultimoComprobante = null,
                error = null,
                successMessage = null,
            )
        }
    }

    fun crearClienteRapido(nombre: String, telefono: String, onDone: () -> Unit) {
        val cleanName = nombre.trim()
        val cleanPhone = telefono.filter { it.isDigit() || it == '+' }.trim()
        if (cleanName.isBlank() || cleanPhone.length < 6) {
            _uiState.update { it.copy(error = "Completá el nombre y un teléfono válido.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null) }
            repository.crearClienteRapido(cleanName, cleanPhone)
                .onSuccess { cliente ->
                    onDone()
                    buscarClientes(_uiState.value.searchQuery)
                    seleccionarCliente(cliente)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isWorking = false, error = err.message) }
                }
        }
    }

    fun onMontoChanged(text: String) {
        val sanitized = text.replace(',', '.').filter { it.isDigit() || it == '.' }
        if (sanitized.count { it == '.' } <= 1) {
            _uiState.update { it.copy(montoCompraText = sanitized, error = null) }
        }
    }

    fun sumarPuntos() {
        val comercio = _uiState.value.comercioAutenticado ?: return
        val cliente = _uiState.value.clienteSeleccionado ?: return
        val billetera = _uiState.value.billeteraCliente ?: return
        val monto = _uiState.value.montoCompraText.toDoubleOrNull() ?: 0.0
        if (monto <= 0.0) {
            _uiState.update { it.copy(error = "Ingresá un monto de compra mayor a $0.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null, successMessage = null) }
            repository.sumarPuntos(comercio, cliente, billetera, monto)
                .onSuccess { (updatedWallet, puntosGanados) ->
                    val comprobante = ComprobanteWhatsApp(
                        clienteNombre = cliente.nombre,
                        clienteTelefono = cliente.telefono,
                        comercioNombre = comercio.nombre,
                        puntosSumados = puntosGanados,
                        montoCompra = monto,
                        saldoTotal = updatedWallet.puntos,
                    )
                    _uiState.update {
                        it.copy(
                            isWorking = false,
                            billeteraCliente = updatedWallet,
                            montoCompraText = "",
                            ultimoComprobante = comprobante,
                            successMessage = "¡Listo! Sumaste +$puntosGanados pts a ${cliente.nombre}.",
                        )
                    }
                    cargarMovimientos(comercio.id)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isWorking = false, error = err.message) }
                }
        }
    }

    fun canjearPremio(premio: Premio) {
        val comercio = _uiState.value.comercioAutenticado ?: return
        val cliente = _uiState.value.clienteSeleccionado ?: return
        val billetera = _uiState.value.billeteraCliente ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null, successMessage = null) }
            repository.canjearPremio(comercio, cliente, billetera, premio)
                .onSuccess { updatedWallet ->
                    _uiState.update {
                        it.copy(
                            isWorking = false,
                            billeteraCliente = updatedWallet,
                            ultimoComprobante = null,
                            successMessage = "¡Canje realizado! Se entregaron \"${premio.nombre}\" (-${premio.puntosRequeridos} pts).",
                        )
                    }
                    cargarMovimientos(comercio.id)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isWorking = false, error = err.message) }
                }
        }
    }

    // --- Premios ---
    fun cargarPremios(comercioId: String? = _uiState.value.comercioAutenticado?.id) {
        if (comercioId == null) return
        viewModelScope.launch {
            repository.fetchPremios(comercioId, soloActivos = false)
                .onSuccess { lista ->
                    _uiState.update { it.copy(premiosComercio = lista) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                }
        }
    }

    fun crearPremio(nombre: String, descripcion: String, puntosText: String, onDone: () -> Unit) {
        val comercio = _uiState.value.comercioAutenticado ?: return
        val puntos = puntosText.toIntOrNull() ?: 0
        if (nombre.isBlank() || puntos <= 0) {
            _uiState.update { it.copy(error = "Completá el nombre y los puntos requeridos.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null) }
            repository.crearPremio(comercio.id, nombre, descripcion, puntos)
                .onSuccess {
                    onDone()
                    _uiState.update {
                        it.copy(isWorking = false, successMessage = "Premio \"$nombre\" creado.")
                    }
                    cargarPremios(comercio.id)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isWorking = false, error = err.message) }
                }
        }
    }

    fun togglePremioActivo(premio: Premio) {
        val comercio = _uiState.value.comercioAutenticado ?: return
        viewModelScope.launch {
            repository.cambiarEstadoPremio(premio.id, !premio.activo)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            premiosComercio = state.premiosComercio.map {
                                if (it.id == updated.id) updated else it
                            },
                            successMessage = if (updated.activo) {
                                "Premio activado."
                            } else {
                                "Premio pausado."
                            },
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                    cargarPremios(comercio.id)
                }
        }
    }

    // --- Movimientos ---
    fun cargarMovimientos(comercioId: String? = _uiState.value.comercioAutenticado?.id) {
        if (comercioId == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val movResult = repository.fetchMovimientosComercio(comercioId)
            val cliResult = repository.fetchTodosClientes()
            _uiState.update { state ->
                val map = cliResult.getOrNull()?.associateBy { it.id } ?: state.clientesMap
                state.copy(
                    isLoading = false,
                    movimientos = movResult.getOrDefault(state.movimientos),
                    clientesMap = map,
                    error = movResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}
