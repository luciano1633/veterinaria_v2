package com.example.veterinaria_v2.model

/**
 * Tipos de mascota disponibles
 */
enum class TipoMascota(val emoji: String, val displayName: String) {
    PERRO("🐕", "Perro"),
    GATO("🐱", "Gato")
}

/**
 * Modelo de datos para Mascota
 * Siguiendo Single Responsibility Principle (SRP): Solo representa los datos de una mascota
 */
data class Mascota(
    val id: String = java.util.UUID.randomUUID().toString(),
    val nombre: String,
    val tipo: TipoMascota = TipoMascota.PERRO,
    val raza: String,
    val duenoId: String? = null,
    val fechaRegistro: Long = System.currentTimeMillis()
) {
    // Validación simple siguiendo KISS
    fun isValid(): Boolean {
        return nombre.isNotBlank() && raza.isNotBlank()
    }
}


