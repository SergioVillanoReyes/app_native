# Feature: global, responsive, multi-brand design system

Estado: flujo completado; alcance, diseño, desarrollo, documentación y QA
aprobados por el IA Maker el 2026-12-02, con limitaciones QA documentadas.
API26–30 pospuesta, tabletas físicas no verificadas y QA-P01 conservado como
observación de rendimiento. Los apartados originales conservan el contexto
funcional de entrada; no reemplazan el registro de aprobaciones.
Nombre para el kit: `feature-liquid-glass-design`.
Fecha: 2026-12-01.

## Objective

Definir un sistema de diseño global y escalable para Native Auth, con estética
Liquid Glass, comportamiento responsive e identidad configurable desde core.
Debe servir a las pantallas actuales y futuras features, evitando diseños
independientes y colores o logotipos fijados en cada pantalla.

Esta revisión reemplaza el planteamiento inicial centrado en Login. El alcance
sigue siendo visual: no añade funciones de autenticación. Este documento no
aprueba un diseño técnico ni autoriza todavía cambios en producción.

## Confirmed requirements

- Usar inglés en nombres de archivos, carpetas y títulos del proyecto. El cuerpo
  explicativo puede permanecer en español.

- Sistema visual compartido, global y escalable.
- Estética Liquid Glass inspirada en la referencia proporcionada.
- Sistema responsive que adapte la composición al espacio disponible.
- Carpeta `identity` dentro de `core` para centralizar la identidad.
- Soporte para varias marcas, cada una con logotipo y colores propios.
- Cambio de logo y colores mediante variables o configuración central de core,
  sin editar las pantallas consumidoras.
- Incluir TSOFT y una segunda marca de ejemplo.
- Conservar el comportamiento funcional existente.
- Integrar el sistema global tanto en Login como en Home.
- La entrega incluye implementación en Jetpack Compose tras aprobar el diseño.
- Liquid Glass tendrá protagonismo visual, manteniendo legibilidad.
- Arrancar con TSOFT seleccionada mediante una variable global de configuración
  en `core/identity/`; cambiar esa variable permite usar otra identidad.
- Los colores serán roles semánticos definidos por marca en core, como `primary`,
  `secondary` y color de texto; no se refieren a colores del fondo del dispositivo.
- Crear un layout o envolvente base reutilizable con header y título de pantalla.
- Mover Home desde `app` a `feature/home/`, como feature hermana de `auth`.
- Home y futuras pantallas podrán consumir el layout base. Login no tiene que
  usarlo: tendrá composición propia respetando identidad, tokens y componentes.

## Multi-brand identity

La ubicación funcional requerida es `core/identity/`. El diseño técnico definirá
si corresponde a un módulo Gradle y su integración con `core:ui`, sin duplicar
responsabilidades ni introducir dependencias entre features.

Cada identidad agrupará identificador, nombre visual, logotipo y paleta. La UI
consumirá roles semánticos compartidos para acciones, fondos, superficies, texto,
bordes y estados. Cambiar la identidad debe propagarse al tema, componentes y
pantallas integradas. Añadir una marca no debe requerir copiar pantallas.

Marcas de la primera entrega:

- **TSOFT:** reutilizar su logotipo oficial y gama cromática, documentando la
  procedencia y distinguiendo colores verificados de tonos derivados.
- **Aurora Demo:** segunda marca ficticia propuesta, con un logotipo sencillo
  propio y paleta diferenciada. Su nombre es provisional. Se elige una identidad
  de demostración en lugar de reutilizar la de Google u otra empresa.

No hay recursos gráficos definitivos generados. La selección de marca tendrá
un único punto de configuración global en core, con TSOFT como valor inicial.
Cambiar ese valor permite seleccionar la segunda marca sin editar pantallas.
No se exige cambiar de marca con la aplicación abierta ni añadir estado reactivo
para ello; la selección se resolverá al iniciar el tema. No se solicita pantalla
de selección, configuración remota, persistencia ni variantes de aplicación.

Los roles como `primary`, `secondary` y color de texto se obtienen de la marca
activa. Los nombres Kotlin concretos se definirán al planificar. No se usará la
paleta del fondo de pantalla del dispositivo para sustituir la identidad elegida.

## Responsive system

- Adaptar la composición al ancho y alto disponibles en teléfonos, tabletas,
  orientaciones vertical/horizontal y ventanas redimensionadas.
- Definir reglas compartidas de tamaños de ventana, márgenes, espaciado, anchos
  máximos y reorganización; sus valores se acordarán en el diseño técnico.
- Evitar formularios excesivamente anchos y adaptaciones que solo reduzcan
  proporcionalmente todos los elementos.
- Considerar teclado, insets, scroll y texto ampliado para mantener accesibles
  campos, mensajes y acciones.
- Hacer reutilizables las reglas en futuras features, sin crear pantallas extra
  únicamente para demostrar tamaños de dispositivo.

## Visual system and Liquid Glass

- Centralizar tokens de tipografía, espaciado, radios, elevación y superficies,
  además de los colores y logotipos de cada identidad.
- Definir componentes compartidos y sus estados pertinentes: normal, foco,
  deshabilitado, carga y error. El conjunto concreto se establecerá al planificar.
- Aplicar transparencias, profundidad y reflejos con jerarquía consistente,
  manteniendo legibilidad y reconocimiento de acciones.
