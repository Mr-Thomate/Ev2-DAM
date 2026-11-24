# 📱 App de Repaso, Autoevaluación y Análisis de Casos Aplicados (MVP - Caso 004D)

Aplicación móvil nativa desarrollada en **Kotlin** con **Jetpack Compose** y **Material Design 3**, diseñada bajo una arquitectura **MVVM** con enfoque **Offline-First**. El proyecto responde al desafío académico de fortalecer el estudio, repaso de normativas, resolución de trivias y análisis de situaciones aplicadas para estudiantes en formación (ESFOCAR), garantizando operatividad continua incluso en zonas sin conectividad.

> **Nota de Alcance y Seguridad:** Este proyecto corresponde a un **MVP académico** alineado con los parámetros de la Evaluación Final Transversal (DSY1105). Opera exclusivamente con datos ficticios y sintéticos, sin conexión a sistemas o bases de datos reales de la institución.

---

## 👥 Equipo de Desarrollo y Distribución de Responsabilidades

| Integrante     | Rol Principal y Responsabilidades Técnicas |
|:---------------| :--- |
| **Ignacio**    | • **Contexto y Alineación EFT:** Modelado del dominio académico (Caso 004D) y reglas de negocio.<br>• **Interfaz y Navegación:** Diseño en Jetpack Compose con Material 3 (`BienvenidaScreen`, `LoginScreen`, `DocumentosScreen`, `PerfilScreen`) y rutas en `AppNavegacion.kt`.<br>• **Gestión de Estado y Validaciones:** Implementación de `ViewModels`, validaciones de formularios y utilidades (`Formato.kt`).<br>• **Integración API Externa:** Consumo de servicios REST externos mediante Retrofit.<br>• **Documentación Técnica:** Arquitectura, especificaciones funcionales y manual de despliegue. |
| **Tomas Mery** | • **Persistencia Local (Offline-First):** Configuración de Room/SQLite (`AppDatabase`, DAOs, entidades y `DatosDePrueba.kt`).<br>• **Microservicios Propios:** Conexión mediante Retrofit con el backend desarrollado en Spring Boot.<br>• **Seguridad y Recursos Nativos:** Gestión de archivos locales (`FileProvider`, `assets/ejemplos/`) y cifrado de credenciales (`SeguridadClave.kt`).<br>• **Calidad y Entrega:** Pruebas unitarias (`JUnit`) y generación del APK firmado en modo `release`. |

---

## 🏗️ Arquitectura del Software (MVVM + Offline-First)

La aplicación implementa el patrón **Model-View-ViewModel (MVVM)** desacoplando la interfaz declarativa de la lógica de negocio y las fuentes de datos:

```text
┌───────────────────────────────────────────────────────────┐
│                 CAPA DE PRESENTACIÓN (UI)                 │
│  Jetpack Compose + Material 3 + Navigation (AppNavegacion)│
└─────────────────────────────┬─────────────────────────────┘
                              │ Observa StateFlow / Estado
                              ▼
┌───────────────────────────────────────────────────────────┐
│                  CAPA DE LÓGICA (ViewModel)               │
│   BienvenidaViewModel │ DocumentosViewModel │ SesionVM    │
└─────────────────────────────┬─────────────────────────────┘
                              │ Invoca casos de uso / datos
                              ▼
┌───────────────────────────────────────────────────────────┐
│               CAPA DE DATOS (Repositories)                │
│         DocumentoRepository   │   UsuarioRepository       │
└──────────────┬─────────────────────────────┬──────────────┘
               │ (Local / Offline)           │ (Remoto / Online)
               ▼                             ▼
┌──────────────────────────────┐ ┌──────────────────────────┐
│    Persistencia Local        │ │   Servicios REST         │
│ • Room DB (AppDatabase)      │ │ • Microservicios Spring  │
│ • DAOs (Usuario / Documento) │ │   Boot (Retrofit)        │
│ • Assets locales (PDF/DOCX)  │ │ • API Externa (Retrofit) │
└──────────────────────────────┘ └──────────────────────────┘