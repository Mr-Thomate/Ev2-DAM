# 🌿 Punto Verde · ESFOCAR

![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-REST%20API-48B983?style=for-the-badge)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Java-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Render%20Cloud-2496ED?style=for-the-badge&logo=docker&logoColor=white)

> **Aplicación móvil nativa para Android y servicio API REST** orientados al apoyo académico, consulta documental y preparación mediante ensayos interactivos para estudiantes de la Escuela de Formación de Carabineros (**ESFOCAR**).

---

## 📋 1. Contexto y Problemática

En los procesos de formación y preparación académica vinculados a **ESFOCAR**, los postulantes y estudiantes necesitan acceder de manera ágil, ordenada y confiable a material de estudio normativo y herramientas de autoevaluación constante. Habitualmente, esta información se encuentra dispersa en documentos estáticos o plataformas poco optimizadas para el uso cotidiano en dispositivos móviles, dificultando el repaso continuo.

**Punto Verde · ESFOCAR** resuelve esta necesidad centralizando en una única aplicación móvil:
* El acceso y gestión del perfil del estudiante con persistencia local.
* La consulta estructurada de material documental institucional.
* Un módulo de ensayos tipo trivia conectado en tiempo real a un servidor en la nube.
* Una interfaz accesible con identidad visual institucional (paleta verde corporativa) y soporte persistente para **Modo Claro y Modo Oscuro**.

---

## 👥 2. Equipo de Desarrollo y Distribución de Roles

El proyecto fue desarrollado de forma colaborativa aplicando control de versiones con **Git y GitHub**, trabajando mediante ramas independientes por funcionalidad antes de integrar los avances validados hacia la rama estable `main`.

* **Institución:** Duoc UC — Ingeniería en Informática
* **Asignatura:** Desarrollo de Aplicaciones Móviles
* **Docente:** `[Nombre del Profesor]`
* **Servicio Cloud (Backend):** `https://triviaesfocar.onrender.com/`

| Integrante | Rol Principal | Responsabilidades Técnicas Implementadas |
| :--- | :--- | :--- |
| **`[Nombre Compañero]`** | Arquitectura Base y Persistencia Local | • Configuración inicial del proyecto Android, dependencias Gradle y estructura base **MVVM**.<br>• Implementación de base de datos local con **Room (SQLite)**: entidad `@Entity` (`Usuario`), interfaz `@Dao` (`UsuarioDao`), `AppDatabase` y `DocumentoRepository`.<br>• Desarrollo de las pantallas iniciales (`BienvenidaScreen`, `LoginScreen`, `DocumentosScreen`) y flujo base de navegación. |
| **Ignacio Fuentes** | UI Reactiva, Módulo Trivia y Backend Cloud | • Diseño de `PerfilScreen` con Material Design 3 (`Scaffold`, `Card`, `Row`, `Column`, `Arrangement.spacedBy`).<br>• Personalización de tema institucional en `Theme.kt` (`dynamicColor = false`) y persistencia de modo oscuro con `SharedPreferences` (`.apply()`).<br>• Implementación de **State Hoisting** entre `MainActivity`, `AppNavegacion` y pantallas hijas.<br>• Desarrollo de `TriviaScreen` y `TriviaViewModel` con manejo de corrutinas (`viewModelScope`) y tolerancia a fallos (`try / catch / finally`).<br>• Integración de red con **Retrofit** (`RetrofitClient`, `TriviaApiService`) y desarrollo del backend en **Java Spring Boot** (`TriviaController`, `TriviaService`, `PreguntaTrivia`) desplegado con **Docker** en **Render**. |

---

## 🏗️ 3. Arquitectura del Sistema y Patrones de Diseño

El sistema implementa una **arquitectura Cliente-Servidor** desacoplada donde la aplicación móvil Android se comunica mediante peticiones **HTTPS** en formato **JSON** con una API REST construida en **Spring Boot**.

