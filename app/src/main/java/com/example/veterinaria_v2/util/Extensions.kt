package com.example.veterinaria_v2.util

import java.text.SimpleDateFormat
import java.util.*

/**
 * Extensiones y utilidades comunes
 * Siguiendo DRY (Don't Repeat Yourself) y KISS
 */

// ============== Extensiones de String ==============

/**
 * Valida si el string tiene al menos cierta longitud mínima
 */
fun String.hasMinLength(min: Int): Boolean = this.trim().length >= min

/**
 * Valida si el string contiene solo letras y espacios
 */
fun String.isAlphaOnly(): Boolean = this.all { it.isLetter() || it.isWhitespace() }

/**
 * Valida si el string es un nombre válido (letras, espacios, mínimo 2 caracteres)
 */
fun String.isValidName(): Boolean = this.isNotBlank() && this.hasMinLength(2) && this.isAlphaOnly()

/**
 * Capitaliza la primera letra de cada palabra
 */
fun String.capitalizeWords(): String =
    this.split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
    }

/**
 * Limpia espacios extras
 */
fun String.cleanSpaces(): String = this.trim().replace("\\s+".toRegex(), " ")

// ============== Extensiones de Long (Timestamps) ==============

/**
 * Formatea un timestamp a fecha legible
 */
fun Long.toFormattedDate(pattern: String = "dd/MM/yyyy"): String {
    return try {
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(this))
    } catch (e: Exception) {
        "Fecha inválida"
    }
}

/**
 * Formatea un timestamp a fecha y hora
 */
fun Long.toFormattedDateTime(): String = this.toFormattedDate("dd/MM/yyyy HH:mm")

/**
 * Verifica si el timestamp es de hoy
 */
fun Long.isToday(): Boolean {
    val today = Calendar.getInstance()
    val date = Calendar.getInstance().apply { timeInMillis = this@isToday }
    return today.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
           today.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
}

// ============== Extensiones de List ==============

/**
 * Obtiene elemento de forma segura
 */
fun <T> List<T>.getOrNull(index: Int): T? =
    if (index in indices) this[index] else null

/**
 * Actualiza un elemento en la lista por predicado
 */
inline fun <T> List<T>.updateWhere(predicate: (T) -> Boolean, update: (T) -> T): List<T> {
    return map { if (predicate(it)) update(it) else it }
}

// ============== Constantes ==============

object ValidationConstants {
    const val MIN_NAME_LENGTH = 2
    const val MIN_DESCRIPTION_LENGTH = 3
    const val MIN_ADDRESS_LENGTH = 5
    const val MAX_NAME_LENGTH = 50
    const val MAX_DESCRIPTION_LENGTH = 200
}

object DatePatterns {
    const val DATE_ONLY = "dd/MM/yyyy"
    const val DATE_TIME = "dd/MM/yyyy HH:mm"
    const val TIME_ONLY = "HH:mm"
    const val ISO_DATE = "yyyy-MM-dd"
}

