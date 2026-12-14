# 🌿 Punto Verde · ESFOCAR

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-2.11.0-48B983?style=for-the-badge)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0%20·%20Java%2017-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon%20Cloud-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Render%20Cloud-2496ED?style=for-the-badge&logo=docker&logoColor=white)

> **Aplicación móvil nativa para Android (Kotlin + Jetpack Compose) y API REST (Java Spring Boot)** orientadas al apoyo académico, gestión privada de documentos de estudio, consulta enciclopédica y ensayos tipo trivia con soporte *offline-first* para estudiantes de la Escuela de Formación de Carabineros (**ESFOCAR**).

---

## 1. Contexto y Problemática

Durante los procesos de formación y preparación académica vinculados a **ESFOCAR**, los estudiantes necesitan acceder de forma ágil, ordenada y segura a sus apuntes, normativas institucionales y herramientas de autoevaluación, incluso cuando no cuentan con conexión estable a internet.

**Punto Verde · ESFOCAR** resuelve esta necesidad integrando en una sola solución Cliente-Servidor:
* **Gestión de cuentas y perfil:** Registro, inicio de sesión con hash criptográfico local (`PBKDF2-HMAC-SHA256`) y sincronización/recuperación de cuenta en la nube.
* **Biblioteca documental privada:** Carga, almacenamiento aislado por usuario (hasta 300 MB por archivo) y apertura segura de documentos (`PDF`, `TXT`, `DOC`, `DOCX`, `PPTX`) mediante `FileProvider`.
* **Ensayos interactivos (Trivia):** Banco de preguntas institucionales conectado a la API REST en la nube, con caché local y cola de sincronización automática de puntajes cuando vuelve la conexión.
* **Consulta rápida en Wikipedia:** Búsqueda de conceptos y definiciones desde la API REST de Wikipedia en español, con historial reciente y caché local sin conexión.
* **Identidad visual accesible:** Paleta institucional verde con soporte persistente para **Modo Claro y Modo Oscuro**.

---

## 2. Equipo de Desarrollo y Distribución de Roles

El proyecto fue desarrollado de forma colaborativa utilizando control de versiones con **Git y GitHub**, integrando funcionalidades mediante ramas independientes hacia `main`.

* **Institución:** Duoc UC — Ingeniería en Informática
* **Asignatura:** Desarrollo de Aplicaciones Móviles
* **Docente:** `Fabian carvacho`
* **Backend en Producción:** `https://triviaesfocar.onrender.com/`

| Integrante | Rol Principal | Responsabilidades Implementadas |
| :--- | :--- | :--- |
| **`Thomas Mery`** | Desarrollo Android, Wikipedia, Backend/Neon y Documentación Inicial | • Desarrollo de gran parte de la aplicación Android: arquitectura base **MVVM**, persistencia local con **Room (SQLite)** (`AppDatabase`, `Usuario`, `Documento`, DAOs y aislamiento por `usuarioId`), almacenamiento privado con `FileProvider` y pantallas base (`BienvenidaScreen`, `LoginScreen`, `DocumentosScreen`).<br>• Integración completa del módulo de consulta enciclopédica con **Wikipedia** (`WikipediaActivity`, `WikipediaViewModel`, `WikipediaApiService`).<br>• Desarrollo en el **backend** Spring Boot y configuración de persistencia en la nube con **PostgreSQL en Neon**.<br>• Elaboración de la **documentación inicial** del proyecto. |
| **Ignacio Fuentes** | Desarrollo Android, Módulo Trivia, Backend/Render, QA y Documentación Final | • Desarrollo de gran parte de la aplicación Android: interfaz reactiva en Material Design 3 (`PerfilScreen`), paleta institucional en `Theme.kt` (`dynamicColor = false`), persistencia de modo oscuro con `SharedPreferences`, **State Hoisting** en `MainActivity` / `AppNavegacion` y `SplashScreen`.<br>• Implementación del módulo completo de **Trivia** en Android (`TriviaScreen`, `TriviaViewModel`, `TriviaRepository`, `TriviaApiService`) con soporte *offline-first* y sincronización automática.<br>• Desarrollo en el **backend** Spring Boot (lógica y endpoints de trivias) y despliegue del contenedor **Docker** en **Render**.<br>• Ejecución de **pruebas QA** (validación funcional, offline, persistencia y tolerancia a fallos) y redacción de la **documentación final**. |

---

## 3. Arquitectura del Sistema y Decisiones Técnicas

El sistema implementa una **arquitectura Cliente-Servidor** desacoplada donde el cliente Android se comunica por **HTTPS/JSON** con su propia API REST en **Render** (conectada a **PostgreSQL en Neon**) y con la API pública de **Wikipedia**. Dentro de la app móvil se aplica el patrón **MVVM (Model-View-ViewModel)** con flujo unidireccional de datos (*Unidirectional Data Flow*).

