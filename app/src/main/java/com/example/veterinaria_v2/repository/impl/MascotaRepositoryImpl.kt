package com.example.veterinaria_v2.repository.impl

import com.example.veterinaria_v2.model.Mascota
import com.example.veterinaria_v2.repository.MascotaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementación en memoria del repositorio de Mascotas
 * Siguiendo Single Responsibility Principle: Solo gestiona el almacenamiento de mascotas
 * Siguiendo KISS: Implementación simple con lista en memoria
 */
class MascotaRepositoryImpl : MascotaRepository {
    private val _mascotas = MutableStateFlow<List<Mascota>>(emptyList())

    override fun getAllMascotas(): Flow<List<Mascota>> {
        return _mascotas.asStateFlow()
    }

    override suspend fun addMascota(mascota: Mascota): Result<Unit> {
        return try {
            if (!mascota.isValid()) {
                Result.failure(IllegalArgumentException("Datos de mascota inválidos"))
            } else {
                val currentList = _mascotas.value.toMutableList()
                currentList.add(mascota)
                _mascotas.value = currentList
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMascotaById(id: String): Mascota? {
        return _mascotas.value.find { it.id == id }
    }

    override suspend fun getMascotasByDuenoId(duenoId: String): List<Mascota> {
        return _mascotas.value.filter { it.duenoId == duenoId }
    }

    override suspend fun updateMascota(mascota: Mascota): Result<Unit> {
        return try {
            if (!mascota.isValid()) {
                Result.failure(IllegalArgumentException("Datos de mascota inválidos"))
            } else {
                val currentList = _mascotas.value.toMutableList()
                val index = currentList.indexOfFirst { it.id == mascota.id }
                if (index != -1) {
                    currentList[index] = mascota
                    _mascotas.value = currentList
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalArgumentException("Mascota no encontrada"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteMascota(id: String): Result<Unit> {
        return try {
            val currentList = _mascotas.value.toMutableList()
            currentList.removeIf { it.id == id }
            _mascotas.value = currentList
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


