package com.example.veterinaria_v2.model

/**
 * Estado de una cita
 */
enum class EstadoCita(val displayName: String, val emoji: String) {
    PENDIENTE("Pendiente", "🕐"),
    CONFIRMADA("Confirmada", "✅"),
    EN_PROGRESO("En Progreso", "🔄"),
    COMPLETADA("Completada", "✔️"),
    CANCELADA("Cancelada", "❌")
}

/**
 * Modelo de datos para Cita
 * Siguiendo Single Responsibility Principle (SRP): Solo representa una cita programada
 */
data class Cita(
    val id: String = java.util.UUID.randomUUID().toString(),
    val mascotaId: String,
    val duenoId: String,
    val motivo: MotivoConsulta = MotivoConsulta.CHEQUEO_GENERAL,
    val fechaProgramada: Long,
    val estado: EstadoCita = EstadoCita.PENDIENTE,
    val notas: String = "",
    val recordatorioEnviado: Boolean = false,
    val fechaCreacion: Long = System.currentTimeMillis()
) {
    /**
     * Validación de la cita siguiendo KISS
     */
    fun isValid(): Boolean {
        return mascotaId.isNotBlank() &&
               duenoId.isNotBlank() &&
               fechaProgramada > System.currentTimeMillis()
    }

    /**
     * Verifica si la cita está próxima (en las próximas 24 horas)
     */
    fun isProxima(): Boolean {
        val ahora = System.currentTimeMillis()
        val en24Horas = ahora + (24 * 60 * 60 * 1000)
        return fechaProgramada in ahora..en24Horas && estado == EstadoCita.PENDIENTE
    }

    /**
     * Verifica si la cita es hoy
     */
    fun isHoy(): Boolean {
        val ahora = System.currentTimeMillis()
        val inicioDia = ahora - (ahora % (24 * 60 * 60 * 1000))
        val finDia = inicioDia + (24 * 60 * 60 * 1000)
        return fechaProgramada in inicioDia..finDia
    }
}

