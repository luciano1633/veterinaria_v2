package com.example.veterinaria_v2.repository

import com.example.veterinaria_v2.model.Usuario
import com.example.veterinaria_v2.model.RolUsuario

/**
 * Interfaz del repositorio de usuarios
 * Siguiendo Interface Segregation Principle (ISP)
 * Siguiendo Dependency Inversion Principle (DIP)
 */
interface UsuarioRepository {
    suspend fun login(email: String, password: String): Result<Usuario>
    suspend fun register(usuario: Usuario): Result<Usuario>
    suspend fun resetPassword(email: String): Result<Boolean>
    suspend fun getCurrentUser(): Usuario?
    suspend fun logout()
    suspend fun updateUser(usuario: Usuario): Result<Usuario>
    suspend fun getAllUsers(): List<Usuario>
    suspend fun getUserById(id: String): Usuario?
    suspend fun getUserByEmail(email: String): Usuario?
}

