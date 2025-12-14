package com.example.veterinaria_v2.util

import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para las funciones de utilidad
 * Verifica las extensiones de String y validaciones
 */
class StringExtensionsTest {

    @Test
    fun `cleanSpaces elimina espacios extras`() {
        val input = "  Hola   mundo  "
        val result = input.cleanSpaces()
        assertEquals("Hola mundo", result)
    }

    @Test
    fun `cleanSpaces con string vacio retorna vacio`() {
        val input = ""
        val result = input.cleanSpaces()
        assertEquals("", result)
    }

    @Test
    fun `cleanSpaces con solo espacios retorna vacio`() {
        val input = "    "
        val result = input.cleanSpaces()
        assertEquals("", result)
    }

    @Test
    fun `capitalizeWords capitaliza primera letra de cada palabra`() {
        val input = "hola mundo"
        val result = input.capitalizeWords()
        assertEquals("Hola Mundo", result)
    }

    @Test
    fun `capitalizeWords con string vacio retorna vacio`() {
        val input = ""
        val result = input.capitalizeWords()
        assertEquals("", result)
    }

    @Test
    fun `capitalizeWords con una palabra`() {
        val input = "hola"
        val result = input.capitalizeWords()
        assertEquals("Hola", result)
    }

    @Test
    fun `capitalizeWords mantiene mayusculas existentes en minuscula excepto primera`() {
        val input = "HOLA MUNDO"
        val result = input.capitalizeWords()
        assertEquals("Hola Mundo", result)
    }

    @Test
    fun `hasMinLength retorna true cuando cumple longitud minima`() {
        val input = "Hola"
        assertTrue(input.hasMinLength(2))
        assertTrue(input.hasMinLength(4))
    }

    @Test
    fun `hasMinLength retorna false cuando no cumple longitud minima`() {
        val input = "Hi"
        assertFalse(input.hasMinLength(3))
        assertFalse(input.hasMinLength(5))
    }

    @Test
    fun `hasMinLength con string vacio retorna false`() {
        val input = ""
        assertFalse(input.hasMinLength(1))
    }

    @Test
    fun `hasMinLength con longitud cero retorna true`() {
        val input = ""
        assertTrue(input.hasMinLength(0))
    }
}

