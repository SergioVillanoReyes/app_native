# Brand identity

## Selection

Cambiar `BrandConfiguration.activeBrand` entre `BrandId.TSOFT` y `BrandId.AURORA`
y reconstruir la aplicación. La identidad se resuelve al iniciar el tema, sin
selector visible ni almacenamiento de preferencias. Las pantallas usan roles
semánticos mediante MaterialTheme y NativeDesignSystem.

La configuración inicial está en
`src/main/kotlin/com/nativeauth/core/identity/BrandConfiguration.kt`:

```kotlin
object BrandConfiguration {
    val activeBrand: BrandId = BrandId.TSOFT
}
```

Para seleccionar Aurora Demo, reemplazar el valor por `BrandId.AURORA` y
reconstruir. La propiedad es `val`: no es una API para cambiar la marca durante
la ejecución. `BrandRegistry.resolve(id)` devuelve la identidad inmutable que
`NativeAuthTheme` convierte al esquema Material 3. Sus parámetros `identity`,
`dark` y `glassTreatment` permiten variantes explícitas en previews y pruebas.

## Adding a brand

Añadir un valor a BrandId, recursos de nombre/logo y una BrandIdentity inmutable
con ambas paletas. Registrar la identidad en BrandRegistry y seleccionarla en
BrandConfiguration. No copiar pantallas ni modificar componentes consumidores.

Guardar los valores ARGB en la identidad y utilizar los roles de
`MaterialTheme.colorScheme` en la UI (`primary`, `secondary`, `onSurface`, etc.).
Los colores del fondo de pantalla del dispositivo no sustituyen la marca.
La utilidad interna `createPalette` puede reutilizarse desde el propio módulo.
Para una nueva marca, proporcionar un logo completo con proporciones apropiadas
para los límites actuales de BrandLogo. Aurora tiene una presentación específica
de símbolo y nombre; esa variante no es un contrato genérico de logo separado.

## Resources and colors

TSOFT: imagen original proporcionada por el IA Maker, descargada y verificada el
2026-12-02 desde la [fuente oficial](https://www.tsoftglobal.com/wp-content/uploads/2025/08/ogimage.png).
PNG RGB 1200 × 675, con fondo claro y márgenes propios, copiado sin modificación.
SHA-256: e177e98b7964d0387cbfa6652cccdc075853a1aea0b23bdc37c1d7f3f93657c0.

Las paletas de interfaz son tonos derivados aprobados en design.md, no una guía
cromática corporativa oficial. Aurora Demo es una marca ficticia con vector
geométrico propio. Los recursos se empaquetan localmente, sin descarga en ejecución.

Los contenedores secundarios mezclan superficie/acento al 12 % en claro y 25 %
en oscuro. Las variantes de superficie usan mezclas al 2/4/6/8/10 %. Tertiary
reutiliza secondary; todos los roles se resuelven explícitamente por identidad.

## Android resource location

El original se empaqueta en `src/main/res/drawable-nodpi/tsoft_logo.png`, sin
densidad asignada ni reescalado por densidad de recursos Android. La UI conserva
las proporciones con ContentScale.Fit. El traslado desde drawable resuelve
IconLocation de lint sin modificar bytes ni añadir supresiones.
