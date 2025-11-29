package com.example.veterinaria_v2.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.veterinaria_v2.screens.ConsultationRegistrationScreen
import com.example.veterinaria_v2.screens.HomeScreen
import com.example.veterinaria_v2.screens.OwnerRegistrationScreen
import com.example.veterinaria_v2.screens.PetRegistrationScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("pet_registration") { PetRegistrationScreen(navController) }
        composable("owner_registration") { OwnerRegistrationScreen(navController) }
        composable("consultation_registration") { ConsultationRegistrationScreen(navController) }
    }
}

