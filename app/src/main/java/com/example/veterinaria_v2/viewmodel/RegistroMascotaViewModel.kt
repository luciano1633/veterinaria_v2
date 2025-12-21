package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.Actividad
import com.example.veterinaria_v2.model.Dueno
import com.example.veterinaria_v2.model.Mascota
import com.example.veterinaria_v2.model.TipoActividad
import com.example.veterinaria_v2.model.TipoMascota
import com.example.veterinaria_v2.repository.ActividadRepository
import com.example.veterinaria_v2.repository.DuenoRepository
import com.example.veterinaria_v2.repository.MascotaRepository
import com.example.veterinaria_v2.repository.RepositoryProvider
import com.example.veterinaria_v2.repository.impl.ActividadRepositoryImpl
import com.example.veterinaria_v2.ui.state.UiMessage
import com.example.veterinaria_v2.util.capitalizeWords
import com.example.veterinaria_v2.util.cleanSpaces
import com.example.veterinaria_v2.util.hasMinLength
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
    private val repository: MascotaRepository = RepositoryProvider.mascotaRepository,
    private val duenoRepository: DuenoRepository = RepositoryProvider.duenoRepository,
    private val actividadRepository: ActividadRepository = ActividadRepositoryImpl.getInstance()
) : ViewModel() {

    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _tipoMascota = MutableStateFlow(TipoMascota.PERRO)
    val tipoMascota: StateFlow<TipoMascota> = _tipoMascota.asStateFlow()

    private val _raza = MutableStateFlow("")
    val raza: StateFlow<String> = _raza.asStateFlow()

    private val _duenoSeleccionado = MutableStateFlow<String?>(null)
    val duenoSeleccionado: StateFlow<String?> = _duenoSeleccionado.asStateFlow()

    private val _duenosDisponibles = MutableStateFlow<List<Dueno>>(emptyList())
    val duenosDisponibles: StateFlow<List<Dueno>> = _duenosDisponibles.asStateFlow()

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private val _mensaje = MutableStateFlow<UiMessage?>(null)
    val mensaje: StateFlow<UiMessage?> = _mensaje.asStateFlow()

    private val _mascotas = MutableStateFlow<List<Mascota>>(emptyList())
    val mascotas: StateFlow<List<Mascota>> = _mascotas.asStateFlow()

    // Estado para edición
    private val _mascotaEditando = MutableStateFlow<String?>(null)
    val mascotaEditando: StateFlow<String?> = _mascotaEditando.asStateFlow()

    // Estados de validación
    val isNombreValid: Boolean get() = _nombre.value.hasMinLength(2)
    val isRazaValid: Boolean get() = _raza.value.hasMinLength(2)
    val isFormValid: Boolean get() = isNombreValid && isRazaValid

    init {
        showScreen()
        loadMascotas()
        loadDuenosDisponibles()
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

    private fun loadDuenosDisponibles() {
        viewModelScope.launch {
            duenoRepository.getAllDuenos().collect { lista ->
                _duenosDisponibles.value = lista
            }
        }
    }

    fun updateNombre(value: String) {
        _nombre.value = value
        clearMensaje()
    }

    fun updateTipoMascota(tipo: TipoMascota) {
        _tipoMascota.value = tipo
        clearMensaje()
    }

    fun updateRaza(value: String) {
        _raza.value = value
        clearMensaje()
    }

    fun updateDuenoSeleccionado(duenoId: String?) {
        _duenoSeleccionado.value = duenoId
        clearMensaje()
    }

    fun guardarMascota(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            // Validación mejorada
            if (!isFormValid) {
                _mensaje.value = UiMessage(
                    text = "Por favor, completa todos los campos correctamente",
                    type = UiMessage.MessageType.ERROR
                )
                return@launch
            }

            // Limpiar y formatear datos
            val nombreLimpio = _nombre.value.cleanSpaces().capitalizeWords()
            val razaLimpia = _raza.value.cleanSpaces().capitalizeWords()

            val mascota = Mascota(
                id = _mascotaEditando.value ?: java.util.UUID.randomUUID().toString(),
                nombre = nombreLimpio,
                tipo = _tipoMascota.value,
                raza = razaLimpia,
                duenoId = _duenoSeleccionado.value
            )

            val result = if (_mascotaEditando.value != null) {
                // Actualizar mascota existente
                repository.updateMascota(mascota)
            } else {
                // Agregar nueva mascota
                repository.addMascota(mascota)
            }

            result.fold(
                onSuccess = {
                    val isEdicion = _mascotaEditando.value != null
                    val mensajeExito = if (isEdicion)
                        "Mascota actualizada exitosamente"
                    else
                        "Mascota registrada exitosamente"

                    // Registrar actividad
                    val tipoActividad = if (isEdicion) TipoActividad.EDICION_MASCOTA else TipoActividad.REGISTRO_MASCOTA
                    val descripcionActividad = if (isEdicion)
                        "Se editó la mascota: ${mascota.nombre} (${mascota.tipo.displayName}, ${mascota.raza})"
                    else
                        "Se registró la mascota: ${mascota.nombre} (${mascota.tipo.displayName}, ${mascota.raza})"

                    actividadRepository.add(
                        Actividad(
                            tipo = tipoActividad,
                            descripcion = descripcionActividad,
                            entidadId = mascota.id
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
     * Inicia el modo de edición para una mascota
     */
    fun iniciarEdicion(mascota: Mascota) {
        _mascotaEditando.value = mascota.id
        _nombre.value = mascota.nombre
        _tipoMascota.value = mascota.tipo
        _raza.value = mascota.raza
        _duenoSeleccionado.value = mascota.duenoId
        _mensaje.value = UiMessage(
            text = "Editando: ${mascota.nombre}",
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
        _tipoMascota.value = TipoMascota.PERRO
        _raza.value = ""
        _duenoSeleccionado.value = null
        _mascotaEditando.value = null
    }

    private fun clearMensaje() {
        _mensaje.value = null
    }

    /**
     * Obtiene el dueño por su ID
     */
    fun getDuenoById(duenoId: String?): Dueno? {
        return _duenosDisponibles.value.find { it.id == duenoId }
    }

    /**
     * Elimina una mascota por su ID
     */
    fun eliminarMascota(id: String) {
        viewModelScope.launch {
            // Obtener nombre de la mascota antes de eliminar
            val mascota = repository.getMascotaById(id)
            val result = repository.deleteMascota(id)
            result.fold(
                onSuccess = {
                    // Registrar actividad
                    actividadRepository.add(
                        Actividad(
                            tipo = TipoActividad.ELIMINACION_MASCOTA,
                            descripcion = "Se eliminó la mascota: ${mascota?.nombre ?: "Desconocida"}",
                            entidadId = id
                        )
                    )

                    _mensaje.value = UiMessage(
                        text = "Mascota eliminada exitosamente",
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
}

