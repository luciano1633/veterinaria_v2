# Veterinaria v2 - Aplicación Android

Aplicación Android con Jetpack Compose que implementa el patrón arquitectónico **MVVM**, siguiendo principios **SOLID** y **KISS**, con animaciones, menú interactivo e indicadores de progreso para un sistema de gestión veterinaria.

---

## 🆕 Actualizaciones Recientes (Diciembre 2025)

### ✅ Mejoras en Gestión de Citas
- **Filtrado reactivo de mascotas**: Al seleccionar un dueño, las mascotas se filtran automáticamente mostrando solo las asignadas a ese dueño
- **Sincronización mejorada**: Las mascotas aparecen inmediatamente sin necesidad de cambiar de pestaña
- **Visualización de cantidad**: El campo de mascota muestra el número de mascotas disponibles

### ✅ Sistema de Historial Mejorado
- **Eliminados datos de prueba**: El historial ahora solo muestra actividades reales
- **Registro automático de actividades**:
  - Registro/Edición/Eliminación de mascotas
  - Registro/Edición/Eliminación de dueños
  - Creación/Edición/Eliminación de consultas
  - Agendamiento de citas

### ✅ Asignación Única de Mascotas
- Una mascota solo puede tener un dueño asignado
- Las mascotas ya asignadas no aparecen disponibles para otros dueños
- Al editar un dueño, sus mascotas siguen disponibles para selección

### ✅ Edición de Consultas
- Botón de editar (✏️) ahora funcional en la gestión de consultas
- Diálogo de edición para modificar el diagnóstico
- Validación de mínimo 3 caracteres en el diagnóstico

---

## 🔐 Sistema de Autenticación (Nuevo)

El proyecto ahora incluye un sistema completo de autenticación de usuarios:

### Funcionalidades
- **Login**: Inicio de sesión con email y contraseña
- **Registro**: Creación de nuevas cuentas de usuario
- **Recuperación de contraseña**: Solicitud de restablecimiento por email
- **Roles de usuario**: Admin, Veterinario, Dueño de Mascota
- **Sesión persistente**: Mantiene la sesión del usuario

### Usuarios de Prueba
| Email | Contraseña | Rol |
|-------|------------|-----|
| admin@veterinaria.com | admin123 | Administrador |
| veterinario@veterinaria.com | vet123 | Veterinario |
| dueno@email.com | dueno123 | Dueño de Mascota |

### Pantallas de Autenticación
- `LoginScreen`: Pantalla de inicio de sesión con validaciones
- `RegisterScreen`: Formulario de registro de usuarios
- `ForgotPasswordScreen`: Recuperación de contraseña

---

## 📊 Portal del Dueño (Nuevo)

Los usuarios con rol "Dueño" tienen acceso a un portal personalizado:

- **Mis Mascotas**: Lista de mascotas registradas
- **Consultas**: Historial de consultas realizadas
- **Citas**: Próximas citas programadas (integrado con el sistema de citas)

---

## 📅 Sistema de Gestión de Citas (Nuevo)

Sistema completo para programar y gestionar citas veterinarias:

### Funcionalidades
- **Programar citas**: Selección de dueño, mascota, motivo, fecha y hora
- **Estados de citas**: Pendiente, Confirmada, En Progreso, Completada, Cancelada
- **Gestión de citas**: Confirmar, cancelar y eliminar citas
- **Visualización**: Lista de citas con filtrado por estado
- **Integración con Portal del Dueño**: Las citas aparecen en el portal del dueño

### Componentes
- `Cita.kt`: Modelo de datos con validaciones
- `CitaRepository.kt`: Interface del repositorio
- `CitaRepositoryImpl.kt`: Implementación del repositorio en memoria
- `CitaViewModel.kt`: ViewModel para gestión de citas siguiendo MVVM
- `CitaRegistrationScreen.kt`: Pantalla de registro y gestión de citas

### Flujo de Uso
1. Desde el menú principal, seleccionar "Programar Cita"
2. Seleccionar el dueño de la mascota
3. Seleccionar la mascota (filtrada por dueño)
4. Elegir el motivo de la cita
5. Seleccionar fecha y hora
6. Agregar notas opcionales
7. Guardar la cita

### Estados de Citas
| Estado | Emoji | Descripción |
|--------|-------|-------------|
| Pendiente | 🕐 | Cita programada sin confirmar |
| Confirmada | ✅ | Cita confirmada |
| En Progreso | 🔄 | Cita en curso |
| Completada | ✔️ | Cita finalizada |
| Cancelada | ❌ | Cita cancelada |

---

## 📜 Historial de Actividades (Nuevo)

Sistema de registro de actividades para auditoría:

- Registro de mascotas, dueños y consultas
- Ediciones y eliminaciones
- Citas agendadas
- Recordatorios enviados
- Filtrado por tipo de actividad

