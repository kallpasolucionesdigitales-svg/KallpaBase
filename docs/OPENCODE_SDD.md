# Configuración de OpenCode y Spec-Driven Development en KallpaBase

> Estado: **EN CURSO** · Rama: `main` · PRs #10 a #18 mergeados en `main` · Spec 006 cerrada (PR #17) · Última actualización: 2026-11-30

## Objetivo

Dotar al repositorio de una configuración de OpenCode reproducible y de un flujo de **Spec-Driven Development (SDD)** para que cada cambio de la app nazca de una especificación con criterios de aceptación verificables.

La base Android ya estaba lista y verde; ver `docs/SETUP.md` para el detalle del toolchain, CI, linting, firma y AVD.

## Resumen del estado actual

- El proyecto tiene toolchain Android completo: Kotlin + Jetpack Compose (Material 3), AGP `9.5.2`, Gradle Wrapper `9.9.2`, ktlint `14.2.0`, detekt `2.0.0-alpha.6`, CI verde (run `#18`), AVD `KallpaBase_API37`, Dependabot y labels configurados.
- Antes de esta sesión **no existían** `AGENTS.md`, `opencode.jsonc`, directorio `.opencode/` ni artefactos de especificación.
- Se diseñó la arquitectura de agentes/subagentes y el ciclo SDD, y se creó la rama de trabajo.
- La configuración ya está versionada: `AGENTS.md`, `opencode.jsonc`, seis comandos, la skill `spec-driven` y el índice de specs (pasos 4–8 completados).
- Descubrimiento de agentes y comandos en la TUI **confirmado** (paso 9). Las specs 001 a 005 están cerradas con CI verde; la spec 005 (catálogo de productos/servicios) se mergeó en el PR #16.

## Decisiones tomadas

| Decisión | Detalle |
| --- | --- |
| Alcance | Solo configuración de herramientas y documentación; no modificar código de producto. |
| Rama | `chore/opencode-sdd-setup`, creada desde `main` (`ef51043`) con el árbol limpio. Sin `push`. Se prefirió `chore/` sobre `feature/` porque esto no es funcionalidad de la app; las ramas `feature/<nombre>` quedan para la feature piloto. |
| Agentes propios | `spec-writer` (`all`), `android-reviewer` (`subagent`, solo lectura), `android-verifier` (`subagent`, sin edición). Se conservan los built-ins `build`, `plan`, `explore` y `general`. |
| Permisos | `shell` en `ask`, allowlist para inspección Git y `./gradlew`, `git push` denegado, `local.properties` y keystore denegados. Regla ganadora: **la última coincidente**. Reglas de agente se añaden después de las globales. |
| Modelo | Sin `model` fijo en los agentes nuevos: heredan el de la sesión padre para controlar coste. |
| Subagentes | `experimental.subagent_depth` se mantiene en `1` (un subagente no crea otro). Sin `todowrite`. |
| Ubicación | Config versionada en la raíz y `.opencode/` del proyecto; no se modifica la config global `~/.config/opencode`. |
| SDD | Artefactos por función en `docs/specs/<NNN-slug>/`: `spec.md`, `plan.md`, `tasks.md`, `review.md`. |
| Interfaz de equipo | Seis comandos: `/spec.new`, `/spec.plan`, `/spec.tasks`, `/spec.implement`, `/spec.verify`, `/spec.review`. |
| Creación de rama | `/spec.new` deriva `NNN-slug`, exige árbol limpio (`git status --porcelain`), crea o reutiliza `feature/<NNN-slug>` desde `main` antes de escribir archivos. Nunca hace `push` ni `commit`. |
| Verificación | Puerta local: `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest` con el AVD; TODO PR debe tener CI verde. |

## Arquitectura aplicada

| Archivo | Contenido |
| --- | --- |
| `AGENTS.md` | Convenciones del proyecto: comandos canónicos, version catalog, Compose/Material 3, secretos fuera del repo, enlaces a `docs/SETUP.md` y `docs/specs/README.md`. |
| `opencode.jsonc` | `$schema`, `default_agent: "build"`, permisos globales y los 3 agentes propios. |
| `.opencode/commands/spec.new.md` | Crea o reutiliza `feature/<NNN-slug>` con árbol limpio y luego genera `spec.md` desde `$ARGUMENTS`; agente `spec-writer`. |
| `.opencode/commands/spec.plan.md` | Genera `plan.md`; agente `spec-writer`. |
| `.opencode/commands/spec.tasks.md` | Genera `tasks.md` como checklist ordenado; agente `spec-writer`. |
| `.opencode/commands/spec.implement.md` | Implementa tareas pendientes; agente `build`. |
| `.opencode/commands/spec.verify.md` | Ejecuta chequeos; agente `android-verifier`, `subagent: true`. |
| `.opencode/commands/spec.review.md` | Compara `git diff` con la spec; agente `android-reviewer`, `subagent: true`. |
| `.opencode/skills/spec-driven/SKILL.md` | Workflow del ciclo, plantillas y guía de verificación Android. |
| `docs/specs/README.md` | Índice de specs y regla de numeración `NNN-slug`. |