- Contemplar modos claro y oscuro para ambas identidades.
- Definir una alternativa de mayor opacidad y una solución compatible desde
  minSdk 26 si el efecto elegido no está disponible o perjudica la legibilidad.
- Sustituir la selección actual de colores del dispositivo por los roles
  semánticos de la identidad activa en `core/identity/`.

El efecto será protagonista. La técnica de desenfoque y las dependencias se
decidirán al diseñar; no se exigen librerías concretas.

## Integration and current state

El Explorador identificó un formulario Login con carga, validaciones y errores,
así como navegación a Home. El contexto de AGENTS.md que describe una pantalla
estática está desactualizado en ese punto. La inspección no demuestra que las
pruebas hayan pasado.

La primera integración incluye Login y Home. Home se trasladará desde `app`
a `feature/home/`, al mismo nivel que `feature/auth/`. `app` conservará la
composición y coordinación de navegación; la organización interna de Home y sus
dependencias se definirán en el diseño técnico, sin imponer capas vacías.

Se creará un layout base compartido con al menos header y título configurable
por pantalla. Home lo consumirá, y las futuras pantallas podrán utilizarlo
sin duplicar la estructura, la identidad ni las reglas responsive. La ubicación
exacta del componente se definirá en el diseño técnico.

Login tendrá composición propia; no está obligado a consumir el layout ni su
header. Sí respetará la marca activa, los tokens y componentes globales.

Se conservarán validaciones, contratos, callbacks de negocio, almacenamiento y
comportamiento de navegación al trasladar Home; no se añaden destinos ni acciones.

## Expected design deliverables

- Organización de `core/identity/`, responsabilidades y selección de marca.
- Definición de ambas identidades, recursos del logo y tokens semánticos.
- Reglas responsive y composiciones en ventanas compactas, medianas y amplias.
- Especificación de componentes, estados, Liquid Glass y sus alternativas.
- Propuesta para Login y Home en ambas marcas y modos claro/oscuro.
- Contrato del layout compartido: header, título por pantalla y contenido.
- Plan para trasladar Home a `feature/home/` y conectar su navegación desde `app`.
- Plan de implementación en Compose y verificación Android.

## Out of scope

- Cambios en backend, autenticación, tokens, almacenamiento o sesiones.
- Nuevas operaciones, pantallas o destinos funcionales por motivos decorativos.
- Cambios de application ID, paquetes o nombre de la aplicación instalada.
- Rediseño del icono de launcher o splash sin confirmación adicional.
- Selector de marcas para el usuario, descarga de temas o gestión remota.
- Actualizaciones de versiones o librerías sin diseño aprobado.

## Open questions for the next exploration

No quedan decisiones funcionales abiertas de la ronda anterior. El Explorador
debe contrastar estas respuestas y devolver el alcance para aprobación explícita.
Las decisiones de módulos, contrato Kotlin y técnica gráfica corresponden al
Planificador y al diseño aprobado.

## Acceptance criteria

- Cambiar la identidad en el punto central cambia logo y colores en las pantallas
  integradas sin editar su código ni duplicar componentes.
- Home usa el layout base con header y título de pantalla.
- Login conserva composición independiente y consume identidad y tokens globales.
- El inicio usa TSOFT; cambiar la variable central selecciona la segunda marca
  y actualiza sus roles semánticos sin editar pantallas.
- Home reside en `feature/home/`; `app` coordina la navegación sin depender de
  implementaciones internas de esa pantalla ni introducir dependencias entre features.
- El layout permite incorporar otra pantalla sin copiar su estructura compartida.
- Ambas marcas usan el mismo contrato y reglas responsive; documentar cómo añadir
  una tercera marca.
- Los colores específicos se definen en cada identidad; la UI usa roles semánticos
  y conserva estados de error comprensibles en ambas marcas.
- Verificar ventanas compactas, medianas y amplias, paisaje, texto ampliado y teclado.
- Mantener legibilidad en ambas marcas, modos claro/oscuro y alternativa al vidrio.
- Conservar el comportamiento funcional existente.
- Liquid Glass tiene protagonismo sin perjudicar legibilidad ni accesibilidad.
- Verificar la interfaz implementada en Android y distinguir pruebas ejecutadas,
  inspección visual, compilación y pendientes.
- Aprobar alcance y diseño técnico antes de modificar producción.

## References

- [10 UI/UX design trends for 2027 — Bootcamp / Medium](https://medium.com/design-bootcamp/10-ui-ux-design-trends-for-2027-7958bbc434e4):
  inspiración visual; sus predicciones no son requisitos de plataforma.
- [Sitio oficial de TSOFT](https://www.tsoftglobal.com/): referencia de identidad;
  confirmar archivos y colores antes de producir recursos definitivos.

## TSOFT workflow entry

Alcance y diseño técnico aprobados explícitamente. El Desarrollador implementó
el plan y se completaron compilación, comprobaciones JVM, lint y 11 pruebas
instrumentadas en Android16. Los detalles de ejecución, resultados desde caché
y limitaciones visuales se registran en design.md y orchestrator-state.md.

Resultado de desarrollo aprobado y ajuste de loader validado. Pendiente
continuación a Documentador/QA.
Los artefactos se conservan en `tsoft-dev/feature-liquid-glass-design/`.

```text
$orquestador feature-liquid-glass-design
```
