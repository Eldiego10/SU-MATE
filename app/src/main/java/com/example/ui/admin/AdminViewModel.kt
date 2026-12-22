package com.example.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Comercio
import com.example.data.ComercioMetrica
import com.example.data.FidelizaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val isConfigured: Boolean = true,
    val isAuthenticated: Boolean = false,
    val isLoading: Boolean = false,
    val isWorking: Boolean = false,
    val metricas: List<ComercioMetrica> = emptyList(),
    val error: String? = null,
    val successMessage: String? = null,
)

class AdminViewModel(
    private val repository: FidelizaRepository = FidelizaRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminUiState(isConfigured = repository.isConfigured)
    )
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun validarClaveMaestra(clave: String) {
        if (clave.trim() == MASTER_KEY) {
            _uiState.update { it.copy(isAuthenticated = true, error = null) }
            cargarMetricas()
        } else {
            _uiState.update { it.copy(error = "Clave maestra incorrecta.") }
        }
    }

    fun cerrarSesion() {
        _uiState.update {
            AdminUiState(isConfigured = repository.isConfigured)
        }
    }

    fun cargarMetricas() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.fetchMetricasAdmin()
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, metricas = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err.message) }
                }
        }
    }

    fun crearComercio(
        nombre: String,
        rubro: String,
        reglaText: String,
        claveAdmin: String,
        onDone: () -> Unit,
    ) {
        val cleanName = nombre.trim()
        val cleanRubro = rubro.trim()
        val cleanClave = claveAdmin.trim()
        val regla = reglaText.replace(',', '.').toDoubleOrNull() ?: 0.0

        if (cleanName.isBlank() || cleanRubro.isBlank() || cleanClave.isBlank() || regla <= 0.0) {
            _uiState.update {
                it.copy(error = "Completá todos los campos y una regla de puntos mayor a 0.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null, successMessage = null) }
            repository.crearComercio(cleanName, cleanRubro, regla, cleanClave)
                .onSuccess {
                    onDone()
                    _uiState.update {
                        it.copy(
                            isWorking = false,
                            successMessage = "Comercio \"$cleanName\" dado de alta correctamente.",
                        )
                    }
                    cargarMetricas()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isWorking = false, error = err.message) }
                }
        }
    }

    fun toggleComercioActivo(comercio: Comercio) {
        viewModelScope.launch {
            repository.cambiarEstadoComercio(comercio.id, !comercio.activo)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            metricas = state.metricas.map {
                                if (it.comercio.id == updated.id) it.copy(comercio = updated) else it
                            },
                            successMessage = if (updated.activo) {
                                "${updated.nombre} ahora está activo."
                            } else {
                                "${updated.nombre} quedó pausado."
                            },
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(error = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }

    companion object {
        const val MASTER_KEY = "fideliza2026"
    }
}
