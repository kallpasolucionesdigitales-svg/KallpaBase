# Roadmap de funcionalidades

- Estado: inventario inicial aprobado
- Fecha: 2026-11-26
- Relación con el flujo SDD: este documento es el inventario de producto; cada funcionalidad que pase a implementarse debe tener su propia spec en `docs/specs/<NNN-slug>/spec.md`.

## Contexto

KallpaBase debe evolucionar de la app base (un contador Compose) hacia una aplicación para **gestionar la cartera de clientes y armar presupuestos**, con **uso en equipo**.

La persistencia sigue el enfoque **B por fases**: el MVP guarda los datos en el dispositivo (`Room` / `DataStore`) con una capa preparada para sincronización; la sincronización con backend, los clientes compartidos y los roles se implementan en Fase 2.

## Convención

- Los IDs `F-NN` son estables: no se renumeran aunque cambie la prioridad.
- Prioridades: `MVP` (necesario para la primera versión), `Fase 2` (planificado después del MVP), `Idea` (propuesta sin decidir).
- Estados: `pendiente`, `spec`, `plan`, `tasks`, `en progreso`, `verificado`, `cerrado`.
- La columna `Spec` se rellena con `docs/specs/<NNN-slug>/spec.md` cuando la funcionalidad entra al ciclo SDD. La numeración `NNN` es secuencial e independiente del ID `F-NN`.

## Módulos

- **Cartera**: clientes e historial.
- **Presupuestos**: armado, cálculo, estados y entrega.
- **Operaciones**: proveedores, stock, maquinarias y recursos imputados.
- **Configuración**: datos del negocio, moneda e impuestos.
- **Colaboración**: usuarios, sincronización y roles.
- **Reportes**: métricas y exportación.
- **Transversal**: capacidades que afectan a varios módulos.

## Inventario

| ID | Funcionalidad | Módulo | Descripción | Valor | Prioridad | Estado | Spec |
| --- | --- | --- | --- | --- | --- | --- | --- |
| F-01 | Gestión de clientes | Cartera | Alta, edición y baja de clientes con datos de contacto | Centralizar la cartera y tener la base para los presupuestos | MVP | verificado | `docs/specs/002-gestion-clientes/spec.md` |
| F-02 | Listado y búsqueda de clientes | Cartera | Listar, filtrar y abrir fichas de clientes | Encontrar rápido un cliente y ver su contexto | MVP | cerrado | `docs/specs/004-listado-busqueda-clientes/spec.md` |
| F-03 | Catálogo de productos/servicios | Presupuestos | Ítems reutilizables con descripción y precio base | No reescribir los mismos conceptos en cada presupuesto | MVP | cerrado | `docs/specs/005-catalogo-productos-servicios/spec.md` |
| F-04 | Crear presupuesto | Presupuestos | Seleccionar cliente, agregar ítems, cantidades, fecha y validez | Armar presupuestos de forma rápida y consistente | MVP | cerrado | `docs/specs/006-crear-presupuesto/spec.md` |
| F-05 | Cálculo de totales | Presupuestos | Subtotal, descuento, impuesto global configurable y total automáticos | Evitar errores de cálculo manual | MVP | cerrado | `docs/specs/006-crear-presupuesto/spec.md` |
| F-06 | Editar y duplicar presupuestos | Presupuestos | Modificar borradores y reutilizar uno como base | Ahorrar tiempo en negociaciones | MVP | cerrado | `docs/specs/007-editar-duplicar-presupuestos/spec.md` |
| F-07 | Estados de presupuesto | Presupuestos | Borrador → enviado → aprobado / rechazado / entregado / finalizado / vencido | Seguimiento comercial | MVP | cerrado | `docs/specs/006-crear-presupuesto/spec.md` |
| F-08 | Historial por cliente | Cartera | Alcance mínimo: listado de presupuestos filtrable por cliente; el historial completo sigue pendiente | Contexto al negociar | MVP | cerrado | `docs/specs/006-crear-presupuesto/spec.md` |
| F-09 | Generar PDF | Presupuestos | Documento exportable y listo para compartir | Entrega profesional al cliente | MVP | cerrado | `docs/specs/006-crear-presupuesto/spec.md` |
| F-10 | Envío por email / WhatsApp | Presupuestos | Compartir el presupuesto desde la app | Cerrar el ciclo sin salir de la aplicación | MVP | cerrado | `docs/specs/006-crear-presupuesto/spec.md` |
| F-11 | Persistencia local | Transversal | `Room` / `DataStore`; los datos sobreviven al cierre de la app, con capa preparada para sincronización | Confiabilidad y base para F-15 | MVP | verificado | `docs/specs/002-gestion-clientes/spec.md` |
| F-12 | Notas y recordatorios | Cartera | Avisos de vencimiento de presupuestos, stock mínimo y mantenimiento | No perder oportunidades ni tareas pendientes | Idea | pendiente | — |
| F-13 | Dashboard comercial | Reportes | Métricas: aprobados, facturación estimada, conversión y valorización de stock | Visión del negocio | Idea | pendiente | — |
| F-14 | Exportar datos (CSV) | Reportes | Backup y portabilidad de clientes y presupuestos | Propiedad de los datos | Idea | pendiente | — |
| F-15 | Multiusuario, sincronización y roles | Colaboración | Clientes compartidos por el equipo, sincronización y roles `admin` / `vendedor` / `solo lectura` | Trabajo en equipo con permisos controlados | Fase 2 | pendiente | — |
| F-16 | Configuración del negocio | Configuración | Moneda, impuesto global configurable, datos del emisor, numeración y validez por defecto | Presupuestos correctos sin rehacerlos cada vez | MVP | cerrado | `docs/specs/008-configuracion-negocio/spec.md` |
| F-17 | Múltiples impuestos por línea | Configuración | Tasas distintas por ítem | Casos fiscales complejos | Idea | pendiente | — |
| F-18 | Gestión de proveedores | Operaciones | Alta y edición, contacto, productos suministrados y condiciones de compra | Reposición y trazabilidad | Fase 2 | pendiente | — |
| F-19 | Control de stock | Operaciones | Existencias, entradas y salidas, stock mínimo y alertas | Saber qué se puede presupuestar | Fase 2 | pendiente | — |
| F-20 | Control de maquinarias | Operaciones | Equipos, disponibilidad, mantenimiento y asignación | Planificar trabajos con recursos reales | Fase 2 | pendiente | — |
| F-21 | Imputar recursos a presupuestos | Operaciones | Usar ítems de stock y maquinaria (con tarifa) dentro de un presupuesto | Presupuestos ajustados a los recursos disponibles | Idea | pendiente | — |
| F-22 | Desactivación de clientes | Cartera | Sustituir la baja por un estado `inactivo`, conservando el historial del cliente | No perder presupuestos ni datos al dejar de trabajar con un cliente | Idea | pendiente | — |
| F-23 | Navegación principal | Transversal | Barra inferior con cuatro destinos y barra superior con título y acciones | Acceder a los módulos sin callejones sin salida | MVP | cerrado | `docs/specs/003-menu-principal/spec.md` |
| F-24 | Captura/imagen del presupuesto | Presupuestos | Imagen del documento generada por la app, compartible como archivo | Entrega rápida sin depender de permisos de captura del sistema | MVP | cerrado | `docs/specs/006-crear-presupuesto/spec.md` |

