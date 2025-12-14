package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla principal
 * Siguiendo Single Responsibility Principle: Solo gestiona la lógica de presentación de Home
 * Mantiene el estado de carga y visibilidad
 */
class MainViewModel : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isContentVisible = MutableStateFlow(false)
    val isContentVisible: StateFlow<Boolean> = _isContentVisible.asStateFlow()

    private val _menuExpanded = MutableStateFlow(false)
    val menuExpanded: StateFlow<Boolean> = _menuExpanded.asStateFlow()

    // Flag para saber si ya se cargó inicialmente
    private var initialLoadComplete = false

    init {
        // Simula carga inicial de datos
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            delay(500) // Simula operación de carga
            _isLoading.value = false
            _isContentVisible.value = true
            initialLoadComplete = true
        }
    }

    fun toggleMenu() {
        _menuExpanded.value = !_menuExpanded.value
    }

    fun dismissMenu() {
        _menuExpanded.value = false
    }

    /**
     * Oculta el contenido (para animación de salida)
     */
    fun hideContent() {
        _isContentVisible.value = false
    }

    /**
     * Muestra el contenido (al volver a la pantalla)
     */
    fun showContent() {
        if (initialLoadComplete) {
            _isContentVisible.value = true
        }
    }
}


