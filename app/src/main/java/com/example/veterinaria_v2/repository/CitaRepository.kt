package com.example.veterinaria_v2.repository

import com.example.veterinaria_v2.model.Cita
import com.example.veterinaria_v2.model.EstadoCita
import kotlinx.coroutines.flow.Flow

/**
 * Interface de repositorio para Citas
 * Siguiendo Interface Segregation Principle (ISP) y Dependency Inversion Principle (DIP)
 */
interface CitaRepository {
    fun getAllCitas(): Flow<List<Cita>>
    fun getCitasByDueno(duenoId: String): Flow<List<Cita>>
    fun getCitasByMascota(mascotaId: String): Flow<List<Cita>>
    fun getCitasPendientes(): Flow<List<Cita>>
    fun getCitasProximas(): Flow<List<Cita>>
    suspend fun addCita(cita: Cita): Result<Unit>
    suspend fun getCitaById(id: String): Cita?
    suspend fun updateCita(cita: Cita): Result<Unit>
    suspend fun updateEstadoCita(id: String, estado: EstadoCita): Result<Unit>
    suspend fun deleteCita(id: String): Result<Unit>
    suspend fun marcarRecordatorioEnviado(id: String): Result<Unit>
}

