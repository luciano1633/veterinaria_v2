package com.example.veterinaria_v2.repository.impl

import com.example.veterinaria_v2.model.Dueno
import com.example.veterinaria_v2.repository.DuenoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación en memoria del repositorio de Dueños
 * Siguiendo Single Responsibility Principle: Solo gestiona el almacenamiento de dueños
 * Siguiendo KISS: Implementación simple con lista en memoria
 */
class DuenoRepositoryImpl : DuenoRepository {
    private val _duenos = MutableStateFlow<List<Dueno>>(emptyList())

    override fun getAllDuenos(): Flow<List<Dueno>> {
        return _duenos.asStateFlow()
    }

    override suspend fun addDueno(dueno: Dueno): Result<Unit> {
        return try {
            if (!dueno.isValid()) {
                Result.failure(IllegalArgumentException("Datos de dueño inválidos"))
            } else {
                val currentList = _duenos.value.toMutableList()
                currentList.add(dueno)
                _duenos.value = currentList
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getDuenoById(id: String): Dueno? {
        return _duenos.value.find { it.id == id }
    }

    override suspend fun updateDueno(dueno: Dueno): Result<Unit> {
        return try {
            if (!dueno.isValid()) {
                Result.failure(IllegalArgumentException("Datos de dueño inválidos"))
            } else {
                val currentList = _duenos.value.toMutableList()
                val index = currentList.indexOfFirst { it.id == dueno.id }
                if (index != -1) {
                    currentList[index] = dueno
                    _duenos.value = currentList
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalArgumentException("Dueño no encontrado"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteDueno(id: String): Result<Unit> {
        return try {
            val currentList = _duenos.value.toMutableList()
            currentList.removeIf { it.id == id }
            _duenos.value = currentList
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

