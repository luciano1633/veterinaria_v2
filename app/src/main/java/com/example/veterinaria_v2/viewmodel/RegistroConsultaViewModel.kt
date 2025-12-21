package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinaria_v2.model.Actividad
import com.example.veterinaria_v2.model.Consulta
import com.example.veterinaria_v2.model.Dueno
import com.example.veterinaria_v2.model.Mascota
import com.example.veterinaria_v2.model.MotivoConsulta
import com.example.veterinaria_v2.model.TipoActividad
import com.example.veterinaria_v2.repository.ActividadRepository
import com.example.veterinaria_v2.repository.ConsultaRepository
import com.example.veterinaria_v2.repository.DuenoRepository
import com.example.veterinaria_v2.repository.MascotaRepository
import com.example.veterinaria_v2.repository.RepositoryProvider
import com.example.veterinaria_v2.repository.impl.ActividadRepositoryImpl
import com.example.veterinaria_v2.ui.state.UiMessage
import com.example.veterinaria_v2.util.cleanSpaces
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
    private val repository: ConsultaRepository = RepositoryProvider.consultaRepository,
    private val duenoRepository: DuenoRepository = RepositoryProvider.duenoRepository,
    private val mascotaRepository: MascotaRepository = RepositoryProvider.mascotaRepository,
    private val actividadRepository: ActividadRepository = ActividadRepositoryImpl.getInstance()
) : ViewModel() {

    private val _motivoSeleccionado = MutableStateFlow(MotivoConsulta.CHEQUEO_GENERAL)
    val motivoSeleccionado: StateFlow<MotivoConsulta> = _motivoSeleccionado.asStateFlow()

    private val _duenoSeleccionado = MutableStateFlow<String?>(null)
    val duenoSeleccionado: StateFlow<String?> = _duenoSeleccionado.asStateFlow()

    private val _mascotaSeleccionada = MutableStateFlow<String?>(null)
    val mascotaSeleccionada: StateFlow<String?> = _mascotaSeleccionada.asStateFlow()

    private val _duenosDisponibles = MutableStateFlow<List<Dueno>>(emptyList())
    val duenosDisponibles: StateFlow<List<Dueno>> = _duenosDisponibles.asStateFlow()

    private val _mascotasDisponibles = MutableStateFlow<List<Mascota>>(emptyList())
    val mascotasDisponibles: StateFlow<List<Mascota>> = _mascotasDisponibles.asStateFlow()

    private val _diagnostico = MutableStateFlow("")
    val diagnostico: StateFlow<String> = _diagnostico.asStateFlow()

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private val _mensaje = MutableStateFlow<UiMessage?>(null)
    val mensaje: StateFlow<UiMessage?> = _mensaje.asStateFlow()

    private val _consultas = MutableStateFlow<List<Consulta>>(emptyList())
    val consultas: StateFlow<List<Consulta>> = _consultas.asStateFlow()

    // Estado para edición
    private val _consultaEditando = MutableStateFlow<String?>(null)
    val consultaEditando: StateFlow<String?> = _consultaEditando.asStateFlow()

    init {
        showScreen()
        loadConsultas()
        loadDuenosDisponibles()
        loadMascotasDisponibles()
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

    private fun loadDuenosDisponibles() {
        viewModelScope.launch {
            duenoRepository.getAllDuenos().collect { lista ->
                _duenosDisponibles.value = lista
            }
        }
    }

    private fun loadMascotasDisponibles() {
        viewModelScope.launch {
            mascotaRepository.getAllMascotas().collect { lista ->
                _mascotasDisponibles.value = lista
            }
        }
    }

    fun updateMotivo(motivo: MotivoConsulta) {
        _motivoSeleccionado.value = motivo
        clearMensaje()
    }

    fun updateDuenoSeleccionado(duenoId: String?) {
        _duenoSeleccionado.value = duenoId

        // Auto-seleccionar la mascota del dueño si existe
        if (duenoId != null) {
            val mascotasDelDueno = getMascotasPorDueno(duenoId)
            _mascotaSeleccionada.value = mascotasDelDueno.firstOrNull()?.id
        } else {
            _mascotaSeleccionada.value = null
        }

        clearMensaje()
    }

    /**
     * Obtiene las mascotas que pertenecen a un dueño específico
     * Busca tanto por mascota.duenoId como por dueno.mascotasIds
     */
    fun getMascotasPorDueno(duenoId: String?): List<Mascota> {
        if (duenoId == null) return emptyList()

        // Buscar mascotas que tienen el duenoId asignado
        val mascotasPorDuenoId = _mascotasDisponibles.value.filter { it.duenoId == duenoId }

        // También buscar mascotas que están en la lista mascotasIds del dueño
        val dueno = _duenosDisponibles.value.find { it.id == duenoId }
        val mascotasPorLista = if (dueno != null && dueno.mascotasIds.isNotEmpty()) {
            _mascotasDisponibles.value.filter { it.id in dueno.mascotasIds }
        } else {
            emptyList()
        }

        // Combinar ambas listas sin duplicados
        return (mascotasPorDuenoId + mascotasPorLista).distinctBy { it.id }
    }

    fun updateDiagnostico(value: String) {
        _diagnostico.value = value
        clearMensaje()
    }

    fun guardarConsulta(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            // Validación
            if (_diagnostico.value.length < 3) {
                _mensaje.value = UiMessage(
                    text = "Por favor, completa el diagnóstico (mínimo 3 caracteres)",
                    type = UiMessage.MessageType.ERROR
                )
                return@launch
            }

            // Limpiar y formatear datos
            val diagnosticoLimpio = _diagnostico.value.cleanSpaces()

            val consulta = Consulta(
                id = _consultaEditando.value ?: java.util.UUID.randomUUID().toString(),
                motivo = _motivoSeleccionado.value,
                duenoId = _duenoSeleccionado.value,
                mascotaId = _mascotaSeleccionada.value,
                diagnostico = diagnosticoLimpio
            )

            val result = if (_consultaEditando.value != null) {
                repository.updateConsulta(consulta)
            } else {
                repository.addConsulta(consulta)
            }

            result.fold(
                onSuccess = {
                    val isEdicion = _consultaEditando.value != null
                    val mensajeExito = if (isEdicion)
                        "Consulta actualizada exitosamente"
                    else
                        "Consulta registrada exitosamente"

                    // Obtener nombre de la mascota para la descripción
                    val mascota = _mascotaSeleccionada.value?.let { mascotaId ->
                        _mascotasDisponibles.value.find { it.id == mascotaId }
                    }

                    // Registrar actividad
                    val tipoActividad = if (isEdicion) TipoActividad.EDICION_CONSULTA else TipoActividad.NUEVA_CONSULTA
                    val descripcionActividad = if (isEdicion)
                        "Se editó consulta: ${consulta.motivo.displayName} - ${mascota?.nombre ?: "Sin mascota"}"
                    else
                        "Nueva consulta: ${consulta.motivo.displayName} - ${mascota?.nombre ?: "Sin mascota"}"

                    actividadRepository.add(
                        Actividad(
                            tipo = tipoActividad,
                            descripcion = descripcionActividad,
                            entidadId = consulta.id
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
     * Inicia el modo de edición para una consulta
     */
    fun iniciarEdicion(consulta: Consulta) {
        _consultaEditando.value = consulta.id
        _motivoSeleccionado.value = consulta.motivo
        _duenoSeleccionado.value = consulta.duenoId
        _mascotaSeleccionada.value = consulta.mascotaId
        _diagnostico.value = consulta.diagnostico
        _mensaje.value = UiMessage(
            text = "Editando consulta: ${consulta.motivo.displayName}",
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
        _motivoSeleccionado.value = MotivoConsulta.CHEQUEO_GENERAL
        _duenoSeleccionado.value = null
        _mascotaSeleccionada.value = null
        _diagnostico.value = ""
        _consultaEditando.value = null
    }

    private fun clearMensaje() {
        _mensaje.value = null
    }

    /**
     * Elimina una consulta por su ID
     */
    fun eliminarConsulta(id: String) {
        viewModelScope.launch {
            // Obtener información de la consulta antes de eliminar
            val consulta = repository.getConsultaById(id)
            val result = repository.deleteConsulta(id)
            result.fold(
                onSuccess = {
                    // Registrar actividad
                    actividadRepository.add(
                        Actividad(
                            tipo = TipoActividad.ELIMINACION_CONSULTA,
                            descripcion = "Se eliminó consulta: ${consulta?.motivo?.displayName ?: "Desconocida"}",
                            entidadId = id
                        )
                    )

                    _mensaje.value = UiMessage(
                        text = "Consulta eliminada exitosamente",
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
     * Obtiene el dueño por su ID
     */
    fun getDuenoById(duenoId: String?): Dueno? {
        return _duenosDisponibles.value.find { it.id == duenoId }
    }

    /**
     * Obtiene la mascota por su ID
     */
    fun getMascotaById(mascotaId: String?): Mascota? {
        return _mascotasDisponibles.value.find { it.id == mascotaId }
    }
}
