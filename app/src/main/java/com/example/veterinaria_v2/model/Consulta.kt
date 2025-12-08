package com.example.veterinaria_v2.model

/**
 * Modelo de datos para Consulta
 * Siguiendo Single Responsibility Principle (SRP): Solo representa los datos de una consulta
 */
data class Consulta(
    val id: String = java.util.UUID.randomUUID().toString(),
    val motivo: String,
    val diagnostico: String,
    val fecha: Long = System.currentTimeMillis()
) {
    // Validación simple siguiendo KISS
    fun isValid(): Boolean {
        return motivo.isNotBlank() && diagnostico.isNotBlank()
    }
}

