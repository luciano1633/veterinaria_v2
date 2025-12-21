package com.example.veterinaria_v2.repository.impl

import com.example.veterinaria_v2.model.Usuario
import com.example.veterinaria_v2.model.RolUsuario
import com.example.veterinaria_v2.repository.UsuarioRepository

/**
 * Implementación del repositorio de usuarios en memoria
 * Siguiendo Single Responsibility Principle (SRP)
 */
class UsuarioRepositoryImpl : UsuarioRepository {

    companion object {
        @Volatile
        private var INSTANCE: UsuarioRepositoryImpl? = null

        fun getInstance(): UsuarioRepositoryImpl {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UsuarioRepositoryImpl().also { INSTANCE = it }
            }
        }
    }

    // Almacenamiento en memoria
    private val usuarios = mutableListOf<Usuario>()
    private var currentUser: Usuario? = null

    init {
        // Agregar usuarios de prueba
        usuarios.addAll(listOf(
            Usuario(
                id = "admin-001",
                email = "admin@veterinaria.com",
                password = "admin123",
                nombre = "Administrador",
                rol = RolUsuario.ADMIN
            ),
            Usuario(
                id = "vet-001",
                email = "veterinario@veterinaria.com",
                password = "vet123",
                nombre = "Dr. Juan Pérez",
                rol = RolUsuario.VETERINARIO
            ),
            Usuario(
                id = "dueno-001",
                email = "dueno@email.com",
                password = "dueno123",
                nombre = "María García",
                rol = RolUsuario.DUENO,
                duenoId = null // Se vincula cuando se crea el dueño
            )
        ))
    }

    override suspend fun login(email: String, password: String): Result<Usuario> {
        return try {
            val usuario = usuarios.find {
                it.email.equals(email, ignoreCase = true) && it.password == password && it.activo
            }
            if (usuario != null) {
                currentUser = usuario
                Result.success(usuario)
            } else {
                Result.failure(Exception("Credenciales incorrectas. Verifica tu email y contraseña."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al iniciar sesión: ${e.message}"))
        }
    }

    override suspend fun register(usuario: Usuario): Result<Usuario> {
        return try {
            // Validar que el email no esté registrado
            if (usuarios.any { it.email.equals(usuario.email, ignoreCase = true) }) {
                return Result.failure(Exception("El email ya está registrado"))
            }

            // Validar datos del usuario
            if (!usuario.isValid()) {
                return Result.failure(Exception("Los datos del usuario no son válidos"))
            }

            usuarios.add(usuario)
            currentUser = usuario
            Result.success(usuario)
        } catch (e: Exception) {
            Result.failure(Exception("Error al registrar usuario: ${e.message}"))
        }
    }

    override suspend fun resetPassword(email: String): Result<Boolean> {
        return try {
            val usuario = usuarios.find { it.email.equals(email, ignoreCase = true) }
            if (usuario != null) {
                // Simular envío de email de recuperación
                // En una app real, aquí se enviaría un email con un token de recuperación
                Result.success(true)
            } else {
                Result.failure(Exception("No existe una cuenta con ese email"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al restablecer contraseña: ${e.message}"))
        }
    }

    override suspend fun getCurrentUser(): Usuario? {
        return currentUser
    }

    override suspend fun logout() {
        currentUser = null
    }

    override suspend fun updateUser(usuario: Usuario): Result<Usuario> {
        return try {
            val index = usuarios.indexOfFirst { it.id == usuario.id }
            if (index != -1) {
                usuarios[index] = usuario
                if (currentUser?.id == usuario.id) {
                    currentUser = usuario
                }
                Result.success(usuario)
            } else {
                Result.failure(Exception("Usuario no encontrado"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al actualizar usuario: ${e.message}"))
        }
    }

    override suspend fun getAllUsers(): List<Usuario> {
        return usuarios.toList()
    }

    override suspend fun getUserById(id: String): Usuario? {
        return usuarios.find { it.id == id }
    }

    override suspend fun getUserByEmail(email: String): Usuario? {
        return usuarios.find { it.email.equals(email, ignoreCase = true) }
    }
}

