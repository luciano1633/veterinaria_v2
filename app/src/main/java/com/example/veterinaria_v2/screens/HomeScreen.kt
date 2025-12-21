package com.example.veterinaria_v2.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.veterinaria_v2.ConsultasActivity
import com.example.veterinaria_v2.SettingsActivity
import com.example.veterinaria_v2.model.RolUsuario
import com.example.veterinaria_v2.viewmodel.MainViewModel
import com.example.veterinaria_v2.viewmodel.AuthViewModel

/**
 * Vista de pantalla principal
 * Siguiendo KISS: Vista simple que solo se encarga de la presentación
 * Material Theme 3: Diseño moderno con colores dinámicos y componentes M3
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current

    // Observar estados del ViewModel
    val isLoading by viewModel.isLoading.collectAsState()
    val visible by viewModel.isContentVisible.collectAsState()

    // Observar usuario actual
    val currentUser by authViewModel.currentUser.collectAsState()

    // Restaurar visibilidad cuando la pantalla se muestra
    LaunchedEffect(Unit) {
        viewModel.showContent()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🐾 Veterinaria",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    // Botón de configuración con Intent explícito
                    IconButton(onClick = {
                        context.startActivity(SettingsActivity.newIntent(context))
                    }) {
                        Icon(Icons.Default.Settings, contentDescription = "Configuración")
                    }
                    // Botón de cerrar sesión
                    IconButton(onClick = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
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
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Cargando datos...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = tween(1000)) + slideInVertically(),
                    exit = fadeOut(animationSpec = tween(500))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Tarjeta de usuario actual
                        currentUser?.let { user ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            "Hola, ${user.nombre}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            user.rol.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // Logo de la veterinaria
                        Card(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(60.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🐾",
                                    style = MaterialTheme.typography.displayLarge,
                                    fontSize = 56.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Título de bienvenida
                        Text(
                            "Bienvenido a la Veterinaria",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Descripción
                        Text(
                            "Gestiona tus mascotas, dueños y consultas de forma fácil y rápida",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Mostrar opciones según rol
                        if (currentUser?.rol == RolUsuario.DUENO) {
                            // Portal del dueño
                            HomeActionButton(
                                icon = Icons.Default.AccountCircle,
                                text = "Mi Portal",
                                containerColor = MaterialTheme.colorScheme.primary,
                                onClick = {
                                    navController.navigate("portal_dueno")
                                }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Botones de navegación con Material Theme 3
                        HomeActionButton(
                            icon = Icons.Default.Add,
                            text = "Registrar Mascota",
                            containerColor = MaterialTheme.colorScheme.primary,
                            onClick = {
                                navController.navigate("pet_registration")
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        HomeActionButton(
                            icon = Icons.Default.Person,
                            text = "Registrar Dueño",
                            containerColor = MaterialTheme.colorScheme.secondary,
                            onClick = {
                                navController.navigate("owner_registration")
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        HomeActionButton(
                            icon = Icons.Default.DateRange,
                            text = "Nueva Consulta",
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            onClick = {
                                navController.navigate("consultation_registration")
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Botón para programar citas
                        HomeActionButton(
                            icon = Icons.Default.DateRange,
                            text = "Programar Cita",
                            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f),
                            onClick = {
                                navController.navigate("cita_registration")
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Botón de historial
                        HomeActionButton(
                            icon = Icons.Default.Refresh,
                            text = "Ver Historial",
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                            onClick = {
                                navController.navigate("historial")
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Botón para abrir Activity con Intent explícito
                        OutlinedButton(
                            onClick = {
                                context.startActivity(ConsultasActivity.newIntent(context))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                Icons.Default.List,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Ver Lista de Consultas",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Información adicional
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "💡 Consejo del día",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Recuerda mantener al día las vacunas de tus mascotas",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeActionButton(
    icon: ImageVector,
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
