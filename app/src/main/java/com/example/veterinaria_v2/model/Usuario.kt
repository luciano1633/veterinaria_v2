package com.example.veterinaria_v2.model

/**
 * Roles de usuario en el sistema
 */
enum class RolUsuario(val displayName: String) {
    ADMIN("Administrador"),
    VETERINARIO("Veterinario"),
    DUENO("Dueño de Mascota")
}

/**
 * Modelo de datos para Usuario
 * Siguiendo Single Responsibility Principle (SRP): Solo representa los datos de un usuario
 */
data class Usuario(
    val id: String = java.util.UUID.randomUUID().toString(),
    val email: String,
    val password: String,
    val nombre: String,
    val rol: RolUsuario = RolUsuario.DUENO,
    val duenoId: String? = null, // Vinculación con Dueño si el rol es DUENO
    val fechaCreacion: Long = System.currentTimeMillis(),
    val activo: Boolean = true
) {
    /**
     * Validación del usuario siguiendo KISS
     */
    fun isValid(): Boolean {
        return email.isNotBlank() &&
               email.contains("@") &&
               password.length >= 6 &&
               nombre.isNotBlank()
    }

    /**
     * Valida el formato del email
     */
    fun isEmailValid(): Boolean {
        val emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"
        return email.matches(emailPattern.toRegex())
    }

    /**
     * Valida la fortaleza de la contraseña
     */
    fun isPasswordStrong(): Boolean {
        return password.length >= 6 &&
               password.any { it.isDigit() } &&
               password.any { it.isLetter() }
    }
}

/**
 * Clase para manejar el estado de autenticación
 */
sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    data class Authenticated(val usuario: Usuario) : AuthState()
    data class Error(val message: String) : AuthState()
    object Unauthenticated : AuthState()
}

