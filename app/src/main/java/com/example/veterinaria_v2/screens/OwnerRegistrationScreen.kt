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
import com.example.veterinaria_v2.ui.components.EmptyStateCard
import com.example.veterinaria_v2.ui.components.SectionHeader
import com.example.veterinaria_v2.ui.components.ValidatedTextField
import com.example.veterinaria_v2.ui.state.UiMessage
import com.example.veterinaria_v2.util.toFormattedDate
import com.example.veterinaria_v2.viewmodel.RegistroDuenoViewModel
import com.example.veterinaria_v2.viewmodel.ViewModelFactory

/**
 * Vista de registro de dueños
 * Material Theme 3: Diseño moderno con OutlinedTextField y validaciones
 * Siguiendo KISS: Vista simple que delega toda la lógica al ViewModel
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerRegistrationScreen(
    navController: NavController,
    viewModel: RegistroDuenoViewModel = viewModel(factory = ViewModelFactory.shared)
) {
    val context = LocalContext.current

    // Observar estados del ViewModel
    val nombre by viewModel.nombre.collectAsState()
    val direccion by viewModel.direccion.collectAsState()
    val mascotasSeleccionadas by viewModel.mascotasSeleccionadas.collectAsState()
    val mascotasDisponibles by viewModel.mascotasDisponibles.collectAsState()
    val visible by viewModel.isVisible.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val duenos by viewModel.duenos.collectAsState()
    val duenoEditando by viewModel.duenoEditando.collectAsState()

    // Estados de validación calculados reactivamente
    val isFormValid = nombre.length >= 2 && direccion.length >= 5
    val isEditMode = duenoEditando != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) "✏️ Editar Dueño" else "👤 Registro de Dueño",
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
                                if (isEditMode) "Editar Dueño" else "Nuevo Dueño",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isEditMode)
                                    MaterialTheme.colorScheme.tertiary
                                else
                                    MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Campo Nombre con validación
                            ValidatedTextField(
                                value = nombre,
                                onValueChange = { viewModel.updateNombre(it) },
                                label = "Nombre del dueño",
                                placeholder = "Ej: Juan Pérez",
                                minValidLength = 2,
                                errorMessage = "El nombre debe tener al menos 2 caracteres"
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Campo Dirección con validación
                            ValidatedTextField(
                                value = direccion,
                                onValueChange = { viewModel.updateDireccion(it) },
                                label = "Dirección",
                                placeholder = "Ej: Av. Principal 123",
                                minValidLength = 5,
                                errorMessage = "La dirección debe tener al menos 5 caracteres"
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Selector de mascotas
                            Text(
                                "Mascotas del dueño",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (mascotasDisponibles.isEmpty()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Text(
                                        "No hay mascotas disponibles. Las mascotas registradas pueden ya tener un dueño asignado o no hay mascotas registradas.",
                                        modifier = Modifier.padding(12.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(mascotasDisponibles) { mascota ->
                                        FilterChip(
                                            selected = mascotasSeleccionadas.contains(mascota.id),
                                            onClick = { viewModel.toggleMascotaSeleccionada(mascota.id) },
                                            label = {
                                                Text("${mascota.tipo.emoji} ${mascota.nombre}")
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }

                                if (mascotasSeleccionadas.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Mascotas seleccionadas: ${mascotasSeleccionadas.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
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
                                        viewModel.guardarDueno {}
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

                // Título de lista
                item {
                    SectionHeader(title = "Dueños Registrados", count = duenos.size)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Lista de dueños
                if (duenos.isEmpty()) {
                    item {
                        EmptyStateCard(message = "No hay dueños registrados aún")
                    }
                } else {
                    items(duenos, key = { it.id }) { dueno ->
                        DuenoItemCard(
                            dueno = dueno,
                            mascotasDelDueno = viewModel.getNombresMascotas(dueno.mascotasIds),
                            isBeingEdited = dueno.id == duenoEditando,
                            onShareClick = { shareDueno(context, dueno, viewModel.getNombresMascotas(dueno.mascotasIds)) },
                            onEditClick = { viewModel.iniciarEdicion(dueno) },
                            onDeleteClick = { viewModel.eliminarDueno(dueno.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DuenoItemCard(
    dueno: Dueno,
    mascotasDelDueno: List<Mascota>,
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
                            "👤 ${dueno.nombre}",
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
                        "📍 ${dueno.direccion}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Mostrar mascotas del dueño
                    if (mascotasDelDueno.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "🐾 Mascotas: ${mascotasDelDueno.joinToString(", ") { "${it.tipo.emoji} ${it.nombre}" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "📅 Registrado: ${dueno.fechaRegistro.toFormattedDate()}",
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
 * Comparte los datos de un dueño usando Intent implícito
 */
private fun shareDueno(context: Context, dueno: Dueno, mascotas: List<Mascota>) {
    val mascotasText = if (mascotas.isNotEmpty()) {
        "🐾 Mascotas: ${mascotas.joinToString(", ") { "${it.tipo.emoji} ${it.nombre}" }}"
    } else {
        "🐾 Sin mascotas registradas"
    }

    val shareText = """
        👤 Dueño - Veterinaria
        
        🔸 Nombre: ${dueno.nombre}
        🔸 Dirección: ${dueno.direccion}
        $mascotasText
        🔸 Registrado: ${dueno.fechaRegistro.toFormattedDate()}
        
        Enviado desde Veterinaria App 🐾
    """.trimIndent()

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        putExtra(Intent.EXTRA_SUBJECT, "Dueño - ${dueno.nombre}")
        type = "text/plain"
    }

    val shareIntent = Intent.createChooser(sendIntent, "Compartir dueño via")
    context.startActivity(shareIntent)
}
