package com.example.veterinaria_v2.repository.impl

import com.example.veterinaria_v2.model.Cita
import com.example.veterinaria_v2.model.EstadoCita
import com.example.veterinaria_v2.repository.CitaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Implementación del repositorio de Citas en memoria
 * Siguiendo SOLID - Single Responsibility: Solo gestiona datos de citas
 */
class CitaRepositoryImpl : CitaRepository {

    private val citas = MutableStateFlow<List<Cita>>(emptyList())

    override fun getAllCitas(): Flow<List<Cita>> = citas

    override fun getCitasByDueno(duenoId: String): Flow<List<Cita>> {
        return citas.map { lista ->
            lista.filter { it.duenoId == duenoId }
        }
    }

    override fun getCitasByMascota(mascotaId: String): Flow<List<Cita>> {
        return citas.map { lista ->
            lista.filter { it.mascotaId == mascotaId }
        }
    }

    override fun getCitasPendientes(): Flow<List<Cita>> {
        return citas.map { lista ->
            lista.filter { it.estado == EstadoCita.PENDIENTE || it.estado == EstadoCita.CONFIRMADA }
                .sortedBy { it.fechaProgramada }
        }
    }

    override fun getCitasProximas(): Flow<List<Cita>> {
        return citas.map { lista ->
            lista.filter { it.isProxima() }
                .sortedBy { it.fechaProgramada }
        }
    }

    override suspend fun addCita(cita: Cita): Result<Unit> {
        return try {
            if (!cita.isValid()) {
                return Result.failure(IllegalArgumentException("La cita no es válida. Verifica que la fecha sea futura."))
            }
            citas.value = citas.value + cita
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCitaById(id: String): Cita? {
        return citas.value.find { it.id == id }
    }

    override suspend fun updateCita(cita: Cita): Result<Unit> {
        return try {
            citas.value = citas.value.map {
                if (it.id == cita.id) cita else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateEstadoCita(id: String, estado: EstadoCita): Result<Unit> {
        return try {
            citas.value = citas.value.map {
                if (it.id == id) it.copy(estado = estado) else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteCita(id: String): Result<Unit> {
        return try {
            citas.value = citas.value.filter { it.id != id }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun marcarRecordatorioEnviado(id: String): Result<Unit> {
        return try {
            citas.value = citas.value.map {
                if (it.id == id) it.copy(recordatorioEnviado = true) else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

