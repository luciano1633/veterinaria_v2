package com.example.veterinaria_v2.util

/**
 * Tipos de error en la aplicación
 */
enum class ErrorType {
    NETWORK,
    VALIDATION,
    AUTHENTICATION,
    NOT_FOUND,
    SERVER,
    UNKNOWN
}

/**
 * Clase para manejar errores de forma consistente
 * Siguiendo Single Responsibility Principle (SRP)
 */
object ErrorHandler {

    /**
     * Clasifica un error y retorna el tipo correspondiente
     */
    fun classifyError(exception: Exception): ErrorType {
        return when {
            exception.message?.contains("network", ignoreCase = true) == true -> ErrorType.NETWORK
            exception.message?.contains("conexión", ignoreCase = true) == true -> ErrorType.NETWORK
            exception.message?.contains("timeout", ignoreCase = true) == true -> ErrorType.NETWORK
            exception.message?.contains("validation", ignoreCase = true) == true -> ErrorType.VALIDATION
            exception.message?.contains("inválid", ignoreCase = true) == true -> ErrorType.VALIDATION
            exception.message?.contains("credencial", ignoreCase = true) == true -> ErrorType.AUTHENTICATION
            exception.message?.contains("password", ignoreCase = true) == true -> ErrorType.AUTHENTICATION
            exception.message?.contains("not found", ignoreCase = true) == true -> ErrorType.NOT_FOUND
            exception.message?.contains("no encontrad", ignoreCase = true) == true -> ErrorType.NOT_FOUND
            exception.message?.contains("server", ignoreCase = true) == true -> ErrorType.SERVER
            else -> ErrorType.UNKNOWN
        }
    }

    /**
     * Genera un mensaje amigable para el usuario basado en el tipo de error
     */
    fun getErrorMessage(errorType: ErrorType): String {
        return when (errorType) {
            ErrorType.NETWORK -> "Error de conexión. Verifica tu conexión a internet e intenta de nuevo."
            ErrorType.VALIDATION -> "Los datos ingresados no son válidos. Por favor, verifica la información."
            ErrorType.AUTHENTICATION -> "Error de autenticación. Verifica tus credenciales."
            ErrorType.NOT_FOUND -> "No se encontró el recurso solicitado."
            ErrorType.SERVER -> "Error en el servidor. Por favor, intenta más tarde."
            ErrorType.UNKNOWN -> "Ha ocurrido un error inesperado. Por favor, intenta de nuevo."
        }
    }

    /**
     * Procesa una excepción y retorna un mensaje amigable
     */
    fun handleException(exception: Exception): String {
        val errorType = classifyError(exception)
        return exception.message ?: getErrorMessage(errorType)
    }

    /**
     * Obtiene el emoji correspondiente al tipo de error
     */
    fun getErrorEmoji(errorType: ErrorType): String {
        return when (errorType) {
            ErrorType.NETWORK -> "📶"
            ErrorType.VALIDATION -> "⚠️"
            ErrorType.AUTHENTICATION -> "🔐"
            ErrorType.NOT_FOUND -> "🔍"
            ErrorType.SERVER -> "🖥️"
            ErrorType.UNKNOWN -> "❌"
        }
    }
}

/**
 * Wrapper para ejecutar operaciones de forma segura con manejo de errores
 */
inline fun <T> safeCall(
    onError: (Exception) -> T? = { null },
    block: () -> T
): T? {
    return try {
        block()
    } catch (e: Exception) {
        onError(e)
    }
}

/**
 * Extension function para Result que proporciona un mensaje de error amigable
 */
fun <T> Result<T>.getErrorMessageOrNull(): String? {
    return exceptionOrNull()?.let { ErrorHandler.handleException(it as Exception) }
}

