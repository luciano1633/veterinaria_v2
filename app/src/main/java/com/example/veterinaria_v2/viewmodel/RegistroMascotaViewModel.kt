package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.Mascota
import com.example.veterinaria_v2.repository.MascotaRepository
import com.example.veterinaria_v2.repository.impl.MascotaRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de registro de mascotas
 * Siguiendo Single Responsibility Principle: Solo gestiona la lógica de registro de mascotas
 * Dependency Inversion: Depende de la interface MascotaRepository
 */
class RegistroMascotaViewModel(
    private val repository: MascotaRepository = MascotaRepositoryImpl()
) : ViewModel() {

    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _raza = MutableStateFlow("")
    val raza: StateFlow<String> = _raza.asStateFlow()

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _mascotas = MutableStateFlow<List<Mascota>>(emptyList())
    val mascotas: StateFlow<List<Mascota>> = _mascotas.asStateFlow()

    init {
        showScreen()
        loadMascotas()
    }

    private fun showScreen() {
        _isVisible.value = true
    }

    private fun loadMascotas() {
        viewModelScope.launch {
            repository.getAllMascotas().collect { lista ->
                _mascotas.value = lista
            }
        }
    }

    fun updateNombre(value: String) {
        _nombre.value = value
        clearMensaje()
    }

    fun updateRaza(value: String) {
        _raza.value = value
        clearMensaje()
    }

    fun guardarMascota(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (_nombre.value.isBlank() || _raza.value.isBlank()) {
                _mensaje.value = "Por favor, completa todos los campos"
                return@launch
            }

            val mascota = Mascota(
                nombre = _nombre.value,
                raza = _raza.value
            )

            val result = repository.addMascota(mascota)
            result.fold(
                onSuccess = {
                    _mensaje.value = "Mascota registrada exitosamente"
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
        _raza.value = ""
    }

    private fun clearMensaje() {
        _mensaje.value = null
    }
}