---

## 🛡️ Manejo de Errores (Mejorado)

Se ha implementado un sistema robusto de manejo de errores:

- **ErrorHandler**: Clasificación y mensajes amigables
- **Tipos de error**: Network, Validation, Authentication, NotFound, Server
- **Mensajes contextuales**: Feedback claro para el usuario
- **Try/catch robusto**: En todas las operaciones críticas

---

## 🏗️ Arquitectura MVVM (Semana 7)

El proyecto ha sido completamente reestructurado siguiendo el patrón **Model-View-ViewModel**:

- **Model**: Clases de datos (`Mascota`, `Dueno`, `Consulta`) y Repositorios para gestión de datos
- **ViewModel**: Lógica de presentación separada de la UI (`MainViewModel`, `RegistroMascotaViewModel`, etc.)
- **View**: Composables simples que solo presentan información (`HomeScreen`, `PetRegistrationScreen`, `LoginScreen`, etc.)

### 📚 Documentación Detallada
Ver [ARQUITECTURA_MVVM.md](./ARQUITECTURA_MVVM.md) para información completa sobre:
- Estructura del proyecto
- Principios SOLID aplicados
- Flujo de datos
- Beneficios de la arquitectura

---

## 🆕 Semana 7: Conceptos Android Avanzados

### Paso 1: Integración de Conceptos Android

#### 📱 Activities
- **MainActivity**: Activity principal con navegación por Compose
- **ConsultasActivity**: Activity para gestión de consultas con Intent explícito
- **SettingsActivity**: Activity de configuración con Intent explícito
- Navegación entre Activities usando `Intent` explícitos

#### ⚙️ Services
- **ReminderService**: Servicio en segundo plano para recordatorios de consultas
- **ReminderScheduler**: Programador de recordatorios usando AlarmManager
- Notificaciones push para seguimiento de consultas
- Funciona incluso cuando la app está en segundo plano

#### 📤 Content Provider
- **VeterinariaContentProvider**: Expone datos de mascotas y consultas
- URIs disponibles:
  - `content://com.example.veterinaria_v2.provider/mascotas`
  - `content://com.example.veterinaria_v2.provider/consultas`
- Permisos definidos: `READ_DATA` y `WRITE_DATA`

#### 📡 Broadcast Receivers
- **ConnectivityReceiver**: Detecta cambios en la conexión WiFi
- **BootReceiver**: Reprograma recordatorios al reiniciar el dispositivo
- **ReminderBroadcastReceiver**: Maneja alarmas de recordatorios

### Paso 4: Pruebas Unitarias e Integración

#### 🧪 Pruebas Unitarias (`app/src/test/`)
Ubicación: `app/src/test/java/com/example/veterinaria_v2/`

| Archivo | Descripción | # Tests |
|---------|-------------|---------|
| `model/MascotaTest.kt` | Validaciones del modelo Mascota | 10 |
| `model/DuenoTest.kt` | Validaciones del modelo Dueño | 8 |
| `model/ConsultaTest.kt` | Validaciones del modelo Consulta | 12 |
| `util/StringExtensionsTest.kt` | Funciones de utilidad para Strings | 10 |
| `util/DateExtensionsTest.kt` | Funciones de formato de fecha | 4 |

**Ejecutar pruebas unitarias:**
```bash
# Ejecutar todas las pruebas unitarias
./gradlew test

# Ejecutar con información detallada
./gradlew test --info

# Ejecutar solo pruebas de debug
./gradlew testDebugUnitTest
```

#### 📱 Pruebas de Integración (`app/src/androidTest/`)
Ubicación: `app/src/androidTest/java/com/example/veterinaria_v2/`

| Archivo | Descripción | # Tests |
|---------|-------------|---------|
| `ApplicationIntegrationTest.kt` | Contexto de aplicación | 4 |
| `UIComponentsIntegrationTest.kt` | Recursos y componentes UI | 7 |
| `ContentProviderIntegrationTest.kt` | Content Provider URIs | 7 |
| `IntentsIntegrationTest.kt` | Intents explícitos e implícitos | 9 |
| `RepositoryIntegrationTest.kt` | Modelos de datos | 8 |

**Ejecutar pruebas de integración:**
```bash
# Ejecutar todas las pruebas instrumentadas (requiere emulador/dispositivo)
./gradlew connectedAndroidTest

# Con información detallada
./gradlew connectedAndroidTest --info
```

**Ver reportes de pruebas:**
| Tipo de Prueba | Ubicación del Reporte |
|----------------|----------------------|
| Unitarias Debug | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Unitarias Release | `app/build/reports/tests/testReleaseUnitTest/index.html` |
| Instrumentadas | `app/build/reports/androidTests/connected/debug/index.html` |

