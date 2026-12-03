# Feature: register

Estado: flujo completado; alcance, diseño, desarrollo, documentación y QA
aprobados por el IA Maker el 2026-12-03. Limitaciones aceptadas: fluidez
perceptual, matriz visual completa e integración con backend real sin verificar.
Nombre para el kit: `feature-register`.
Fecha: 2026-12-03.

## Objective

Permitir crear una cuenta en Native Auth desde una pantalla de registro
accesible desde Login, consumiendo `POST auth/register` de la misma API
utilizada para iniciar sesión.

Este documento conserva los requisitos funcionales de entrada. El diseño,
las aprobaciones y la evidencia de ejecución se registran en
`tsoft-dev/feature-register/`; los apartados de preparación conservan su
contexto original y no sustituyen ese registro.

## Confirmed requirements

- Debajo del botón `Entrar` de Login, agregar el texto
  `¿No tienes cuenta? Regístrate aquí`.
- Al pulsar `Regístrate aquí`, navegar a una nueva pantalla de registro.
- Incluir los campos de nombre de usuario, correo electrónico y contraseña,
  correspondientes a `username`, `email` y `password`.
- Incluir una acción `Registrarse` para enviar el formulario.
- Incluir un botón `Regresar al login` en la pantalla de registro.
- Atrás del sistema Android también regresa de Registro a Login.
- Tras el registro exitoso, mostrar un Toast de éxito y regresar a Login.
- Aplicar transiciones fluidas de deslizamiento entre Login y Registro,
  tanto al entrar como al regresar.
- Usar la misma configuración de API y conectividad del login existente.
- Enviar una petición `POST` a la ruta relativa `auth/register`, equivalente
  a `POST /api/auth/register` con la base documentada para Login.
- Enviar el body como JSON, con `Content-Type: application/json`.
- El endpoint es público: no requiere token ni header `Authorization`, igual
  que `auth/login`. No adjuntar credenciales de una sesión previa al registro.

## Request contract

Los nombres de las propiedades del body deben conservarse exactamente:

```json
{
  "username": "usuario_demo",
  "email": "usuario@example.test",
  "password": "<contraseña ingresada por el usuario>"
}
```

Los valores son ilustrativos; no constituyen credenciales de prueba. No guardar
datos personales ni contraseñas reales en código, documentación, pruebas o logs.

## Validation rules

### Username

- Obligatorio, con longitud entre 3 y 32 caracteres, inclusive.
- Solo admite letras ASCII `A-Z` y `a-z`, números `0-9`, punto (`.`),
  guion bajo (`_`) y guion (`-`).
- No admite espacios, acentos ni `ñ`.
- Debe ser único sin distinguir mayúsculas y minúsculas. El backend determina
  la unicidad; un duplicado se informa mediante 409 y `username_already_exists`.

### Email

- Obligatorio, con un máximo de 254 caracteres y formato de correo válido.
- Debe contener únicamente la dirección: no admite nombres para mostrar,
  como `Juan <juan@example.test>`, ni espacios al inicio o al final.
- Debe ser único sin distinguir mayúsculas y minúsculas. El backend determina
  la unicidad; un duplicado se informa mediante 409 y `email_already_exists`.
- La validación local debe rechazar espacios al inicio o al final, en lugar
  de eliminarlos silenciosamente para aceptar el valor.

### Password

- Obligatoria, con longitud entre 12 y 128 caracteres, inclusive.
- No requiere mayúsculas, minúsculas, números ni símbolos.
- Los espacios cuentan como caracteres. Una contraseña compuesta únicamente
  por espacios es válida si cumple la longitud requerida, según el contrato
  actual del backend.
- Usar y enviar el valor exactamente como se recibe, sin recortar espacios
  ni aplicar transformaciones. No tratar una contraseña de solo espacios
  como vacía ni rechazarla mediante una comprobación de contenido en blanco.

Aplicar estas reglas al formulario antes del envío, con errores localizados
por campo. La validación del servidor sigue siendo autoritativa; no añadir
políticas ni restricciones de registro heredadas del login.

## Response contract

Ejemplos proporcionados por el usuario a partir del código actual del backend;
la colección de Postman no contiene respuestas guardadas. No representan
peticiones ejecutadas ni pruebas de integración realizadas durante esta redacción.

### 201 Created

`Content-Type: application/json`.

Usuario registrado correctamente. `id` es un Guid de C# serializado como una
cadena UUID en JSON. No devuelve contraseña ni token.

```json
{
  "id": "c41ab378-035c-4f25-a383-62687ecdc493",
  "username": "juan",
  "email": "juan@ejemplo.com"
}
```

