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
| F-18 | Gestión de proveedores | Operaciones | ABM propio (nombre, contacto, activo), vinculación N:N con ítems de catálogo para trazabilidad del costo de adquisición | Reposición y trazabilidad | MVP | pendiente | — |
| F-19 | Control de stock | Operaciones | Existencias, entradas y salidas, stock mínimo y alertas | Saber qué se puede presupuestar | Fase 2 | pendiente | — |
| F-20 | Control de maquinarias | Operaciones | Equipos, disponibilidad, mantenimiento y asignación | Planificar trabajos con recursos reales | Fase 2 | pendiente | — |
| F-21 | Imputar recursos a presupuestos | Operaciones | Usar ítems de stock y maquinaria (con tarifa) dentro de un presupuesto | Presupuestos ajustados a los recursos disponibles | Idea | pendiente | — |
| F-22 | Desactivación de clientes | Cartera | Sustituir la baja por estado `activo/inactivo` (soft-delete), conservando historial; bloquear desactivación si hay presupuestos activos (`ENVIADO/APROBADO/ENTREGADO`) | No perder presupuestos ni datos al dejar de trabajar con un cliente | MVP | pendiente | — |
| F-23 | Navegación principal | Transversal | Barra inferior con cuatro destinos y barra superior con título y acciones | Acceder a los módulos sin callejones sin salida | MVP | cerrado | `docs/specs/003-menu-principal/spec.md` |
| F-24 | Captura/imagen del presupuesto | Presupuestos | Imagen del documento generada por la app, compartible como archivo | Entrega rápida sin depender de permisos de captura del sistema | MVP | cerrado | `docs/specs/006-crear-presupuesto/spec.md` |
| F-25 | Shell/navegación principal v2 | Transversal | Home con logo Kallpa al abrir; bottom bar de primer nivel `Clientes \| Catálogo \| Presupuestos \| Configuración`; `Catálogo` sale del hub de Presupuestos; volver atrás consistente; "Salir" diferido | Acceso claro a módulos y mejor UX base | MVP | pendiente | — |
| F-26 | Formatos AR y UX de campos | Transversal | Moneda `$1.234,56` (miles `.`, decimal `,`); teléfono AR `+54 387 5049165` con normalización; teclados por tipo de dato (texto/email/teléfono/numérico/decimal) | Entrada de datos consistente y menor error | MVP | pendiente | — |
| F-27 | Desactivación de clientes (regla de bloqueo) | Cartera | Soft-delete de cliente con toggle "Mostrar inactivos" y marca visual; bloquea desactivación si existen presupuestos `ENVIADO/APROBADO/ENTREGADO` | Integridad comercial e historial | MVP | pendiente | — |
| F-28 | Archivar presupuestos + estado resaltado | Presupuestos | Soft-delete/archivo de presupuesto (sin borrado físico), toggle "Mostrar inactivos"; bloqueo al archivar si estado `ENVIADO/APROBADO/ENTREGADO`; estado visible como chip/color accesible | Control del ciclo de vida y lectura rápida | MVP | pendiente | — |
| F-29 | Modelo de costeo alineado a hoja | Presupuestos | Alinear UI/campos al modelo: materiales, mano de obra, gastos fijos, costo total, margen, precio final/unitario, ganancia esperada; descuento por cantidad simple (cantidad mínima + % por línea); comentario opcional | Presupuestos consistentes con el cálculo real del negocio | MVP | pendiente | — |

## Decisiones tomadas

