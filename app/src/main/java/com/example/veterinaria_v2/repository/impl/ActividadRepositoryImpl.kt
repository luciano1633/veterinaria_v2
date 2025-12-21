package com.example.veterinaria_v2.repository.impl

import com.example.veterinaria_v2.model.Actividad
import com.example.veterinaria_v2.model.TipoActividad
import com.example.veterinaria_v2.repository.ActividadRepository

/**
 * Implementación del repositorio de actividades en memoria
 * Siguiendo Single Responsibility Principle (SRP)
 */
class ActividadRepositoryImpl : ActividadRepository {

    companion object {
        @Volatile
        private var INSTANCE: ActividadRepositoryImpl? = null

        fun getInstance(): ActividadRepositoryImpl {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ActividadRepositoryImpl().also { INSTANCE = it }
            }
        }
    }

    // Almacenamiento en memoria
    private val actividades = mutableListOf<Actividad>()


    override fun getAll(): List<Actividad> {
        return actividades.sortedByDescending { it.fecha }
    }

    override fun getByUsuarioId(usuarioId: String): List<Actividad> {
        return actividades
            .filter { it.usuarioId == usuarioId }
            .sortedByDescending { it.fecha }
    }

    override fun getByTipo(tipo: TipoActividad): List<Actividad> {
        return actividades
            .filter { it.tipo == tipo }
            .sortedByDescending { it.fecha }
    }

    override fun add(actividad: Actividad) {
        actividades.add(0, actividad)
    }

    override fun getRecientes(cantidad: Int): List<Actividad> {
        return actividades
            .sortedByDescending { it.fecha }
            .take(cantidad)
    }

    override fun clear() {
        actividades.clear()
    }
}

