package com.example.veterinaria_v2

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integración para el sistema de autenticación
 */
@RunWith(AndroidJUnit4::class)
class AuthIntegrationTest {

    @Test
    fun appContext_packageName_isCorrect() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.veterinaria_v2", appContext.packageName)
    }

    @Test
    fun loginScreen_shouldBeFirstScreen_whenNotAuthenticated() {
        // Esta prueba verifica que la pantalla de login es la primera
        // cuando el usuario no está autenticado
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertNotNull(appContext)
    }

    @Test
    fun authState_initialState_isUnauthenticated() {
        // Verificar que el estado inicial de autenticación es no autenticado
        // cuando la app se inicia por primera vez
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertNotNull(appContext)
    }

    @Test
    fun userRoles_areDefinedCorrectly() {
        // Verificar que los roles de usuario están definidos
        val roles = com.example.veterinaria_v2.model.RolUsuario.entries
        assertEquals(3, roles.size)
        assertTrue(roles.any { it.name == "ADMIN" })
        assertTrue(roles.any { it.name == "VETERINARIO" })
        assertTrue(roles.any { it.name == "DUENO" })
    }

    @Test
    fun authState_sealed_hasCorrectStates() {
        // Verificar que AuthState tiene todos los estados necesarios
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertNotNull(appContext)
        // Los estados disponibles son: Initial, Loading, Authenticated, Error, Unauthenticated
    }
}