### 400 Bad Request

Para errores de validación de campos:
`Content-Type: application/problem+json`.

```json
{
  "type": "https://tools.ietf.org/html/rfc9110#section-15.5.1",
  "title": "One or more validation errors occurred.",
  "status": 400,
  "errors": {
    "Username": [
      "Username must be 3-32 characters and contain only letters, numbers, '.', '_' or '-'."
    ],
    "Email": [
      "A valid email address is required (maximum 254 characters)."
    ],
    "Password": [
      "Password must be between 12 and 128 characters."
    ]
  }
}
```

`errors` contiene solamente los campos que fallaron. Las claves empiezan con
mayúscula: `Username`, `Email` y `Password`; cada valor es un arreglo de strings.
Respetar la diferencia con las propiedades en minúscula del body de la petición.

Un JSON malformado o un cuerpo ausente también puede producir 400, rechazado
por ASP.NET Core antes de ejecutar el endpoint, sin garantizar este mismo
formato. Manejar un 400 sin `errors` reconocibles mediante un mensaje localizado
general, manteniendo Registro sin mostrar el cuerpo técnico.

### 409 Conflict

Username o email ya registrado. La respuesta incluye uno de estos códigos:

- `username_already_exists`: nombre de usuario ya registrado.
- `email_already_exists`: correo electrónico ya registrado.

`Content-Type: application/problem+json`.

Email duplicado:

```json
{
  "type": "https://tools.ietf.org/html/rfc9110#section-15.5.10",
  "title": "Conflict",
  "status": 409,
  "detail": "The email is already registered.",
  "code": "email_already_exists"
}
```

Username duplicado:

```json
{
  "type": "https://tools.ietf.org/html/rfc9110#section-15.5.10",
  "title": "Conflict",
  "status": 409,
  "detail": "The username is already registered.",
  "code": "username_already_exists"
}
```

`code` está en la raíz del JSON, no dentro de `extensions`. Usar este código
para resolver mensajes localizados, sin depender del texto de `detail`.

No se ha definido un body específico para fallos del servidor. Aplicar el
manejo compartido de errores técnicos con mensajes localizados, sin asumir
un esquema adicional para esas respuestas.

## Navigation and success behavior

- Flujo de entrada: `Login → Registro` desde el texto situado bajo `Entrar`.
- El botón `Regresar al login` vuelve al Login existente, evitando acumular
  copias del formulario en el historial.
- Atrás del sistema Android también vuelve a Login, con el mismo comportamiento
  de navegación que el botón `Regresar al login`.
- Al recibir 201, mostrar un Toast de éxito y regresar al Login existente,
  retirando Registro del historial. No iniciar sesión automáticamente.
- El Toast usará un recurso Android con un mensaje como
  `Usuario registrado correctamente`. Mostrarlo y navegar una sola vez por
  registro exitoso, sin repetir efectos por recomposición.
- Animar el cambio entre Login y Registro mediante deslizamiento fluido.
  La transición de regreso debe ser coherente con la de entrada y aplicarse
  también al regreso tras el éxito.
- La dirección, duración y curva se definirán en el diseño técnico conforme
  al sistema visual. Se solicita una animación de transición; no se añade
  navegación mediante gestos de arrastre como requisito.

## Form and visual integration

- Mantener la identidad activa, los componentes y los tokens del sistema
  visual global existente, incluida la estética Liquid Glass.
- Adaptar el formulario a ventanas compactas y amplias, orientación, teclado,
  insets, scroll y texto ampliado.
- Usar recursos Android para etiquetas, acciones, validaciones y mensajes.
- Mostrar la contraseña oculta y conservar el valor introducido sin recortarlo
  ni transformarlo.
- No añadir confirmación de contraseña, aceptación de términos ni campos
  adicionales sin requisitos que los soliciten.
- Aplicar las reglas de `Validation rules`; no copiar límites del login ni
  añadir requisitos de complejidad a la contraseña.

## Loading and error behavior

Comportamiento propuesto para validar durante la exploración:

- Mostrar carga mientras se procesa el registro y evitar envíos duplicados.
- Mantener la pantalla de registro ante errores y permitir reintento explícito.
- No reenviar automáticamente el formulario tras un fallo.
- Mostrar mensajes localizados para errores de validación, conectividad,
  timeout y servidor; asociar errores a campos cuando lo permita el contrato.
- No mostrar excepciones, cuerpos HTTP ni mensajes técnicos directamente.
- Definir al diseñar qué ocurre con una solicitud en curso al volver a Login,
  evitando que un resultado tardío provoque navegación desde una pantalla cerrada.

