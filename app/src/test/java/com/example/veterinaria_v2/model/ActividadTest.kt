package com.example.veterinaria_v2.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el modelo Actividad
 */
class ActividadTest {

    @Test
    fun `actividad con descripcion valida es valida`() {
        val actividad = Actividad(
            tipo = TipoActividad.REGISTRO_MASCOTA,
            descripcion = "Se registró a Max"
        )
        assertTrue(actividad.isValid())
    }

    @Test
    fun `actividad sin descripcion es invalida`() {
        val actividad = Actividad(
            tipo = TipoActividad.REGISTRO_MASCOTA,
            descripcion = ""
        )
        assertFalse(actividad.isValid())
    }

    @Test
    fun `id unico para cada actividad`() {
        val actividad1 = Actividad(
            tipo = TipoActividad.REGISTRO_MASCOTA,
            descripcion = "Actividad 1"
        )
        val actividad2 = Actividad(
            tipo = TipoActividad.REGISTRO_DUENO,
            descripcion = "Actividad 2"
        )
        assertNotEquals(actividad1.id, actividad2.id)
    }

    @Test
    fun `fecha se asigna automaticamente`() {
        val antes = System.currentTimeMillis()
        val actividad = Actividad(
            tipo = TipoActividad.NUEVA_CONSULTA,
            descripcion = "Test"
        )
        val despues = System.currentTimeMillis()

        assertTrue(actividad.fecha >= antes)
        assertTrue(actividad.fecha <= despues)
    }

    @Test
    fun `tipo actividad REGISTRO_MASCOTA tiene display name correcto`() {
        assertEquals("Registro de Mascota", TipoActividad.REGISTRO_MASCOTA.displayName)
    }

    @Test
    fun `tipo actividad REGISTRO_MASCOTA tiene emoji correcto`() {
        assertEquals("🐾", TipoActividad.REGISTRO_MASCOTA.emoji)
    }

    @Test
    fun `todos los tipos de actividad tienen display names`() {
        TipoActividad.entries.forEach { tipo ->
            assertTrue(tipo.displayName.isNotBlank())
        }
    }

    @Test
    fun `todos los tipos de actividad tienen emojis`() {
        TipoActividad.entries.forEach { tipo ->
            assertTrue(tipo.emoji.isNotBlank())
        }
    }
}

