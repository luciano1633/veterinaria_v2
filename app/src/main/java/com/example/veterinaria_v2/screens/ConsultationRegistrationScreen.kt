package com.example.veterinaria_v2.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.veterinaria_v2.viewmodel.RegistroConsultaViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Vista de registro de consultas
 * Siguiendo KISS: Vista simple que solo presenta información y captura eventos
 * No contiene lógica de negocio, delega todo al ViewModel
 */
@Composable
fun ConsultationRegistrationScreen(
    navController: NavController,
    viewModel: RegistroConsultaViewModel = viewModel()
) {
    // Observar estados del ViewModel
    val motivo by viewModel.motivo.collectAsState()
    val diagnostico by viewModel.diagnostico.collectAsState()
    val visible by viewModel.isVisible.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val consultas by viewModel.consultas.collectAsState()

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(800)),
        exit = fadeOut(animationSpec = tween(800))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Registro de Consulta", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = motivo,
                onValueChange = { viewModel.updateMotivo(it) },
                label = { Text("Motivo") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            TextField(
                value = diagnostico,
                onValueChange = { viewModel.updateDiagnostico(it) },
                label = { Text("Diagnóstico") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Mostrar mensaje si existe
            mensaje?.let {
                Text(
                    text = it,
                    color = if (it.contains("exitosamente")) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = {
                    viewModel.guardarConsulta {
                        // Opcional: navegar de vuelta después de guardar
                    }
                }) {
                    Text("Guardar")
                }

                OutlinedButton(onClick = { navController.popBackStack() }) {
                    Text("Volver")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            // Lista de consultas registradas
            Text("Consultas Registradas (${consultas.size})", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(consultas) { consulta ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Motivo: ${consulta.motivo}", style = MaterialTheme.typography.bodyLarge)
                            Text("Diagnóstico: ${consulta.diagnostico}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Fecha: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(consulta.fecha))}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

