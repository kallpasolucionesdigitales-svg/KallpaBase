# 007 — Editar y duplicar presupuestos

- Estado: cerrado
- Rama: `feature/007-editar-duplicar-presupuestos`
- PR: https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/19
- Fecha: 2026-11-30
- Relación: F-06 del roadmap (módulo `Presupuestos`, prioridad `MVP`). Se apoya en la spec 006, cerrada, que crea, calcula, cambia de estado y entrega presupuestos, y declara explícitamente la edición y duplicación como no-objetivo. No afecta a F-16 (configuración global), pendiente.

## Contexto

La spec 006 dejó operativo el hub de `Presupuestos`: se pueden crear presupuestos desde el hub y desde la ficha del cliente, agregar líneas desde el catálogo con snapshot propio, calcular totales con descuento e impuesto globales, recorrer los estados `borrador`, `enviado`, `aprobado`, `rechazado`, `entregado`, `finalizado` y `vencido`, y entregarlos por PDF, imagen, email o WhatsApp. El detalle permite cambiar de estado, pero el contenido queda congelado desde el momento en que se guarda.

En una negociación real el borrador se ajusta varias veces y un presupuesto aprobado suele reutilizarse como base para otro cliente o para una nueva versión. Hoy ambas operaciones obligan a volver a cargar cliente, líneas, cantidades, horas, precios y descuentos desde cero, con el riesgo de perder el cálculo determinista de la spec 006.

## Problema

No se puede corregir un borrador ni reutilizar el contenido de un presupuesto ya guardado sin crear uno nuevo a mano. La única mutación disponible es el cambio de estado, así que un error de cantidad, de precio manual o de cliente obliga a descartar el presupuesto y rehacerlo. Además, rehacerlo a mano rompe la trazabilidad: no queda claro qué versión se envió ni qué datos se modificaron después del envío.

## Objetivos

- Permitir editar en el lugar únicamente los presupuestos en estado `borrador`, reutilizando el formulario y las reglas de validación y cálculo de la spec 006.
- Permitir duplicar cualquier presupuesto existente como un borrador nuevo e independiente, con copia de cliente, líneas, snapshot, descuento, impuesto y vigencia.
- Garantizar que editar o duplicar no altera los presupuestos ya enviados, aprobados, entregados, finalizados, rechazados ni vencidos, ni sus documentos exportados.
- Mantener el cálculo en céntimos con `BigDecimal` y `RoundingMode.HALF_UP`, recalculando subtotal, descuento, impuesto y monto final tras cada cambio.
- Cubrir cada criterio de aceptación con un test unitario, Compose o instrumentado identificable, sin modificar el comportamiento de las specs 002 a 006.
- Ofrecer `Guardar como nuevo` durante la edición y `Actualizar desde catálogo` por línea, sin modificar nunca el presupuesto original salvo cuando el usuario confirme la edición.

## No-objetivos

- No editar en el lugar presupuestos en estados distintos de `borrador`; para ellos solo se ofrece `Duplicar`.
- No reabrir ni revertir estados: las transiciones de la spec 006 se mantienen intactas y esta spec no añade transiciones nuevas.
- No modificar archivos PDF o imágenes ya exportados: siguen siendo el registro del documento entregado.
- No añadir numeración de presupuesto, datos del emisor, moneda configurable ni vigencia global por defecto (F-16).
- No aplicar impuestos por línea (F-17), descuentos por cantidad, stock, proveedores ni maquinaria (F-18 a F-21).
- No añadir auditoría, `fechaModificacion`, historial de versiones, sincronización ni roles (F-15).
- No modificar el alta, edición, baja, búsqueda ni ficha de clientes, ni el alta, edición o desactivación del catálogo.
- No cambiar la navegación principal, añadir un quinto destino ni introducir `Navigation Compose`, deep links o back stack propio (F-23).
- No añadir dependencias nuevas; cualquier dependencia futura se declara en `gradle/libs.versions.toml`, nunca como literal.
- No hacer `commit`, `push` ni PR en esta fase: la spec es solo el contrato.

## Requisitos funcionales