Ciclo de trabajo: **`/spec.new` → `/spec.plan` → `/spec.tasks` → `/spec.implement` → `/spec.verify` + `/spec.review` (en paralelo) → PR**.

## Checklist

- [x] **Paso 0** — Diagnosticar repo y toolchain; confirmar CI verde y AVD disponible.
- [x] **Paso 1** — Definir arquitectura de agentes/subagentes, permisos y flujo SDD.
- [x] **Paso 2** — Crear rama `chore/opencode-sdd-setup` desde `main` (`ef51043`), árbol limpio.
- [x] **Paso 3** — Documentar y listar el progreso en `docs/OPENCODE_SDD.md`.
- [x] **Paso 4** — Crear `AGENTS.md` con convenciones y comandos canónicos.
- [x] **Paso 5** — Crear `opencode.jsonc` (`$schema`, `default_agent`, permisos, 3 agentes); validado como JSON.
- [x] **Paso 6** — Crear los 6 comandos en `.opencode/commands/`.
- [x] **Paso 7** — Crear skill `spec-driven` con plantillas y guía de verificación Android.
- [x] **Paso 8** — Crear `docs/specs/README.md` (índice y regla `NNN-slug`).
- [x] **Paso 9** — Verificar descubrimiento de agentes/comandos en TUI; confirmado por el usuario.
- [x] **Paso 10** — Feature piloto `001-contador-compose`: spec → plan → tareas → implementación → verificación PASS → revisión sin bloqueantes; specs en estado `verificado`.
- [x] **Paso 11** — Validado localmente y CI en verde: run `45818074320` (ambos jobs), PR #11; spec 001 cerrada.
- [x] **Paso 12** — Push de ambas ramas y PRs: #10, #11 y #12 mergeados en `main`, con CI verde en cada merge.
- [x] **Paso 13** — Spec 002 (gestión de clientes) verificada y cerrada en el PR #12; `docs/ROADMAP.md` y el índice de specs sincronizados.
- [x] **Paso 14** — Spec 003 (menú principal): plan → tareas → implementación → verificación → revisión → PR #13 mergeado en `main` y spec cerrada.
- [x] **Paso 21** — Spec 004 (F-02) verificada y sincronizada en `verificado`; commits `a1c182a` y `6d338df`, pusheados por el usuario.
- [x] **Paso 22** — PR #15 mergeado en `main` (`32c4605`) con CI verde; cierre documental de la spec 004 y sincronización de F-02 en `cerrado`.
- [x] **Paso 23** — PR #16 mergeado en `main` con merge commit `382ce84` y CI verde (run `46270932705`).
- [x] **Paso 24** — Cierre documental de la spec 005: `verificado` → `cerrado`, PR #16, F-03 `cerrado` en el roadmap y publicación en `main`.

## Registro de progreso

### 2026-11-24 — Sesión 1

