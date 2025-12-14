package com.example.veterinaria_v2.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.veterinaria_v2.model.Consulta
import com.example.veterinaria_v2.model.MotivoConsulta
import com.example.veterinaria_v2.model.Mascota

/**
 * Content Provider para compartir datos de mascotas y consultas con otras aplicaciones
 * Siguiendo Single Responsibility Principle: Solo gestiona el acceso externo a datos
 * Siguiendo KISS: Implementación simple con datos en memoria
 */
class VeterinariaContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.veterinaria_v2.provider"

        // URIs
        val CONTENT_URI_MASCOTAS: Uri = Uri.parse("content://$AUTHORITY/mascotas")
        val CONTENT_URI_CONSULTAS: Uri = Uri.parse("content://$AUTHORITY/consultas")

        // Códigos de URI
        private const val MASCOTAS = 1
        private const val MASCOTA_ID = 2
        private const val CONSULTAS = 3
        private const val CONSULTA_ID = 4

        // Columnas para Mascotas
        const val COLUMN_ID = "_id"
        const val COLUMN_NOMBRE = "nombre"
        const val COLUMN_RAZA = "raza"
        const val COLUMN_FECHA_REGISTRO = "fecha_registro"

        // Columnas para Consultas
        const val COLUMN_MOTIVO = "motivo"
        const val COLUMN_DIAGNOSTICO = "diagnostico"
        const val COLUMN_FECHA = "fecha"

        // MIME Types
        private const val MIME_TYPE_MASCOTAS = "vnd.android.cursor.dir/vnd.$AUTHORITY.mascotas"
        private const val MIME_TYPE_MASCOTA = "vnd.android.cursor.item/vnd.$AUTHORITY.mascotas"
        private const val MIME_TYPE_CONSULTAS = "vnd.android.cursor.dir/vnd.$AUTHORITY.consultas"
        private const val MIME_TYPE_CONSULTA = "vnd.android.cursor.item/vnd.$AUTHORITY.consultas"

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "mascotas", MASCOTAS)
            addURI(AUTHORITY, "mascotas/#", MASCOTA_ID)
            addURI(AUTHORITY, "consultas", CONSULTAS)
            addURI(AUTHORITY, "consultas/#", CONSULTA_ID)
        }
    }

    // Almacenamiento en memoria (compartido con la app)
    private val mascotas = mutableListOf<Mascota>()
    private val consultas = mutableListOf<Consulta>()

    override fun onCreate(): Boolean {
        // Agregar datos de ejemplo
        mascotas.add(Mascota(nombre = "Max", raza = "Labrador"))
        mascotas.add(Mascota(nombre = "Luna", raza = "Golden Retriever"))
        consultas.add(Consulta(motivo = MotivoConsulta.VACUNACION_ANUAL, diagnostico = "Saludable"))
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        return when (uriMatcher.match(uri)) {
            MASCOTAS -> getMascotasCursor()
            MASCOTA_ID -> getMascotaCursorById(ContentUris.parseId(uri).toString())
            CONSULTAS -> getConsultasCursor()
            CONSULTA_ID -> getConsultaCursorById(ContentUris.parseId(uri).toString())
            else -> null
        }
    }

    private fun getMascotasCursor(): Cursor {
        val cursor = MatrixCursor(arrayOf(COLUMN_ID, COLUMN_NOMBRE, COLUMN_RAZA, COLUMN_FECHA_REGISTRO))
        mascotas.forEach { mascota ->
            cursor.addRow(arrayOf(mascota.id, mascota.nombre, mascota.raza, mascota.fechaRegistro))
        }
        return cursor
    }

    private fun getMascotaCursorById(id: String): Cursor {
        val cursor = MatrixCursor(arrayOf(COLUMN_ID, COLUMN_NOMBRE, COLUMN_RAZA, COLUMN_FECHA_REGISTRO))
        mascotas.find { it.id == id }?.let { mascota ->
            cursor.addRow(arrayOf(mascota.id, mascota.nombre, mascota.raza, mascota.fechaRegistro))
        }
        return cursor
    }

    private fun getConsultasCursor(): Cursor {
        val cursor = MatrixCursor(arrayOf(COLUMN_ID, COLUMN_MOTIVO, COLUMN_DIAGNOSTICO, COLUMN_FECHA))
        consultas.forEach { consulta ->
            cursor.addRow(arrayOf(consulta.id, consulta.motivo.displayName, consulta.diagnostico, consulta.fecha))
        }
        return cursor
    }

    private fun getConsultaCursorById(id: String): Cursor {
        val cursor = MatrixCursor(arrayOf(COLUMN_ID, COLUMN_MOTIVO, COLUMN_DIAGNOSTICO, COLUMN_FECHA))
        consultas.find { it.id == id }?.let { consulta ->
            cursor.addRow(arrayOf(consulta.id, consulta.motivo.displayName, consulta.diagnostico, consulta.fecha))
        }
        return cursor
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            MASCOTAS -> MIME_TYPE_MASCOTAS
            MASCOTA_ID -> MIME_TYPE_MASCOTA
            CONSULTAS -> MIME_TYPE_CONSULTAS
            CONSULTA_ID -> MIME_TYPE_CONSULTA
            else -> null
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        values ?: return null

        return when (uriMatcher.match(uri)) {
            MASCOTAS -> {
                val mascota = Mascota(
                    nombre = values.getAsString(COLUMN_NOMBRE) ?: "",
                    raza = values.getAsString(COLUMN_RAZA) ?: ""
                )
                if (mascota.isValid()) {
                    mascotas.add(mascota)
                    context?.contentResolver?.notifyChange(uri, null)
                    Uri.withAppendedPath(CONTENT_URI_MASCOTAS, mascota.id)
                } else null
            }
            CONSULTAS -> {
                val motivoString = values.getAsString(COLUMN_MOTIVO) ?: ""
                val motivo = MotivoConsulta.entries.find { it.displayName == motivoString }
                    ?: MotivoConsulta.CHEQUEO_GENERAL
                val consulta = Consulta(
                    motivo = motivo,
                    diagnostico = values.getAsString(COLUMN_DIAGNOSTICO) ?: ""
                )
                if (consulta.isValid()) {
                    consultas.add(consulta)
                    context?.contentResolver?.notifyChange(uri, null)
                    Uri.withAppendedPath(CONTENT_URI_CONSULTAS, consulta.id)
                } else null
            }
            else -> null
        }
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        var deletedCount = 0

        when (uriMatcher.match(uri)) {
            MASCOTA_ID -> {
                val id = ContentUris.parseId(uri).toString()
                if (mascotas.removeIf { it.id == id }) {
                    deletedCount = 1
                    context?.contentResolver?.notifyChange(uri, null)
                }
            }
            CONSULTA_ID -> {
                val id = ContentUris.parseId(uri).toString()
                if (consultas.removeIf { it.id == id }) {
                    deletedCount = 1
                    context?.contentResolver?.notifyChange(uri, null)
                }
            }
        }

        return deletedCount
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        // Implementación básica - se puede expandir según necesidades
        return 0
    }
}