- RF-1: El detalle de un presupuesto en `borrador` ofrece la acción `Editar`. En cualquier otro estado la acción no se ofrece y, si se invoca el callback directamente, el dominio la rechaza sin mutar el registro.
- RF-2: `Editar` abre el formulario de la spec 006 precargado con el mismo `clienteId`, todas las líneas con su snapshot, descuento global, impuesto global y vigencia en días. Al guardar se actualiza el mismo `budgetId`: no se crea un presupuesto nuevo, no cambia el estado y permanecen `fechaCreacion`, `fechaEnvio` y `fechaVencimiento` con sus valores originales.
- RF-3: `Cancelar` en la edición descarta los cambios y deja el presupuesto original exactamente como estaba; no se escribe nada en la base.
- RF-4: La edición aplica las mismas validaciones que la creación: `cantidad >= 1`, precio unitario manual numérico y no negativo, vigencia positiva. Los errores son los mismos mensajes (`La cantidad debe ser mayor a cero`, `El precio unitario no es válido`) y bloquean el guardado sin persistencia parcial.
- RF-5: Toda edición de cantidad, horas, tarifa por hora, gastos fijos, margen o precio manual recalcula `G`, `H`, `I`, `J`, ganancia, `K`, precio unitario final, subtotal, descuento, impuesto y monto final con el mismo calculador de la spec 006; el desglose mostrado coincide con el valor persistido.
- RF-6: El detalle y el listado ofrecen `Duplicar` para presupuestos en cualquier estado. La acción pide confirmación con el texto `¿Duplicar como borrador?`; al confirmar se crea y persiste un presupuesto nuevo en `borrador` y se abre su formulario para editarlo.
- RF-7: El duplicado copia `clienteId`, cada línea con su snapshot (`descripcion`, costos, horas, tarifa, gastos fijos y margen), `precioUnitarioManual`, descuento global, impuesto global y vigencia en días. Asigna un `budgetId` nuevo, un identificador nuevo por línea, `fechaCreacion` igual al momento de la duplicación y `fechaEnvio` / `fechaVencimiento` vacíos.
- RF-8: El presupuesto original no cambia al duplicarlo: conserva identificador, estado, líneas, totales, adjuntos y documentos ya compartidos. Las líneas del duplicado son copias independientes, sin referencias compartidas.
- RF-9: Duplicar un presupuesto `vencido` o `rechazado` produce un `borrador` sin fecha de envío; el nuevo borrador no hereda el vencimiento ni las transiciones ya consumidas.
- RF-10: La exportación a PDF o imagen de un presupuesto editado refleja los valores guardados tras la edición. No se regeneran ni se sobrescriben archivos exportados antes de la edición.
- RF-11: Los controles de edición y duplicación exponen semántica accesible, indican en `contentDescription` su estado cuando un control visible está deshabilitado y conservan cliente, líneas, diálogo de confirmación y valores en edición al rotar mediante `rememberSaveable`.
- RF-12: Todas las operaciones de edición y duplicación se ejecutan en una transacción de Room: si falla una línea, no queda ni el presupuesto cabecera ni líneas huérfanas.
- RF-13: Durante la edición el formulario ofrece `Guardar como nuevo`: crea y persiste un borrador independiente con el contenido actual del formulario, deja el presupuesto que se estaba editando sin cambios y abre el formulario del nuevo borrador.
- RF-14: Cada línea del formulario ofrece `Actualizar desde catálogo`: copia descripción, costos, horas, tarifa, gastos fijos y margen del ítem activo con el mismo `catalogItemId`, conserva cantidad y precio manual y recalcula totales. Si el ítem no existe o está inactivo, muestra `El producto no está disponible en el catálogo activo` y deja el snapshot intacto.

## Requisitos no funcionales

