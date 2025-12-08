# Arquitectura MVVM - Veterinaria V2

## Descripción General

Este proyecto ha sido reestructurado siguiendo el patrón arquitectónico **MVVM (Model-View-ViewModel)**, aplicando las buenas prácticas de desarrollo **SOLID** y **KISS**.

---

## Estructura del Proyecto

```
app/src/main/java/com/example/veterinaria_v2/
├── model/                      # Capa Model: Modelos de datos
│   ├── Mascota.kt             # Entidad Mascota
│   ├── Dueno.kt               # Entidad Dueño
│   └── Consulta.kt            # Entidad Consulta
├── repository/                 # Interfaces de Repositorio (SOLID - DIP)
│   ├── MascotaRepository.kt
│   ├── DuenoRepository.kt
│   ├── ConsultaRepository.kt
│   └── impl/                   # Implementaciones concretas
│       ├── MascotaRepositoryImpl.kt
│       ├── DuenoRepositoryImpl.kt
│       └── ConsultaRepositoryImpl.kt
├── viewmodel/                  # Capa ViewModel: Lógica de presentación
│   ├── MainViewModel.kt
│   ├── RegistroMascotaViewModel.kt
│   ├── RegistroDuenoViewModel.kt
│   └── RegistroConsultaViewModel.kt
├── screens/                    # Capa View: Interfaz de usuario
│   ├── HomeScreen.kt
│   ├── PetRegistrationScreen.kt
│   ├── OwnerRegistrationScreen.kt
│   └── ConsultationRegistrationScreen.kt
└── navigation/
    └── AppNavigation.kt
```

---

## Componentes del Patrón MVVM

### 1. Model (Modelo)

**Responsabilidad**: Gestionar los datos y la lógica de negocio.

#### Modelos de Datos:
- **`Mascota`**: Representa los datos de una mascota (id, nombre, raza)
- **`Dueno`**: Representa los datos de un dueño (id, nombre, dirección)
- **`Consulta`**: Representa los datos de una consulta (id, motivo, diagnóstico, fecha)

Cada modelo incluye:
- Validación de datos mediante el método `isValid()`
- Generación automática de ID único
- Marca de tiempo de registro

#### Repositorios:
Los repositorios actúan como intermediarios entre los datos y los ViewModels:

- **`MascotaRepository`** / **`MascotaRepositoryImpl`**: Gestiona el almacenamiento de mascotas
- **`DuenoRepository`** / **`DuenoRepositoryImpl`**: Gestiona el almacenamiento de dueños
- **`ConsultaRepository`** / **`ConsultaRepositoryImpl`**: Gestiona el almacenamiento de consultas

**Características**:
- Uso de `Flow<List<T>>` para observar cambios en tiempo real
- Operaciones CRUD básicas (Create, Read, Delete)
- Manejo de errores con `Result<T>`
- Almacenamiento en memoria usando `MutableStateFlow`

---

### 2. ViewModel

**Responsabilidad**: Manejar la lógica de presentación y comunicación entre Model y View.

#### ViewModels Implementados:

**`MainViewModel`**:
- Gestiona el estado de carga inicial
- Controla la visibilidad del contenido
- Maneja el estado del menú desplegable

**`RegistroMascotaViewModel`**:
- Gestiona el formulario de registro de mascotas
- Valida los datos antes de guardar
- Mantiene la lista de mascotas registradas
- Comunica mensajes de éxito/error a la vista

**`RegistroDuenoViewModel`**:
- Gestiona el formulario de registro de dueños
- Valida los datos antes de guardar
- Mantiene la lista de dueños registrados
- Comunica mensajes de éxito/error a la vista

**`RegistroConsultaViewModel`**:
- Gestiona el formulario de registro de consultas
- Valida los datos antes de guardar
- Mantiene la lista de consultas registradas
- Comunica mensajes de éxito/error a la vista

**Características Comunes**:
- Uso de `StateFlow` para exponer estados observables
- Separación entre estados mutables (privados) e inmutables (públicos)
- Uso de `viewModelScope` para operaciones asíncronas
- No contienen referencias a la vista (Android Context)

---

### 3. View (Vista)

**Responsabilidad**: Presentar la información y capturar eventos del usuario.

#### Pantallas (Composables):

