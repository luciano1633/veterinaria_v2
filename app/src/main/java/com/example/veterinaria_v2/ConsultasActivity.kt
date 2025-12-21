package com.example.veterinaria_v2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.veterinaria_v2.model.Consulta
import com.example.veterinaria_v2.model.Dueno
import com.example.veterinaria_v2.model.Mascota
import com.example.veterinaria_v2.repository.RepositoryProvider
import com.example.veterinaria_v2.ui.theme.Veterinaria_v2Theme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * Activity para gestión de consultas
 * Demuestra el uso de Explicit Intents para navegación entre actividades
 * Siguiendo Single Responsibility Principle: Solo gestiona la lista de consultas
 */
class ConsultasActivity : ComponentActivity() {

    companion object {
        /**
         * Crea un Intent explícito para iniciar esta Activity
         */
        fun newIntent(context: Context): Intent {
            return Intent(context, ConsultasActivity::class.java)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Veterinaria_v2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ConsultasListScreen(
                        onBackClick = { finish() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultasListScreen(
    onBackClick: () -> Unit
) {
    // Usar repositorios compartidos
    val consultaRepository = RepositoryProvider.consultaRepository
    val duenoRepository = RepositoryProvider.duenoRepository
    val mascotaRepository = RepositoryProvider.mascotaRepository

    // Observar consultas del repositorio
    val consultas by consultaRepository.getAllConsultas().collectAsState(initial = emptyList())
    val duenos by duenoRepository.getAllDuenos().collectAsState(initial = emptyList())
    val mascotas by mascotaRepository.getAllMascotas().collectAsState(initial = emptyList())

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estado para edición
    var consultaEditando by remember { mutableStateOf<Consulta?>(null) }
    var diagnosticoEditado by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📋 Gestión de Consultas") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Navegar a registro de consulta usando Intent explícito
                    val intent = Intent(context, MainActivity::class.java).apply {
                        putExtra("navigate_to", "consultation_registration")
                    }
                    context.startActivity(intent)
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Mostrar contador de consultas
            Text(
                text = "Total: ${consultas.size} consulta(s)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (consultas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "📋",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No hay consultas registradas",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Presiona + para agregar una nueva consulta",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(consultas, key = { it.id }) { consulta ->
                        val dueno = duenos.find { it.id == consulta.duenoId }
                        val mascota = mascotas.find { it.id == consulta.mascotaId }
                        ConsultaCard(
                            consulta = consulta,
                            dueno = dueno,
                            mascota = mascota,
                            onShareClick = { shareConsulta(context, consulta, dueno, mascota) },
                            onEditClick = {
                                consultaEditando = consulta
                                diagnosticoEditado = consulta.diagnostico
                                showEditDialog = true
                            },
                            onDeleteClick = {
                                scope.launch {
                                    consultaRepository.deleteConsulta(consulta.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Diálogo de edición
    if (showEditDialog && consultaEditando != null) {
        AlertDialog(
            onDismissRequest = {
                showEditDialog = false
                consultaEditando = null
            },
            title = {
                Text("✏️ Editar Consulta")
            },
            text = {
                Column {
                    Text(
                        "Motivo: ${consultaEditando!!.motivo.emoji} ${consultaEditando!!.motivo.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    OutlinedTextField(
                        value = diagnosticoEditado,
                        onValueChange = { diagnosticoEditado = it },
                        label = { Text("Diagnóstico") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val consultaActualizada = consultaEditando!!.copy(
                                diagnostico = diagnosticoEditado
                            )
                            consultaRepository.updateConsulta(consultaActualizada)
                            showEditDialog = false
                            consultaEditando = null
                        }
                    },
                    enabled = diagnosticoEditado.length >= 3
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEditDialog = false
                        consultaEditando = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun ConsultaCard(
    consulta: Consulta,
    dueno: Dueno?,
    mascota: Mascota?,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${consulta.motivo.emoji} ${consulta.motivo.displayName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Mostrar mascota si existe
            if (mascota != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${mascota.tipo.emoji} Mascota: ${mascota.nombre} (${mascota.raza})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // Mostrar dueño si existe
            if (dueno != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "👤 Dueño: ${dueno.nombre}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Diagnóstico: ${consulta.diagnostico}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "📅 ${formatDate(consulta.fecha)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(12.dp))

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
                IconButton(onClick = onEditClick) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.secondary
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
 * Comparte los datos de una consulta usando un Intent implícito
 */
private fun shareConsulta(context: Context, consulta: Consulta, dueno: Dueno?, mascota: Mascota?) {
    val mascotaText = if (mascota != null) "${mascota.tipo.emoji} Mascota: ${mascota.nombre} (${mascota.raza})" else "🐾 Sin mascota asignada"
    val duenoText = if (dueno != null) "👤 Dueño: ${dueno.nombre}" else "👤 Sin dueño asignado"

    val shareText = """
        📋 Consulta Veterinaria
        
        Motivo: ${consulta.motivo.emoji} ${consulta.motivo.displayName}
        $mascotaText
        $duenoText
        Diagnóstico: ${consulta.diagnostico}
        Fecha: ${formatDate(consulta.fecha)}
        
        Enviado desde la app Veterinaria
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

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
}