Dentro de la aplicación móvil se aplica el patrón **MVVM (Model-View-ViewModel)** junto con flujo unidireccional de datos (*Unidirectional Data Flow*):

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                         CLIENTE ANDROID (KOTLIN)                        │
│                                                                         │
│  ┌─────────────────────┐    Eventos (Lambdas)    ┌───────────────────┐  │
│  │   CAPA VIEW (UI)    │ ──────────────────────► │  CAPA VIEWMODEL   │  │
│  │  Jetpack Compose    │                         │  SesionViewModel  │  │
│  │  Perfil / Trivia    │ ◄────────────────────── │  TriviaViewModel  │  │
│  └─────────────────────┘   Estado (mutableState) └─────────┬─────────┘  │
│                                                            │            │
│                         ┌──────────────────────────────────┴──────┐     │
│                         ▼                                         ▼     │
│            ┌─────────────────────────┐              ┌────────────────┐  │
│            │   PERSISTENCIA LOCAL    │              │   CAPA RED     │  │
│            │  Room (SQLite) & Prefs  │              │   Retrofit +   │  │
│            │  UsuarioDao / Repo      │              │   Gson         │  │
│            └─────────────────────────┘              └───────┬────────┘  │
└─────────────────────────────────────────────────────────────┼───────────┘
                                                              │ HTTPS/JSON
                                                              ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                    BACKEND CLOUD (SPRING BOOT · RENDER)                 │
│                                                                         │
│   TriviaController (@RestController) ──► TriviaService ──► Model DTO    │
│   Endpoint: GET /api/trivias                                            │
└─────────────────────────────────────────────────────────────────────────┘
```

### Decisiones Técnicas Clave
1. **Elevación de Estado (*State Hoisting*):** Las pantallas en `ui/screens/` son funciones `@Composable` desacopladas que no acceden directamente a bases de datos ni a internet. Los datos descienden desde `MainActivity` y `AppNavegacion` hacia las vistas, y los eventos suben mediante funciones *lambda* (`onGuardar`, `onTrivia`, `onCambiarModoOscuro`).
2. **Reactividad y Ciclo de Vida:** El estado de interfaz se gestiona con `mutableStateOf` dentro de clases que heredan de `ViewModel()`. Esto garantiza que Compose recomponga únicamente los elementos modificados y que los datos sobrevivan a rotaciones de pantalla sin recargas innecesarias.
3. **Ejecución Asíncrona Segura:** Todas las operaciones de lectura/escritura en Room y llamadas HTTP en Retrofit se ejecutan en segundo plano mediante corrutinas dentro de `viewModelScope.launch`, manteniendo fluido el hilo principal de interfaz.
4. **Identidad Visual Controlada:** En `Theme.kt` se desactivó `dynamicColor = false` para evitar que dispositivos con Android 12+ sobrescriban la paleta institucional verde de ESFOCAR con los colores del fondo de pantalla del usuario.

---

## 📂 4. Estructura Modular del Proyecto

```text
PuntoVerdeESFOCAR/
├── android-app/
│   ├── AndroidManifest.xml              # Declaración de permisos (android.permission.INTERNET)
│   └── java/com/esfocar/puntoverde/
│       ├── MainActivity.kt              # Punto de entrada, enableEdgeToEdge y SharedPreferences
│       ├── ui/
│       │   ├── AppNavegacion.kt         # Coordinador de rutas y puente de State Hoisting
│       │   ├── theme/
│       │   │   └── Theme.kt             # Paleta institucional verde (LightColorScheme / DarkColorScheme)
│       │   └── screens/
│       │       ├── BienvenidaScreen.kt  # Pantalla inicial de bienvenida
│       │       ├── LoginScreen.kt       # Autenticación de estudiante
│       │       ├── PerfilScreen.kt      # Gestión de perfil y Switch persistente de modo oscuro
│       │       ├── DocumentosScreen.kt  # Listado de material académico
│       │       └── TriviaScreen.kt      # Interfaz interactiva de ensayos y retroalimentación
│       ├── viewmodel/
│       │   ├── SesionViewModel.kt       # Estado de sesión activa y actualización en Room
│       │   └── TriviaViewModel.kt       # Consumo de preguntas y manejo de errores (try/catch/finally)
│       ├── data/
│       │   ├── AppDatabase.kt           # Base de datos SQLite centralizada con Room
│       │   ├── Usuario.kt               # Entidad @Entity mapeada a tabla local
│       │   ├── UsuarioDao.kt            # Consultas SQL verificadas en compilación (@Query, @Update)
│       │   └── DocumentoRepository.kt   # Repositorio de acceso a datos documentales
│       ├── network/
│       │   ├── RetrofitClient.kt        # Instancia Singleton (object + by lazy) apuntando a Render
│       │   ├── TriviaApiService.kt      # Interfaz de contrato REST (@GET("api/trivias"))
│       │   └── PreguntaTrivia.kt        # Modelo DTO deserializado con Gson
│       └── util/                        # Funciones auxiliares de formateo y validación
│
└── backend-springboot/
    ├── Dockerfile                       # Imagen de contenedor para despliegue en Render
    └── src/main/java/com/esfocar/trivia/
        ├── controller/
        │   └── TriviaController.java    # Controlador REST que expone GET /api/trivias
        ├── service/
        │   └── TriviaService.java       # Lógica de negocio y provisión del banco de preguntas
        └── model/
            └── PreguntaTrivia.java      # Entidad de dominio con anotaciones Lombok (@Data)
