# Native Auth

Aplicación Android nativa de autenticación, desarrollada con Kotlin, Jetpack
Compose y Material 3. Usa una arquitectura modular por capas, Hilt para inyección
de dependencias y Retrofit para la comunicación con la API.

## Funcionalidad actual

- Login con usuario o correo y contraseña mediante `POST /api/auth/login`.
- Validaciones básicas, estados de carga y mensajes de error localizados.
- Almacenamiento del resultado de login en DataStore, cifrado con AES-GCM y una
  clave protegida por Android Keystore.
- Navegación a una pantalla Home mínima tras guardar correctamente el resultado.

El token permanece guardado al cerrar la app, pero un nuevo inicio muestra Login.
La restauración de sesión, renovación de tokens y peticiones autenticadas quedan
para futuras funcionalidades.

## Ejecutar en desarrollo

Requiere Android SDK y un dispositivo Android 8.0 (API 26) o superior. El proyecto
configura el daemon de Gradle con Java 25. Configura el SDK mediante `ANDROID_HOME`
o `local.properties` y ejecuta los comandos desde la raíz del repositorio.

Para probar en un teléfono conectado por USB, inicia la API en el puerto 5186 de
la computadora, habilita la depuración USB y configura la redirección:

```sh
adb reverse tcp:5186 tcp:5186
./gradlew --gradle-user-home .gradle-home :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug utiliza `http://localhost:5186/api/`, con HTTP permitido únicamente hacia
`localhost`. Si hay varios dispositivos, selecciona el autorizado con `adb -s`.
Release conserva una URL HTTPS de marcador; no hay un backend productivo configurado.

## Estructura

- `app/`: entrada de la aplicación, Home y navegación.
- `feature/auth/`: dominio, datos y presentación del login.
- `core/`: utilidades, red, tema y soporte de pruebas.
- `build-logic/`: configuración compartida de construcción.
- `docs/`: requisitos funcionales de las features.

Consulta los [requisitos del login](docs/feature-login.md) y la
[guía del kit TSOFT](.agents/README.md).
