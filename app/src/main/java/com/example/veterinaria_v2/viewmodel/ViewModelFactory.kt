package com.example.veterinaria_v2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.veterinaria_v2.repository.CitaRepository
import com.example.veterinaria_v2.repository.ConsultaRepository
import com.example.veterinaria_v2.repository.DuenoRepository
import com.example.veterinaria_v2.repository.MascotaRepository
import com.example.veterinaria_v2.repository.RepositoryProvider

/**
 * Factory para crear ViewModels con inyección de dependencias
 * Siguiendo Dependency Inversion Principle y Open/Closed Principle
 * Permite testing más fácil al poder inyectar mocks
 */
class ViewModelFactory(
    private val mascotaRepository: MascotaRepository = RepositoryProvider.mascotaRepository,
    private val duenoRepository: DuenoRepository = RepositoryProvider.duenoRepository,
    private val consultaRepository: ConsultaRepository = RepositoryProvider.consultaRepository,
    private val citaRepository: CitaRepository = RepositoryProvider.citaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(RegistroMascotaViewModel::class.java) -> {
                RegistroMascotaViewModel(mascotaRepository, duenoRepository) as T
            }
            modelClass.isAssignableFrom(RegistroDuenoViewModel::class.java) -> {
                RegistroDuenoViewModel(duenoRepository, mascotaRepository) as T
            }
            modelClass.isAssignableFrom(RegistroConsultaViewModel::class.java) -> {
                RegistroConsultaViewModel(consultaRepository, duenoRepository, mascotaRepository) as T
            }
            modelClass.isAssignableFrom(CitaViewModel::class.java) -> {
                CitaViewModel(citaRepository, duenoRepository, mascotaRepository) as T
            }
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel() as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        /**
         * Factory compartida con repositorios singleton
         */
        val shared: ViewModelFactory by lazy {
            ViewModelFactory()
        }
    }
}

