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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.veterinaria_v2.model.Dueno
import com.example.veterinaria_v2.model.Mascota
import com.example.veterinaria_v2.model.TipoMascota
import com.example.veterinaria_v2.ui.components.EmptyStateCard
import com.example.veterinaria_v2.ui.components.SectionHeader
import com.example.veterinaria_v2.ui.components.ValidatedTextField
import com.example.veterinaria_v2.ui.state.UiMessage
import com.example.veterinaria_v2.util.toFormattedDate
import com.example.veterinaria_v2.viewmodel.RegistroMascotaViewModel
import com.example.veterinaria_v2.viewmodel.ViewModelFactory
import java.util.*

/**
 * Vista de registro de mascotas
 * Material Theme 3: Diseño moderno con OutlinedTextField y validaciones
 * Siguiendo KISS: Vista simple que delega toda la lógica al ViewModel
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetRegistrationScreen(
    navController: NavController,
    viewModel: RegistroMascotaViewModel = viewModel(factory = ViewModelFactory.shared)
) {
    val context = LocalContext.current

    // Observar estados del ViewModel
    val nombre by viewModel.nombre.collectAsState()
    val tipoMascota by viewModel.tipoMascota.collectAsState()
    val raza by viewModel.raza.collectAsState()
    val duenoSeleccionado by viewModel.duenoSeleccionado.collectAsState()
    val duenosDisponibles by viewModel.duenosDisponibles.collectAsState()
    val visible by viewModel.isVisible.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val mascotas by viewModel.mascotas.collectAsState()
    val mascotaEditando by viewModel.mascotaEditando.collectAsState()

    // Estados de validación calculados reactivamente
    val isFormValid = nombre.length >= 2 && raza.length >= 2
    val isEditMode = mascotaEditando != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) "✏️ Editar Mascota" else "🐾 Registro de Mascota",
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
                                if (isEditMode) "Editar Mascota" else "Nueva Mascota",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isEditMode)
                                    MaterialTheme.colorScheme.tertiary
                                else
                                    MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Campo Nombre con validación usando componente reutilizable
                            ValidatedTextField(
                                value = nombre,
                                onValueChange = { viewModel.updateNombre(it) },
                                label = "Nombre de la mascota",
                                placeholder = "Ej: Max, Luna, etc.",
                                minValidLength = 2,
                                errorMessage = "El nombre debe tener al menos 2 caracteres"
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Selector de tipo de mascota
                            Text(
                                "Tipo de mascota",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TipoMascota.entries.forEach { tipo ->
                                    FilterChip(
                                        selected = tipoMascota == tipo,
                                        onClick = { viewModel.updateTipoMascota(tipo) },
                                        label = {
                                            Text("${tipo.emoji} ${tipo.displayName}")
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Campo Raza con validación
                            ValidatedTextField(
                                value = raza,
                                onValueChange = { viewModel.updateRaza(it) },
                                label = "Raza",
                                placeholder = "Ej: Labrador, Persa, etc.",
                                minValidLength = 2,
                                errorMessage = "La raza debe tener al menos 2 caracteres"
                            )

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
                                        viewModel.guardarMascota {}
                                    },
                                    enabled = isFormValid,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = if (isEditMode)
                                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                    else
                                        ButtonDefaults.buttonColors()
                                ) {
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

                // Título de lista usando componente reutilizable
                item {
                    SectionHeader(title = "Mascotas Registradas", count = mascotas.size)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Lista de mascotas
                if (mascotas.isEmpty()) {
                    item {
                        EmptyStateCard(message = "No hay mascotas registradas aún")
                    }
                } else {
                    items(mascotas, key = { it.id }) { mascota ->
                        MascotaItemCard(
                            mascota = mascota,
                            dueno = viewModel.getDuenoById(mascota.duenoId),
                            isBeingEdited = mascota.id == mascotaEditando,
                            onShareClick = { shareMascota(context, mascota, viewModel.getDuenoById(mascota.duenoId)) },
                            onEditClick = { viewModel.iniciarEdicion(mascota) },
                            onDeleteClick = { viewModel.eliminarMascota(mascota.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MascotaItemCard(
    mascota: Mascota,
    dueno: Dueno?,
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
                            "${mascota.tipo.emoji} ${mascota.nombre}",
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
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Raza: ${mascota.raza}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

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
                        "📅 Registrado: ${mascota.fechaRegistro.toFormattedDate()}",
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
 * Comparte los datos de una mascota usando Intent implícito
 */
private fun shareMascota(context: Context, mascota: Mascota, dueno: Dueno?) {
    val duenoText = if (dueno != null) "👤 Dueño: ${dueno.nombre}" else "👤 Sin dueño asignado"

    val shareText = """
        🐾 Mascota Veterinaria
        
        🔸 Nombre: ${mascota.nombre}
        🔸 Tipo: ${mascota.tipo.emoji} ${mascota.tipo.displayName}
        🔸 Raza: ${mascota.raza}
        $duenoText
        🔸 Registrado: ${mascota.fechaRegistro.toFormattedDate()}
        
        Enviado desde Veterinaria App 🐾
    """.trimIndent()

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        putExtra(Intent.EXTRA_SUBJECT, "Mascota - ${mascota.nombre}")
        type = "text/plain"
    }

    val shareIntent = Intent.createChooser(sendIntent, "Compartir mascota via")
    context.startActivity(shareIntent)
}