```

---

## 🌐 5. Contrato de API REST e Infraestructura Cloud

El backend está desarrollado en **Java con Spring Boot**, empaquetado mediante **Docker** y desplegado en **Render**.

* **Endpoint principal:** `GET https://triviaesfocar.onrender.com/api/trivias`
* **Formato de respuesta (`200 OK` - JSON):**

```json
[
  {
    "id": 1,
    "enunciado": "¿Cuál es la misión constitucional principal de Carabineros de Chile?",
    "opciones": [
      "Garantizar el orden y la seguridad pública interior",
      "Administrar los tribunales de justicia",
      "Fiscalizar exclusivamente el comercio exterior"
    ],
    "respuestaCorrecta": 0
  }
]
```

> **Nota de disponibilidad (Plan Gratuito Render):** El servicio web en la nube puede encontrarse en estado suspendido (*Suspended*) tras periodos de inactividad para optimizar recursos. En caso de ausencia de respuesta del servidor o falta de conectividad en el dispositivo móvil, `TriviaViewModel` captura la excepción mediante un bloque `try / catch / finally`, evitando cierres inesperados de la aplicación y mostrando un mensaje informativo controlado al usuario.

---

## 🚀 6. Instalación y Ejecución Local

### Requisitos Previos
* **Android Studio** Ladybug o superior con JDK 17 configurado.
* Dispositivo físico Android (API 26+) con depuración USB habilitada o emulador Android.
* Conexión a internet para consumir el servicio de trivias desde Render.

### Pasos para ejecutar el cliente Android
1. Clonar este repositorio:
   ```bash
   git clone https://github.com/[tu-usuario]/[nombre-del-repo].git
   ```
2. Abrir la carpeta del proyecto móvil en **Android Studio** y esperar la sincronización de dependencias de **Gradle**.
3. Verificar que `RetrofitClient.kt` apunte a la URL activa de producción (`https://triviaesfocar.onrender.com/`).
4. Seleccionar el dispositivo destino y presionar **Run (`Shift + F10`)**.

---

## ✅ 7. Pruebas Funcionales Validadas

* [x] **Persistencia de tema visual:** Activación de modo oscuro desde `PerfilScreen`, cierre completo de la app y conservación del estado al reiniciar mediante `SharedPreferences`.
* [x] **Persistencia de perfil en SQLite:** Edición y actualización de datos de usuario reflejados inmediatamente en interfaz y almacenados vía `UsuarioDao` en Room.
* [x] **Integridad ante rotación de pantalla:** Conservación del estado de sesión y preguntas cargadas frente a cambios de orientación gracias a `ViewModel`.
* [x] **Tolerancia a fallos de red:** Manejo controlado de excepciones cuando el servidor se encuentra suspendido o el dispositivo no cuenta con acceso a internet.