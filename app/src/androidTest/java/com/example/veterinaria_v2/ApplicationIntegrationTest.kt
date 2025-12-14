package com.example.veterinaria_v2

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integración para verificar el contexto de la aplicación
 * y la correcta configuración del proyecto Android
 */
@RunWith(AndroidJUnit4::class)
class ApplicationIntegrationTest {

    @Test
    fun useAppContext() {
        // Contexto de la aplicación bajo prueba
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.veterinaria_v2", appContext.packageName)
    }

    @Test
    fun applicationContextIsNotNull() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertNotNull("El contexto de la aplicación no debe ser null", appContext)
    }

    @Test
    fun applicationHasCorrectPackage() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue(
            "El paquete debe comenzar con com.example.veterinaria",
            appContext.packageName.startsWith("com.example.veterinaria")
        )
    }

    @Test
    fun applicationResourcesAreAvailable() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val resources = appContext.resources
        assertNotNull("Los recursos no deben ser null", resources)
    }
}