**`HomeScreen`**:
- Pantalla principal de bienvenida
- Menú desplegable de navegación
- Indicador de progreso durante la carga
- Animaciones fade-in/fade-out

**`PetRegistrationScreen`**:
- Formulario de registro de mascotas
- Lista de mascotas registradas
- Mensajes de validación
- Navegación de retorno

**`OwnerRegistrationScreen`**:
- Formulario de registro de dueños
- Lista de dueños registrados
- Mensajes de validación
- Navegación de retorno

**`ConsultationRegistrationScreen`**:
- Formulario de registro de consultas
- Lista de consultas con fecha
- Mensajes de validación
- Navegación de retorno

**Principios Aplicados**:
- **KISS**: Vistas simples sin lógica de negocio
- Solo presentan información y capturan eventos
- Observan estados del ViewModel mediante `collectAsState()`
- Delegan toda la lógica al ViewModel

---

## Principios SOLID Aplicados

### 1. **S**ingle Responsibility Principle (SRP)
- Cada clase tiene una única responsabilidad
- Los modelos solo representan datos
- Los repositorios solo gestionan almacenamiento
- Los ViewModels solo gestionan lógica de presentación
- Las vistas solo presentan información

### 2. **O**pen/Closed Principle (OCP)
- Los repositorios usan interfaces, permitiendo extensión sin modificación
- Fácil agregar nuevas implementaciones de repositorio (ej: Base de datos)

### 3. **L**iskov Substitution Principle (LSP)
- Las implementaciones de repositorios pueden sustituirse sin afectar el funcionamiento
- Los ViewModels dependen de interfaces, no de implementaciones concretas

### 4. **I**nterface Segregation Principle (ISP)
- Interfaces específicas por cada tipo de repositorio
- Cada interface contiene solo los métodos necesarios

### 5. **D**ependency Inversion Principle (DIP)
- Los ViewModels dependen de interfaces (abstracciones)
- No dependen de implementaciones concretas
- Facilita testing y mantenimiento

---

## Principio KISS Aplicado

**Keep It Simple, Stupid**

- Código claro y fácil de entender
- Vistas simples sin lógica compleja
- Funciones pequeñas con responsabilidades específicas
- Validaciones simples y directas
- Uso de estructuras de datos básicas para el almacenamiento

---

## Flujo de Datos

```
Usuario interactúa con View (Screen)
         ↓
View llama método del ViewModel
         ↓
ViewModel procesa la lógica de presentación
         ↓
ViewModel llama al Repository
         ↓
Repository gestiona los datos (Model)
         ↓
Repository emite cambios vía Flow
         ↓
ViewModel observa y actualiza su estado
         ↓
View observa el estado del ViewModel y se actualiza
```

---

## Beneficios de la Arquitectura

### ✅ Modularidad
- Componentes independientes y reutilizables
- Fácil agregar nuevas funcionalidades

### ✅ Mantenibilidad
- Código organizado y fácil de entender
- Cambios localizados en capas específicas

### ✅ Escalabilidad
- Base sólida para crecer la aplicación
- Fácil migrar de almacenamiento en memoria a base de datos

### ✅ Testabilidad
- Cada capa puede probarse independientemente
- ViewModels sin dependencias de Android

### ✅ Separación de Responsabilidades
- Lógica de negocio separada de la UI
- Datos desacoplados de la presentación

---

## Próximas Mejoras Sugeridas

1. **Inyección de Dependencias**: Implementar Hilt o Koin
2. **Base de Datos**: Migrar a Room Database
3. **Testing**: Agregar pruebas unitarias para ViewModels y Repositorios
4. **Estados UI**: Implementar sealed classes para estados (Loading, Success, Error)
5. **Validaciones**: Crear clases validadoras específicas
6. **Use Cases**: Agregar capa de casos de uso para lógica compleja

---

## Tecnologías Utilizadas

- **Kotlin**: Lenguaje de programación
- **Jetpack Compose**: Framework de UI declarativa
- **ViewModel**: Gestión de estados y ciclo de vida
- **Flow & StateFlow**: Programación reactiva
- **Coroutines**: Operaciones asíncronas
- **Material Design 3**: Diseño de UI

---

## Autor

**Proyecto Académico - DUOC UC**
- Asignatura: Desarrollo de Aplicaciones Móviles
- Semana: 7
- Fecha: 07 Diciembre 2025

