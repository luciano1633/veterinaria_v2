package com.example.veterinaria_v2.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.veterinaria_v2.model.Cita
import com.example.veterinaria_v2.model.EstadoCita
import com.example.veterinaria_v2.model.MotivoConsulta
import com.example.veterinaria_v2.viewmodel.CitaViewModel
import com.example.veterinaria_v2.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

/**
 * Pantalla de gestión de citas
 * Siguiendo KISS y Material Theme 3
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitaRegistrationScreen(
    navController: NavController,
    viewModel: CitaViewModel = viewModel(factory = ViewModelFactory.shared)
) {
    val context = LocalContext.current

    // Estados del ViewModel
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val selectedDuenoId by viewModel.selectedDuenoId.collectAsState()
    val selectedMascotaId by viewModel.selectedMascotaId.collectAsState()
    val selectedMotivo by viewModel.selectedMotivo.collectAsState()
    val fechaProgramada by viewModel.fechaProgramada.collectAsState()
    val notas by viewModel.notas.collectAsState()

    // Datos de repositorios
    val duenos by viewModel.duenos.collectAsState(initial = emptyList())
    val todasMascotas by viewModel.mascotas.collectAsState(initial = emptyList())
    val citas by viewModel.citas.collectAsState(initial = emptyList())

    // Mascotas del dueño seleccionado (calculado reactivamente en el ViewModel)
    val mascotasDelDueno by viewModel.mascotasDelDueno.collectAsState()


    // Estados de dropdown
    var expandedDueno by remember { mutableStateOf(false) }
    var expandedMascota by remember { mutableStateOf(false) }
    var expandedMotivo by remember { mutableStateOf(false) }

    // Estado de tab (0 = Nueva Cita, 1 = Ver Citas)
    var selectedTab by remember { mutableStateOf(0) }

    // Animación
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    // Snackbar
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📅 Gestión de Citas") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500)) + slideInVertically(),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Nueva Cita") },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Ver Citas (${citas.size})") },
                        icon = { Icon(Icons.Default.List, contentDescription = null) }
                    )
                }

                when (selectedTab) {
                    0 -> NuevaCitaTab(
                        duenos = duenos,
                        mascotasDelDueno = mascotasDelDueno,
                        selectedDuenoId = selectedDuenoId,
                        selectedMascotaId = selectedMascotaId,
                        selectedMotivo = selectedMotivo,
                        fechaProgramada = fechaProgramada,
                        notas = notas,
                        expandedDueno = expandedDueno,
                        expandedMascota = expandedMascota,
                        expandedMotivo = expandedMotivo,
                        isLoading = isLoading,
                        onExpandedDuenoChange = { expandedDueno = it },
                        onExpandedMascotaChange = { expandedMascota = it },
                        onExpandedMotivoChange = { expandedMotivo = it },
                        onDuenoSelected = { viewModel.setSelectedDueno(it) },
                        onMascotaSelected = { viewModel.setSelectedMascota(it) },
                        onMotivoSelected = { viewModel.setSelectedMotivo(it) },
                        onFechaChanged = { viewModel.setFechaProgramada(it) },
                        onNotasChanged = { viewModel.setNotas(it) },
                        onGuardarClick = { viewModel.guardarCita() },
                        context = context
                    )
                    1 -> VerCitasTab(
                        citas = citas,
                        duenos = duenos,
                        mascotas = todasMascotas,
                        onConfirmar = { viewModel.confirmarCita(it) },
                        onCancelar = { viewModel.cancelarCita(it) },
                        onEliminar = { viewModel.eliminarCita(it) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NuevaCitaTab(
    duenos: List<com.example.veterinaria_v2.model.Dueno>,
    mascotasDelDueno: List<com.example.veterinaria_v2.model.Mascota>,
    selectedDuenoId: String?,
    selectedMascotaId: String?,
    selectedMotivo: MotivoConsulta,
    fechaProgramada: Long,
    notas: String,
    expandedDueno: Boolean,
    expandedMascota: Boolean,
    expandedMotivo: Boolean,
    isLoading: Boolean,
    onExpandedDuenoChange: (Boolean) -> Unit,
    onExpandedMascotaChange: (Boolean) -> Unit,
    onExpandedMotivoChange: (Boolean) -> Unit,
    onDuenoSelected: (String) -> Unit,
    onMascotaSelected: (String) -> Unit,
    onMotivoSelected: (MotivoConsulta) -> Unit,
    onFechaChanged: (Long) -> Unit,
    onNotasChanged: (String) -> Unit,
    onGuardarClick: () -> Unit,
    context: android.content.Context
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val calendar = remember { Calendar.getInstance().apply { timeInMillis = fechaProgramada } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Título
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "📅 Programar Nueva Cita",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Complete los datos para agendar una cita",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }

        // Selector de Dueño
        ExposedDropdownMenuBox(
            expanded = expandedDueno,
            onExpandedChange = { onExpandedDuenoChange(!expandedDueno) }
        ) {
            OutlinedTextField(
                value = duenos.find { it.id == selectedDuenoId }?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Seleccionar Dueño *") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDueno) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                colors = OutlinedTextFieldDefaults.colors()
            )
            ExposedDropdownMenu(
                expanded = expandedDueno,
                onDismissRequest = { onExpandedDuenoChange(false) }
            ) {
                if (duenos.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No hay dueños registrados") },
                        onClick = { onExpandedDuenoChange(false) }
                    )
                } else {
                    duenos.forEach { dueno ->
                        DropdownMenuItem(
                            text = { Text(dueno.nombre) },
                            onClick = {
                                onDuenoSelected(dueno.id)
                                onExpandedDuenoChange(false)
                            },
                            leadingIcon = { Text("👤") }
                        )
                    }
                }
            }
        }

        // Selector de Mascota (dependiente del dueño)
        // Key para forzar recomposición cuando cambian las mascotas
        androidx.compose.runtime.key(mascotasDelDueno.size, selectedDuenoId) {
            ExposedDropdownMenuBox(
                expanded = expandedMascota,
                onExpandedChange = {
                    if (selectedDuenoId != null) {
                        onExpandedMascotaChange(!expandedMascota)
                    }
                }
            ) {
                OutlinedTextField(
                    value = mascotasDelDueno.find { it.id == selectedMascotaId }?.nombre ?: "",
                    onValueChange = {},
                    readOnly = true,
                    enabled = selectedDuenoId != null,
                    label = { Text("Seleccionar Mascota * (${mascotasDelDueno.size})") },
                    leadingIcon = {
                        Text(
                            mascotasDelDueno.find { it.id == selectedMascotaId }?.tipo?.emoji ?: "🐾"
                        )
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMascota) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors()
                )
                ExposedDropdownMenu(
                    expanded = expandedMascota,
                    onDismissRequest = { onExpandedMascotaChange(false) }
                ) {
                    if (mascotasDelDueno.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Este dueño no tiene mascotas asignadas") },
                            onClick = { onExpandedMascotaChange(false) }
                        )
                    } else {
                        mascotasDelDueno.forEach { mascota ->
                            DropdownMenuItem(
                                text = { Text("${mascota.tipo.emoji} ${mascota.nombre}") },
                                onClick = {
                                    onMascotaSelected(mascota.id)
                                    onExpandedMascotaChange(false)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Selector de Motivo
        ExposedDropdownMenuBox(
            expanded = expandedMotivo,
            onExpandedChange = { onExpandedMotivoChange(!expandedMotivo) }
        ) {
            OutlinedTextField(
                value = "${selectedMotivo.emoji} ${selectedMotivo.displayName}",
                onValueChange = {},
                readOnly = true,
                label = { Text("Motivo de la Cita") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMotivo) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                colors = OutlinedTextFieldDefaults.colors()
            )
            ExposedDropdownMenu(
                expanded = expandedMotivo,
                onDismissRequest = { onExpandedMotivoChange(false) }
            ) {
                MotivoConsulta.entries.forEach { motivo ->
                    DropdownMenuItem(
                        text = { Text("${motivo.emoji} ${motivo.displayName}") },
                        onClick = {
                            onMotivoSelected(motivo)
                            onExpandedMotivoChange(false)
                        }
                    )
                }
            }
        }

        // Selector de Fecha y Hora
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    // Mostrar DatePicker
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            // Después de seleccionar fecha, mostrar TimePicker
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    calendar.set(Calendar.YEAR, year)
                                    calendar.set(Calendar.MONTH, month)
                                    calendar.set(Calendar.DAY_OF_MONTH, day)
                                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                                    calendar.set(Calendar.MINUTE, minute)
                                    onFechaChanged(calendar.timeInMillis)
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                            ).show()
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "Fecha y Hora de la Cita *",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        dateFormat.format(Date(fechaProgramada)),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Editar",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Notas adicionales
        OutlinedTextField(
            value = notas,
            onValueChange = onNotasChanged,
            label = { Text("Notas adicionales (opcional)") },
            leadingIcon = { Icon(Icons.Default.Create, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Botón guardar
        Button(
            onClick = onGuardarClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = selectedDuenoId != null && selectedMascotaId != null && !isLoading,
            shape = RoundedCornerShape(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Programar Cita", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun VerCitasTab(
    citas: List<Cita>,
    duenos: List<com.example.veterinaria_v2.model.Dueno>,
    mascotas: List<com.example.veterinaria_v2.model.Mascota>,
    onConfirmar: (String) -> Unit,
    onCancelar: (String) -> Unit,
    onEliminar: (String) -> Unit
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    if (citas.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📅", style = MaterialTheme.typography.displayLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "No hay citas programadas",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Las citas aparecerán aquí cuando las programes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(citas.sortedBy { it.fechaProgramada }) { cita ->
                val mascota = mascotas.find { it.id == cita.mascotaId }
                val dueno = duenos.find { it.id == cita.duenoId }

                CitaCard(
                    cita = cita,
                    mascotaNombre = mascota?.nombre ?: "Desconocido",
                    mascotaEmoji = mascota?.tipo?.emoji ?: "🐾",
                    duenoNombre = dueno?.nombre ?: "Desconocido",
                    fechaFormateada = dateFormat.format(Date(cita.fechaProgramada)),
                    onConfirmar = { onConfirmar(cita.id) },
                    onCancelar = { onCancelar(cita.id) },
                    onEliminar = { onEliminar(cita.id) }
                )
            }
        }
    }
}

@Composable
private fun CitaCard(
    cita: Cita,
    mascotaNombre: String,
    mascotaEmoji: String,
    duenoNombre: String,
    fechaFormateada: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    onEliminar: () -> Unit
) {
    val containerColor = when (cita.estado) {
        EstadoCita.PENDIENTE -> MaterialTheme.colorScheme.surfaceVariant
        EstadoCita.CONFIRMADA -> MaterialTheme.colorScheme.primaryContainer
        EstadoCita.EN_PROGRESO -> MaterialTheme.colorScheme.tertiaryContainer
        EstadoCita.COMPLETADA -> MaterialTheme.colorScheme.secondaryContainer
        EstadoCita.CANCELADA -> MaterialTheme.colorScheme.errorContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header con estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(mascotaEmoji, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            mascotaNombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Dueño: $duenoNombre",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
                AssistChip(
                    onClick = {},
                    label = { Text("${cita.estado.emoji} ${cita.estado.displayName}") }
                )
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            // Detalles
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(fechaFormateada, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(cita.motivo.emoji)
                Spacer(modifier = Modifier.width(8.dp))
                Text(cita.motivo.displayName, style = MaterialTheme.typography.bodyMedium)
            }

            if (cita.notas.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "📝 ${cita.notas}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            // Acciones (solo para citas pendientes o confirmadas)
            if (cita.estado == EstadoCita.PENDIENTE || cita.estado == EstadoCita.CONFIRMADA) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (cita.estado == EstadoCita.PENDIENTE) {
                        OutlinedButton(
                            onClick = onConfirmar,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Confirmar")
                        }
                    }
                    OutlinedButton(
                        onClick = onCancelar,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancelar")
                    }
                }
            }

            // Botón eliminar para citas canceladas o completadas
            if (cita.estado == EstadoCita.CANCELADA || cita.estado == EstadoCita.COMPLETADA) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = onEliminar,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar")
                }
            }
        }
    }
}

