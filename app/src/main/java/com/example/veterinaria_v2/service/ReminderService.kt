package com.example.veterinaria_v2.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.veterinaria_v2.MainActivity
import com.example.veterinaria_v2.R

/**
 * Servicio de Android para recordatorios en segundo plano
 * Siguiendo Single Responsibility Principle: Solo maneja el servicio
 */
class ReminderService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val title = intent?.getStringExtra("title") ?: "Recordatorio"
        val message = intent?.getStringExtra("message") ?: "Tienes una consulta pendiente"

        NotificationHelper.startReminder(this, title, message)

        stopSelf()
        return START_NOT_STICKY
    }
}

/**
 * Helper object para gestionar notificaciones
 * Siguiendo Single Responsibility Principle: Solo maneja notificaciones
 */
object NotificationHelper {

    private const val CHANNEL_ID = "veterinaria_reminders"
    private const val CHANNEL_NAME = "Recordatorios Veterinaria"
    private var notificationId = 1000

    /**
     * Inicia un recordatorio mostrando una notificación
     */
    fun startReminder(context: Context, title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Crear canal de notificación para Android 8.0+
        createNotificationChannel(notificationManager)

        // Intent para abrir la app al tocar la notificación
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId++, notification)
    }

    /**
     * Crea el canal de notificación para Android 8.0+
     */
    private fun createNotificationChannel(notificationManager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones de recordatorios de la veterinaria"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
}

/**
 * Alias para compatibilidad - redirige al NotificationHelper
 */
object ReminderServiceHelper {
    fun startReminder(context: Context, title: String, message: String) {
        NotificationHelper.startReminder(context, title, message)
    }
}

