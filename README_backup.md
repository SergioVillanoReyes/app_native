# Native Posts

Proyecto Android nativo de ejemplo con Kotlin, Jetpack Compose, MVVM, Clean Architecture, Hilt y Retrofit. Muestra publicaciones de [JSONPlaceholder](https://jsonplaceholder.typicode.com/) y permite abrir su detalle. El servicio es público y los datos son de demostración.

## Requisitos

- JDK 17 o superior (verificado con JDK 21).
- Android SDK Platform 36 y Build Tools 36.0.0.
- Android 8.0 / API 26 o superior para ejecutar la aplicación.
- Acceso a Google Maven, Maven Central y los servidores oficiales de Gradle durante la primera compilación.

Abre la raíz en Android Studio. Configura `sdk.dir` en un archivo local `local.properties` o exporta `ANDROID_HOME`; no subas rutas locales al repositorio.

```sh
./gradlew :app:assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Módulos y dependencias

```text
app ──> feature:posts:presentation ──> feature:posts:domain ──> core:common
  └──> feature:posts:data ──────────> feature:posts:domain
                  └───────────────> core:network ───────────> core:common
presentation ──> core:ui ──> core:common
pruebas ──> core:testing
```

- `app`: aplicación Hilt, actividad y navegación entre funcionalidades.
- `core:common`: resultados, errores y contrato de dispatchers. Kotlin/JVM puro.
- `core:network`: cliente HTTP, Retrofit, serialización y traducción de excepciones de transporte.
- `core:ui`: tema Compose, mensajes localizados y componentes de carga/error.
- `core:testing`: regla para sustituir `Dispatchers.Main` y dependencias de pruebas.
- `feature:posts:domain`: modelo, contrato del repositorio y casos de uso. Kotlin/JVM puro.
- `feature:posts:data`: API, DTO, mappers, repositorio concreto y enlaces Hilt.
- `feature:posts:presentation`: estados inmutables, ViewModels, pantallas y destinos tipados.
- `build-logic`: convenciones de Android, Compose y Kotlin/JVM. SDK y compatibilidad Java se configuran aquí.

Las flechas representan dependencias de compilación. Presentación conoce los contratos de dominio; la aplicación incluye la implementación de datos para que Hilt construya el grafo. Las funcionalidades no dependen entre sí. Las versiones se fijan en `gradle/libs.versions.toml`. La configuración usa Gradle 9.3.1, AGP 9.0.1 y Kotlin 2.2.10; Hilt utiliza KSP. Los módulos JVM también aplican lint independiente sin incorporar dependencias Android a su código. Lint trata los avisos de nuevas versiones como información; los demás avisos se consideran errores. Las actualizaciones de dependencias requieren verificar la compatibilidad del conjunto. El icono adaptativo conserva el calificador `v26`, necesario para el procesamiento de recursos con esta configuración de AGP; `app/lint.xml` excluye únicamente el aviso de calificador redundante de esa carpeta.

## Flujo de datos

`Screen → ViewModel → caso de uso → contrato de repositorio → implementación → Retrofit`.

El repositorio convierte DTO en modelos del dominio y devuelve `AppResult`. Las excepciones HTTP, de conectividad, de timeout y de serialización se convierten en `AppError` mediante una frontera compartida. Los fallos conservan su causa para diagnóstico; los mensajes visibles se obtienen de recursos Android en presentación. `CancellationException` se propaga y nunca se transforma en un error de pantalla.

Cada ViewModel expone un `StateFlow` de solo lectura. Las rutas recogen el estado con `collectAsStateWithLifecycle`; las pantallas reciben estado y callbacks y pueden probarse sin Hilt. Un reintento cancela la solicitud anterior para evitar resultados obsoletos. Los destinos de Navigation Compose son serializables y el detalle recibe solo el ID, recuperado mediante `SavedStateHandle.toRoute`.

## Inyección y HTTP

AGP 9 proporciona Kotlin integrado para Android; no se aplica `org.jetbrains.kotlin.android`. El compilador Compose y Kotlin Serialization usan la misma versión Kotlin que el proyecto. Hilt genera código con KSP.

Los casos de uso se construyen en el componente de ViewModel. El repositorio, Retrofit, JSON y OkHttp viven en el componente singleton. Las implementaciones de datos son `internal` y se inyectan por constructor.

La URL está definida mediante `BuildConfig.BASE_URL` en `core/network/build.gradle.kts`; puede sobrescribirse por tipo de compilación al integrar un backend real. El cliente tiene límites de conexión, lectura y duración total. No registra cuerpos HTTP ni incorpora credenciales. La aplicación permite únicamente tráfico HTTPS.

## Pruebas y verificación

```sh
# Compilación de la aplicación
./gradlew :app:assembleDebug

# Pruebas unitarias, sin emulador y sin depender del backend público
./gradlew :core:network:testDebugUnitTest :feature:posts:domain:test \
  :feature:posts:data:testDebugUnitTest :feature:posts:presentation:testDebugUnitTest

# Análisis estático y compilación de las pruebas Compose
./gradlew lintDebug :core:common:lint :core:testing:lint :feature:posts:domain:lint \
  :app:assembleDebugAndroidTest :feature:posts:presentation:assembleDebugAndroidTest

# Pruebas de interfaz: requieren dispositivo o emulador en ejecución
./gradlew :app:connectedDebugAndroidTest :feature:posts:presentation:connectedDebugAndroidTest
```

Las pruebas del repositorio usan MockWebServer y respuestas controladas. Las de dominio y ViewModels usan repositorios falsos y tiempo virtual. Cubren éxito, vacío, HTTP, serialización, timeout, validación del ID, reintento y cancelación. Las pruebas Compose comprueban selección de publicaciones, mensajes, reintentos y detalle. Las pruebas de integración de la aplicación sustituyen el repositorio con Hilt y verifican el grafo real, el ID del detalle, el regreso al listado y la restauración tras recrear la actividad.

Los informes unitarios quedan en `build/reports/tests/` de cada módulo. Los informes de lint quedan en `build/reports/` de cada módulo.

### Verificación realizada

| Comprobación | Resultado |
| --- | --- |
| `:app:assembleDebug` | Correcto; APK generado |
| Pruebas unitarias | 28 aprobadas, 0 fallos, 0 omitidas |
| Lint Android y JVM | Sin errores ni advertencias; 22 avisos informativos de nuevas versiones |
| APK de pruebas de aplicación y presentación | Ambos compilados correctamente |
| Respuesta HTTP real de `/posts/1` | Correcta y compatible con el DTO |
| Ejecución de pruebas instrumentadas | Pendiente: no hay dispositivo o emulador conectado |

La verificación se ejecutó con JDK 21 y `--gradle-user-home .gradle-home` para mantener la caché de Gradle dentro del proyecto. Esa carpeta está excluida del control de versiones. Los comandos anteriores también funcionan con la caché predeterminada de Gradle.

## Añadir una funcionalidad

1. Crea `feature/<nombre>/domain`, `data` y `presentation` y decláralos en `settings.gradle.kts`.
2. Aplica las convenciones existentes; usa Kotlin/JVM para dominio y Android Library para datos/presentación.
3. Define modelos y contratos en dominio, adaptadores y enlaces Hilt en datos, y estado y pantallas en presentación.
4. Expón una función que registre los destinos y conecte callbacks en `app`.
5. Incluye el módulo de datos en `app` y añade pruebas de comportamiento.

Extrae código a `core` cuando tenga uso compartido real. Mantén los DTO y los tipos del transporte fuera del dominio. Evita clases base, interfaces y capas adicionales sin una responsabilidad concreta.
