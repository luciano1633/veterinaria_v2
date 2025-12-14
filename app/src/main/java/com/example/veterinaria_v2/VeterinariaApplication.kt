package com.example.veterinaria_v2

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Build
import com.example.veterinaria_v2.receiver.ConnectivityReceiver

/**
 * Clase Application personalizada para la veterinaria
 * Siguiendo Single Responsibility Principle: Maneja la inicialización de la app
 */
class VeterinariaApplication : Application() {

    companion object {
        const val CHANNEL_ID = "veterinaria_reminders"
        const val CHANNEL_NAME = "Recordatorios de Consultas"
        const val CHANNEL_DESCRIPTION = "Notificaciones de recordatorios de consultas veterinarias"
    }

    private var connectivityReceiver: ConnectivityReceiver? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        registerConnectivityReceiver()
    }

    /**
     * Crea el canal de notificaciones para Android 8.0+
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                importance
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Registra el receiver de conectividad dinámicamente
     * Necesario para Android 7.0+ donde los receivers del manifest no funcionan
     */
    private fun registerConnectivityReceiver() {
        connectivityReceiver = ConnectivityReceiver()
        val intentFilter = IntentFilter().apply {
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction("android.net.wifi.STATE_CHANGE")
        }
        registerReceiver(connectivityReceiver, intentFilter)
    }

    override fun onTerminate() {
        super.onTerminate()
        // Desregistrar el receiver cuando la aplicación termine
        connectivityReceiver?.let {
            unregisterReceiver(it)
        }
    }
}

