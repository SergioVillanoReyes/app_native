# TSOFT AI Dev Kit — Codex

> Proyecto anfitrión: **Native Auth** (`com.nativeauth`). Base Android modular de autenticación con una única pantalla Login. La documentación técnica está en [README_backup.md](README_backup.md).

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

Cada subagente tiene su propio modelo, sus propias herramientas y su
propio nivel de acceso al repositorio — nada más que lo que necesita
para hacer su trabajo.

---

## Los subagentes

| Subagente               | Modelo      | Acceso          | Rol                                    |
| ----------------------- | ----------- | --------------- | -------------------------------------- |
| **explorador**    | gpt-4o-mini | read-only       | Lee /docs y refina el scope            |
| **planificador**  | gpt-5.4     | read-only       | Diseña el plan en design.md           |
| **desarrollador** | gpt-5.4     | workspace-write | Ejecuta el plan (requiere aprobación) |
| **documentador**  | gpt-4o-mini | workspace-write | Genera feature-doc.md                  |
| **qa**            | gpt-5.4     | workspace-write | Genera qa.md y corre tests             |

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
│   │   ├── explorador.toml      ← subagente read-only
│   │   ├── planificador.toml    ← subagente read-only
│   │   ├── desarrollador.toml   ← subagente workspace-write
│   │   ├── documentador.toml    ← subagente workspace-write
│   │   └── qa.toml              ← subagente workspace-write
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

### Paso 4 — Creá la carpeta /docs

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

---

## Cómo usarlo

### Antes de cada feature

1. Poné el material de la feature en `/docs`:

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
/docs/feature-login.[extensión]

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

**¿Qué pasa si no tengo nada en /docs?**
El Explorador te avisa y lista lo que hay en la carpeta. Siempre
poné el material antes de invocar el Orquestador.

**¿Puedo tener varias features en /docs al mismo tiempo?**
Sí. El Orquestador trabaja sobre la feature que le indicás como
parámetro. No hay conflicto entre features.

**¿Los subagentes aparecen en la extensión de VS Code?**
La visibilidad de subagentes en la IDE Extension está llegando próximamente
según la documentación oficial de Codex. Por ahora se ven en el CLI y
en la app de Codex.

---

## Soporte

Cualquier duda, escribí al canal del AI Adoption Program.

---

*TSOFT AI Dev Kit · Codex · AI Adoption Program 2026*