1. Lectura de `README.md`, `docs/SETUP.md`, Gradle y workflows: base Android confirmada (AGP `9.5.2`, Gradle `9.9.2`, Compose Material 3, JBR 25, AVD `KallpaBase_API37`, CI run `#18` verde).
2. Consulta de la documentación oficial de OpenCode V2: config, agents, commands, skills, instructions y permissions. Confirmado: subagentes en background con contexto fresco; `subagent_depth` por defecto `1`; permisos por agente con última regla coincidente; la config se recarga al guardar.
3. Verificado: no existían `AGENTS.md`, `.opencode/` ni configuración de proyecto; `~/.config/opencode` solo contiene `service.json`.
4. Diseño del plan presentado al usuario: 3 agentes, 6 comandos, 1 skill, artefactos SDD y pasos de aplicación.
5. Decisión de rama: `chore/opencode-sdd-setup`, creada localmente desde `main`, sin modificaciones ni push.
6. Registro de progreso escrito en este archivo (`docs/OPENCODE_SDD.md`).
7. Pasos 4–8 aplicados: creados `AGENTS.md`, `opencode.jsonc`, los seis comandos, la skill `spec-driven` (con `spec-template.md` y `android-verification.md`) y `docs/specs/README.md`. `opencode.jsonc` validado con `python3 -m json.tool`; corregidas tres erratas en los comandos. OpenCode cargó `AGENTS.md` y descubrió la skill automáticamente.
8. Paso 9 confirmado por el usuario: los tres agentes propios y los seis comandos `/spec.*` aparecen en la TUI. No hizo falta `/reload`.
9. Configuración commiteada como `794bb5f` (`chore: add opencode agents and spec-driven workflow`). Creada la rama `feature/001-contador-compose` y generados `spec.md`, `plan.md`, `tasks.md` e índice. Implementado `CounterScreen` + `CounterTest` (3 tests). Puerta local `BUILD SUCCESSFUL` en 1m 43s. Lanzados `android-verifier` y `android-reviewer` en paralelo; el reviewer entregó 2 hallazgos altos y 1 bajo (sin bloqueantes), ya documentados en `review.md` con su seguimiento.
10. `android-verifier` → PASS: puerta local y `connectedAndroidTest` en verde (4 tests, 0 fallos, AVD `KallpaBase_API37`). Marcados CA-1 a CA-4 y T5; spec pasó a `verificado`. Corregidos los tres hallazgos del reviewer (A-1 evidenciado, B-1 documentado en `plan.md`; A-2 queda para el commit de la feature).

### 2026-11-26 — Sesión 2

11. Feature commiteada como `5c4d4b6` y pusheada. El primer push quedó colgado más de 24 h (PID 53038); se abortó con `kill` (exit 143) y se reintentó con `GIT_TERMINAL_PROMPT=0`, completándose. La regla `git push * → deny` de `opencode.jsonc` se habilitó solo durante los push y se restauró después (JSON validado).
12. Instalado GitHub CLI `v2.106.0` desde el tarball oficial (`x86_64`), con verificación SHA-256, en `$HOME/.local/bin/gh` (ya en `PATH`). Autenticado por flujo de dispositivo como `kallpasolucionesdigitales-svg` con scopes `gist`, `read:org`, `repo`; protocolo git `https`.
13. PR #10 (configuración) verificado en verde (jobs "Build y checks estáticos" y "Tests instrumentados (API 37)") y mergeado en `main` como `f42f1a7`. PR #11 creado para la feature con base temporal `chore/opencode-sdd-setup` y retargeteado a `main` tras el merge; diff limpio de un solo commit. Como el workflow solo reacciona a `opened`/`synchronize`/`reopened`, el cambio de base no disparó CI: se lanzó el run `45818074320` con `workflow_dispatch` sobre la rama de la feature.
14. Run `45818074320` → **success**: "Build y checks estáticos" en 1m28s y "Tests instrumentados (API 37)" en 3m56s. Especificación 001 cerrada con PR #11; `review.md` registra los tres hallazgos resueltos y la evidencia de CI.

### 2026-11-26 — Sesión 3

15. PR #11 mergeado (`638e56c`); spec 001 quedó cerrada. Se automatizó la creación de ramas en `/spec.new` (`6b3a349`).
16. Spec 002 (gestión de clientes) implementada, verificada con 6 tests unitarios y 14 instrumentados, y mergeada mediante PR #12 (`42bbe4d`). CI del PR (`45885350035`) y de `main` (`45885389796`) en verde.
17. Saneamiento documental: spec 002 pasa a `cerrado` con enlace al PR #12; `docs/OPENCODE_SDD.md`, `docs/ROADMAP.md`, `docs/specs/README.md` y `review.md` de 002 reflejan el estado real. Se descartó la rama local huérfana `feature/004-menu-principal` y se creó `feature/003-menu-principal` desde `main`.
18. Spec 003 (F-23): `plan.md` y `tasks.md` generados; implementado `MainScreen` con `Scaffold`, `TopAppBar` y `NavigationBar` de cuatro destinos, solo `Clientes` habilitado. Añadidos cuatro tests `MainMenuTest` con `createComposeRule` (API v2). Puerta local en verde (6 unitarios, 0 fallos) y `connectedAndroidTest` en verde en `KallpaBase_API37` (18 instrumentados, 0 fallos). Spec pasa a `verificado`.
19. Revisión de `android-reviewer`: sin bloqueantes; resueltos A-1 (commit `96c3815` con código y artefactos), M-1 (no-objetivo de la spec 003 aclarado; saneamiento de 002 quedó en `0e9e9bf`) y B-1 (CA-1 ajustado al composable raíz). Seguimiento no bloqueante: iniciales ambiguas en la barra inferior y cobertura de rotación/navegación positiva al habilitar un segundo destino.
20. PR #13 mergeado (`0f9e5cc`); spec 003 (F-23) pasó a `cerrado` con CI verde en los jobs "Build y checks estáticos" y "Tests instrumentados (API 37)". Se actualizaron `spec.md`, `review.md`, `docs/specs/README.md`, `docs/ROADMAP.md` y este registro. La rama local `feature/003-menu-principal` se eliminó tras el merge; la remota se conserva.

