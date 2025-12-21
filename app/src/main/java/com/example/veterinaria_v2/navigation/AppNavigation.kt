package com.example.veterinaria_v2.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.veterinaria_v2.model.AuthState
import com.example.veterinaria_v2.screens.CitaRegistrationScreen
import com.example.veterinaria_v2.screens.ConsultationRegistrationScreen
import com.example.veterinaria_v2.screens.DuenoPortalScreen
import com.example.veterinaria_v2.screens.ForgotPasswordScreen
import com.example.veterinaria_v2.screens.HistorialScreen
import com.example.veterinaria_v2.screens.HomeScreen
import com.example.veterinaria_v2.screens.LoginScreen
import com.example.veterinaria_v2.screens.OwnerRegistrationScreen
import com.example.veterinaria_v2.screens.PetRegistrationScreen
import com.example.veterinaria_v2.screens.RegisterScreen
import com.example.veterinaria_v2.viewmodel.AuthViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.authState.collectAsState()

    // Determinar la ruta inicial basada en el estado de autenticación
    val startDestination = when (authState) {
        is AuthState.Authenticated -> "home"
        else -> "login"
    }

    NavHost(navController = navController, startDestination = startDestination) {
        // Rutas de autenticación
        composable("login") {
            LoginScreen(navController, authViewModel)
        }
        composable("register") {
            RegisterScreen(navController, authViewModel)
        }
        composable("forgot_password") {
            ForgotPasswordScreen(navController, authViewModel)
        }

        // Rutas principales
        composable("home") {
            HomeScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }
        composable("pet_registration") {
            PetRegistrationScreen(navController)
        }
        composable("owner_registration") {
            OwnerRegistrationScreen(navController)
        }
        composable("consultation_registration") {
            ConsultationRegistrationScreen(navController)
        }

        // Nueva ruta: Gestión de Citas
        composable("cita_registration") {
            CitaRegistrationScreen(navController)
        }

        // Nueva ruta: Historial de consultas
        composable("historial") {
            HistorialScreen(navController)
        }

        // Nueva ruta: Portal del dueño
        composable("portal_dueno") {
            DuenoPortalScreen(navController, authViewModel)
        }
    }
}

