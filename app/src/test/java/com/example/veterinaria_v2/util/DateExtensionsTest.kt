package com.example.veterinaria_v2.util

import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para las funciones de formato de fecha
 */
class DateExtensionsTest {

    @Test
    fun `toFormattedDate formatea timestamp correctamente`() {
        // Timestamp para 1 de enero 2025 00:00:00 (aproximado)
        val timestamp = 1704067200000L // 1 de enero 2024
        val result = timestamp.toFormattedDate()

        // Verificamos que el resultado no está vacío y tiene formato de fecha
        assertNotNull(result)
        assertTrue("El resultado debe contener una barra '/'", result.contains("/"))
    }

    @Test
    fun `toFormattedDateTime formatea timestamp con hora correctamente`() {
        val timestamp = 1704067200000L
        val result = timestamp.toFormattedDateTime()

        // Verificamos que el resultado contiene fecha y hora
        assertNotNull(result)
        assertTrue("El resultado debe contener una barra '/'", result.contains("/"))
        assertTrue("El resultado debe contener dos puntos ':'", result.contains(":"))
    }

    @Test
    fun `toFormattedDate con timestamp actual no esta vacio`() {
        val timestamp = System.currentTimeMillis()
        val result = timestamp.toFormattedDate()

        assertNotNull(result)
        assertTrue("El resultado no debe estar vacío", result.isNotEmpty())
    }

    @Test
    fun `toFormattedDateTime con timestamp actual no esta vacio`() {
        val timestamp = System.currentTimeMillis()
        val result = timestamp.toFormattedDateTime()

        assertNotNull(result)
        assertTrue("El resultado no debe estar vacío", result.isNotEmpty())
    }
}