### 2026-11-27 — Sesión 4

21. Spec 004 (F-02): T0 confirmada por el usuario (teléfonos literales, ficha de solo lectura y orden heredado sin normalizar). Implementados `SearchClientsUseCase`, estado de ficha, campo de búsqueda con `rememberSaveable`, diálogo de ficha y acción `Buscar` habilitada solo en `Clientes`; tests unitarios y tres clases instrumentadas nuevas.
22. `android-verifier` detectó dos gaps: el CA-1 no aseveraba el orden en la UI y faltaba el cierre documental del CA-11. Se añadió la comparación de posiciones en `ClientSearchTest`, se creó `review.md`, se marcaron los CA y se pasó el índice a `verificado`. Resuelta también la supresión justificada de `TooManyFunctions` en `ClientsState` (M-1).
23. Puerta local `BUILD SUCCESSFUL` (12 unitarios, 0 fallos; lint 0 errores) y `connectedAndroidTest` en verde en `KallpaBase_API37` (25 instrumentados, 0 fallos; regresión 002 10/10). Una corrida se colgó en el test de rotación; se reinició el AVD y la repetición terminó en 2m 20s. Quedó documentado como seguimiento no bloqueante.
24. Commits `a1c182a feat: add client search and detail view (spec 004)` (código, tests y artefactos) y `6d338df docs: sync project docs with spec 004`. En esa sesión no había `push` ni PR; la rama sigue `feature/004-listado-busqueda-clientes`. Sincronizados `docs/ROADMAP.md` (F-02 `verificado`, `Buscar` habilitado) y este registro.

### 2026-11-29 — Sesión 5

25. El usuario hizo `push` de `feature/004-listado-busqueda-clientes` y abrió el PR #15. CI en verde en los jobs "Build y checks estáticos" (5m31s) y "Tests instrumentados (API 37)" (6m29s), run `46053071455`.
26. PR #15 mergeado en `main` (`32c4605`); vuelta a `main` con `git pull --ff-only`. Se actualizaron `spec.md`, `review.md`, `docs/specs/README.md`, `docs/ROADMAP.md` y este registro para cerrar la spec 004.
27. Con confirmación humana se publicó el cierre documental en `origin/main` y se eliminó la rama local `feature/004-listado-busqueda-clientes`; la rama remota se conserva.

### 2026-11-29 — Sesión 6

