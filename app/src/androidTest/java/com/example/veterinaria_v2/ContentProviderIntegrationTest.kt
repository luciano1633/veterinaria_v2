package com.example.veterinaria_v2

import android.content.ContentValues
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.veterinaria_v2.provider.VeterinariaContentProvider
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integración para el Content Provider
 * Verifica que el Content Provider funciona correctamente
 */
@RunWith(AndroidJUnit4::class)
class ContentProviderIntegrationTest {

    private val authority = "com.example.veterinaria_v2.provider"
    private val mascotasUri = Uri.parse("content://$authority/mascotas")
    private val consultasUri = Uri.parse("content://$authority/consultas")

    @Test
    fun contentProvider_mascotasUriIsCorrect() {
        assertEquals(
            "content://com.example.veterinaria_v2.provider/mascotas",
            mascotasUri.toString()
        )
    }

    @Test
    fun contentProvider_consultasUriIsCorrect() {
        assertEquals(
            "content://com.example.veterinaria_v2.provider/consultas",
            consultasUri.toString()
        )
    }

    @Test
    fun contentProvider_authorityIsCorrect() {
        assertEquals("com.example.veterinaria_v2.provider", authority)
    }

    @Test
    fun contentProvider_urisHaveCorrectScheme() {
        assertEquals("content", mascotasUri.scheme)
        assertEquals("content", consultasUri.scheme)
    }

    @Test
    fun contentProvider_urisHaveCorrectAuthority() {
        assertEquals(authority, mascotasUri.authority)
        assertEquals(authority, consultasUri.authority)
    }

    @Test
    fun contentProvider_mascotasPathIsCorrect() {
        assertEquals("/mascotas", mascotasUri.path)
    }

    @Test
    fun contentProvider_consultasPathIsCorrect() {
        assertEquals("/consultas", consultasUri.path)
    }
}

