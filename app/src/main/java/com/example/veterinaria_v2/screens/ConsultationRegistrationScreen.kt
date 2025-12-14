package com.example.veterinaria_v2.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.veterinaria_v2.model.Consulta
import com.example.veterinaria_v2.model.Dueno
import com.example.veterinaria_v2.model.Mascota
import com.example.veterinaria_v2.model.MotivoConsulta
import com.example.veterinaria_v2.service.ReminderScheduler
import com.example.veterinaria_v2.ui.components.EmptyStateCard
import com.example.veterinaria_v2.ui.components.SectionHeader
import com.example.veterinaria_v2.ui.components.ValidatedTextField
import com.example.veterinaria_v2.ui.state.UiMessage
import com.example.veterinaria_v2.util.toFormattedDateTime
import com.example.veterinaria_v2.viewmodel.RegistroConsultaViewModel
import com.example.veterinaria_v2.viewmodel.ViewModelFactory

/**
 * Vista de registro de consultas
 * Material Theme 3: Diseño moderno con OutlinedTextField y validaciones
 * Siguiendo KISS: Vista simple que delega toda la lógica al ViewModel
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultationRegistrationScreen(
    navController: NavController,
    viewModel: RegistroConsultaViewModel = viewModel(factory = ViewModelFactory.shared)
) {
    val context = LocalContext.current

    // Observar estados del ViewModel
    val motivoSeleccionado by viewModel.motivoSeleccionado.collectAsState()
    val duenoSeleccionado by viewModel.duenoSeleccionado.collectAsState()
    val duenosDisponibles by viewModel.duenosDisponibles.collectAsState()
    val diagnostico by viewModel.diagnostico.collectAsState()
    val visible by viewModel.isVisible.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val consultas by viewModel.consultas.collectAsState()
    val consultaEditando by viewModel.consultaEditando.collectAsState()

    // Estados de validación calculados reactivamente
    val isFormValid = diagnostico.length >= 3
    val isEditMode = consultaEditando != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) "✏️ Editar Consulta" else "📋 Nueva Consulta",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isEditMode) viewModel.cancelarEdicion()
                        else navController.popBackStack()
                    }) {
                        Icon(
                            if (isEditMode) Icons.Default.Close else Icons.Default.ArrowBack,
                            contentDescription = if (isEditMode) "Cancelar" else "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isEditMode)
                        MaterialTheme.colorScheme.tertiaryContainer
                    else
                        MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = if (isEditMode)
                        MaterialTheme.colorScheme.onTertiaryContainer
                    else
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(800)),
            exit = fadeOut(animationSpec = tween(800))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Formulario
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                if (isEditMode) "Editar Consulta" else "Nueva Consulta",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isEditMode)
                                    MaterialTheme.colorScheme.tertiary
                                else
                                    MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Selector de Motivo de consulta
                            Text(
                                "Motivo de la consulta",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(MotivoConsulta.entries.toList()) { motivo ->
                                    FilterChip(
                                        selected = motivoSeleccionado == motivo,
                                        onClick = { viewModel.updateMotivo(motivo) },
                                        label = {
                                            Text("${motivo.emoji} ${motivo.displayName}")
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Selector de Dueño
                            Text(
                                "Dueño (opcional)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (duenosDisponibles.isEmpty()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Text(
                                        "No hay dueños registrados. Registra un dueño primero.",
                                        modifier = Modifier.padding(12.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Opción "Sin dueño"
                                    item {
                                        FilterChip(
                                            selected = duenoSeleccionado == null,
                                            onClick = { viewModel.updateDuenoSeleccionado(null) },
                                            label = { Text("Sin asignar") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        )
                                    }
                                    items(duenosDisponibles) { dueno ->
                                        FilterChip(
                                            selected = duenoSeleccionado == dueno.id,
                                            onClick = { viewModel.updateDuenoSeleccionado(dueno.id) },
                                            label = { Text("👤 ${dueno.nombre}") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Mostrar mascota del dueño seleccionado (automático)
                            if (duenoSeleccionado != null) {
                                val mascotasDelDueno = viewModel.getMascotasPorDueno(duenoSeleccionado)

                                Text(
                                    "Mascota del dueño",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                if (mascotasDelDueno.isEmpty()) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                        )
                                    ) {
                                        Text(
                                            "⚠️ Este dueño no tiene mascotas asignadas",
                                            modifier = Modifier.padding(12.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                } else {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            mascotasDelDueno.forEach { mascota ->
                                                Text(
                                                    "${mascota.tipo.emoji} ${mascota.nombre} (${mascota.raza})",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Campo Diagnóstico con validación
                            ValidatedTextField(
                                value = diagnostico,
                                onValueChange = { viewModel.updateDiagnostico(it) },
                                label = "Diagnóstico",
                                placeholder = "Describe el diagnóstico o resultado",
                                minValidLength = 3,
                                singleLine = false,
                                minLines = 2,
                                maxLines = 4,
                                errorMessage = "El diagnóstico debe tener al menos 3 caracteres"
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Mostrar mensaje si existe
                            mensaje?.let { msg ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = when (msg.type) {
                                            UiMessage.MessageType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
                                            UiMessage.MessageType.ERROR -> MaterialTheme.colorScheme.errorContainer
                                            UiMessage.MessageType.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
                                            UiMessage.MessageType.INFO -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                ) {
                                    Text(
                                        text = msg.text,
                                        modifier = Modifier.padding(12.dp),
                                        color = when (msg.type) {
                                            UiMessage.MessageType.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer
                                            UiMessage.MessageType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
                                            UiMessage.MessageType.WARNING -> MaterialTheme.colorScheme.onTertiaryContainer
                                            UiMessage.MessageType.INFO -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // Botones
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.guardarConsulta {
                                            // Programar recordatorio solo al crear nueva consulta
                                            if (!isEditMode) {
                                                val scheduler = ReminderScheduler(context)
                                                scheduler.scheduleReminder(
                                                    consultaId = System.currentTimeMillis().toString(),
                                                    title = "Seguimiento de Consulta",
                                                    message = "Recuerda hacer seguimiento: ${motivoSeleccionado.displayName}",
                                                    delayMinutes = 1
                                                )
                                            }
                                        }
                                    },
                                    enabled = isFormValid,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = if (isEditMode)
                                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                    else
                                        ButtonDefaults.buttonColors()
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isEditMode) "Actualizar" else "Guardar")
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (isEditMode) viewModel.cancelarEdicion()
                                        else navController.popBackStack()
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(if (isEditMode) "Cancelar" else "Volver")
                                }
                            }
                        }
                    }
                }

                // Separador
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Título de lista
                item {
                    SectionHeader(title = "Consultas Registradas", count = consultas.size)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Lista de consultas
                if (consultas.isEmpty()) {
                    item {
                        EmptyStateCard(message = "No hay consultas registradas aún")
                    }
                } else {
                    items(consultas, key = { it.id }) { consulta ->
                        ConsultaItemCard(
                            consulta = consulta,
                            dueno = viewModel.getDuenoById(consulta.duenoId),
                            mascota = viewModel.getMascotaById(consulta.mascotaId),
                            isBeingEdited = consulta.id == consultaEditando,
                            onShareClick = { shareConsulta(context, consulta, viewModel.getDuenoById(consulta.duenoId), viewModel.getMascotaById(consulta.mascotaId)) },
                            onEditClick = { viewModel.iniciarEdicion(consulta) },
                            onDeleteClick = { viewModel.eliminarConsulta(consulta.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConsultaItemCard(
    consulta: Consulta,
    dueno: Dueno?,
    mascota: Mascota?,
    isBeingEdited: Boolean = false,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isBeingEdited)
                MaterialTheme.colorScheme.tertiaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isBeingEdited) 8.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${consulta.motivo.emoji} ${consulta.motivo.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isBeingEdited) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "• Editando",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    // Mostrar mascota si existe
                    if (mascota != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${mascota.tipo.emoji} Mascota: ${mascota.nombre} (${mascota.raza})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    // Mostrar dueño si existe
                    if (dueno != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "👤 Dueño: ${dueno.nombre}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Diagnóstico: ${consulta.diagnostico}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "📅 ${consulta.fecha.toFormattedDateTime()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onShareClick) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Compartir",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEditClick, enabled = !isBeingEdited) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = if (isBeingEdited)
                            MaterialTheme.colorScheme.outline
                        else
                            MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * Comparte los datos de una consulta usando Intent implícito
 */
private fun shareConsulta(context: Context, consulta: Consulta, dueno: Dueno?, mascota: Mascota?) {
    val mascotaText = if (mascota != null) "${mascota.tipo.emoji} Mascota: ${mascota.nombre} (${mascota.raza})" else "🐾 Sin mascota asignada"
    val duenoText = if (dueno != null) "👤 Dueño: ${dueno.nombre}" else "👤 Sin dueño asignado"

    val shareText = """
        📋 Consulta Veterinaria
        
        🔸 Motivo: ${consulta.motivo.emoji} ${consulta.motivo.displayName}
        $mascotaText
        $duenoText
        🔸 Diagnóstico: ${consulta.diagnostico}
        🔸 Fecha: ${consulta.fecha.toFormattedDateTime()}
        
        Enviado desde Veterinaria App 🐾
    """.trimIndent()

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        putExtra(Intent.EXTRA_SUBJECT, "Consulta Veterinaria - ${consulta.motivo.displayName}")
        type = "text/plain"
    }

    val shareIntent = Intent.createChooser(sendIntent, "Compartir consulta via")
    context.startActivity(shareIntent)
}
