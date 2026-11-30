# TSOFT AI Dev Kit — Codex

> Proyecto anfitrión: **Native Auth** (`com.nativeauth`). Base Android modular de autenticación con una única pantalla Login.

Kit de subagentes de desarrollo para Codex (VS Code Extension / CLI).
Parte del AI Adoption Program 2026.

> **Versión 3 (septiembre 2026).** Qué cambió respecto de v2 y por qué:
> - El skill `orquestador` ahora vive en `.agents/skills/` (antes `.codex/skills/`).
>   Es la ruta que documenta hoy Codex para las skills del repo; la vieja ya no figura.
> - En `config.toml`, `max_threads` pasa a `max_concurrent_threads_per_session`.
>   El nombre viejo sigue funcionando como alias, pero conviene usar el actual.
> - Se suma `.agents/skills/orquestador/` a la exclusión local del Paso 2.

Un Orquestador central coordina cinco subagentes especializados
(Explorador, Planificador, Desarrollador, Documentador, QA).
Vos siempre tenés el control — el flujo pausa en cada paso para
que puedas aprobar, ajustar o decidir si continuar.

---

## Qué es esto

El TSOFT AI Dev Kit para Codex es un sistema de subagentes que
transforma la forma en que desarrollás con IA. Un único skill arranca
el flujo. El Orquestador coordina cinco subagentes especializados.
Vos aprobás cada paso antes de continuar.

Cada subagente tiene instrucciones especializadas y límites de actuación.
La disponibilidad de herramientas y permisos depende de la sesión activa.

---

## Los subagentes

| Subagente | Modelo | Responsabilidad |
| --- | --- | --- |
| **explorador** | Heredado de la sesión | Lee requisitos y devuelve el scope al Orquestador |
| **planificador** | Heredado de la sesión | Devuelve design.md al Orquestador |
| **desarrollador** | Heredado de la sesión | Implementa el diseño aprobado |
| **documentador** | Heredado de la sesión | Lee fuentes y escribe documentación |
| **qa** | Heredado de la sesión | Genera pruebas relevantes e informe; ejecuta checks Android |

Esta adaptación local omite modelos fijados y sandbox_mode por rol. Los
permisos efectivos se heredan de la sesión principal; las restricciones de
lectura de Explorador y Planificador son instrucciones de actuación. Ambos
devuelven el documento completo y el Orquestador lo guarda en tsoft-dev/.
Documentador puede usar comandos de lectura y búsqueda.

Los roles se descubren desde .codex/agents/ por su campo name. Antes de
iniciar una feature, el Orquestador comprueba que los cinco estén disponibles.
Tras cambiar las plantillas, abrí una sesión nueva y verificá su carga; un
archivo presente no prueba que el rol ya esté disponible. Si falta un rol,
se informa el problema antes de continuar y no se sustituye silenciosamente.

QA usa JUnit, lint y Compose UI Test según el cambio. La verificación visual
requiere Android: dispositivo/emulador y ADB, sin MCP de navegador. Si falta
dispositivo, se registra lo pendiente y se completan las comprobaciones
disponibles. Compilar pruebas instrumentadas no equivale a ejecutarlas.

El Orquestador es un **skill** (`$orquestador`) que le da a Codex las
instrucciones de cómo coordinar estos subagentes con Human in the Loop.

---

## El flujo con Human in the Loop

Después de cada subagente, el Orquestador te hace dos preguntas:

1. ¿Aprobás este output o querés ajustar algo?
2. ¿Continuamos con el siguiente subagente o pausamos acá?

Vos siempre tenés el control. Podés pausar después de cualquier paso,
retomar después, saltear subagentes o arrancar desde cualquier punto.

**Una regla que nunca se rompe:** el subagente `desarrollador` nunca
toca archivos del proyecto sin que vos hayas aprobado el plan explícitamente.

---

## Instalación

### Paso 1 — Copiá los archivos a tu proyecto

Descomprimí el zip. Dentro de la carpeta `codex/` encontrás las carpetas
`.codex/` y `.agents/` y el archivo `AGENTS.md`. Copialos a la raíz de tu proyecto:

```
tu-proyecto/
├── .codex/
│   ├── config.toml              ← configuración de subagentes
│   ├── agents/
│   │   ├── explorador.toml      ← lee y devuelve el scope
│   │   ├── planificador.toml    ← lee y devuelve el diseño
│   │   ├── desarrollador.toml   ← implementa el diseño aprobado
│   │   ├── documentador.toml    ← escribe documentación
│   │   └── qa.toml              ← escribe pruebas e informe
├── .agents/
│   └── skills/
│       └── orquestador/
│           └── SKILL.md         ← punto de entrada del flujo
├── AGENTS.md                    ← contexto global del proyecto
└── [resto de tu proyecto]
```

### Paso 2 — Excluí los archivos del repositorio del cliente

Los archivos del kit son tuyos, no del cliente. Ejecutá esto en la
terminal dentro de tu proyecto:

```bash
echo ".codex/" >> .git/info/exclude
echo ".agents/skills/orquestador/" >> .git/info/exclude
echo "AGENTS.md" >> .git/info/exclude
echo "tsoft-dev/" >> .git/info/exclude
```

