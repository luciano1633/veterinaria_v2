package com.example.veterinaria_v2.repository

import com.example.veterinaria_v2.repository.impl.CitaRepositoryImpl
import com.example.veterinaria_v2.repository.impl.ConsultaRepositoryImpl
import com.example.veterinaria_v2.repository.impl.DuenoRepositoryImpl
import com.example.veterinaria_v2.repository.impl.MascotaRepositoryImpl

/**
 * Proveedor de repositorios siguiendo el patrón Singleton
 * Siguiendo Dependency Inversion Principle: Proporciona abstracciones en lugar de implementaciones
 * Esto garantiza que todos los ViewModels compartan los mismos datos
 */
object RepositoryProvider {

    /**
     * Instancia única del repositorio de mascotas
     * Lazy initialization para mejor rendimiento
     */
    val mascotaRepository: MascotaRepository by lazy {
        MascotaRepositoryImpl()
    }

    /**
     * Instancia única del repositorio de dueños
     */
    val duenoRepository: DuenoRepository by lazy {
        DuenoRepositoryImpl()
    }

    /**
     * Instancia única del repositorio de consultas
     */
    val consultaRepository: ConsultaRepository by lazy {
        ConsultaRepositoryImpl()
    }

    /**
     * Instancia única del repositorio de citas
     */
    val citaRepository: CitaRepository by lazy {
        CitaRepositoryImpl()
    }

    /**
     * Limpia todos los datos (útil para testing o logout)
     */
    fun clearAllData() {
        // Los repositorios en memoria se limpiarán al recrear la app
        // En una implementación con base de datos, aquí se limpiarían las tablas
    }
}

