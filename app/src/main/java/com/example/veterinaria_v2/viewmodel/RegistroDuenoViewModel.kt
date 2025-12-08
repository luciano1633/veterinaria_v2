package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.Dueno
import com.example.veterinaria_v2.repository.DuenoRepository
import com.example.veterinaria_v2.repository.impl.DuenoRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de registro de dueños
 * Siguiendo Single Responsibility Principle: Solo gestiona la lógica de registro de dueños
 * Dependency Inversion: Depende de la interface DuenoRepository
 */
class RegistroDuenoViewModel(
    private val repository: DuenoRepository = DuenoRepositoryImpl()
) : ViewModel() {

    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _direccion = MutableStateFlow("")
    val direccion: StateFlow<String> = _direccion.asStateFlow()

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _duenos = MutableStateFlow<List<Dueno>>(emptyList())
    val duenos: StateFlow<List<Dueno>> = _duenos.asStateFlow()

    init {
        showScreen()
        loadDuenos()
    }

    private fun showScreen() {
        _isVisible.value = true
    }

    private fun loadDuenos() {
        viewModelScope.launch {
            repository.getAllDuenos().collect { lista ->
                _duenos.value = lista
            }
        }
    }

    fun updateNombre(value: String) {
        _nombre.value = value
        clearMensaje()
    }

    fun updateDireccion(value: String) {
        _direccion.value = value
        clearMensaje()
    }

    fun guardarDueno(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (_nombre.value.isBlank() || _direccion.value.isBlank()) {
                _mensaje.value = "Por favor, completa todos los campos"
                return@launch
            }

            val dueno = Dueno(
                nombre = _nombre.value,
                direccion = _direccion.value
            )

            val result = repository.addDueno(dueno)
            result.fold(
                onSuccess = {
                    _mensaje.value = "Dueño registrado exitosamente"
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
        _nombre.value = ""
        _direccion.value = ""
    }

    private fun clearMensaje() {
        _mensaje.value = null
    }
}