```text
┌───────────────────────────────────────────────────────────────────────────────┐
│                           CLIENTE ANDROID (KOTLIN)                            │
│                                                                               │
│  ┌─────────────────────────┐  Eventos (Lambdas)  ┌─────────────────────────┐  │
│  │     CAPA UI (COMPOSE)   │ ──────────────────► │     CAPA VIEWMODEL      │  │
│  │  Login / Perfil / Docs  │                     │ Sesion / Documentos     │  │
│  │  Trivia / Wikipedia     │ ◄────────────────── │ Trivia / Wiki / Red     │  │
│  └─────────────────────────┘  StateFlow / State  └────────────┬────────────┘  │
│                                                               │               │
│                 ┌─────────────────────────────────────────────┴───────┐       │
│                 ▼                                                     ▼       │
│  ┌──────────────────────────────┐                    ┌─────────────────────┐  │
│  │      PERSISTENCIA LOCAL      │                    │      CAPA RED       │  │
│  │ • Room SQLite (esfocar_db)   │                    │ • RetrofitClient    │  │
│  │ • SharedPreferences (Caché)  │                    │ • UsuarioNube       │  │
│  │ • filesDir + FileProvider    │                    │ • WikipediaClient   │  │
│  └──────────────────────────────┘                    └──────────┬──────────┘  │
└─────────────────────────────────────────────────────────────────┼─────────────┘
                                                                  │
                         ┌────────────────────────────────────────┴────────┐
                         │ HTTPS / JSON                                    │ HTTPS / JSON
                         ▼                                                 ▼
┌─────────────────────────────────────────────────┐   ┌─────────────────────────┐
│     BACKEND CLOUD (SPRING BOOT · RENDER)        │   │   API EXTERNA WIKIMEDIA │
│                                                 │   │                         │
│  TriviaController · UsuarioController           │   │ es.wikipedia.org/       │
│  DocumentoController ──► Services ──► Neon DB   │   │ api/rest_v1/page/summary│
└─────────────────────────────────────────────────┘   └─────────────────────────┘
```

### Decisiones Técnicas Clave
1. **Elevación de Estado (*State Hoisting*):** `MainActivity` y `AppNavegacion` centralizan el estado global de sesión, tema oscuro y conectividad, descendiendo datos hacia las vistas `@Composable` y recibiendo eventos mediante funciones *lambda*.
2. **Estrategia *Offline-First* y Monitor de Red:** `ConexionMonitor` observa la conectividad con `ConnectivityManager.NetworkCallback`. Sin internet, los documentos siguen accesibles en `filesDir`, las trivias se cargan desde `SharedPreferences` (`trivia_offline`) y los puntajes se encolan localmente para sincronizarse al recuperar conexión (`TriviaRepository.sincronizar()`).
3. **Seguridad y Principio de Mínimo Privilegio:** La aplicación utiliza el selector nativo `ActivityResultContracts.OpenDocument()` sin pedir permisos invasivos de almacenamiento, y comparte archivos hacia visores externos mediante permisos temporales con `FileProvider`. Las contraseñas se cifran localmente con `PBKDF2WithHmacSHA256` (600.000 iteraciones) y en el servidor con `BCryptPasswordEncoder`.
4. **Identidad Visual Controlada:** En `Theme.kt` se desactiva `dynamicColor = false` para mantener la paleta verde institucional (`#1B4D3E` en modo claro y `#7CD4B2` en modo oscuro) en dispositivos con Android 12+.

---

## 4. Estructura Modular del Proyecto

```text
├── Ev2-DAM-main/                                      # Cliente Móvil Android (Kotlin)
│   └── app/src/
│       ├── main/
│       │   ├── AndroidManifest.xml                    # Permisos de red, Activities y FileProvider
│       │   ├── assets/ejemplos/                       # 4 PDFs y 1 DOCX institucionales de muestra
│       │   └── java/com/fabiancg/ejemplosfuncionesnativas/
│       │       ├── MainActivity.kt                    # Punto de entrada, Splash, tema y barra de red
│       │       ├── data/                              # Room (AppDatabase, DAOs), Repositorios, Retrofit y Monitor de red
│       │       ├── ui/
│       │       │   ├── components/                    # AvisoConexionBarra.kt
│       │       │   ├── navigation/                    # AppNavegacion.kt
│       │       │   ├── screens/                       # Splash, Bienvenida, Login, Perfil, Documentos, Trivia, WikipediaActivity
│       │       │   └── theme/                         # Color.kt, Theme.kt, Type.kt
│       │       ├── util/                              # Formato.kt y SeguridadClave.kt
│       │       └── viewmodel/                         # Bienvenida, Conexion, Documentos, Sesion, Trivia, Wikipedia
│       ├── test/                                      # Pruebas unitarias JUnit
│       └── androidTest/                               # Pruebas instrumentadas (Room y Trivia Offline)
│
└── triviaEsfocar-main/trivia-api/                     # Backend REST API (Java 17 + Spring Boot 4.2.0)
    ├── Dockerfile                                     # Build multi-etapa Maven + Temurin 17 Alpine
    ├── pom.xml                                        # Dependencias WebMVC, JPA, PostgreSQL, Security, Lombok
    └── src/
        ├── main/
        │   ├── java/cl/esfocar/trivia_api/
        │   │   ├── TriviaApiApplication.java          # Clase principal Spring Boot
        │   │   ├── config/                            # DataLoader y UsuarioDataLoader
        │   │   ├── controller/                        # TriviaController, UsuarioController, DocumentoController
        │   │   ├── model/                             # PreguntaTrivia, ResultadoTrivia, Usuario, TipoUsuario, Documento
        │   │   ├── repository/                        # Repositorios Spring Data JPA y DocumentoResumen
        │   │   └── service/                           # TriviaService y UsuarioService
        │   └── resources/application.properties       # Configuración de servidor y conexión a Neon
        └── test/                                      # Pruebas de integración con base H2 en memoria
```

