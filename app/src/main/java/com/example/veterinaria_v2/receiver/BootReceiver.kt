package com.example.veterinaria_v2.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.veterinaria_v2.service.NotificationHelper

/**
 * Broadcast Receiver para reinicio del dispositivo
 * Reprograma recordatorios cuando el dispositivo se reinicia
 * Siguiendo Single Responsibility Principle: Solo maneja eventos de boot
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Aquí se podrían reprogramar los recordatorios guardados
            // Por ahora, mostramos un recordatorio de bienvenida
            NotificationHelper.startReminder(
                context,
                "Veterinaria",
                "Bienvenido de vuelta. No olvides revisar tus consultas pendientes."
            )
        }
    }
}

