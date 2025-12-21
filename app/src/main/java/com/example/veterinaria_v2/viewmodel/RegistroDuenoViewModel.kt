package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.Actividad
import com.example.veterinaria_v2.model.Dueno
import com.example.veterinaria_v2.model.Mascota
import com.example.veterinaria_v2.model.TipoActividad
import com.example.veterinaria_v2.repository.ActividadRepository
import com.example.veterinaria_v2.repository.DuenoRepository
import com.example.veterinaria_v2.repository.MascotaRepository
import com.example.veterinaria_v2.repository.RepositoryProvider
import com.example.veterinaria_v2.repository.impl.ActividadRepositoryImpl
import com.example.veterinaria_v2.ui.state.UiMessage
import com.example.veterinaria_v2.util.capitalizeWords
import com.example.veterinaria_v2.util.cleanSpaces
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
    private val repository: DuenoRepository = RepositoryProvider.duenoRepository,
    private val mascotaRepository: MascotaRepository = RepositoryProvider.mascotaRepository,
    private val actividadRepository: ActividadRepository = ActividadRepositoryImpl.getInstance()
) : ViewModel() {

    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _direccion = MutableStateFlow("")
    val direccion: StateFlow<String> = _direccion.asStateFlow()

    private val _mascotasSeleccionadas = MutableStateFlow<Set<String>>(emptySet())
    val mascotasSeleccionadas: StateFlow<Set<String>> = _mascotasSeleccionadas.asStateFlow()

    private val _mascotasDisponibles = MutableStateFlow<List<Mascota>>(emptyList())
    val mascotasDisponibles: StateFlow<List<Mascota>> = _mascotasDisponibles.asStateFlow()

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private val _mensaje = MutableStateFlow<UiMessage?>(null)
    val mensaje: StateFlow<UiMessage?> = _mensaje.asStateFlow()

    private val _duenos = MutableStateFlow<List<Dueno>>(emptyList())
    val duenos: StateFlow<List<Dueno>> = _duenos.asStateFlow()

    // Estado para edición
    private val _duenoEditando = MutableStateFlow<String?>(null)
    val duenoEditando: StateFlow<String?> = _duenoEditando.asStateFlow()

    init {
        showScreen()
        loadDuenos()
        loadMascotasDisponibles()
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

    private fun loadMascotasDisponibles() {
        viewModelScope.launch {
            mascotaRepository.getAllMascotas().collect { lista ->
                // Filtrar solo mascotas sin dueño asignado O que pertenecen al dueño que se está editando
                val mascotasFiltradas = lista.filter { mascota ->
                    mascota.duenoId == null ||
                    mascota.duenoId.isBlank() ||
                    mascota.duenoId == _duenoEditando.value
                }
                _mascotasDisponibles.value = mascotasFiltradas
            }
        }
    }

    /**
     * Recarga las mascotas disponibles (útil después de cambios)
     */
    fun recargarMascotasDisponibles() {
        loadMascotasDisponibles()
    }

    fun updateNombre(value: String) {
        _nombre.value = value
        clearMensaje()
    }

    fun updateDireccion(value: String) {
        _direccion.value = value
        clearMensaje()
    }

    fun toggleMascotaSeleccionada(mascotaId: String) {
        val currentSet = _mascotasSeleccionadas.value.toMutableSet()
        if (currentSet.contains(mascotaId)) {
            currentSet.remove(mascotaId)
        } else {
            currentSet.add(mascotaId)
        }
        _mascotasSeleccionadas.value = currentSet
        clearMensaje()
    }

    fun guardarDueno(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            // Validación
            if (_nombre.value.length < 2 || _direccion.value.length < 5) {
                _mensaje.value = UiMessage(
                    text = "Por favor, completa todos los campos correctamente",
                    type = UiMessage.MessageType.ERROR
                )
                return@launch
            }

            // Limpiar y formatear datos
            val nombreLimpio = _nombre.value.cleanSpaces().capitalizeWords()
            val direccionLimpia = _direccion.value.cleanSpaces()

            val dueno = Dueno(
                id = _duenoEditando.value ?: java.util.UUID.randomUUID().toString(),
                nombre = nombreLimpio,
                direccion = direccionLimpia,
                mascotasIds = _mascotasSeleccionadas.value.toList()
            )

            val result = if (_duenoEditando.value != null) {
                repository.updateDueno(dueno)
            } else {
                repository.addDueno(dueno)
            }

            result.fold(
                onSuccess = {
                    // Actualizar el duenoId de las mascotas seleccionadas
                    actualizarMascotasConDueno(dueno.id, _mascotasSeleccionadas.value)
                    // Recargar mascotas disponibles después de asignar
                    loadMascotasDisponibles()

                    val isEdicion = _duenoEditando.value != null
                    val mensajeExito = if (isEdicion)
                        "Dueño actualizado exitosamente"
                    else
                        "Dueño registrado exitosamente"

                    // Registrar actividad
                    val tipoActividad = if (isEdicion) TipoActividad.EDICION_DUENO else TipoActividad.REGISTRO_DUENO
                    val descripcionActividad = if (isEdicion)
                        "Se editó el dueño: ${dueno.nombre}"
                    else
                        "Se registró el dueño: ${dueno.nombre}"

                    actividadRepository.add(
                        Actividad(
                            tipo = tipoActividad,
                            descripcion = descripcionActividad,
                            entidadId = dueno.id
                        )
                    )

                    _mensaje.value = UiMessage(
                        text = mensajeExito,
                        type = UiMessage.MessageType.SUCCESS
                    )
                    limpiarFormulario()
                    onSuccess()
                },
                onFailure = { error ->
                    _mensaje.value = UiMessage(
                        text = "Error: ${error.message}",
                        type = UiMessage.MessageType.ERROR
                    )
                }
            )
        }
    }

    /**
     * Actualiza el duenoId de las mascotas seleccionadas
     */
    private suspend fun actualizarMascotasConDueno(duenoId: String, mascotasIds: Set<String>) {
        android.util.Log.d("RegistroDuenoVM", "Actualizando mascotas con duenoId: $duenoId, mascotasIds: $mascotasIds")
        mascotasIds.forEach { mascotaId ->
            val mascota = mascotaRepository.getMascotaById(mascotaId)
            android.util.Log.d("RegistroDuenoVM", "Mascota encontrada: ${mascota?.nombre}, duenoId actual: ${mascota?.duenoId}")
            mascota?.let {
                val mascotaActualizada = it.copy(duenoId = duenoId)
                val result = mascotaRepository.updateMascota(mascotaActualizada)
                android.util.Log.d("RegistroDuenoVM", "Mascota actualizada: ${mascotaActualizada.nombre}, nuevo duenoId: ${mascotaActualizada.duenoId}, resultado: ${result.isSuccess}")
            }
        }
    }

    /**
     * Inicia el modo de edición para un dueño
     */
    fun iniciarEdicion(dueno: Dueno) {
        _duenoEditando.value = dueno.id
        _nombre.value = dueno.nombre
        _direccion.value = dueno.direccion
        _mascotasSeleccionadas.value = dueno.mascotasIds.toSet()
        // Recargar mascotas disponibles para incluir las del dueño que se está editando
        loadMascotasDisponibles()
        _mensaje.value = UiMessage(
            text = "Editando: ${dueno.nombre}",
            type = UiMessage.MessageType.INFO
        )
    }

    /**
     * Cancela el modo de edición
     */
    fun cancelarEdicion() {
        limpiarFormulario()
        _mensaje.value = UiMessage(
            text = "Edición cancelada",
            type = UiMessage.MessageType.INFO
        )
    }

    private fun limpiarFormulario() {
        _nombre.value = ""
        _direccion.value = ""
        _mascotasSeleccionadas.value = emptySet()
        _duenoEditando.value = null
        // Recargar mascotas disponibles después de limpiar
        loadMascotasDisponibles()
    }

    private fun clearMensaje() {
        _mensaje.value = null
    }

    /**
     * Elimina un dueño por su ID
     */
    fun eliminarDueno(id: String) {
        viewModelScope.launch {
            // Obtener nombre del dueño antes de eliminar
            val dueno = repository.getDuenoById(id)
            val result = repository.deleteDueno(id)
            result.fold(
                onSuccess = {
                    // Registrar actividad
                    actividadRepository.add(
                        Actividad(
                            tipo = TipoActividad.ELIMINACION_DUENO,
                            descripcion = "Se eliminó el dueño: ${dueno?.nombre ?: "Desconocido"}",
                            entidadId = id
                        )
                    )

                    _mensaje.value = UiMessage(
                        text = "Dueño eliminado exitosamente",
                        type = UiMessage.MessageType.SUCCESS
                    )
                },
                onFailure = { error ->
                    _mensaje.value = UiMessage(
                        text = "Error al eliminar: ${error.message}",
                        type = UiMessage.MessageType.ERROR
                    )
                }
            )
        }
    }

    /**
     * Obtiene los nombres de las mascotas por sus IDs
     */
    fun getNombresMascotas(mascotasIds: List<String>): List<Mascota> {
        return _mascotasDisponibles.value.filter { it.id in mascotasIds }
    }
}