- RNF-1: Room permanece en `version = 3`; no se requiere `MIGRATION_3_4`. La edición usa `UPDATE` sobre `budget` y `budget_item` y la duplicación usa `INSERT` en ambas tablas dentro de `@Transaction`. No se alteran `ClientEntity` ni el orden de clientes.
- RNF-2: Todos los importes siguen siendo `Long` en céntimos. El cálculo reutiliza `BigDecimal` con `RoundingMode.HALF_UP` y el margen en puntos base; se prohíbe `Float`/`Double` en importes y se mantiene el formato `$` determinista sin depender del `Locale`.
- RNF-3: No se rompen las firmas públicas de las pantallas de las specs 002 a 006. Las nuevas acciones se añaden como composables y callbacks opcionales con valores por defecto; no se introducen ViewModel, Hilt ni `Navigation Compose`.
- RNF-4: El reloj se inyecta como `Clock` para fijar `fechaCreacion` del duplicado en tests. El vencimiento se evalúa con la misma regla de la spec 006 y no se añaden `WorkManager`, alarmas ni notificaciones.
- RNF-5: Compatibilidad con `minSdk 24`, Material 3 y tests de UI con `createComposeRule` (API v2). `ktlint`, `detekt` y `lint` sin errores nuevos.
- RNF-6: Los tests existentes de las specs 002, 003, 004, 005 y 006 pasan sin modificación, salvo la adición puntual de nuevos tests y los ajustes de aserciones que nombren expresamente las nuevas acciones.
- RNF-7: La puerta de calidad es `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y, al existir UI, `./gradlew connectedAndroidTest` en el AVD `KallpaBase_API37` (Pixel 9 x86_64 / Google APIs).

## Criterios de aceptación

- [x] CA-1: Dado un presupuesto en `borrador` con cliente, tres líneas, descuento 10 %, impuesto 18 % y vigencia 7 días, cuando se pulsa `Editar`, entonces el formulario se abre con todos esos valores y el identificador del presupuesto original. Verificación: `BudgetEditFormTest.editaBorradorPrecargado` con `createComposeRule` → `./gradlew connectedAndroidTest`.
- [x] CA-2: Dado un presupuesto en `borrador`, cuando se cambia la cantidad de una línea de 1 a 2 y se guarda, entonces se actualiza el mismo `budgetId`, se recalculan `K`, subtotal y monto final con el calculador de la spec 006 y no se inserta un presupuesto nuevo. Verificación: `BudgetEditRepositoryTest.guardarMismoIdRecalcula` → `connectedAndroidTest`; `BudgetTotalsRecalculationTest.recalculaTrasEditar` → `./gradlew test`.
- [x] CA-3: Dado un presupuesto en `borrador`, cuando se pulsa `Cancelar` tras modificar líneas, entonces no se escribe en la base y el detalle muestra los valores originales. Verificación: `BudgetEditFormTest.cancelarConservaOriginal` → `connectedAndroidTest`.
- [x] CA-4: Dado un presupuesto en `borrador`, cuando se guarda con cantidad `0`, precio manual no numérico o vigencia no positiva, entonces aparece el mensaje correspondiente (`La cantidad debe ser mayor a cero`, `El precio unitario no es válido` o `La vigencia debe ser mayor a cero`), no se guarda nada y no aparece `#DIV/0!`. Verificación: `BudgetEditValidatorTest.camposInvalidosBloqueanGuardado` → `./gradlew test`; `BudgetEditFormTest.erroresBloqueanGuardado` y `BudgetEditFormTest.vigenciaInvalidaBloqueaGuardado` → `connectedAndroidTest`.
- [x] CA-5: Dado un presupuesto en `borrador` con `Clock` falso, cuando se edita y guarda, entonces `fechaCreacion`, `fechaEnvio`, `fechaVencimiento` y el estado `borrador` permanecen sin cambios. Verificación: `BudgetEditRepositoryTest.edicionNoTocaFechasNiEstado` → `connectedAndroidTest`.
- [x] CA-6: Dado un presupuesto en `enviado`, `aprobado`, `rechazado`, `entregado`, `finalizado` o `vencido`, cuando se abre su detalle, entonces no se ofrece `Editar` y una llamada directa al caso de uso de edición es rechazada sin mutar el registro. Verificación: `BudgetEditPolicyTest.soloBorradorEditable` → `./gradlew test`; `BudgetDetailActionsTest.sinEditarFueraDeBorrador` → `connectedAndroidTest`.
- [x] CA-7: Dado un presupuesto en cualquier estado, cuando se pulsa `Duplicar` y se confirma `¿Duplicar como borrador?`, entonces se crea un presupuesto nuevo en `borrador`, se abre su formulario y el original conserva identificador, estado, líneas, totales y documentos. Verificación: `BudgetDuplicateUseCaseTest.duplicaSinTocarOriginal` → `./gradlew test`; `BudgetDuplicateTest.confirmacionCreaBorrador` → `connectedAndroidTest`.
- [x] CA-8: Dado un presupuesto con dos líneas, descuento 10 %, impuesto 18 % y vigencia 7 días, cuando se duplica con `Clock` falso, entonces el duplicado copia cliente, snapshot de líneas, precio manual, descuento, impuesto y vigencia, con `fechaCreacion` fija, `fechaEnvio` y `fechaVencimiento` vacíos e identificadores nuevos de cabecera y líneas. Verificación: `BudgetDuplicateMapperTest.copiaCompletaIndependiente` → `./gradlew test`.
- [x] CA-9: Dado un presupuesto duplicado, cuando se edita una línea del duplicado y se guarda, entonces la línea original permanece con sus valores y el monto final del original no cambia. Verificación: `BudgetDuplicateRepositoryTest.lineasSinReferenciasCompartidas` → `connectedAndroidTest`.
- [x] CA-10: Dado un presupuesto `vencido` o `rechazado`, cuando se duplica, entonces el nuevo borrador no tiene `fechaEnvio`, no hereda el estado `vencido` ni `rechazado` y ofrece las acciones normales de un borrador. Verificación: `BudgetDuplicateUseCaseTest.duplicaVencidoComoBorrador` → `./gradlew test`; `BudgetDetailActionsTest.duplicadoOfreceAccionesDeBorrador` → `connectedAndroidTest`.
- [x] CA-11: Dado un presupuesto editado, cuando se exporta a PDF, entonces el documento contiene el cliente, las líneas, el subtotal, el descuento, el impuesto, el monto final y la vigencia resultantes de la edición, con cabecera `%PDF-`. Verificación: `BudgetPdfWriterTest.pdfReflejaEdicion` → `connectedAndroidTest`.
- [x] CA-12: Dado un presupuesto con una línea en edición o con el diálogo `¿Duplicar como borrador?` abierto, cuando se rota el dispositivo, entonces se conservan cliente, líneas, valores en edición y estado del diálogo. Verificación: `BudgetEditRotationTest.estadoSobreviveRotacion` con `ActivityScenario` → `connectedAndroidTest` en `KallpaBase_API37`.
- [x] CA-13: Dado el detalle y el listado con las nuevas acciones, cuando se inspecciona la semántica, entonces `Editar` y `Duplicar` exponen etiquetas accesibles; `Editar` no se renderiza fuera de `borrador` (RF-1) y los controles visibles que estén deshabilitados indican su estado en `contentDescription`. Verificación: aserciones de semántica en `BudgetDetailActionsTest` y `BudgetListActionsTest` → `connectedAndroidTest`.
- [x] CA-14: Dado un presupuesto en `borrador`, cuando se fuerza un fallo al insertar la segunda línea durante la duplicación, entonces no queda cabecera ni línea huérfana del duplicado y el original sigue íntegro. Verificación: `BudgetDuplicateRepositoryTest.transaccionAtomica` → `connectedAndroidTest`.
- [x] CA-15: Dado el cambio completo, cuando se ejecutan los tests existentes, entonces los de las specs 002 a 006 pasan sin modificación, salvo los ajustes de aserciones para las nuevas acciones. Verificación: `./gradlew connectedAndroidTest` en `KallpaBase_API37`.
- [x] CA-16: Dado el cambio completo, cuando se ejecutan la puerta local y los instrumentados, entonces `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` termina en `BUILD SUCCESSFUL` y `./gradlew connectedAndroidTest` pasa con 0 fallos. Verificación: salidas de ambos comandos registradas en `review.md` durante `/spec.verify`.
- [x] CA-17: Dado un borrador en edición con una línea modificada, cuando se pulsa `Guardar como nuevo`, entonces se crea un borrador nuevo e independiente con ese contenido (incluidos `id` de línea nuevos), el presupuesto editado conserva sus líneas y valores originales y se abre el formulario de la copia. Verificación: `BudgetSaveAsNewUseCaseTest.guardaCopiaSinTocarOriginal` → `./gradlew test`; `BudgetSaveAsNewFormTest.creaCopiaDesdeFormulario` y `BudgetSaveAsNewRepositoryTest.guardarComoNuevoNoMueveLineasDelOriginal` → `connectedAndroidTest`.
- [x] CA-18: Dado un borrador con una línea cuyo producto del catálogo cambió de tarifa, cuando se pulsa `Actualizar desde catálogo`, entonces el snapshot toma los valores activos, se conservan cantidad y precio manual y se recalculan los totales; si el producto está inactivo aparece `El producto no está disponible en el catálogo activo` y el snapshot no cambia. Verificación: `BudgetSnapshotRefreshTest.actualizaDesdeCatalogoActivo` → `./gradlew test`; `BudgetEditFormTest.actualizarDesdeCatalogo` → `connectedAndroidTest`.

