package com.example.veterinaria_v2.model

/**
 * Modelo de datos para Mascota
 * Siguiendo Single Responsibility Principle (SRP): Solo representa los datos de una mascota
 */
data class Mascota(
    val id: String = java.util.UUID.randomUUID().toString(),
    val nombre: String,
    val raza: String,
    val fechaRegistro: Long = System.currentTimeMillis()
) {
    // Validación simple siguiendo KISS
    fun isValid(): Boolean {
        return nombre.isNotBlank() && raza.isNotBlank()
    }
}


