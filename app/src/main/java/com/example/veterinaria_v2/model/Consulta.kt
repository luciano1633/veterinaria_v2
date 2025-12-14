package com.example.veterinaria_v2.model

/**
 * Motivos de consulta predeterminados
 */
enum class MotivoConsulta(val displayName: String, val emoji: String) {
    VACUNACION_MENSUAL("Vacunación mensual", "💉"),
    VACUNACION_ANUAL("Vacunación anual", "💉"),
    CONTROL_PESO("Control de peso", "⚖️"),
    CHEQUEO_GENERAL("Chequeo general", "🩺"),
    EMERGENCIA("Emergencia", "🚨"),
    DESPARASITACION("Desparasitación", "💊"),
    CIRUGIA("Cirugía", "🏥"),
    OTRO("Otro", "📋")
}

/**
 * Modelo de datos para Consulta
 * Siguiendo Single Responsibility Principle (SRP): Solo representa los datos de una consulta
 */
data class Consulta(
    val id: String = java.util.UUID.randomUUID().toString(),
    val motivo: MotivoConsulta = MotivoConsulta.CHEQUEO_GENERAL,
    val duenoId: String? = null,
    val mascotaId: String? = null,
    val diagnostico: String,
    val fecha: Long = System.currentTimeMillis()
) {
    // Validación simple siguiendo KISS
    fun isValid(): Boolean {
        return diagnostico.isNotBlank()
    }
}

