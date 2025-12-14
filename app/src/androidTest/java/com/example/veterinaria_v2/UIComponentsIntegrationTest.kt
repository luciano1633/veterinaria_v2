package com.example.veterinaria_v2

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de integración para verificar componentes de UI
 * Verifica configuración y recursos de la aplicación
 */
@RunWith(AndroidJUnit4::class)
class UIComponentsIntegrationTest {

    @Test
    fun themeResources_areAvailable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resources = context.resources

        assertNotNull("Los recursos deben estar disponibles", resources)
    }

    @Test
    fun stringResources_areAccessible() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Verificar que podemos acceder a strings
        val appName = context.getString(R.string.app_name)
        assertNotNull("El nombre de la app debe existir", appName)
        assertTrue("El nombre no debe estar vacío", appName.isNotEmpty())
    }

    @Test
    fun drawableResources_areAccessible() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Verificar que los drawables existen
        val drawable = context.getDrawable(R.drawable.ic_launcher_foreground)
        assertNotNull("El drawable debe existir", drawable)
    }

    @Test
    fun colorResources_areAccessible() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Verificar que podemos acceder al tema
        val theme = context.theme
        assertNotNull("El tema debe estar disponible", theme)
    }

    @Test
    fun packageManager_isAvailable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packageManager = context.packageManager

        assertNotNull("El PackageManager debe estar disponible", packageManager)
    }

    @Test
    fun applicationInfo_isCorrect() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val appInfo = context.applicationInfo

        assertNotNull("ApplicationInfo no debe ser null", appInfo)
        assertTrue("El paquete debe contener veterinaria",
            appInfo.packageName.contains("veterinaria"))
    }

    @Test
    fun mainActivity_isRegistered() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packageManager = context.packageManager

        val intent = packageManager.getLaunchIntentForPackage(context.packageName)
        assertNotNull("Debe existir un intent de lanzamiento", intent)
    }
}

