# Feature: login

Estado: requisitos confirmados por el usuario; listo como entrada al Explorador.
Nombre para el kit: `feature-login`.
Fecha: 2026-11-30.

## Objetivo

Implementar únicamente el inicio de sesión en Native Auth mediante una
petición POST al backend indicado. El diseño visual personalizado se abordará
en una feature posterior. Este documento no aprueba un diseño técnico ni
autoriza a iniciar el desarrollo.

## Requisitos confirmados

- La funcionalidad de esta entrega es exclusivamente login.
- El método de la operación es POST.
- La base de API proporcionada es `http://localhost:5186/api/`.
- La ruta relativa es `auth/login`: `POST /api/auth/login`.
- El body contiene los campos `usernameOrEmail` y `password`.
- El endpoint no requiere `Authorization` ni headers personalizados;
  la petición envía JSON con `Content-Type: application/json`.
- La app se probará en el teléfono Android conectado, autorizado por el usuario
  el 2026-12-01 porque los emuladores no arrancan. La API sigue ejecutándose
  en la computadora de desarrollo.
- Se incluirá un formulario básico Material 3 con validaciones mínimas.
- Tras un login exitoso se navegará a una pantalla Home vacía que solo
  muestre el texto `Home`.
- Al entrar a Home se retirará Login del historial: Atrás no volverá al formulario.
- Se conservará el token de forma persistente en el dispositivo usando DataStore,
  con protección criptográfica del token y clave protegida por Android Keystore.
- El token se utilizará posteriormente para validación de sesiones y peticiones
  autenticadas mediante headers; esas operaciones futuras no forman parte de
  esta entrega de login.
- El diseño visual definitivo queda fuera de esta entrega.

Estructura del body, con valores ilustrativos que no son credenciales de prueba:

```json
{
  "usernameOrEmail": "usuario@example.test",
  "password": "<contraseña ingresada por el usuario>"
}
```

## Contrato de respuestas proporcionado

Los siguientes valores son ficticios. El backend puede incluir campos
auxiliares de ProblemDetails, como `type` o `traceId`, que se omiten aquí.

### 200 OK — Credenciales correctas

```json
{
  "accessToken": "<JWT_FICTICIO>",
  "tokenType": "Bearer",
  "expiresAtUtc": "2026-11-30T18:15:00Z"
}
```

El resultado exitoso permite guardar `accessToken`, `tokenType` y `expiresAtUtc`
en DataStore y, una vez guardados correctamente, navegar a Home.
La respuesta no contiene datos de usuario.
El ejemplo de expiración no debe convertirse en una constante de aplicación.

### 400 Bad Request — Campos inválidos

Ejemplo al enviar ambos campos vacíos:

```json
{
  "title": "One or more validation errors occurred.",
  "status": 400,
  "errors": {
    "UsernameOrEmail": [
      "Username or email is required."
    ],
    "Password": [
      "Password is required."
    ]
  }
}
```

También se devuelve 400 cuando `usernameOrEmail` supera 254 caracteres o
`password` supera 128. Respetar la diferencia entre los nombres de campos
del body y las claves de `errors`.

### 401 Unauthorized — Credenciales incorrectas

```json
{
  "title": "Unauthorized",
  "status": 401,
  "detail": "Invalid username/email or password."
}
```

La respuesta es idéntica para usuario inexistente y contraseña incorrecta.
La interfaz tampoco debe distinguir estos casos.

### 500 Internal Server Error — Error inesperado

```json
{
  "title": "An error occurred while processing your request.",
  "status": 500
}
```

Los mensajes técnicos del backend no se mostrarán directamente al usuario;
la interfaz usará mensajes localizados mediante recursos Android.

## Persistencia local del resultado de login

- Usar DataStore para conservar el resultado de autenticación entre aperturas.
- Proteger el token con cifrado y una clave administrada por Android Keystore;
  DataStore es el almacenamiento, no el mecanismo de cifrado por sí solo.
- Conservar token, tipo y expiración de forma consistente para su uso posterior.
- No persistir la contraseña ni registrar tokens o credenciales en logs.
- La persistencia no equivale a validar una sesión ante el backend. No inventar
  endpoints de validación, refresh ni peticiones autenticadas en esta entrega.
- El POST de login permanece sin `Authorization`. El uso posterior previsto
  para peticiones protegidas es `Authorization: Bearer <accessToken>`.
- En un nuevo inicio de la app se mostrará Login, aunque exista un token guardado.
  La restauración automática de sesión y el manejo de expiración quedan para
  una feature posterior. No navegar a Home automáticamente por el token local.
- Si el POST tiene éxito pero falla la persistencia, permanecer en Login y
  mostrar un mensaje de error localizado. No navegar a Home sin guardar el token.

## Estado actual del proyecto

- `LoginScreen` solo muestra el texto `Login`; no hay formulario ni ViewModel.
- Existen `LoadingContent` y `ErrorContent` en `core:ui`.
- Están disponibles Material 3, infraestructura de red y módulos Auth por capas.
- No existen repositorios de autenticación, usuarios, tokens ni sesiones.
- La URL de red actual es un marcador y el manifiesto bloquea HTTP sin cifrado.

