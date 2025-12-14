package com.example.veterinaria_v2.model

/**
 * Modelo de datos para Dueño
 * Siguiendo Single Responsibility Principle (SRP): Solo representa los datos de un dueño
 */
data class Dueno(
    val id: String = java.util.UUID.randomUUID().toString(),
    val nombre: String,
    val direccion: String,
    val mascotasIds: List<String> = emptyList(),
    val fechaRegistro: Long = System.currentTimeMillis()
) {
    // Validación simple siguiendo KISS
    fun isValid(): Boolean {
        return nombre.isNotBlank() && direccion.isNotBlank()
    }
}

