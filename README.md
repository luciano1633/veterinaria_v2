# Veterinaria v2 - Aplicación Android

Aplicación Android con Jetpack Compose que implementa el patrón arquitectónico **MVVM**, siguiendo principios **SOLID** y **KISS**, con animaciones, menú interactivo e indicadores de progreso para un sistema de gestión veterinaria.

---

## 🏗️ Arquitectura MVVM (Semana 7)

El proyecto ha sido completamente reestructurado siguiendo el patrón **Model-View-ViewModel**:

- **Model**: Clases de datos (`Mascota`, `Dueno`, `Consulta`) y Repositorios para gestión de datos
- **ViewModel**: Lógica de presentación separada de la UI (`MainViewModel`, `RegistroMascotaViewModel`, etc.)
- **View**: Composables simples que solo presentan información (`HomeScreen`, `PetRegistrationScreen`, etc.)

### 📚 Documentación Detallada
Ver [ARQUITECTURA_MVVM.md](./ARQUITECTURA_MVVM.md) para información completa sobre:
- Estructura del proyecto
- Principios SOLID aplicados
- Flujo de datos
- Beneficios de la arquitectura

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
│   │   ├── MainActivity.kt
│   │   ├── model/                    # 📊 MODEL
│   │   │   ├── Mascota.kt
│   │   │   ├── Dueno.kt
│   │   │   └── Consulta.kt
│   │   ├── repository/               # 🗄️ REPOSITORY
│   │   │   ├── MascotaRepository.kt
│   │   │   ├── DuenoRepository.kt
│   │   │   ├── ConsultaRepository.kt
│   │   │   └── impl/
│   │   │       ├── MascotaRepositoryImpl.kt
│   │   │       ├── DuenoRepositoryImpl.kt
│   │   │       └── ConsultaRepositoryImpl.kt
│   │   ├── viewmodel/                # 🎮 VIEWMODEL
│   │   │   ├── MainViewModel.kt
│   │   │   ├── RegistroMascotaViewModel.kt
│   │   │   ├── RegistroDuenoViewModel.kt
│   │   │   └── RegistroConsultaViewModel.kt
│   │   ├── screens/                  # 📱 VIEW
│   │   │   ├── HomeScreen.kt
│   │   │   ├── PetRegistrationScreen.kt
│   │   │   ├── OwnerRegistrationScreen.kt
│   │   │   └── ConsultationRegistrationScreen.kt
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
- **Fecha:** 07 diciembre 2025

---

## 📄 Licencia

Proyecto académico - DUOC UC © 2025
