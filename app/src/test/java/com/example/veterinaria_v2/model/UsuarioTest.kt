package com.example.veterinaria_v2.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el modelo Usuario
 */
class UsuarioTest {

    @Test
    fun `usuario con datos validos es valido`() {
        val usuario = Usuario(
            email = "test@email.com",
            password = "pass123",
            nombre = "Test User"
        )
        assertTrue(usuario.isValid())
    }

    @Test
    fun `usuario sin email es invalido`() {
        val usuario = Usuario(
            email = "",
            password = "pass123",
            nombre = "Test User"
        )
        assertFalse(usuario.isValid())
    }

    @Test
    fun `usuario sin arroba en email es invalido`() {
        val usuario = Usuario(
            email = "testemail.com",
            password = "pass123",
            nombre = "Test User"
        )
        assertFalse(usuario.isValid())
    }

    @Test
    fun `usuario con password corta es invalido`() {
        val usuario = Usuario(
            email = "test@email.com",
            password = "12345",
            nombre = "Test User"
        )
        assertFalse(usuario.isValid())
    }

    @Test
    fun `usuario sin nombre es invalido`() {
        val usuario = Usuario(
            email = "test@email.com",
            password = "pass123",
            nombre = ""
        )
        assertFalse(usuario.isValid())
    }

    @Test
    fun `id unico para cada usuario`() {
        val usuario1 = Usuario(email = "u1@email.com", password = "pass123", nombre = "User 1")
        val usuario2 = Usuario(email = "u2@email.com", password = "pass123", nombre = "User 2")
        assertNotEquals(usuario1.id, usuario2.id)
    }

    @Test
    fun `rol por defecto es DUENO`() {
        val usuario = Usuario(
            email = "test@email.com",
            password = "pass123",
            nombre = "Test User"
        )
        assertEquals(RolUsuario.DUENO, usuario.rol)
    }

    @Test
    fun `email valido pasa validacion isEmailValid`() {
        val usuario = Usuario(
            email = "test@email.com",
            password = "pass123",
            nombre = "Test User"
        )
        assertTrue(usuario.isEmailValid())
    }

    @Test
    fun `password fuerte pasa validacion isPasswordStrong`() {
        val usuario = Usuario(
            email = "test@email.com",
            password = "abc123",
            nombre = "Test User"
        )
        assertTrue(usuario.isPasswordStrong())
    }

    @Test
    fun `password sin numeros no es fuerte`() {
        val usuario = Usuario(
            email = "test@email.com",
            password = "abcdef",
            nombre = "Test User"
        )
        assertFalse(usuario.isPasswordStrong())
    }

    @Test
    fun `fecha de creacion se asigna automaticamente`() {
        val antes = System.currentTimeMillis()
        val usuario = Usuario(
            email = "test@email.com",
            password = "pass123",
            nombre = "Test User"
        )
        val despues = System.currentTimeMillis()

        assertTrue(usuario.fechaCreacion >= antes)
        assertTrue(usuario.fechaCreacion <= despues)
    }

    @Test
    fun `usuario por defecto esta activo`() {
        val usuario = Usuario(
            email = "test@email.com",
            password = "pass123",
            nombre = "Test User"
        )
        assertTrue(usuario.activo)
    }
}

