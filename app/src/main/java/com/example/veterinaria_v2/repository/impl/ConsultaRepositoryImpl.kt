package com.example.veterinaria_v2.repository.impl

import com.example.veterinaria_v2.model.Consulta
import com.example.veterinaria_v2.repository.ConsultaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación en memoria del repositorio de Consultas
 * Siguiendo Single Responsibility Principle: Solo gestiona el almacenamiento de consultas
 * Siguiendo KISS: Implementación simple con lista en memoria
 */
class ConsultaRepositoryImpl : ConsultaRepository {
    private val _consultas = MutableStateFlow<List<Consulta>>(emptyList())

    override fun getAllConsultas(): Flow<List<Consulta>> {
        return _consultas.asStateFlow()
    }

    override suspend fun addConsulta(consulta: Consulta): Result<Unit> {
        return try {
            if (!consulta.isValid()) {
                Result.failure(IllegalArgumentException("Datos de consulta inválidos"))
            } else {
                val currentList = _consultas.value.toMutableList()
                currentList.add(consulta)
                _consultas.value = currentList
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getConsultaById(id: String): Consulta? {
        return _consultas.value.find { it.id == id }
    }

    override suspend fun updateConsulta(consulta: Consulta): Result<Unit> {
        return try {
            if (!consulta.isValid()) {
                Result.failure(IllegalArgumentException("Datos de consulta inválidos"))
            } else {
                val currentList = _consultas.value.toMutableList()
                val index = currentList.indexOfFirst { it.id == consulta.id }
                if (index != -1) {
                    currentList[index] = consulta
                    _consultas.value = currentList
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalArgumentException("Consulta no encontrada"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteConsulta(id: String): Result<Unit> {
        return try {
            val currentList = _consultas.value.toMutableList()
            currentList.removeIf { it.id == id }
            _consultas.value = currentList
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