Esto los excluye de manera local sin tocar el `.gitignore` del proyecto.
De `.agents/` excluís solo la carpeta del orquestador: si el equipo tiene
sus propias skills en `.agents/skills/`, esas sí se comparten por git.

> **Ojo con `docs/`**: no la excluyas. Ahí vive la documentación
> funcional de cada feature — es contenido del equipo, no un artefacto
> interno de TSOFT. Excluirla del repo significa que las specs nunca
> se comparten con el resto del equipo por git.

### Paso 3 — Completá el AGENTS.md

El `AGENTS.md` le da contexto a todos los subagentes sobre tu proyecto.
Sin él, los subagentes trabajan sin contexto y los resultados serán genéricos.

**Opción 1 — Codex lo genera:**

```
"Analizá la estructura de este repositorio y completá el AGENTS.md
 con lo que encontrés."
```

**Opción 2 — Lo completás a mano:**
Seguís las secciones del template. Recomendado para proyectos nuevos.

**Opción 3 — Combinado (mejor práctica):**
Codex genera el borrador, vos revisás y ajustás.

### Paso 4 — Creá la carpeta docs/

```bash
mkdir docs
```

Esta carpeta es donde vas a poner el material de cada feature antes
de arrancar. El subagente `explorador` lee desde acá.

**Regla simple: un archivo por feature, con el nombre de la feature.**

```
docs/
├── feature-login.md
├── admin-panel.pdf
└── checkout-flow.xml
```

### Paso 5 — Verificá que el skill orquestador está cargado

Escribí en el chat de Codex:

```
/skills
```

Deberías ver `orquestador` en la lista. Si no aparece, reiniciá Codex.

Listo. El kit está instalado.

### Revisión local — 30 de noviembre de 2026

Se comprobó la presencia de los archivos del kit, la sintaxis TOML de la
configuración y de los cinco roles, la disponibilidad del skill y de los
roles en la sesión, y las exclusiones locales de Git. `docs/` existe y no
está excluida. Los nombres y descripciones expuestos coinciden con las
plantillas locales; las instrucciones internas cargadas no son inspeccionables
íntegramente desde la sesión.

Ajustes pendientes identificados:

- Unificar el registro de aprobación: el Desarrollador exige que `design.md`
  esté marcado como aprobado, mientras que el Orquestador registra la
  aprobación en `orquestador-estado.md` sin exigir esa marca en el diseño.
- Verificar el soporte de `agents.max_depth` en el cliente instalado antes
  de dar por aplicado ese límite. No aparece en la
  [referencia oficial consultada](https://learn.chatgpt.com/docs/agent-configuration/subagents.md).

Esta fue una revisión estática: no se ejecutaron agentes ni se inició una
feature. La ejecución completa del flujo queda pendiente de validación.

---

## Cómo usarlo

### Antes de cada feature

1. Poné el material de la feature en `docs/`:

   ```
   docs/feature-login.md
   ```
2. Abrí Codex en VS Code en la raíz del proyecto.
3. Invocá el Orquestador:

   ```
   $orquestador feature-login
   ```

### Lo que pasa a continuación

El Orquestador verifica si hay un estado previo guardado.
Si es la primera vez, te pregunta desde dónde arrancar:

```
🚀 Nueva feature: feature-login

Antes de arrancar, asegurate de tener el material en:
docs/feature-login.[extensión]

¿Desde dónde querés arrancar?

1. Explorador    → no tengo nada, necesito refinar el scope
2. Planificador  → el scope ya está claro
3. Desarrollador → el plan ya está aprobado
4. Documentador  → el desarrollo está listo
5. QA            → quiero generar los casos de prueba
```

### Después de cada subagente

El Orquestador siempre pausa y te pregunta:

```
✅ Explorador completado.

[resumen del scope validado]

¿Aprobás este output o querés ajustar algo?
A. Aprobado
B. Necesito ajustes

¿Continuamos con el Planificador o pausamos acá?
1. Continuar
2. Pausar y retomar después
3. Saltar a otro subagente
```

### Para retomar una feature pausada

```
$orquestador feature-login
```

El Orquestador detecta el estado guardado y te ofrece retomar.

---

## Dónde quedan los archivos generados

```
tsoft-dev/
└── feature-login/
    ├── orquestador-estado.md  → estado del flujo y aprobaciones
    ├── explorador-output.md   → scope validado
    ├── design.md              → plan + registro de ejecución
    ├── feature-doc.md         → documentación técnica
    └── qa.md                  → casos de prueba
```

---

## Preguntas frecuentes

**¿Qué pasa si no tengo nada en docs/?**
El Explorador te avisa y lista lo que hay en la carpeta. Siempre
poné el material antes de invocar el Orquestador.

**¿Puedo tener varias features en docs/ al mismo tiempo?**
Sí. El Orquestador trabaja sobre la feature que le indicás como
parámetro. No hay conflicto entre features.

**¿Crear los archivos carga los roles en la sesión actual?**
No se debe asumir. Abrí una sesión nueva y comprobá que estén disponibles
explorador, planificador, desarrollador, documentador y qa antes de usarlos.

---

## Soporte

Cualquier duda, escribí al canal del AI Adoption Program.

---

*TSOFT AI Dev Kit · Codex · AI Adoption Program 2026*
