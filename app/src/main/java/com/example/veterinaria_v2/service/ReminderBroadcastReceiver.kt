package com.example.veterinaria_v2.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver para manejar alarmas de recordatorios
 * Siguiendo Single Responsibility Principle: Solo recibe broadcasts de recordatorios
 */
class ReminderBroadcastReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_REMINDER = "com.example.veterinaria_v2.ACTION_REMINDER"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_CONSULTA_ID = "extra_consulta_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REMINDER -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "Recordatorio de Consulta"
                val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Tienes una consulta pendiente"

                // Iniciar el servicio para mostrar la notificación
                NotificationHelper.startReminder(context, title, message)
            }
        }
    }
}

