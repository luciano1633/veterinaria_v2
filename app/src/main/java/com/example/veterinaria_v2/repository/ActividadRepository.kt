package com.example.veterinaria_v2.repository

import com.example.veterinaria_v2.model.Actividad

/**
 * Interfaz del repositorio de actividades
 * Siguiendo Interface Segregation Principle (ISP)
 */
interface ActividadRepository {
    fun getAll(): List<Actividad>
    fun getByUsuarioId(usuarioId: String): List<Actividad>
    fun getByTipo(tipo: com.example.veterinaria_v2.model.TipoActividad): List<Actividad>
    fun add(actividad: Actividad)
    fun getRecientes(cantidad: Int = 20): List<Actividad>
    fun clear()
}

