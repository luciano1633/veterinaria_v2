# Veterinaria v2 - Aplicación Android

Aplicación Android con Jetpack Compose que implementa animaciones, menú interactivo e indicadores de progreso para un sistema de gestión veterinaria.

---

## 📋 Requisitos Implementados

A continuación se presenta una descripción narrativa y detallada de cómo cada requisito de la pauta fue implementado en este proyecto, incluyendo decisiones técnicas y cómo se integran entre sí.

1) Animaciones Fade In/Out

- Las pantallas principales y las transiciones entre ellas usan Jetpack Compose con `AnimatedVisibility` para producir apariciones y desapariciones suaves. Se emplean transiciones combinadas de `fadeIn` y `fadeOut` para una experiencia visual coherente y no intrusiva.
- El timing se ajustó para ser perceptible pero ágil: el indicador de carga inicial aparece durante 500 ms y las animaciones de contenido usan una duración aproximada de 1000 ms cuando corresponde. Esto facilita la lectura y evita saltos visuales.
- Las animaciones están integradas con la navegación para que el contenido entre y salga sincronizado con los cambios de pantalla y el estado de carga, manteniendo consistencia visual y evitando parpadeos.

2) Menú Interactivo

- La aplicación incluye un `DropdownMenu` en la `TopAppBar` que facilita el acceso a los módulos principales. El menú contiene tres opciones con iconografía de Material Design para mejorar usabilidad y accesibilidad.
- Cada opción del menú dispara la navegación correspondiente (Gestión de Mascotas, Gestión de Dueños, Gestión de Consultas) usando Navigation Compose, con feedback visual inmediato y mantenimiento del historial de navegación.
- El diseño del menú prioriza claridad y rapidez de uso en pantallas móviles.

3) Indicadores de Progreso 

- En puntos de carga (inicio de la app y cuando una pantalla necesita preparación) se muestra un `CircularProgressIndicator` acompañado de un mensaje contextual que explica la acción en curso.
- El estado del indicador se gestiona con `LaunchedEffect` y `mutableStateOf` para controlar duración y la transición automática cuando la preparación finaliza.
- Esto permite que el usuario entienda qué ocurre y que la interfaz transicione de forma fluida hacia el contenido activo en cuanto la carga termina.

4) Integración (20/20)

- Navigation Compose orquesta cuatro pantallas principales (Home, Registro de Mascotas, Registro de Dueños, Registro de Consultas). Las animaciones, el menú y los indicadores se coordinan con el enrutador para asegurar un flujo reactivo y consistente.
- La visibilidad del contenido, el estado de carga y las rutas se actualizan de forma declarativa, evitando estados inconsistentes y mejorando la experiencia de usuario.

5) Pruebas

- La aplicación compila con la configuración provista y se probó en un dispositivo real (Motorola G85). Durante la verificación se comprobó que las transiciones, el menú y los indicadores funcionan correctamente sin provocar crashes.
- Las pruebas incluyen navegación básica, visualización de animaciones y comportamiento del indicador en condiciones típicas de uso.

---

## 🛠️ Tecnologías

- **Kotlin** 1.9.0
- **Jetpack Compose** BOM 2023.08.00
- **Material Design 3**
- **Navigation Compose** 2.7.6
- **Android SDK** 34 (min 24)

---

## 📱 Instalación

### Requisitos Previos
1. Android Studio instalado
2. Android SDK Platform Tools (ADB)
3. Dispositivo Android con Depuración USB activada

### Instalación Rápida

```powershell
# Conecta tu dispositivo por USB
# Ejecuta:
.\instalar.ps1
```

El script automáticamente:
1. Verifica que tu dispositivo esté conectado
2. Desinstala versiones anteriores
3. Compila el APK
4. Instala en tu dispositivo

### Instalación Manual

```powershell
# 1. Compilar
.\gradlew assembleDebug

# 2. Instalar
adb install app\build\outputs\apk\debug\app-debug.apk
```

---

## 🎨 Funcionalidades

### Pantalla Principal (HomeScreen)
- Indicador de progreso al iniciar (0.5s)
- Animación fade-in del contenido
- Menú desplegable con 3 opciones

### Navegación
- **Gestión de Mascotas**: Registro de nombre y raza
- **Gestión de Dueños**: Registro de nombre y dirección
- **Gestión de Consultas**: Registro de motivo y diagnóstico

### Características Técnicas
- Animaciones fluidas con `AnimatedVisibility`
- Estado reactivo con `remember` y `mutableStateOf`
- Navegación declarativa con Navigation Compose
- UI responsiva con Material Design 3

---

## 📸 Capturas de Pantalla

1. Indicador de progreso circular
2. Menú desplegado con opciones
3. Pantalla de Gestión de Mascotas
4. Pantalla de Gestión de Dueños
5. Pantalla de Gestión de Consultas

---

## 📦 Estructura del Proyecto

```
veterinaria_v2/
├── app/src/main/
│   ├── java/com/example/veterinaria_v2/
│   │   ├── MainActivity.kt
│   │   ├── navigation/AppNavigation.kt
│   │   ├── screens/
│   │   │   ├── HomeScreen.kt
│   │   │   ├── PetRegistrationScreen.kt
│   │   │   ├── OwnerRegistrationScreen.kt
│   │   │   └── ConsultationRegistrationScreen.kt
│   │   └── ui/theme/
│   │       ├── Color.kt
│   │       ├── Theme.kt
│   │       └── Type.kt
│   ├── res/
│   │   ├── drawable/ (íconos)
│   │   └── values/ (strings, themes)
│   └── AndroidManifest.xml
├── build.gradle.kts
├── settings.gradle.kts
├── instalar.ps1
└── README.md
```

### Dependencias Clave
```kotlin
implementation(platform("androidx.compose:compose-bom:2023.08.00"))
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.animation:animation") // Sin versión específica
implementation("androidx.navigation:navigation-compose:2.7.6")
```

### Compilar
```powershell
.\gradlew assembleDebug
```

### Limpiar y Recompilar
```powershell
.\gradlew clean
.\gradlew assembleDebug
```

### Ver Logs del Dispositivo
```powershell
adb logcat | Select-String "veterinaria"
```

---

```powershell
cd "D:\Proyecto Duoc\"
Compress-Archive -Path "veterinaria_v2" -DestinationPath "veterinaria_v2_entrega.zip" -Force
```

## 🎓 Información del Proyecto

- **Asignatura:** Desarrollo de Aplicaciones Móviles
- **Semana:6
- **Fecha:01 diciembre 2025

---

## 📄 Licencia

Proyecto académico - DUOC UC © 2025