| Decisión | Detalle |
| --- | --- |
| Persistencia | Enfoque B por fases: local-first en el MVP y backend con sincronización en Fase 2. |
| Equipo | Los clientes son compartidos por todo el equipo, no privados por usuario. |
| Roles | Necesarios, pero en Fase 2 junto con F-15; no bloquean el MVP. |
| PDF y envío | Generación de PDF (F-09), envío por email/WhatsApp (F-10) e imagen del documento (F-24) en el MVP, dentro de la spec 006; el estado `enviado` se fija solo tras confirmación explícita. |
| Impuestos | Un impuesto global configurable en el MVP (F-05 / F-16); múltiples tasas por línea queda como Idea (F-17). |
| Operaciones | Stock y maquinarias en Fase 2; imputar recursos a presupuestos queda como Idea (F-21). Proveedores (F-18) se adelanta a MVP como ABM propio para trazabilidad de costo de adquisición. |
| Clientes | Se reemplaza la baja física por desactivación/activación (F-22). La desactivación se **bloquea** si el cliente tiene presupuestos activos (`ENVIADO`, `APROBADO`, `ENTREGADO`). Los clientes inactivos se ocultan por defecto y se distinguen visualmente. |
| Presupuestos | No se elimina físicamente: se archiva/desactiva (F-28) con la misma regla de bloqueo por estado activo (`ENVIADO`, `APROBADO`, `ENTREGADO` permitidos para bloquear; `BORRADOR`, `RECHAZADO`, `FINALIZADO`, `VENCIDO` permiten archivar). El estado se resalta visualmente (chip/color accesible). |
| Navegación | Evolución de F-23 (F-25): home con logo Kallpa al abrir, barra inferior de primer nivel `Clientes | Catálogo | Presupuestos | Configuración`. `Catálogo` deja de ser subpantalla del hub de Presupuestos. "Salir/Cerrar" queda diferido. |
| Formatos | Formato AR fijo para MVP: moneda `$1.234,56` (miles `.`, decimal `,`), teléfono `+54 387 5049165` (prefijo +54 por defecto). Teclados por tipo de dato (texto/email/teléfono/numérico/decimal). |
| Costeo | El modelo de costeo sigue la hoja de referencia: `Materiales = Cantidad*(Costo material + Insumos)`, `Mano de obra = Horas*Valor hora`, `Gastos fijos = Horas*Gasto fijo por hora`, `Costo total = Materiales + Mano de obra + Gastos fijos`, `Precio final = Costo total*(1 + Margen%)`, `Precio unitario = Precio final/Cantidad`. Descuento por cantidad: modelo simple por línea (cantidad mínima + % descuento). |

## Navegación principal

> **Estado actual (implementado, specs 003-008):** bottom bar con `Clientes | Presupuestos | Operaciones (Fase 2) | Configuración`; `Catálogo` vive dentro del hub de Presupuestos. **Evolución definida (F-25, pendiente de spec):** home con logo Kallpa y bottom bar de primer nivel `Clientes | Catálogo | Presupuestos | Configuración`.

La pantalla principal es un `Scaffold` de Material 3 con una `NavigationBar` inferior de cuatro destinos y un `TopAppBar` con el título del destino activo.

| Destino (actual) | Módulo | Estado | Funcionalidades asociadas |
| --- | --- | --- | --- |
| Clientes | Cartera | habilitado (specs 002 y 004 cerradas) | F-01, F-02, F-22/F-27 |
| Presupuestos | Presupuestos | habilitado (hub: `Catálogo` y `Presupuestos` disponibles) | F-03…F-07, F-08 parcial, F-09, F-10, F-24, F-28, F-29 |
| Operaciones | Operaciones | deshabilitado (`Fase 2`) | F-18 (parcialmente adelantado como ABM proveedor), F-19…F-21 |
| Configuración | Configuración | habilitado (spec 008 cerrada) | F-16, F-17 |

| Destino (objetivo F-25) | Módulo | Estado | Nota |
| --- | --- | --- | --- |
| Clientes | Cartera | habilitado | Sin cambio de alcance |
| Catálogo | Presupuestos/Catálogo | pendiente (F-25) | Pasa a primer nivel; sale del hub de Presupuestos |
| Presupuestos | Presupuestos | habilitado | Abre listado directo (sin hub intermedio) |
| Configuración | Configuración | habilitado | Sin cambio de alcance |

El `TopAppBar` muestra las acciones `Buscar` y `Sincronizar`, además de un overflow con `Reportes`, `Exportar` y `Acerca de`. `Buscar` está habilitado en el destino `Clientes` (spec 004, F-02); `Sincronizar` y el overflow permanecen deshabilitados hasta que exista la funcionalidad correspondiente.

**Regla de habilitación:** un destino o acción se habilita únicamente cuando su pantalla está implementada y su spec tiene estado `verificado`. Al habilitarse, se actualizan esta tabla y el estado de la fila correspondiente del inventario.

**Decisiones derivadas:** el destino inicial es `Clientes` (hoy) y evolucionará a home con logo Kallpa (F-25). El botón `Nuevo cliente` permanece dentro de `ClientsScreen` (no se mueve a un FAB global); no se añade `Navigation Compose` hasta que haya deep links o un back stack de varios niveles. Con F-25 se elimina el hub intermedio de Presupuestos y se retira “Volver al HUB”. El botón “Salir/Cerrar” queda diferido. El detalle verificable del estado actual está en la spec [`003-menu-principal`](specs/003-menu-principal/spec.md).

## Dependencias entre funcionalidades

