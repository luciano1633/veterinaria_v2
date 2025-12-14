package com.example.veterinaria_v2.repository

import com.example.veterinaria_v2.model.Dueno
import kotlinx.coroutines.flow.Flow

/**
 * Interface de repositorio para Dueños
 * Siguiendo Interface Segregation Principle (ISP) y Dependency Inversion Principle (DIP)
 */
interface DuenoRepository {
    fun getAllDuenos(): Flow<List<Dueno>>
    suspend fun addDueno(dueno: Dueno): Result<Unit>
    suspend fun getDuenoById(id: String): Dueno?
    suspend fun updateDueno(dueno: Dueno): Result<Unit>
    suspend fun deleteDueno(id: String): Result<Unit>
}

