# Índice de especificaciones

Toda funcionalidad nueva de KallpaBase se define aquí antes de implementarse. El flujo y la configuración de OpenCode están documentados en `docs/OPENCODE_SDD.md`.

El inventario de funcionalidades, prioridades y decisiones de producto está en [`docs/ROADMAP.md`](../ROADMAP.md).

## Convención

- ID secuencial de 3 dígitos con el nombre en `kebab-case`: `docs/specs/<NNN-slug>/`.
- Rama de trabajo: `feature/<NNN-slug>`.
- Artefactos: `spec.md` (qué y por qué), `plan.md` (cómo), `tasks.md` (checklist), `review.md` (hallazgos y verificación).
- Estados: `spec` → `plan` → `tasks` → `en progreso` → `verificado` → `cerrado`.
- Comandos: `/spec.new`, `/spec.plan`, `/spec.tasks`, `/spec.implement`, `/spec.verify`, `/spec.review`.
- Una spec no se cierra sin `ktlintCheck detekt lint test assembleDebug` en verde y CI del PR en verde.

## Especificaciones

| ID | Título | Estado | Rama | PR |
| --- | --- | --- | --- | --- |
| 001 | Contador Compose en MainActivity | cerrado | `feature/001-contador-compose` | [#11](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/11) |
| 002 | Gestión de clientes | cerrado | `feature/002-gestion-clientes` | [#12](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/12) |
| 003 | Menú principal | cerrado | `feature/003-menu-principal` | [#13](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/13) |
| 004 | Listado y búsqueda de clientes | cerrado | `feature/004-listado-busqueda-clientes` | [#15](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/15) |
| 005 | Catálogo de productos/servicios | cerrado | `feature/005-catalogo-productos-servicios` | [#16](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/16) |
| 006 | Presupuestos: creación, estados y entrega | cerrado | `feature/006-crear-presupuesto` | [#17](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/17) |
| 007 | Editar y duplicar presupuestos | cerrado | `feature/007-editar-duplicar-presupuestos` | [#19](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/19) |
| 008 | Configuración del negocio | cerrado | `feature/008-configuracion-negocio` | [#20](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/20) |
| 009 | Shell y navegación principal v2 | verificado | `feature/009-shell-navegacion` | — |
| 010 | Costos y cálculo de presupuestos | verificado | `feature/010-costos-y-calculo-presupuesto` | — |