## Pruebas requeridas

- Unitarias: `BudgetEditValidatorTest` (cantidad, precio manual y vigencia), `BudgetEditPolicyTest` (estados editables), `BudgetTotalsRecalculationTest` (mismo resultado que la spec 006 tras editar), `BudgetDuplicateUseCaseTest` (estado destino e independencia), `BudgetDuplicateMapperTest` (copia de snapshot y fechas con `Clock` falso), `BudgetSaveAsNewUseCaseTest`, `BudgetSnapshotRefreshTest` y regresión de `BudgetCalculatorTest` y `BudgetStateMachineTest`. Ejecutar con `./gradlew test`.
- Compose UI: `BudgetEditFormTest`, `BudgetDetailActionsTest`, `BudgetListActionsTest`, `BudgetDuplicateTest`, `BudgetSaveAsNewFormTest` y `BudgetEditRotationTest`, con `createComposeRule` (API v2); en la regresión de la spec 006 solo se añadió `accionesDeEdicionYDuplicacionVisibles` en `BudgetDetailTest` (`MainMenuTest` no requirió cambios). Ejecutar con `./gradlew connectedAndroidTest`.
- Instrumentadas: `BudgetEditRepositoryTest`, `BudgetDuplicateRepositoryTest`, `BudgetSaveAsNewRepositoryTest`, `BudgetPdfWriterTest.pdfReflejaEdicion`, `BudgetDuplicateFailureTest` y `BudgetSaveAsNewGuardTest` en el AVD `KallpaBase_API37`. Regresión sin editar de `ClientListTest`, `ClientFormTest`, `ClientEditTest`, `ClientDeleteTest`, `ClientDetailTest`, `ClientSearchTest`, `ClientRepositoryTest`, `ClientPersistenceTest`, `CatalogListTest`, `CatalogFormTest`, `CatalogDeactivateTest`, `CatalogSearchTest`, `CatalogRepositoryTest`, `CatalogMigrationTest`, `BudgetsHubTest`, `BudgetFormTest`, `BudgetListTest`, `BudgetDetailTest`, `BudgetMigrationTest` y `BudgetPersistenceTest`.