## Decisiones tomadas

| Decisión | Detalle |
| --- | --- |
| Persistencia | Enfoque B por fases: local-first en el MVP y backend con sincronización en Fase 2. |
| Equipo | Los clientes son compartidos por todo el equipo, no privados por usuario. |
| Roles | Necesarios, pero en Fase 2 junto con F-15; no bloquean el MVP. |
| PDF y envío | Generación de PDF (F-09), envío por email/WhatsApp (F-10) e imagen del documento (F-24) en el MVP, dentro de la spec 006; el estado `enviado` se fija solo tras confirmación explícita. |
| Impuestos | Un impuesto global configurable en el MVP (F-05 / F-16); múltiples tasas por línea queda como Idea (F-17). |
| Operaciones | Proveedores, stock y maquinarias en Fase 2; imputar recursos a presupuestos queda como Idea (F-21). |
| Clientes | El MVP mantiene la baja de F-01 (spec 002); marcar como inactivo en lugar de eliminar se evalúa como Idea (F-22), conservando el historial. |
| Navegación | Menú inferior de cuatro destinos; los módulos sin pantalla se muestran visibles pero deshabilitados con indicador `Próximamente` / `Fase 2` (F-23). El hub de `Presupuestos` ofrece `Catálogo` y `Presupuestos` habilitados desde la spec 006. |

## Navegación principal

La pantalla principal es un `Scaffold` de Material 3 con una `NavigationBar` inferior de cuatro destinos y un `TopAppBar` con el título del destino activo.