Estas observaciones describen el código actual; no obligan a reutilizar un
componente si no corresponde al comportamiento que se apruebe.

## Formulario y validaciones mínimas

- Formulario funcional con componentes estándar Material 3: usuario o correo,
  contraseña oculta y botón para enviar las credenciales.
- Exigir ambos campos, sin imponer formato de correo a un campo que también
  acepta nombre de usuario ni inventar una política de contraseñas.
- Aplicar los límites del contrato: máximo 254 caracteres en usuario o correo
  y máximo 128 en contraseña. No enviar formularios que incumplan estas reglas.
- No transformar ni recortar la contraseña ingresada.

## Comportamiento propuesto para carga y errores

- Mostrar carga mientras se procesa el envío y evitar envíos duplicados.
- Mostrar mensajes comprensibles ante credenciales rechazadas, falta de
  conexión, timeout o fallo del servidor, según el contrato proporcionado.
- Ante 400, informar de los campos inválidos; ante 401, mostrar un mensaje
  genérico de credenciales incorrectas; ante 500, mostrar un fallo del servicio.
- Mantener al usuario en Login ante errores, incluidos los de persistencia;
  navegar a Home solo tras éxito del POST y del guardado local.
- Permitir un nuevo intento explícito tras un fallo, sin reenvíos automáticos
  de credenciales.

DataStore está elegido para persistencia. Al iniciar nuevamente la app se
mostrará Login; la restauración automática queda fuera de esta entrega.

## Fuera de alcance

- Registro de usuarios y recuperación o cambio de contraseña.
- Login social, biometría y autenticación multifactor.
- Diseño visual personalizado, contenido o funcionalidades de Home más allá
  del texto `Home`, otras pantallas y rediseño general de componentes.
- Desarrollo o modificación del backend.
- Validación de sesiones contra el servidor, peticiones protegidas y conexión
  automática del token a sus headers: se implementarán en un alcance posterior.
- Logout, renovación de tokens, restauración automática de sesión y manejo de
  expiración: quedan para features posteriores. En esta entrega se conserva
  `expiresAtUtc` sin introducir políticas de renovación o borrado por vencimiento.

## Entorno y manejo de credenciales

- La app se ejecutará en el teléfono Android autorizado y la API en la
  computadora de desarrollo. El diseño debe establecer el acceso desde el
  teléfono; `localhost` no representa por sí solo la computadora y la dirección
  especial del emulador no aplica al dispositivo físico.
- Para la prueba manual se usará conexión USB con ADB reverse del puerto 5186
  del teléfono al mismo puerto de la computadora. La URL debug será
  `http://localhost:5186/api/`; no se requiere la IP LAN de la computadora.
- Permitir HTTP hacia `localhost` exclusivamente en debug según el diseño;
  conservar la prohibición de tráfico sin cifrado en release.
- No guardar credenciales reales en requisitos, código, pruebas o logs.
- No mostrar excepciones ni detalles técnicos al usuario.
- La API devuelve un token Bearer y su expiración. Conservarlos mediante
  DataStore con la protección indicada; los detalles de integración deben
  quedar en el diseño aprobado. No introducir renovación por inferencia.

## Preguntas pendientes

Ninguna identificada en esta preparación. El Explorador podrá detectar nuevas
ambigüedades al contrastar estos requisitos con el repositorio.

## Criterios de validación

- Verificar método, ruta y nombres exactos de los campos enviados mediante
  pruebas con un servidor simulado, sin depender de credenciales reales.
- Cubrir 200, 400, 401 y 500, además de errores de conectividad y timeout.
- Verificar campos vacíos y límites de 254/128 caracteres, incluyendo los
  valores en el límite y los que lo exceden.
- Verificar el formulario básico, carga, prevención de duplicados y reintento.
- Verificar que token, tipo y expiración se guardan consistentemente y se
  recuperan tras recrear el almacenamiento; no confundir persistencia de datos
  con validación o restauración automática de sesión.
- Verificar que un fallo de persistencia mantiene Login y muestra un error,
  y que no se almacenan contraseñas ni tokens sin la protección definida.
- Comprobar que solo un login exitoso con guardado local correcto navega a Home
  y que esta pantalla
  únicamente muestra `Home`; Atrás no debe volver a Login.
- Verificar que un nuevo inicio de la app muestra Login aunque haya un token
  persistido, sin restauración automática ni manejo de expiración en esta entrega.
- Seleccionar pruebas JVM, lint y pruebas Android según el diseño aprobado;
  distinguir compilación de ejecución en dispositivo.

## Entrada al flujo TSOFT

Este archivo es la entrada funcional del Explorador. Las preguntas pendientes
deben resolverse antes de considerar validado el scope. El Orquestador guardará
los artefactos en `tsoft-dev/feature-login/` y presentará el diseño para aprobación
explícita antes de invocar al Desarrollador.

Invocación futura, cuando el usuario decida iniciar el flujo:

```text
$orquestador feature-login
```
