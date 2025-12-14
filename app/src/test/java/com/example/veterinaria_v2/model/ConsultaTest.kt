package com.example.veterinaria_v2.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el modelo Consulta
 * Verifica las validaciones y propiedades del modelo
 */
class ConsultaTest {

    @Test
    fun `consulta con diagnostico valido es valida`() {
        val consulta = Consulta(
            motivo = MotivoConsulta.CHEQUEO_GENERAL,
            diagnostico = "Mascota saludable"
        )
        assertTrue("La consulta debería ser válida", consulta.isValid())
    }

    @Test
    fun `consulta con diagnostico vacio no es valida`() {
        val consulta = Consulta(
            motivo = MotivoConsulta.VACUNACION_ANUAL,
            diagnostico = ""
        )
        assertFalse("La consulta con diagnóstico vacío no debería ser válida", consulta.isValid())
    }

    @Test
    fun `consulta con diagnostico solo espacios no es valida`() {
        val consulta = Consulta(
            motivo = MotivoConsulta.CONTROL_PESO,
            diagnostico = "   "
        )
        assertFalse("La consulta con diagnóstico de solo espacios no debería ser válida", consulta.isValid())
    }

    @Test
    fun `motivo consulta vacunacion mensual tiene datos correctos`() {
        assertEquals("Vacunación mensual", MotivoConsulta.VACUNACION_MENSUAL.displayName)
        assertEquals("💉", MotivoConsulta.VACUNACION_MENSUAL.emoji)
    }

    @Test
    fun `motivo consulta vacunacion anual tiene datos correctos`() {
        assertEquals("Vacunación anual", MotivoConsulta.VACUNACION_ANUAL.displayName)
        assertEquals("💉", MotivoConsulta.VACUNACION_ANUAL.emoji)
    }

    @Test
    fun `motivo consulta control peso tiene datos correctos`() {
        assertEquals("Control de peso", MotivoConsulta.CONTROL_PESO.displayName)
        assertEquals("⚖️", MotivoConsulta.CONTROL_PESO.emoji)
    }

    @Test
    fun `motivo consulta chequeo general tiene datos correctos`() {
        assertEquals("Chequeo general", MotivoConsulta.CHEQUEO_GENERAL.displayName)
        assertEquals("🩺", MotivoConsulta.CHEQUEO_GENERAL.emoji)
    }

    @Test
    fun `motivo consulta emergencia tiene datos correctos`() {
        assertEquals("Emergencia", MotivoConsulta.EMERGENCIA.displayName)
        assertEquals("🚨", MotivoConsulta.EMERGENCIA.emoji)
    }

    @Test
    fun `consulta genera id unico automaticamente`() {
        val consulta1 = Consulta(motivo = MotivoConsulta.CHEQUEO_GENERAL, diagnostico = "Ok")
        val consulta2 = Consulta(motivo = MotivoConsulta.VACUNACION_ANUAL, diagnostico = "Ok")

        assertNotEquals("Los IDs deben ser únicos", consulta1.id, consulta2.id)
    }

    @Test
    fun `consulta tiene fecha automatica`() {
        val antes = System.currentTimeMillis()
        val consulta = Consulta(motivo = MotivoConsulta.CHEQUEO_GENERAL, diagnostico = "Ok")
        val despues = System.currentTimeMillis()

        assertTrue("La fecha debe estar en el rango correcto",
            consulta.fecha in antes..despues)
    }

    @Test
    fun `consulta puede tener dueno y mascota asignados`() {
        val consulta = Consulta(
            motivo = MotivoConsulta.CHEQUEO_GENERAL,
            duenoId = "dueno-123",
            mascotaId = "mascota-456",
            diagnostico = "Todo bien"
        )
        assertEquals("dueno-123", consulta.duenoId)
        assertEquals("mascota-456", consulta.mascotaId)
    }

    @Test
    fun `consulta sin dueno ni mascota tiene valores null`() {
        val consulta = Consulta(motivo = MotivoConsulta.CHEQUEO_GENERAL, diagnostico = "Ok")
        assertNull("El dueñoId debe ser null por defecto", consulta.duenoId)
        assertNull("El mascotaId debe ser null por defecto", consulta.mascotaId)
    }

    @Test
    fun `existen todos los motivos de consulta requeridos`() {
        val motivos = MotivoConsulta.entries
        assertTrue("Debe existir VACUNACION_MENSUAL", motivos.contains(MotivoConsulta.VACUNACION_MENSUAL))
        assertTrue("Debe existir VACUNACION_ANUAL", motivos.contains(MotivoConsulta.VACUNACION_ANUAL))
        assertTrue("Debe existir CONTROL_PESO", motivos.contains(MotivoConsulta.CONTROL_PESO))
        assertTrue("Debe existir CHEQUEO_GENERAL", motivos.contains(MotivoConsulta.CHEQUEO_GENERAL))
    }
}