| Destino | Módulo | Estado inicial | Funcionalidades asociadas |
| --- | --- | --- | --- |
| Clientes | Cartera | habilitado (specs 002 y 004 cerradas) | F-01, F-02, F-22 |
| Presupuestos | Presupuestos | habilitado (hub: `Catálogo` y `Presupuestos` disponibles, sin `Próximamente`) | F-03…F-05, F-07…F-10, F-17, F-24 |
| Operaciones | Operaciones | deshabilitado (`Fase 2`) | F-18…F-21 |
| Configuración | Configuración | habilitado (spec 008 cerrada, sin `Próximamente`) | F-16, F-17 |

El `TopAppBar` muestra las acciones `Buscar` y `Sincronizar`, además de un overflow con `Reportes`, `Exportar` y `Acerca de`. `Buscar` está habilitado en el destino `Clientes` (spec 004, F-02); `Sincronizar` y el overflow permanecen deshabilitados hasta que exista la funcionalidad correspondiente.

**Regla de habilitación:** un destino o acción se habilita únicamente cuando su pantalla está implementada y su spec tiene estado `verificado`. Al habilitarse, se actualizan esta tabla y el estado de la fila correspondiente del inventario.

**Decisiones derivadas:** el destino inicial es `Clientes`; el botón `Nuevo cliente` permanece dentro de `ClientsScreen` (no se mueve a un FAB global); no se añade `Navigation Compose` hasta que haya deep links o un back stack de varios niveles. El destino `Presupuestos` se habilitó con un hub al verificarse la spec 005 (F-03, catálogo); con la spec 006 se habilitan la creación, el listado, el detalle y la entrega dentro de ese hub, y la ficha de cliente añade `Nuevo presupuesto` sin cambiar su firma pública. `Operaciones` sigue deshabilitado y `Configuración` se habilitó al verificarse la spec 008 (F-16). El detalle verificable está en la spec [`003-menu-principal`](specs/003-menu-principal/spec.md).

## Dependencias entre funcionalidades

- **F-19 ↔ F-03**: el catálogo de productos/servicios puede alimentarse del stock en lugar de duplicar conceptos.
- **F-21 ↔ F-04 / F-05**: si un presupuesto consume stock o maquinaria, el cálculo de totales debe considerar esas tarifas.
- **F-18 ↔ F-19**: cada producto puede tener un proveedor asociado para reposiciones.
- **F-11 → F-15**: el modelo de datos local debe estar preparado para la futura sincronización.
- **F-12 / F-13**: los recordatorios y el dashboard pueden aprovechar stock, maquinarias y estados de presupuesto.

## Preguntas abiertas

Se resuelven al escribir la spec correspondiente; no bloquean el inventario.

- Proveedor de backend para F-15: Firestore, Supabase o API propia.
- Diseño concreto de roles y permisos por módulo en F-15.
- Formato de numeración de presupuestos en F-16: resuelto como `<prefijo>-<secuencia>` continuo de al menos cuatro dígitos, sin reinicio anual (spec 008).
- ¿El catálogo (F-03) se deriva del stock (F-19) o se mantiene independiente?
- Política de resolución de conflictos al sincronizar cambios concurrentes en F-15.

## Cómo pasar una funcionalidad a spec

1. Elegir el `ID F-NN` del inventario.
2. Ejecutar `/spec.new <NNN> <slug>` para crear `docs/specs/<NNN-slug>/spec.md` con criterios de aceptación verificables.
3. Actualizar en esta tabla la columna `Spec` con la ruta creada y el `Estado` con la fase del ciclo SDD.
4. Continuar con `/spec.plan` → `/spec.tasks` → `/spec.implement` → `/spec.verify` + `/spec.review` → PR.

Primera funcionalidad ejecutada: **F-01 Gestión de clientes** → `docs/specs/002-gestion-clientes/spec.md` (cerrada), con F-11 (persistencia local) como requisito no funcional y también verificada. **F-23 Navegación principal** → `docs/specs/003-menu-principal/spec.md` (cerrada, PR #13). **F-02 Listado y búsqueda de clientes** → `docs/specs/004-listado-busqueda-clientes/spec.md` (cerrada, PR #15). **F-03 Catálogo de productos/servicios** → `docs/specs/005-catalogo-productos-servicios/spec.md` (cerrada, PR #16). **F-04/F-05/F-07/F-08 (parcial)/F-09/F-10/F-24** → `docs/specs/006-crear-presupuesto/spec.md` (cerrada, PR #17). **F-06 Editar y duplicar presupuestos** → `docs/specs/007-editar-duplicar-presupuestos/spec.md` (cerrada, PR #19). **F-16 Configuración del negocio** → `docs/specs/008-configuracion-negocio/spec.md` (cerrada, PR #20). Con F-16 se completa el alcance MVP definido; las siguientes funcionalidades son de Fase 2 (`F-15`, `F-18`…`F-20`) o Idea y requieren su propia spec.
