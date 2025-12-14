package com.example.veterinaria_v2

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integración para los Intents
 * Verifica que los Intents explícitos e implícitos funcionan correctamente
 */
@RunWith(AndroidJUnit4::class)
class IntentsIntegrationTest {

    @Test
    fun explicitIntent_mainActivityCanBeCreated() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(context, MainActivity::class.java)

        assertNotNull("El Intent para MainActivity no debe ser null", intent)
        assertEquals(MainActivity::class.java.name, intent.component?.className)
    }

    @Test
    fun explicitIntent_consultasActivityCanBeCreated() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(context, ConsultasActivity::class.java)

        assertNotNull("El Intent para ConsultasActivity no debe ser null", intent)
        assertEquals(ConsultasActivity::class.java.name, intent.component?.className)
    }

    @Test
    fun explicitIntent_settingsActivityCanBeCreated() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(context, SettingsActivity::class.java)

        assertNotNull("El Intent para SettingsActivity no debe ser null", intent)
        assertEquals(SettingsActivity::class.java.name, intent.component?.className)
    }

    @Test
    fun implicitIntent_shareActionIsCorrect() {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "Texto de prueba")
            type = "text/plain"
        }

        assertEquals(Intent.ACTION_SEND, shareIntent.action)
        assertEquals("text/plain", shareIntent.type)
        assertEquals("Texto de prueba", shareIntent.getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test
    fun implicitIntent_viewActionIsCorrect() {
        val viewIntent = Intent().apply {
            action = Intent.ACTION_VIEW
        }

        assertEquals(Intent.ACTION_VIEW, viewIntent.action)
    }

    @Test
    fun intent_canAddExtras() {
        val intent = Intent().apply {
            putExtra("navigate_to", "consultation_registration")
            putExtra("test_int", 123)
            putExtra("test_boolean", true)
        }

        assertEquals("consultation_registration", intent.getStringExtra("navigate_to"))
        assertEquals(123, intent.getIntExtra("test_int", 0))
        assertTrue(intent.getBooleanExtra("test_boolean", false))
    }

    @Test
    fun intent_chooserCanBeCreated() {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "Compartir texto")
            type = "text/plain"
        }

        val chooserIntent = Intent.createChooser(sendIntent, "Compartir via")

        assertNotNull("El Intent chooser no debe ser null", chooserIntent)
        assertEquals(Intent.ACTION_CHOOSER, chooserIntent.action)
    }

    @Test
    fun intent_deepLinkUriIsValid() {
        val deepLinkUri = android.net.Uri.parse("veterinaria://app")

        assertEquals("veterinaria", deepLinkUri.scheme)
        assertEquals("app", deepLinkUri.host)
    }

    @Test
    fun intent_webLinkUriIsValid() {
        val webLinkUri = android.net.Uri.parse("https://veterinaria.example.com/consultas")

        assertEquals("https", webLinkUri.scheme)
        assertEquals("veterinaria.example.com", webLinkUri.host)
        assertEquals("/consultas", webLinkUri.path)
    }
}

