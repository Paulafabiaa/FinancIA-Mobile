# FinancIA Mobile 💰

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org/)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-orange.svg)](https://firebase.google.com/)

Aplicación móvil de gestión de finanzas personales desarrollada en Android con Kotlin, Jetpack Compose y Firebase.

## 📱 Características

- ✅ **Autenticación de Usuarios**: Registro y login con Firebase Authentication
- 💾 **Persistencia de Sesión**: Mantiene al usuario autenticado entre sesiones
- 🏠 **Dashboard Personalizado**: Panel principal con información financiera del usuario
- 📊 **Seguimiento de Transacciones**: Registro de ingresos y gastos
- 🎯 **Metas de Ahorro**: Configura y rastrea objetivos financieros mensuales
- 🔄 **Sincronización en la Nube**: Datos respaldados en Firebase Firestore
- 💿 **Base de Datos Local**: SQLite con Room para operaciones offline
- 🔐 **Seguridad**: Implementación de Android Security Crypto

## 🛠️ Tecnologías

### Core
- **Lenguaje**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Arquitectura**: MVVM + Clean Architecture
- **Inyección de Dependencias**: Hilt
- **Navegación**: Navigation Compose

### Backend & Persistencia
- **Cloud**: Firebase (Authentication + Firestore)
- **Local**: Room Database (SQLite)
- **API**: Retrofit + OkHttp

### Otras Librerías
- **Asincronía**: Kotlin Coroutines + Flow
- **Seguridad**: AndroidX Security Crypto
- **JSON**: Gson

## 📋 Requisitos Previos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 35
- Dispositivo/Emulador con Android 8.0 (API 26) o superior

## 🚀 Instalación

### 1. Clonar el Repositorio

```bash
git clone https://github.com/barvaro0411/FinancIA-Mobile.git
cd FinancIA-Mobile
```

### 2. Configurar Firebase

1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com/)
2. Registra tu aplicación Android con el package name: `com.financia.mobile`
3. Habilita **Firebase Authentication** (Email/Password)
4. Crea una base de datos en **Firestore**
5. Descarga el archivo `google-services.json`
6. Coloca `google-services.json` en la carpeta `app/`

> ⚠️ **Importante**: El archivo `google-services.json` está en el `.gitignore` por seguridad. No lo subas a GitHub.

### 3. Compilar y Ejecutar

```bash
# Opción 1: Desde Android Studio
# - Abre el proyecto
# - Espera a que Gradle sincronice
# - Presiona Run (Shift + F10)

# Opción 2: Desde línea de comandos
./gradlew assembleDebug
./gradlew installDebug
```

## 📱 Uso

1. **Registro**: Crea una cuenta nueva con email y contraseña
2. **Login**: Inicia sesión con tus credenciales
3. **Dashboard**: Accede a tu panel de finanzas personalizado
4. **Agregar Transacciones**: Registra ingresos y gastos
5. **Configurar Metas**: Define objetivos de ahorro mensuales

## 🏗️ Estructura del Proyecto

```
app/src/main/java/com/financia/mobile/
├── config/          # Configuraciones generales
├── data/
│   ├── api/         # Servicios REST
│   ├── local/       # Room Database (DAO, Entities)
│   ├── model/       # Modelos de datos
│   ├── preferences/ # SharedPreferences
│   └── repository/  # Repositorios (Firebase, Local)
├── di/              # Módulos de Hilt
├── ui/
│   ├── navigation/  # Configuración de navegación
│   ├── screens/     # Pantallas (Login, Register, Dashboard)
│   └── theme/       # Tema de la app
└── util/            # Utilidades y extensiones
```

## 🔐 Seguridad

- Las credenciales de Firebase **NO** deben estar en el repositorio
- Usa variables de entorno o archivos locales para configuraciones sensibles
- El archivo `.gitignore` incluye:
  - `google-services.json`
  - `*.keystore`
  - Archivos de configuración local

## 🧪 Testing

```bash
# Tests unitarios
./gradlew test

# Tests instrumentados
./gradlew connectedAndroidTest
```

## 📦 Build para Producción

```bash
# Generar APK firmado
./gradlew assembleRelease

# Generar Android App Bundle (AAB)
./gradlew bundleRelease
```

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:

1. Haz fork del proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto es de código privado. Todos los derechos reservados.

## 👤 Autor

**barvaro0411**
- GitHub: [@barvaro0411](https://github.com/barvaro0411)

## 📞 Soporte

Si encuentras algún problema o tienes sugerencias, por favor abre un [issue](https://github.com/barvaro0411/FinancIA-Mobile/issues).

---

⭐ Si este proyecto te fue útil, considera darle una estrella!
