package com.example.veterinaria_v2.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el modelo Dueno
 * Verifica las validaciones y propiedades del modelo
 */
class DuenoTest {

    @Test
    fun `dueno con nombre y direccion validos es valido`() {
        val dueno = Dueno(
            nombre = "Juan Pérez",
            direccion = "Av. Principal 123"
        )
        assertTrue("El dueño debería ser válido", dueno.isValid())
    }

    @Test
    fun `dueno con nombre vacio no es valido`() {
        val dueno = Dueno(
            nombre = "",
            direccion = "Av. Principal 123"
        )
        assertFalse("El dueño con nombre vacío no debería ser válido", dueno.isValid())
    }

    @Test
    fun `dueno con direccion vacia no es valido`() {
        val dueno = Dueno(
            nombre = "Juan Pérez",
            direccion = ""
        )
        assertFalse("El dueño con dirección vacía no debería ser válido", dueno.isValid())
    }

    @Test
    fun `dueno con nombre solo espacios no es valido`() {
        val dueno = Dueno(
            nombre = "   ",
            direccion = "Av. Principal 123"
        )
        assertFalse("El dueño con nombre de solo espacios no debería ser válido", dueno.isValid())
    }

    @Test
    fun `dueno genera id unico automaticamente`() {
        val dueno1 = Dueno(nombre = "Juan", direccion = "Dir 1")
        val dueno2 = Dueno(nombre = "María", direccion = "Dir 2")

        assertNotEquals("Los IDs deben ser únicos", dueno1.id, dueno2.id)
    }

    @Test
    fun `dueno tiene fecha de registro automatica`() {
        val antes = System.currentTimeMillis()
        val dueno = Dueno(nombre = "Juan", direccion = "Dir 1")
        val despues = System.currentTimeMillis()

        assertTrue("La fecha de registro debe estar en el rango correcto",
            dueno.fechaRegistro in antes..despues)
    }

    @Test
    fun `dueno puede tener mascotas asignadas`() {
        val dueno = Dueno(
            nombre = "Juan",
            direccion = "Dir 1",
            mascotasIds = listOf("mascota-1", "mascota-2")
        )
        assertEquals(2, dueno.mascotasIds.size)
        assertTrue(dueno.mascotasIds.contains("mascota-1"))
        assertTrue(dueno.mascotasIds.contains("mascota-2"))
    }

    @Test
    fun `dueno sin mascotas tiene lista vacia`() {
        val dueno = Dueno(nombre = "Juan", direccion = "Dir 1")
        assertTrue("La lista de mascotas debe estar vacía por defecto", dueno.mascotasIds.isEmpty())
    }
}