#### ✅ Cobertura de Pruebas
- **Modelos**: Validaciones, IDs únicos, fechas automáticas
- **Utilidades**: Extensiones de String, formato de fechas
- **UI**: Elementos visibles, botones clickeables
- **Intents**: Explícitos, implícitos, deep links
- **Content Provider**: URIs correctas, esquemas válidos
- **Repositorios**: CRUD operations, singletons

### Paso 2: Diseño UI con Jetpack Compose y Material Theme 3

#### 🏠 Pantalla Principal (HomeScreen)
- Logo de la veterinaria con diseño circular
- Título de bienvenida con tipografía Material 3
- Descripción de la aplicación
- Botones de acción con colores M3 (primary, secondary, tertiary)
- Card con consejo del día
- Menú dropdown con navegación

#### 📝 Formularios de Registro
- **OutlinedTextField** con validación en tiempo real
- Mensajes de error/éxito con colores M3
- Botones con forma redondeada (RoundedCornerShape)
- Campos: nombre, raza/dirección/motivo, etc.

#### 📋 Pantallas de Listado
- **LazyColumn** para listas dinámicas
- Cards con información detallada
- Botones de acción: Compartir, Editar, Eliminar
- Iconos con colores temáticos

### Paso 3: Configuración de Intents

#### 🔗 Explicit Intents
```kotlin
// Navegación a ConsultasActivity
context.startActivity(ConsultasActivity.newIntent(context))

// Navegación a SettingsActivity
context.startActivity(SettingsActivity.newIntent(context))
```

#### 📨 Implicit Intents
```kotlin
// Compartir datos de consulta
val sendIntent = Intent().apply {
    action = Intent.ACTION_SEND
    putExtra(Intent.EXTRA_TEXT, shareText)
    type = "text/plain"
}
context.startActivity(Intent.createChooser(sendIntent, "Compartir via"))
```

#### 🔍 Intent Filters (AndroidManifest.xml)
- Deep Link: `veterinaria://app`
- Web Link: `https://veterinaria.example.com/consultas`
- Recibir texto compartido: `android.intent.action.SEND`

---

## 📋 Requisitos Implementados

### Semana 6: Animaciones y UI Interactiva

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

### Semana 7: Arquitectura MVVM y Principios SOLID/KISS

1) **Análisis y Preparación de la Estructura**
   - Se identificaron las responsabilidades de cada módulo y clase
   - Se definieron las entidades del patrón MVVM separadas en carpetas específicas
   - Se estableció la estructura de carpetas Model, Repository, ViewModel y Screens

2) **Implementación del Modelo (Model)**
   - Clases de datos `Mascota`, `Dueno` y `Consulta` con lógica de negocio mínima
   - Repositorios implementados como interfaces (DIP - Dependency Inversion Principle)
   - Implementaciones concretas de repositorios con almacenamiento en memoria
   - Aplicación del principio SRP: cada clase tiene una única responsabilidad

3) **Implementación del ViewModel**
   - `MainViewModel`: Gestiona el estado de la pantalla principal
   - `RegistroMascotaViewModel`: Maneja la lógica de registro de mascotas
   - `RegistroDuenoViewModel`: Maneja la lógica de registro de dueños
   - `RegistroConsultaViewModel`: Maneja la lógica de registro de consultas
   - Uso de StateFlow para estados reactivos
   - Validaciones y mensajes de error centralizados

4) **Reestructuración de las Vistas (View)**
   - Vistas simples siguiendo el principio KISS
   - Sin lógica de negocio en los Composables
   - Observación de estados mediante `collectAsState()`
   - Delegación de eventos al ViewModel
   - Mejora: Listas de elementos registrados en cada pantalla

5) **Aplicación de SOLID y KISS**
   - **Single Responsibility**: Cada clase con una responsabilidad específica
   - **Open/Closed**: Repositorios extensibles mediante interfaces
   - **Liskov Substitution**: Implementaciones intercambiables
   - **Interface Segregation**: Interfaces específicas por tipo de dato
   - **Dependency Inversion**: ViewModels dependen de abstracciones
   - **KISS**: Código simple, claro y directo

