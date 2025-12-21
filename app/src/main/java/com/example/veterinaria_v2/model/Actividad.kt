package com.example.veterinaria_v2.model

/**
 * Tipos de actividad en el sistema
 */
enum class TipoActividad(val displayName: String, val emoji: String) {
    REGISTRO_MASCOTA("Registro de Mascota", "🐾"),
    REGISTRO_DUENO("Registro de Dueño", "👤"),
    NUEVA_CONSULTA("Nueva Consulta", "📋"),
    EDICION_MASCOTA("Edición de Mascota", "✏️"),
    EDICION_DUENO("Edición de Dueño", "✏️"),
    EDICION_CONSULTA("Edición de Consulta", "✏️"),
    ELIMINACION_MASCOTA("Eliminación de Mascota", "🗑️"),
    ELIMINACION_DUENO("Eliminación de Dueño", "🗑️"),
    ELIMINACION_CONSULTA("Eliminación de Consulta", "🗑️"),
    CITA_AGENDADA("Cita Agendada", "📅"),
    RECORDATORIO_ENVIADO("Recordatorio Enviado", "🔔"),
    LOGIN("Inicio de Sesión", "🔐"),
    LOGOUT("Cierre de Sesión", "🚪")
}

/**
 * Modelo de datos para Actividad (Historial)
 * Siguiendo Single Responsibility Principle (SRP): Solo representa una actividad del sistema
 */
data class Actividad(
    val id: String = java.util.UUID.randomUUID().toString(),
    val tipo: TipoActividad,
    val descripcion: String,
    val usuarioId: String? = null,
    val entidadId: String? = null, // ID de la mascota/dueño/consulta relacionada
    val fecha: Long = System.currentTimeMillis()
) {
    fun isValid(): Boolean {
        return descripcion.isNotBlank()
    }
}