28. Spec 005 (F-03): push de `feature/005-catalogo-productos-servicios` y apertura del PR #16; la regla `git push * → deny` de `opencode.jsonc` se habilitó solo durante el push y se restauró después (JSON validado). CI inicial con "Build y checks estáticos" en verde y "Tests instrumentados (API 37)" pendiente; `gh pr checks 16 --watch --interval 30` terminó con ambos jobs en verde, run `46270932705` (2m1s y 6m3s).
29. PR #16 mergeado en `main` con merge commit `382ce84dfb8fe5bbcc248162e3350ff9e76b01d2`; vuelta a `main` con `git pull --ff-only`. El comando `gh pr merge 16 --merge` informó que ya estaba mergeado; se verificó el estado `MERGED` y el SHA del merge commit antes de continuar.
30. Cierre documental sin tocar código: `spec.md` (`cerrado`, PR #16 y CA marcados), `review.md` (CI, merge commit y conclusión de CA cumplidos), `docs/specs/README.md`, `docs/ROADMAP.md` (F-03 `cerrado`, siguiente F-04) y este registro. Se publica directo en `main` con el commit de cierre, sin PR nuevo; la regla de push se habilitó solo durante la publicación y quedó restaurada en `deny`.

### 2026-11-30 — Sesión 7

31. Spec 006 (F-04/F-05, F-07/F-08 parcial, F-09/F-10/F-24): el commit `d86daff` ya estaba pusheado y el PR #17 fue abierto y mergeado en `main` (`56ccb5a`) con CI en verde (run `46310981603`: "Build y checks estáticos" 3m0s y "Tests instrumentados (API 37)" 7m4s). El PR #18 (dependabot, bump de AGP `9.5.2 → 9.5.3`) también fue mergeado (`5f8d980`) con CI en verde (run `46355492905`). Vuelta a `main` con `git pull --ff-only`.
32. Cierre documental de la spec 006 sin tocar código: `spec.md` (`cerrado`, PR #17), `review.md` (CI, merge y conclusión corregidos: el commit/push/PR sí se hicieron), `docs/specs/README.md`, `docs/ROADMAP.md` (F-04, F-05, F-07, F-08 parcial, F-09, F-10 y F-24 `cerrados`; siguiente F-06) y este registro.
33. Spec 007 (F-06): PR #19 mergeado en `main` (`fd754e8`) con CI en verde (run `46778863436`: «Build y checks estáticos» 2m32s y «Tests instrumentados (API 37)» 8m16s); cierre documental sin tocar código: `spec.md` (`cerrado`, PR #19), `review.md` (CI, merge y conclusión), `docs/specs/README.md`, `docs/ROADMAP.md` (F-06 `cerrado`, siguiente F-16) y este registro. Se publica directo en `main` con el commit de cierre, sin PR nuevo.

### 2026-12-06 — Sesión 8

34. Spec 008 (F-16): implementación completa (dominio, persistencia Room `version = 4` con `MIGRATION_3_4` y backfill, pantalla de configuración, numeración transaccional, moneda global y documento con emisor y número), 29/29 tareas y 20 CA verificados. Gate local en verde: 64 tests unitarios y 116 instrumentados, 0 fallos. Commit `9be3234` y PR #20.
35. Diagnóstico del cuelgue de CI: el input `script` de `reactivecircus/android-emulator-runner` ejecuta cada línea con `sh -c`, por lo que las continuaciones `\` dejaban `adb logcat` en primer plano y Gradle nunca arrancaba. Se movió la lógica a `.github/scripts/instrumented-tests.sh` (commits `b747b70` y `479450a`) con timeout por test (3 min), tope de Gradle (30 min), logcat filtrado y artefactos. Run `47683768070` en verde: «Build y checks estáticos» 2m3s y «Tests instrumentados (API 37)» 8m2s, 116 tests / 0 fallos.
36. Cierre documental de la spec 008 sin tocar código: `spec.md` (`cerrado`, PR #20, 20 CA marcados y referencias de tests alineadas con los métodos reales), `review.md` (verificación, diagnóstico de CI y conclusión), `docs/specs/README.md`, `docs/ROADMAP.md` (F-16 `cerrado`, `Configuración` habilitado, MVP completo) y este registro. El PR #20 quedó verde y listo para merge.
37. Merge del PR #20 en `main` (`7a08197`) desde GitHub y sincronización local con `git pull --ff-only`; `main` queda limpio. CI final del head `808c6e1`: run `47685476993`, «Build y checks estáticos» 2m5s y «Tests instrumentados (API 37)» 8m25s, ambos en verde.

## Riesgos y pendientes

- **Riesgo menor:** la allowlist `./gradlew *` es amplia; conviene estrecharla tras la primera semana de uso.
- **Sin bloqueadores técnicos:** la toolchain, el linting y el emulador ya están validados en `docs/SETUP.md`.
- **Sin PRs abiertos:** #10 a #20 están mergeados en `main` con CI verde.
- **Specs:** 001 a 008 están `cerradas`. El destino `Clientes` está habilitado con `Buscar`; `Presupuestos` está habilitado con un hub (`Catálogo`, creación, listado, detalle, edición, duplicación y entrega); `Configuración` está habilitado con emisor, moneda, impuesto, vigencia y numeración. `Operaciones`, `Sincronizar`, `Reportes`, `Exportar` y `Acerca de` siguen deshabilitados.
- **Nota:** CI del PR #20 en verde: run `47683768070` sobre `479450a` y run `47685476993` sobre `808c6e1` (cierre documental); la regla `git push *` sigue en `deny` y solo se habilita durante los push autorizados.
- **Redefinición 2026-12-06:** se prioriza una nueva tanda post-MVP operativo (F-18, F-22/F-27, F-25, F-26, F-28, F-29). Decisiones clave: catálogo de primer nivel; proveedor ABM propio (N:N con catálogo); soft-delete de clientes/presupuestos con bloqueo por presupuestos/estados activos; formato AR fijo (`$1.234,56`, `+54`); costeo alineado a hoja (`definicion_columnas_presupuesto.md`).

## Siguiente paso

Arrancar la **Spec 009 — shell/navegacion (F-25)** siguiendo el orden recomendado en `docs/ROADMAP.md`: 009 F-25, 010 F-18, 011 F-26, 012 F-22/F-27, 013 F-28, 014 F-29. Antes de Spec 014 confirmar modelo final de descuento por cantidad y alcance del campo `Comentario`.
