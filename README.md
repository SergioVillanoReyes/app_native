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

Para probar en un teléfono, conecta el teléfono y la computadora a la misma red.
Inicia la API escuchando en la interfaz de red de la computadora (por ejemplo,
`0.0.0.0:5186`) y permite conexiones entrantes al puerto en el firewall.
Añade a `local.properties` la URL con la IP LAN de tu computadora:

```properties
nativeAuth.debugBaseUrl=http://<IP-LAN>:5186/api/
```

Sustituye `<IP-LAN>` por la IP real. `local.properties` está excluido de Git.
Reconstruye e instala la aplicación después de cambiar la URL:

```sh
./gradlew --gradle-user-home .gradle-home :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug permite HTTP únicamente hacia el host configurado. La URL también se puede pasar
con `-PnativeAuth.debugBaseUrl=http://<IP-LAN>:5186/api/`, con prioridad sobre
`local.properties`. Sin configuración se usa `http://10.0.2.2:5186/api/` para
el emulador Android. No se requiere `adb reverse` para la conexión por IP LAN.
Si hay varios dispositivos, selecciona el autorizado con `adb -s`.
Release conserva una URL HTTPS de marcador; no hay un backend productivo configurado.

## Estructura

- `app/`: entrada de la aplicación y coordinación de navegación.
- `feature/auth/`: dominio, datos y presentación del login.
- `feature/home/`: Home y su entrada pública, con el layout visual compartido.
- `core/`: utilidades, red, identidad multimarca, sistema visual y soporte de pruebas.
- `core/identity/`: marcas, logotipos, paletas y selección global.
- `core/ui/`: tema, tokens, componentes, reglas responsive y layout base.
- `build-logic/`: configuración compartida de construcción.
- `docs/`: requisitos funcionales de las features.

Consulta los [requisitos del login](docs/feature-login.md) y la
[guía del kit TSOFT](.agents/README.md).
La selección y el alta de marcas se describen en la
[guía de identidad](core/identity/README.md).
