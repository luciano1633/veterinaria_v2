package com.example.veterinaria_v2

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.veterinaria_v2.model.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integración para los modelos de datos
 * Verifica que los modelos funcionan correctamente
 */
@RunWith(AndroidJUnit4::class)
class RepositoryIntegrationTest {

    @Test
    fun mascota_canBeCreated() {
        val mascota = Mascota(
            nombre = "Max",
            tipo = TipoMascota.PERRO,
            raza = "Labrador"
        )

        assertNotNull("La mascota no debe ser null", mascota)
        assertEquals("Max", mascota.nombre)
        assertEquals(TipoMascota.PERRO, mascota.tipo)
        assertEquals("Labrador", mascota.raza)
        assertTrue(mascota.isValid())
    }

    @Test
    fun dueno_canBeCreated() {
        val dueno = Dueno(
            nombre = "Juan Pérez",
            direccion = "Av. Principal 123"
        )

        assertNotNull("El dueño no debe ser null", dueno)
        assertEquals("Juan Pérez", dueno.nombre)
        assertEquals("Av. Principal 123", dueno.direccion)
        assertTrue(dueno.isValid())
    }

    @Test
    fun consulta_canBeCreated() {
        val consulta = Consulta(
            motivo = MotivoConsulta.CHEQUEO_GENERAL,
            diagnostico = "Mascota saludable"
        )

        assertNotNull("La consulta no debe ser null", consulta)
        assertEquals(MotivoConsulta.CHEQUEO_GENERAL, consulta.motivo)
        assertEquals("Mascota saludable", consulta.diagnostico)
        assertTrue(consulta.isValid())
    }

    @Test
    fun mascota_hasUniqueId() {
        val mascota1 = Mascota(nombre = "Max", raza = "Labrador")
        val mascota2 = Mascota(nombre = "Luna", raza = "Golden")

        assertNotEquals("Los IDs deben ser únicos", mascota1.id, mascota2.id)
    }

    @Test
    fun dueno_hasUniqueId() {
        val dueno1 = Dueno(nombre = "Juan", direccion = "Dir 1")
        val dueno2 = Dueno(nombre = "María", direccion = "Dir 2")

        assertNotEquals("Los IDs deben ser únicos", dueno1.id, dueno2.id)
    }

    @Test
    fun consulta_hasUniqueId() {
        val consulta1 = Consulta(motivo = MotivoConsulta.CHEQUEO_GENERAL, diagnostico = "Ok")
        val consulta2 = Consulta(motivo = MotivoConsulta.VACUNACION_ANUAL, diagnostico = "Ok")

        assertNotEquals("Los IDs deben ser únicos", consulta1.id, consulta2.id)
    }

    @Test
    fun tipoMascota_hasCorrectValues() {
        assertEquals("🐕", TipoMascota.PERRO.emoji)
        assertEquals("🐱", TipoMascota.GATO.emoji)
        assertEquals("Perro", TipoMascota.PERRO.displayName)
        assertEquals("Gato", TipoMascota.GATO.displayName)
    }

    @Test
    fun motivoConsulta_hasCorrectValues() {
        assertEquals("💉", MotivoConsulta.VACUNACION_MENSUAL.emoji)
        assertEquals("🩺", MotivoConsulta.CHEQUEO_GENERAL.emoji)
        assertEquals("⚖️", MotivoConsulta.CONTROL_PESO.emoji)
    }
}

