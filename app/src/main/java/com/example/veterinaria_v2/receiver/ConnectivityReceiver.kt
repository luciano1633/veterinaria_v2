package com.example.veterinaria_v2.receiver

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import android.widget.Toast
import com.example.veterinaria_v2.service.NotificationHelper

/**
 * Broadcast Receiver para eventos de conectividad y modo avión
 * Responde a cambios en la conexión de red y modo avión
 * Siguiendo Single Responsibility Principle: Solo maneja eventos de conectividad
 */
class ConnectivityReceiver : BroadcastReceiver() {

    companion object {
        private var lastConnectionState: Boolean? = null
        private var lastAirplaneMode: Boolean? = null
        const val ACTION_AIRPLANE_MODE = "android.intent.action.AIRPLANE_MODE"
    }

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            // Detectar cambio de modo avión
            Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                handleAirplaneModeChange(context)
            }
            // Detectar cambio de conectividad
            @Suppress("DEPRECATION")
            ConnectivityManager.CONNECTIVITY_ACTION,
            "android.net.wifi.STATE_CHANGE" -> {
                handleConnectivityChange(context)
            }
        }
    }

    /**
     * Maneja el cambio del modo avión
     */
    private fun handleAirplaneModeChange(context: Context) {
        val isAirplaneModeOn = isAirplaneModeEnabled(context)

        // Solo mostrar mensaje si el estado cambió
        if (lastAirplaneMode != isAirplaneModeOn) {
            lastAirplaneMode = isAirplaneModeOn

            if (isAirplaneModeOn) {
                // Modo avión activado
                Toast.makeText(
                    context,
                    "✈️ Modo avión activado. La sincronización está pausada.",
                    Toast.LENGTH_LONG
                ).show()

                // También enviar notificación
                NotificationHelper.startReminder(
                    context,
                    "Modo Avión Activado",
                    "La sincronización de datos de la veterinaria está pausada."
                )
            } else {
                // Modo avión desactivado
                Toast.makeText(
                    context,
                    "📶 Modo avión desactivado. Sincronizando datos...",
                    Toast.LENGTH_LONG
                ).show()

                // También enviar notificación
                NotificationHelper.startReminder(
                    context,
                    "Conexión Restaurada",
                    "Los datos de la veterinaria se están sincronizando."
                )
            }
        }
    }

    /**
     * Maneja el cambio de conectividad
     */
    @SuppressLint("MissingPermission")
    private fun handleConnectivityChange(context: Context) {
        val isConnected = isNetworkAvailable(context)

        // Solo mostrar mensaje si el estado cambió
        if (lastConnectionState != isConnected) {
            lastConnectionState = isConnected

            val message = if (isConnected) {
                "📶 Conectado a la red. Los datos de la veterinaria están sincronizados."
            } else {
                "📵 Sin conexión. Los cambios se guardarán localmente."
            }

            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Verifica si el modo avión está activado
     */
    private fun isAirplaneModeEnabled(context: Context): Boolean {
        return Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.AIRPLANE_MODE_ON,
            0
        ) != 0
    }

    /**
     * Verifica si hay conexión de red disponible
     */
    @SuppressLint("MissingPermission")
    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        return capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }

    /**
     * Verifica si la conexión es WiFi
     */
    @SuppressLint("MissingPermission")
    @Suppress("unused")
    private fun isWifiConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        return capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    }
}

