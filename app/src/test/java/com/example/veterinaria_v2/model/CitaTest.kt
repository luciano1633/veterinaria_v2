package com.example.veterinaria_v2.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el modelo Cita
 */
class CitaTest {

    @Test
    fun `cita con datos validos es valida`() {
        val cita = Cita(
            mascotaId = "mascota-123",
            duenoId = "dueno-123",
            fechaProgramada = System.currentTimeMillis() + 86400000 // mañana
        )
        assertTrue(cita.isValid())
    }

    @Test
    fun `cita sin mascotaId es invalida`() {
        val cita = Cita(
            mascotaId = "",
            duenoId = "dueno-123",
            fechaProgramada = System.currentTimeMillis() + 86400000
        )
        assertFalse(cita.isValid())
    }

    @Test
    fun `cita sin duenoId es invalida`() {
        val cita = Cita(
            mascotaId = "mascota-123",
            duenoId = "",
            fechaProgramada = System.currentTimeMillis() + 86400000
        )
        assertFalse(cita.isValid())
    }

    @Test
    fun `cita con fecha pasada es invalida`() {
        val cita = Cita(
            mascotaId = "mascota-123",
            duenoId = "dueno-123",
            fechaProgramada = System.currentTimeMillis() - 86400000 // ayer
        )
        assertFalse(cita.isValid())
    }

    @Test
    fun `id unico para cada cita`() {
        val cita1 = Cita(
            mascotaId = "m1",
            duenoId = "d1",
            fechaProgramada = System.currentTimeMillis() + 86400000
        )
        val cita2 = Cita(
            mascotaId = "m2",
            duenoId = "d2",
            fechaProgramada = System.currentTimeMillis() + 86400000
        )
        assertNotEquals(cita1.id, cita2.id)
    }

    @Test
    fun `estado por defecto es PENDIENTE`() {
        val cita = Cita(
            mascotaId = "mascota-123",
            duenoId = "dueno-123",
            fechaProgramada = System.currentTimeMillis() + 86400000
        )
        assertEquals(EstadoCita.PENDIENTE, cita.estado)
    }

    @Test
    fun `motivo por defecto es CHEQUEO_GENERAL`() {
        val cita = Cita(
            mascotaId = "mascota-123",
            duenoId = "dueno-123",
            fechaProgramada = System.currentTimeMillis() + 86400000
        )
        assertEquals(MotivoConsulta.CHEQUEO_GENERAL, cita.motivo)
    }

    @Test
    fun `recordatorioEnviado es false por defecto`() {
        val cita = Cita(
            mascotaId = "mascota-123",
            duenoId = "dueno-123",
            fechaProgramada = System.currentTimeMillis() + 86400000
        )
        assertFalse(cita.recordatorioEnviado)
    }

    @Test
    fun `cita proxima en menos de 24 horas retorna true`() {
        val cita = Cita(
            mascotaId = "mascota-123",
            duenoId = "dueno-123",
            fechaProgramada = System.currentTimeMillis() + (12 * 60 * 60 * 1000) // 12 horas
        )
        assertTrue(cita.isProxima())
    }

    @Test
    fun `cita en mas de 24 horas no es proxima`() {
        val cita = Cita(
            mascotaId = "mascota-123",
            duenoId = "dueno-123",
            fechaProgramada = System.currentTimeMillis() + (48 * 60 * 60 * 1000) // 48 horas
        )
        assertFalse(cita.isProxima())
    }

    @Test
    fun `estado cita CONFIRMADA tiene display name correcto`() {
        assertEquals("Confirmada", EstadoCita.CONFIRMADA.displayName)
    }

    @Test
    fun `estado cita CANCELADA tiene emoji correcto`() {
        assertEquals("❌", EstadoCita.CANCELADA.emoji)
    }
}