- **F-19 ↔ F-03**: el catálogo de productos/servicios puede alimentarse del stock en lugar de duplicar conceptos.
- **F-21 ↔ F-04 / F-05**: si un presupuesto consume stock o maquinaria, el cálculo de totales debe considerar esas tarifas.
- **F-18 ↔ F-03/F-29**: cada ítem de catálogo puede asociarse a uno o varios proveedores (N:N) para trazabilidad del costo de adquisición (materia prima). El costo por proveedor se puede extender en la join en una iteración futura.
- **F-11 → F-15**: el modelo de datos local debe estar preparado para la futura sincronización.
- **F-12 / F-13**: los recordatorios y el dashboard pueden aprovechar stock, maquinarias y estados de presupuesto.
- **F-25 → F-18**: al llevar `Catálogo` a primer nivel se habilita una UX natural para el ABM de proveedor.
- **F-27 ↔ F-04/F-07**: la desactivación de cliente depende de la definición de “presupuesto activo” (`ENVIADO/APROBADO/ENTREGADO`).
- **F-28 ↔ F-07**: el archivo de presupuesto reutiliza la máquina de estados y la regla de bloqueo por estado activo.
- **F-26 ↔ F-29**: el modelo de costeo usa los formatters/parseo AR para importes y porcentajes.

## Preguntas abiertas

Se resuelven al escribir la spec correspondiente; no bloquean el inventario.

- Proveedor de backend para F-15: Firestore, Supabase o API propia.
- Diseño concreto de roles y permisos por módulo en F-15.
- Formato de numeración de presupuestos en F-16: resuelto como `<prefijo>-<secuencia>` continuo de al menos cuatro dígitos, sin reinicio anual (spec 008).
- ¿El catálogo (F-03) se deriva del stock (F-19) o se mantiene independiente?
- Política de resolución de conflictos al sincronizar cambios concurrentes en F-15.
- F-18: campos mínimos del proveedor confirmados (`nombre*`, teléfono, email, dirección, notas, activo). Queda definir si la relación N:N llevará costo/precio por proveedor en una iteración posterior.
- F-29: confirmar modelo final de “descuento por cantidad” (propuesto: cantidad mínima + % descuento por línea) y si `Comentario` aplica por línea, por presupuesto o ambos (la hoja lo muestra por línea).

## Cómo pasar una funcionalidad a spec

1. Elegir el `ID F-NN` del inventario.
2. Ejecutar `/spec.new <NNN> <slug>` para crear `docs/specs/<NNN-slug>/spec.md` con criterios de aceptación verificables.
3. Actualizar en esta tabla la columna `Spec` con la ruta creada y el `Estado` con la fase del ciclo SDD.
4. Continuar con `/spec.plan` → `/spec.tasks` → `/spec.implement` → `/spec.verify` + `/spec.review` → PR.

Primera funcionalidad ejecutada: **F-01 Gestión de clientes** → `docs/specs/002-gestion-clientes/spec.md` (cerrada), con F-11 (persistencia local) como requisito no funcional y también verificada. **F-23 Navegación principal** → `docs/specs/003-menu-principal/spec.md` (cerrada, PR #13). **F-02 Listado y búsqueda de clientes** → `docs/specs/004-listado-busqueda-clientes/spec.md` (cerrada, PR #15). **F-03 Catálogo de productos/servicios** → `docs/specs/005-catalogo-productos-servicios/spec.md` (cerrada, PR #16). **F-04/F-05/F-07/F-08 (parcial)/F-09/F-10/F-24** → `docs/specs/006-crear-presupuesto/spec.md` (cerrada, PR #17). **F-06 Editar y duplicar presupuestos** → `docs/specs/007-editar-duplicar-presupuestos/spec.md` (cerrada, PR #19). **F-16 Configuración del negocio** → `docs/specs/008-configuracion-negocio/spec.md` (cerrada, PR #20).

Con F-16 se completó el alcance MVP original. El 2026-12-06 se redefinió una nueva tanda priorizada (post-MVP operativo): **F-25/F-26/F-27/F-28/F-29** y se adelantó **F-18** (proveedores ABM, N:N con catálogo) para trazabilidad de costos. Orden recomendado de specs: 009 `shell-navegacion` (F-25), 010 `proveedores-abm` (F-18), 011 `formatos-ar-campos` (F-26), 012 `clientes-desactivar` (F-22/F-27), 013 `presupuestos-archivar-estado` (F-28), 014 `costeo-presupuesto-hoja` (F-29).
