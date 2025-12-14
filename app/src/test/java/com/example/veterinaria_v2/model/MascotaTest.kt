package com.example.veterinaria_v2.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el modelo Mascota
 * Verifica las validaciones y propiedades del modelo
 */
class MascotaTest {

    @Test
    fun `mascota con nombre y raza validos es valida`() {
        val mascota = Mascota(
            nombre = "Max",
            tipo = TipoMascota.PERRO,
            raza = "Labrador"
        )
        assertTrue("La mascota debería ser válida", mascota.isValid())
    }

    @Test
    fun `mascota con nombre vacio no es valida`() {
        val mascota = Mascota(
            nombre = "",
            tipo = TipoMascota.PERRO,
            raza = "Labrador"
        )
        assertFalse("La mascota con nombre vacío no debería ser válida", mascota.isValid())
    }

    @Test
    fun `mascota con raza vacia no es valida`() {
        val mascota = Mascota(
            nombre = "Max",
            tipo = TipoMascota.GATO,
            raza = ""
        )
        assertFalse("La mascota con raza vacía no debería ser válida", mascota.isValid())
    }

    @Test
    fun `mascota con nombre solo espacios no es valida`() {
        val mascota = Mascota(
            nombre = "   ",
            tipo = TipoMascota.PERRO,
            raza = "Labrador"
        )
        assertFalse("La mascota con nombre de solo espacios no debería ser válida", mascota.isValid())
    }

    @Test
    fun `tipo mascota perro tiene emoji correcto`() {
        assertEquals("🐕", TipoMascota.PERRO.emoji)
        assertEquals("Perro", TipoMascota.PERRO.displayName)
    }

    @Test
    fun `tipo mascota gato tiene emoji correcto`() {
        assertEquals("🐱", TipoMascota.GATO.emoji)
        assertEquals("Gato", TipoMascota.GATO.displayName)
    }

    @Test
    fun `mascota genera id unico automaticamente`() {
        val mascota1 = Mascota(nombre = "Max", raza = "Labrador")
        val mascota2 = Mascota(nombre = "Luna", raza = "Siamés")

        assertNotEquals("Los IDs deben ser únicos", mascota1.id, mascota2.id)
    }

    @Test
    fun `mascota tiene fecha de registro automatica`() {
        val antes = System.currentTimeMillis()
        val mascota = Mascota(nombre = "Max", raza = "Labrador")
        val despues = System.currentTimeMillis()

        assertTrue("La fecha de registro debe estar en el rango correcto",
            mascota.fechaRegistro in antes..despues)
    }

    @Test
    fun `mascota puede tener dueno asignado`() {
        val mascota = Mascota(
            nombre = "Max",
            raza = "Labrador",
            duenoId = "dueno-123"
        )
        assertEquals("dueno-123", mascota.duenoId)
    }

    @Test
    fun `mascota sin dueno tiene duenoId null`() {
        val mascota = Mascota(nombre = "Max", raza = "Labrador")
        assertNull("El dueñoId debe ser null por defecto", mascota.duenoId)
    }
}

