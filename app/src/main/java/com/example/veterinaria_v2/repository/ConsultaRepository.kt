package com.example.veterinaria_v2.repository

import com.example.veterinaria_v2.model.Consulta
import kotlinx.coroutines.flow.Flow

/**
 * Interface de repositorio para Consultas
 * Siguiendo Interface Segregation Principle (ISP) y Dependency Inversion Principle (DIP)
 */
interface ConsultaRepository {
    fun getAllConsultas(): Flow<List<Consulta>>
    suspend fun addConsulta(consulta: Consulta): Result<Unit>
    suspend fun getConsultaById(id: String): Consulta?
    suspend fun updateConsulta(consulta: Consulta): Result<Unit>
    suspend fun deleteConsulta(id: String): Result<Unit>
}

