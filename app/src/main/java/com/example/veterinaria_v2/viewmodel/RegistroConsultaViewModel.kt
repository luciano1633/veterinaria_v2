package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.Consulta
import com.example.veterinaria_v2.repository.ConsultaRepository
import com.example.veterinaria_v2.repository.impl.ConsultaRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de registro de consultas
 * Siguiendo Single Responsibility Principle: Solo gestiona la lógica de registro de consultas
 * Dependency Inversion: Depende de la interface ConsultaRepository
 */
class RegistroConsultaViewModel(
    private val repository: ConsultaRepository = ConsultaRepositoryImpl()
) : ViewModel() {

    private val _motivo = MutableStateFlow("")
    val motivo: StateFlow<String> = _motivo.asStateFlow()

    private val _diagnostico = MutableStateFlow("")
    val diagnostico: StateFlow<String> = _diagnostico.asStateFlow()

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _consultas = MutableStateFlow<List<Consulta>>(emptyList())
    val consultas: StateFlow<List<Consulta>> = _consultas.asStateFlow()

    init {
        showScreen()
        loadConsultas()
    }

    private fun showScreen() {
        _isVisible.value = true
    }

    private fun loadConsultas() {
        viewModelScope.launch {
            repository.getAllConsultas().collect { lista ->
                _consultas.value = lista
            }
        }
    }

    fun updateMotivo(value: String) {
        _motivo.value = value
        clearMensaje()
    }

    fun updateDiagnostico(value: String) {
        _diagnostico.value = value
        clearMensaje()
    }

    fun guardarConsulta(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (_motivo.value.isBlank() || _diagnostico.value.isBlank()) {
                _mensaje.value = "Por favor, completa todos los campos"
                return@launch
            }

            val consulta = Consulta(
                motivo = _motivo.value,
                diagnostico = _diagnostico.value
            )

            val result = repository.addConsulta(consulta)
            result.fold(
                onSuccess = {
                    _mensaje.value = "Consulta registrada exitosamente"
                    limpiarFormulario()
                    onSuccess()
                },
                onFailure = { error ->
                    _mensaje.value = "Error: ${error.message}"
                }
            )
        }
    }

    private fun limpiarFormulario() {
        _motivo.value = ""
        _diagnostico.value = ""
    }

    private fun clearMensaje() {
        _mensaje.value = null
    }
}

