package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.Actividad
import com.example.veterinaria_v2.model.TipoActividad
import com.example.veterinaria_v2.repository.ActividadRepository
import com.example.veterinaria_v2.repository.impl.ActividadRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para el historial de actividades
 * Siguiendo Single Responsibility Principle (SRP)
 */
class HistorialViewModel(
    private val actividadRepository: ActividadRepository = ActividadRepositoryImpl.getInstance()
) : ViewModel() {

    // Estados
    private val _actividades = MutableStateFlow<List<Actividad>>(emptyList())
    val actividades: StateFlow<List<Actividad>> = _actividades.asStateFlow()

    private val _filtroTipo = MutableStateFlow<TipoActividad?>(null)
    val filtroTipo: StateFlow<TipoActividad?> = _filtroTipo.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        cargarActividades()
    }

    /**
     * Carga las actividades del repositorio
     */
    fun cargarActividades() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val filtro = _filtroTipo.value
                _actividades.value = if (filtro != null) {
                    actividadRepository.getByTipo(filtro)
                } else {
                    actividadRepository.getAll()
                }
            } catch (e: Exception) {
                // Manejar error silenciosamente
                _actividades.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Aplica un filtro por tipo de actividad
     */
    fun filtrarPorTipo(tipo: TipoActividad?) {
        _filtroTipo.value = tipo
        cargarActividades()
    }

    /**
     * Limpia el filtro
     */
    fun limpiarFiltro() {
        _filtroTipo.value = null
        cargarActividades()
    }

    /**
     * Registra una nueva actividad
     */
    fun registrarActividad(actividad: Actividad) {
        viewModelScope.launch {
            actividadRepository.add(actividad)
            cargarActividades()
        }
    }
}

