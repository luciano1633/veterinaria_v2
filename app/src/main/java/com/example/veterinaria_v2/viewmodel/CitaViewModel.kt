package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.Actividad
import com.example.veterinaria_v2.model.Cita
import com.example.veterinaria_v2.model.EstadoCita
import com.example.veterinaria_v2.model.MotivoConsulta
import com.example.veterinaria_v2.model.TipoActividad
import com.example.veterinaria_v2.repository.ActividadRepository
import com.example.veterinaria_v2.repository.CitaRepository
import com.example.veterinaria_v2.repository.DuenoRepository
import com.example.veterinaria_v2.repository.MascotaRepository
import com.example.veterinaria_v2.repository.RepositoryProvider
import com.example.veterinaria_v2.repository.impl.ActividadRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * ViewModel para gestión de Citas
 * Siguiendo MVVM y Single Responsibility Principle
 */
class CitaViewModel(
    private val citaRepository: CitaRepository = RepositoryProvider.citaRepository,
    private val duenoRepository: DuenoRepository = RepositoryProvider.duenoRepository,
    private val mascotaRepository: MascotaRepository = RepositoryProvider.mascotaRepository,
    private val actividadRepository: ActividadRepository = ActividadRepositoryImpl.getInstance()
) : ViewModel() {

    // Estados de UI
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    // Campos del formulario
    private val _selectedDuenoId = MutableStateFlow<String?>(null)
    val selectedDuenoId: StateFlow<String?> = _selectedDuenoId.asStateFlow()

    private val _selectedMascotaId = MutableStateFlow<String?>(null)
    val selectedMascotaId: StateFlow<String?> = _selectedMascotaId.asStateFlow()

    private val _selectedMotivo = MutableStateFlow(MotivoConsulta.CHEQUEO_GENERAL)
    val selectedMotivo: StateFlow<MotivoConsulta> = _selectedMotivo.asStateFlow()

    private val _fechaProgramada = MutableStateFlow(System.currentTimeMillis() + (24 * 60 * 60 * 1000)) // Mañana por defecto
    val fechaProgramada: StateFlow<Long> = _fechaProgramada.asStateFlow()

    private val _notas = MutableStateFlow("")
    val notas: StateFlow<String> = _notas.asStateFlow()

    // Datos de repositorios
    val citas = citaRepository.getAllCitas()
    val citasPendientes = citaRepository.getCitasPendientes()
    val citasProximas = citaRepository.getCitasProximas()
    val duenos = duenoRepository.getAllDuenos()
    val mascotas = mascotaRepository.getAllMascotas()

    // Mascotas del dueño seleccionado
    private val _mascotasDelDueno = MutableStateFlow<List<com.example.veterinaria_v2.model.Mascota>>(emptyList())
    val mascotasDelDueno: StateFlow<List<com.example.veterinaria_v2.model.Mascota>> = _mascotasDelDueno.asStateFlow()

    fun setSelectedDueno(duenoId: String?) {
        _selectedDuenoId.value = duenoId
        // Limpiar mascota seleccionada si cambia el dueño
        _selectedMascotaId.value = null
        // Actualizar mascotas del dueño
        actualizarMascotasDelDueno(duenoId)
    }

    private fun actualizarMascotasDelDueno(duenoId: String?) {
        viewModelScope.launch {
            if (duenoId == null) {
                _mascotasDelDueno.value = emptyList()
                return@launch
            }

            // Obtener el dueño
            val dueno = duenoRepository.getDuenoById(duenoId)
            android.util.Log.d("CitaViewModel", "Dueño encontrado: ${dueno?.nombre}, mascotasIds: ${dueno?.mascotasIds}")

            // Obtener mascotas por duenoId
            val mascotasPorDuenoId = mascotaRepository.getMascotasByDuenoId(duenoId)
            android.util.Log.d("CitaViewModel", "Mascotas por duenoId: ${mascotasPorDuenoId.map { it.nombre }}")

            // También incluir mascotas que están en la lista mascotasIds del dueño
            val mascotasPorListaIds = dueno?.mascotasIds?.mapNotNull { mascotaId ->
                mascotaRepository.getMascotaById(mascotaId)
            } ?: emptyList()
            android.util.Log.d("CitaViewModel", "Mascotas por lista IDs: ${mascotasPorListaIds.map { it.nombre }}")

            // Combinar ambas listas sin duplicados
            val todasLasMascotas = (mascotasPorDuenoId + mascotasPorListaIds).distinctBy { it.id }
            android.util.Log.d("CitaViewModel", "Total mascotas combinadas: ${todasLasMascotas.map { it.nombre }}")

            _mascotasDelDueno.value = todasLasMascotas
        }
    }

    fun setSelectedMascota(mascotaId: String?) {
        _selectedMascotaId.value = mascotaId
    }

    fun setSelectedMotivo(motivo: MotivoConsulta) {
        _selectedMotivo.value = motivo
    }

    fun setFechaProgramada(fecha: Long) {
        _fechaProgramada.value = fecha
    }

    fun setNotas(notas: String) {
        _notas.value = notas
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    /**
     * Valida el formulario antes de guardar
     */
    fun isFormValid(): Boolean {
        return _selectedDuenoId.value != null &&
               _selectedMascotaId.value != null &&
               _fechaProgramada.value > System.currentTimeMillis()
    }

    /**
     * Guarda una nueva cita
     */
    fun guardarCita() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val duenoId = _selectedDuenoId.value
                val mascotaId = _selectedMascotaId.value

                if (duenoId == null) {
                    _errorMessage.value = "Debe seleccionar un dueño"
                    _isLoading.value = false
                    return@launch
                }

                if (mascotaId == null) {
                    _errorMessage.value = "Debe seleccionar una mascota"
                    _isLoading.value = false
                    return@launch
                }

                if (_fechaProgramada.value <= System.currentTimeMillis()) {
                    _errorMessage.value = "La fecha de la cita debe ser futura"
                    _isLoading.value = false
                    return@launch
                }

                val nuevaCita = Cita(
                    mascotaId = mascotaId,
                    duenoId = duenoId,
                    motivo = _selectedMotivo.value,
                    fechaProgramada = _fechaProgramada.value,
                    notas = _notas.value
                )

                val result = citaRepository.addCita(nuevaCita)

                if (result.isSuccess) {
                    // Obtener nombre de la mascota para la descripción
                    val mascota = mascotaRepository.getMascotaById(mascotaId)

                    // Registrar actividad
                    actividadRepository.add(
                        Actividad(
                            tipo = TipoActividad.CITA_AGENDADA,
                            descripcion = "Cita agendada: ${_selectedMotivo.value.displayName} - ${mascota?.nombre ?: "Mascota"}",
                            entidadId = nuevaCita.id
                        )
                    )

                    _successMessage.value = "Cita programada exitosamente"
                    limpiarFormulario()
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "Error al guardar la cita"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error inesperado: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Actualiza el estado de una cita
     */
    fun actualizarEstadoCita(citaId: String, nuevoEstado: EstadoCita) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = citaRepository.updateEstadoCita(citaId, nuevoEstado)
                if (result.isSuccess) {
                    _successMessage.value = "Estado actualizado a: ${nuevoEstado.displayName}"
                } else {
                    _errorMessage.value = "Error al actualizar el estado"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Cancela una cita
     */
    fun cancelarCita(citaId: String) {
        actualizarEstadoCita(citaId, EstadoCita.CANCELADA)
    }

    /**
     * Confirma una cita
     */
    fun confirmarCita(citaId: String) {
        actualizarEstadoCita(citaId, EstadoCita.CONFIRMADA)
    }

    /**
     * Elimina una cita
     */
    fun eliminarCita(citaId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = citaRepository.deleteCita(citaId)
                if (result.isSuccess) {
                    _successMessage.value = "Cita eliminada"
                } else {
                    _errorMessage.value = "Error al eliminar la cita"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Limpia el formulario
     */
    fun limpiarFormulario() {
        _selectedDuenoId.value = null
        _selectedMascotaId.value = null
        _selectedMotivo.value = MotivoConsulta.CHEQUEO_GENERAL
        _fechaProgramada.value = System.currentTimeMillis() + (24 * 60 * 60 * 1000)
        _notas.value = ""
    }
}

