package com.example.veterinaria_v2.repository

import com.example.veterinaria_v2.model.Mascota
import kotlinx.coroutines.flow.Flow

/**
 * Interface de repositorio para Mascotas
 * Siguiendo Interface Segregation Principle (ISP) y Dependency Inversion Principle (DIP)
 * Permite desacoplar la implementación del repositorio del ViewModel
 */
interface MascotaRepository {
    fun getAllMascotas(): Flow<List<Mascota>>
    suspend fun addMascota(mascota: Mascota): Result<Unit>
    suspend fun getMascotaById(id: String): Mascota?
    suspend fun getMascotasByDuenoId(duenoId: String): List<Mascota>
    suspend fun updateMascota(mascota: Mascota): Result<Unit>
    suspend fun deleteMascota(id: String): Result<Unit>
}


