package com.example.veterinaria_v2.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.concurrent.TimeUnit

/**
 * Programador de recordatorios para consultas
 * Siguiendo Single Responsibility Principle: Solo programa recordatorios
 * Siguiendo KISS: Implementación simple con AlarmManager
 */
class ReminderScheduler(private val context: Context) {

    companion object {
        private const val REQUEST_CODE_BASE = 2000
        const val ACTION_REMINDER = "com.example.veterinaria_v2.ACTION_REMINDER"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_CONSULTA_ID = "extra_consulta_id"
    }

    private val alarmManager: AlarmManager by lazy {
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    }

    /**
     * Programa un recordatorio para una consulta
     * @param consultaId ID de la consulta
     * @param title Título del recordatorio
     * @param message Mensaje del recordatorio
     * @param delayMinutes Minutos hasta que se muestre el recordatorio
     */
    fun scheduleReminder(
        consultaId: String,
        title: String,
        message: String,
        delayMinutes: Long = 30
    ) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_CONSULTA_ID, consultaId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + consultaId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(delayMinutes)

        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }

    /**
     * Cancela un recordatorio programado
     */
    fun cancelReminder(consultaId: String) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + consultaId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Programa un recordatorio inmediato (para pruebas)
     */
    fun scheduleImmediateReminder(title: String, message: String) {
        NotificationHelper.startReminder(context, title, message)
    }
}