6) **Pruebas y Validación**
   - Verificación de sincronización entre Model-ViewModel-View
   - Pruebas de validación de formularios
   - Pruebas de persistencia de datos en memoria
   - Verificación de flujo reactivo con StateFlow
   - Mensajes de éxito/error funcionando correctamente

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
│   │   ├── MainActivity.kt           # Activity principal
│   │   ├── ConsultasActivity.kt       # Activity de consultas (Explicit Intent)
│   │   ├── SettingsActivity.kt        # Activity de configuración
│   │   ├── VeterinariaApplication.kt  # Application class
│   │   ├── model/                     # 📊 MODEL
│   │   │   ├── Mascota.kt
│   │   │   ├── Dueno.kt
│   │   │   └── Consulta.kt
│   │   ├── repository/                # 🗄️ REPOSITORY
│   │   │   ├── MascotaRepository.kt
│   │   │   ├── DuenoRepository.kt
│   │   │   ├── ConsultaRepository.kt
│   │   │   └── impl/
│   │   │       ├── MascotaRepositoryImpl.kt
│   │   │       ├── DuenoRepositoryImpl.kt
│   │   │       └── ConsultaRepositoryImpl.kt
│   │   ├── viewmodel/                 # 🎮 VIEWMODEL
│   │   │   ├── MainViewModel.kt
│   │   │   ├── RegistroMascotaViewModel.kt
│   │   │   ├── RegistroDuenoViewModel.kt
│   │   │   └── RegistroConsultaViewModel.kt
│   │   ├── screens/                   # 📱 VIEW
│   │   │   ├── HomeScreen.kt
│   │   │   ├── PetRegistrationScreen.kt
│   │   │   ├── OwnerRegistrationScreen.kt
│   │   │   └── ConsultationRegistrationScreen.kt
│   │   ├── service/                   # ⚙️ SERVICES
│   │   │   ├── ReminderService.kt
│   │   │   ├── ReminderScheduler.kt
│   │   │   └── ReminderBroadcastReceiver.kt
│   │   ├── receiver/                  # 📡 BROADCAST RECEIVERS
│   │   │   ├── ConnectivityReceiver.kt
│   │   │   └── BootReceiver.kt
│   │   ├── provider/                  # 📤 CONTENT PROVIDER
│   │   │   └── VeterinariaContentProvider.kt
│   │   ├── navigation/
│   │   │   └── AppNavigation.kt
│   │   └── ui/theme/
│   │       ├── Color.kt
│   │       ├── Theme.kt
│   │       └── Type.kt
│   ├── res/
│   │   ├── drawable/ (íconos)
│   │   └── values/ (strings, themes)
│   └── AndroidManifest.xml
├── app/src/test/                      # 🧪 PRUEBAS UNITARIAS
│   └── java/com/example/veterinaria_v2/
│       ├── model/
│       │   ├── MascotaTest.kt
│       │   ├── DuenoTest.kt
│       │   └── ConsultaTest.kt
│       └── util/
│           ├── StringExtensionsTest.kt
│           └── DateExtensionsTest.kt
├── app/src/androidTest/               # 📱 PRUEBAS INTEGRACIÓN
│   └── java/com/example/veterinaria_v2/
│       ├── ApplicationIntegrationTest.kt
│       ├── UIComponentsIntegrationTest.kt
│       ├── ContentProviderIntegrationTest.kt
│       ├── IntentsIntegrationTest.kt
│       └── RepositoryIntegrationTest.kt
├── build.gradle.kts
├── settings.gradle.kts
├── instalar.ps1
├── ARQUITECTURA_MVVM.md
└── README.md
```

### Dependencias Clave
```kotlin
implementation(platform("androidx.compose:compose-bom:2023.08.00"))
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.animation:animation")
implementation("androidx.navigation:navigation-compose:2.7.6")

// MVVM - ViewModel y LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")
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

## 🔄 Subir al Repositorio GitHub

### Método 1: Script Automatizado (Recomendado)
```powershell
cd "D:\Proyecto Duoc\veterinaria_v2"
.\subir_github.ps1
```

El script te guiará interactivamente para:
- ✅ Verificar instalación de Git
- ✅ Agregar archivos modificados
- ✅ Crear commit con mensaje personalizado
- ✅ Configurar repositorio remoto
- ✅ Subir cambios (normal o forzado)
- ✅ Abrir el repositorio en el navegador

### Método 2: Comandos Manuales

#### Primera vez
```powershell
cd "D:\Proyecto Duoc\veterinaria_v2"
git init
git add .
git commit -m "Implementación de arquitectura MVVM con SOLID y KISS - Semana 7"
git branch -M main
git remote add origin https://github.com/luciano1633/veterinaria_v2.git
git push -u origin main --force
```

#### Actualizaciones posteriores
```powershell
cd "D:\Proyecto Duoc\veterinaria_v2"
git add .
git commit -m "Descripción de los cambios"
git push origin main
```

## 📦 Crear Entrega Comprimida

```powershell
cd "D:\Proyecto Duoc\"
Compress-Archive -Path "veterinaria_v2" -DestinationPath "veterinaria_v2_entrega.zip" -Force
```

## 🎓 Información del Proyecto

- **Asignatura:** Desarrollo de Aplicaciones Móviles
- **Semana:** 7 - Arquitectura MVVM
- **Última actualización:** 14 diciembre 2025
- **Estado de pruebas:** ✅ 79 tests (44 unitarios + 35 integración) - 100% exitosos

---

## 📄 Licencia

Proyecto académico - DUOC UC © 2025
