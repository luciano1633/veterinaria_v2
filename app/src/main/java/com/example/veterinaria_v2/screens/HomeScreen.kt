package com.example.veterinaria_v2.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.veterinaria_v2.viewmodel.MainViewModel

/**
 * Vista de pantalla principal
 * Siguiendo KISS: Vista simple que solo se encarga de la presentación
 * No contiene lógica de negocio, solo consume el estado del ViewModel
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    // Observar estados del ViewModel
    val isLoading by viewModel.isLoading.collectAsState()
    val visible by viewModel.isContentVisible.collectAsState()
    val menuExpanded by viewModel.menuExpanded.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Veterinaria") },
                actions = {
                    IconButton(onClick = { viewModel.toggleMenu() }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { viewModel.dismissMenu() }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Gestión de Mascotas") },
                            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                            onClick = {
                                navController.navigate("pet_registration")
                                viewModel.dismissMenu()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Gestión de Dueños") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            onClick = {
                                navController.navigate("owner_registration")
                                viewModel.dismissMenu()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Gestión de Consultas") },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                            onClick = {
                                navController.navigate("consultation_registration")
                                viewModel.dismissMenu()
                            }
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Cargando datos...")
                }
            } else {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = tween(1000)),
                    exit = fadeOut(animationSpec = tween(1000))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Bienvenido a la Veterinaria", style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            viewModel.hideContent()
                            navController.navigate("pet_registration")
                        }) {
                            Text("Registrar Mascota")
                        }
                    }
                }
            }
        }
    }
}