## Current implementation context

La inspección del repositorio para preparar este archivo confirma que existe
un formulario Login con ViewModel, validaciones, carga y errores. La capa de
datos define `AuthApi.login` con `POST auth/login`; la navegación Auth registra
actualmente el destino Login. La UI ya consume componentes de marca,
superficies de vidrio y reglas responsive compartidas.

Esta observación actualiza el contexto histórico de pantalla estática para
esta feature. No acredita ejecución ni aprobación de pruebas.

El diseño debe preservar las capas de Auth y la separación Route/Screen,
reutilizando la infraestructura existente. Las decisiones sobre modelos,
casos de uso, repositorios y navegación se detallarán en el diseño técnico.

## Out of scope

- Modificar el backend o crear nuevos endpoints.
- Recuperación de contraseña, verificación de correo, login social o MFA,
  salvo que un contrato posterior obligue a revisar el alcance.
- Cambios en sesiones, persistencia de tokens, refresh o logout.
- Inicio de sesión automático tras registro.
- Rediseñar Login, Home o el sistema global de identidad.
- Cambiar versiones de dependencias o añadir campos ajenos al body definido.

## Open questions

Ninguna identificada en esta preparación. El Explorador podrá detectar nuevas
ambigüedades al contrastar los requisitos con el repositorio. Las decisiones
de animación y manejo de una solicitud en curso al regresar se resolverán
en el diseño técnico.

## Acceptance criteria

- Login muestra `¿No tienes cuenta? Regístrate aquí` debajo de `Entrar` y su
  acción abre Registro.
- Registro incluye los tres campos solicitados y las acciones `Registrarse`
  y `Regresar al login`.
- El envío usa `POST auth/register`, la misma base de API del login y las
  propiedades JSON `username`, `email` y `password`, sin `Authorization`.
- Tanto el botón de regreso como Atrás de Android muestran Login sin acumular
  destinos duplicados.
- Una respuesta 201 muestra un Toast de éxito una sola vez y devuelve a Login,
  sin iniciar sesión ni dejar Registro en el historial.
- Las transiciones Login → Registro y Registro → Login se realizan con
  deslizamiento fluido, incluido el regreso tras un registro exitoso.
- Una respuesta 400 mantiene Registro e informa del problema de validación.
- Verificar el mapeo de `errors` con claves `Username`, `Email` y `Password`,
  arreglos de mensajes y presencia únicamente de los campos rechazados.
- Un 400 por cuerpo ausente o JSON malformado se maneja aunque no presente
  el mismo esquema de validación por campo.
- Una respuesta 409 distingue `username_already_exists` y
  `email_already_exists` mediante mensajes localizados y mantiene Registro.
- Verificar que el código de conflicto se lee desde `code` en la raíz.
- Verificar la respuesta 201 con `id` como cadena UUID, `username` y `email`,
  sin esperar contraseña ni token.
- Las validaciones y el manejo de respuestas se ajustan al contrato confirmado.
- Verificar campos obligatorios y límites: username de 3 y 32 caracteres
  aceptado, de 2 y 33 rechazado; email de hasta 254 caracteres aceptado si su
  formato es válido y de 255 rechazado; password de 12 y 128 caracteres
  aceptada, de 11 y 129 rechazada.
- Verificar username con caracteres permitidos y rechazo de espacios, acentos
  y `ñ`; email sin nombre para mostrar ni espacios al inicio o al final.
- Verificar que una contraseña formada por 12 espacios pasa la validación
  local y que los espacios se conservan exactamente en el JSON enviado.
- Verificar conflictos de unicidad sin distinguir mayúsculas y minúsculas
  mediante respuestas simuladas del backend y su mensaje localizado.
- Se verifica carga, prevención de duplicados, errores y reintento explícito.
- El formulario mantiene identidad, legibilidad y acceso a sus acciones con
  teclado visible y texto ampliado.
- Se conserva el comportamiento existente de Login y su navegación a Home.
- Verificar contrato HTTP con servidor simulado y lógica con pruebas JVM;
  verificar formulario y navegación con pruebas Android según el diseño.
- Distinguir pruebas ejecutadas, compilación, comprobaciones visuales y pendientes.

## TSOFT workflow entry

Este archivo será la entrada funcional del Explorador cuando el usuario
invoque el flujo. Los artefactos corresponderán a
`tsoft-dev/feature-register/`. El desarrollo requiere diseño aprobado
explícitamente.

```text
$orquestador feature-register
```