---

## 5. Contratos de API REST e Integraciones Externas

### A. Backend Propio (`https://triviaesfocar.onrender.com`)

| Módulo | Método y Ruta | Descripción | Autenticación |
| :--- | :--- | :--- | :--- |
| **Trivias** | `GET /api/trivias` | Obtiene el listado completo de preguntas institucionales. | Pública |
| **Trivias** | `POST /api/trivias` | Agrega una nueva pregunta al banco de datos. | Header `X-API-KEY` |
| **Resultados** | `POST /api/resultados` | Registra el puntaje de un ensayo evitando duplicados con `idLocal`. | Pública |
| **Usuarios** | `POST /api/usuarios` | Registra un nuevo usuario con rol `ESTUDIANTE`. | Pública |
| **Usuarios** | `POST /api/usuarios/login` | Valida credenciales y retorna un `token` de sesión. | Pública |
| **Usuarios** | `GET / PUT /api/usuarios/yo` | Consulta o edita nombre y código del usuario autenticado. | Header `X-TOKEN` |
| **Documentos** | `GET / POST /api/documentos` | Lista metadatos (`DocumentoResumen`) o sube archivos (máx. 10 MB). | Header `X-TOKEN` |
| **Documentos** | `GET /api/documentos/{id}` | Descarga el archivo binario del usuario autenticado. | Header `X-TOKEN` |

### B. Integración Externa con Wikipedia
* **Base URL:** `https://es.wikipedia.org/api/rest_v1/`
* **Endpoint:** `GET page/summary/{termino}` (con header `User-Agent: PuntoVerdeESFOCAR/1.0`) para obtener título, descripción breve y extracto del artículo, guardando las respuestas en caché local (`wiki_cache`) para su lectura sin conexión.

> **Nota sobre disponibilidad en Render:** En el plan gratuito de Render, el servicio web puede suspenderse tras periodos de inactividad. Ante tiempos de reactivación o ausencia de conexión, la app opera con normalidad gracias a su persistencia local en `Room` y `SharedPreferences`.

---

## 6. Instalación y Ejecución Local

### Cliente Android (`Ev2-DAM-main`)
1. **Requisitos:** Android Studio con JDK 17+, Android SDK 36/37 y dispositivo o emulador con **Android 13 (API 33) o superior**.
2. Clonar el repositorio:
   ```bash
   git clone [https://github.com/Mr-Thomate/Ev2-DAM.git](https://github.com/Mr-Thomate/Ev2-DAM.git)
   ```
3. Abrir la carpeta en **Android Studio**, esperar la sincronización de **Gradle** y ejecutar (`Run`).
4. *(Opcional)* Para apuntar a un backend local en lugar de Render, cambiar `API_URL` en `RetrofitClient.kt` a `"http://10.0.2.2:8080/"`.

### Backend API (`triviaEsfocar-main/trivia-api`)
1. **Requisitos:** Java 17, Maven 3.9+ y base de datos **PostgreSQL** (Neon o local).
2. Configurar las variables de entorno `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` (y opcionalmente `CLAVE_ADMIN` y `CLAVE_PRUEBA`).
3. Ejecutar con `./mvnw spring-boot:run` o construir la imagen con `docker build -t trivia-api .`.

---

## 7. Pruebas QA y Validación

* **Pruebas Unitarias (`app/src/test`):** Validación de formateo de tamaños y fechas (`FormatoTest`, `FormatoLimitesTest`), cifrado/verificación `PBKDF2-HMAC-SHA256` (`SeguridadClaveTest`), modelos de trivia (`TriviaModelosTest`) y reglas de registro/login (`UsuarioRepositoryTest`).
* **Pruebas Instrumentadas (`app/src/androidTest`):** Comprobación en `Room` en memoria del aislamiento de documentos por usuario (`AislamientoDocumentosTest`) y funcionamiento de trivias/resultados sin internet (`TriviaOfflineTest`).
* **Validación QA Funcional:** Verificación de persistencia de tema oscuro tras reinicio, integridad ante rotación de pantalla, apertura segura de archivos con `FileProvider`, consultas a Wikipedia en caché y tolerancia a fallos de red frente a la suspensión del servidor en Render.
* **Pruebas de Integración Backend (`trivia-api/src/test`):** Validación en base `H2` de la carga inicial de preguntas (`TriviaApiApplicationTests`) y autenticación por roles (`UsuariosTests`).