## Riesgos y decisiones abiertas

- **Decisión confirmada:** solo `borrador` se edita en el lugar; `rechazado` y `vencido` no se reabren, solo se duplican, para preservar la trazabilidad de lo enviado.
- **Decisión confirmada:** `Duplicar` está disponible en todos los estados, siempre produce un `borrador` con fechas de envío y vencimiento vacías, no copia el historial de estados y abre directamente el formulario de la copia.
- **Decisión confirmada:** la edición ofrece `Guardar como nuevo` como atajo de duplicación, además de `Duplicar` en detalle y listado.
- **Decisión confirmada:** la edición permite `Actualizar desde catálogo` por línea, de forma explícita; nunca se aplica de forma automática.
- **Decisión confirmada:** numeración, auditoría y `fechaModificacion` se dejan para F-16; esta spec no cambia el esquema de Room ni añade `MIGRATION_3_4`.
- **Riesgo:** editar precios manuales puede dejar una línea por debajo del costo; se reutiliza el aviso `Precio por debajo del costo` de la spec 006 y se permite guardar igual.
- **Riesgo:** duplicar un presupuesto cuyo producto del catálogo fue desactivado copia el snapshot existente; solo se actualiza si el usuario pulsa explícitamente `Actualizar desde catálogo` y el ítem sigue activo, para no perder el precio negociado.
- **Riesgo:** una edición concurrente mientras el presupuesto se marca como enviado podría sobrescribir el estado; la transacción y la policy de solo `borrador` mitigan el riesgo, pero se verifican en `BudgetEditPolicyTest`.
- **Riesgo:** las aserciones de `BudgetDetailTest` de la spec 006 pueden necesitar ajustes puntuales por las nuevas acciones; `MainMenuTest` no requirió cambios. Cualquier cambio se documenta en `review.md` sin reabrir la spec 006.
