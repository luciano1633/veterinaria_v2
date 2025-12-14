package com.example.veterinaria_v2.ui.state

/**
 * Sealed class para representar estados de UI
 * Siguiendo principios SOLID: Single Responsibility y Open/Closed
 * Facilita el manejo de estados de carga, éxito, error y vacío
 */
sealed class UiState<out T> {

    /**
     * Estado de carga
     */
    data object Loading : UiState<Nothing>()

    /**
     * Estado de éxito con datos
     */
    data class Success<T>(val data: T) : UiState<T>()

    /**
     * Estado de error con mensaje
     */
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>()

    /**
     * Estado vacío (lista vacía, sin datos)
     */
    data object Empty : UiState<Nothing>()

    /**
     * Estado inicial (antes de cualquier operación)
     */
    data object Idle : UiState<Nothing>()

    /**
     * Verifica si está en estado de carga
     */
    val isLoading: Boolean get() = this is Loading

    /**
     * Verifica si es un éxito
     */
    val isSuccess: Boolean get() = this is Success

    /**
     * Verifica si es un error
     */
    val isError: Boolean get() = this is Error

    /**
     * Obtiene los datos si es éxito, null en caso contrario
     */
    fun getOrNull(): T? = (this as? Success)?.data

    /**
     * Ejecuta una acción si es éxito
     */
    inline fun onSuccess(action: (T) -> Unit): UiState<T> {
        if (this is Success) action(data)
        return this
    }

    /**
     * Ejecuta una acción si es error
     */
    inline fun onError(action: (String) -> Unit): UiState<T> {
        if (this is Error) action(message)
        return this
    }

    /**
     * Ejecuta una acción si está cargando
     */
    inline fun onLoading(action: () -> Unit): UiState<T> {
        if (this is Loading) action()
        return this
    }
}

/**
 * Mensaje de UI para mostrar feedback al usuario
 */
data class UiMessage(
    val text: String,
    val type: MessageType = MessageType.INFO
) {
    enum class MessageType {
        SUCCESS,
        ERROR,
        WARNING,
        INFO
    }

    val isSuccess: Boolean get() = type == MessageType.SUCCESS
    val isError: Boolean get() = type == MessageType.ERROR
}

