# Plan técnico — 007

## Decisiones

- **D1 — Reutilizar la persistencia existente.** `BudgetRepository.save()` ya llama a `BudgetDao.saveBudget()`, anotado como `@Transaction`, que reemplaza cabecera más líneas. La edición guarda con el mismo `id`; duplicar y `Guardar como nuevo` guardan con un `id` nuevo. No se añaden métodos al repositorio, no se crea `MIGRATION_3_4` y Room permanece en `version = 3`. Justificación: solución mínima sin tocar el esquema ni los fakes de las specs 002–006.
- **D2 — Edición en el lugar solo para `borrador` (confirmado).** `Budget.canEditInPlace()` se comprueba en la UI y antes de persistir. `rechazado` y `vencido`, igual que los demás estados, solo ofrecen `Duplicar`; no se reabren como borrador.
- **D3 — Duplicar crea y abre el formulario (confirmado).** Tras confirmar `¿Duplicar como borrador?` se persiste primero la copia con `clock.nowMillis()` como `fechaEmision`; solo si el guardado termina bien se actualiza `editingBudgetId`, se precarga el draft y se abre el formulario de la copia. Si falla, se muestra un mensaje y no se navega ni se muta el formulario.
- **D4 — `Guardar como nuevo` incluido en la edición (confirmado).** El formulario en modo edición ofrece este atajo de duplicación sobre el contenido actual, sin modificar el presupuesto editado. Usa `BudgetFormDraft.toNewBudget()`, que asigna un `id` nuevo a cada línea, persiste la copia y recarga el draft desde ella para que una edición posterior no reutilice identificadores del original. Se mantiene además `Duplicar` en detalle y listado.
- **D5 — Re-sincronización explícita del snapshot (confirmado).** Cada línea ofrece `Actualizar desde catálogo`: se busca el ítem por `catalogItemId` entre los activos de `uiState.catalogItems`, se copian descripción, costos, horas, tarifa, gastos fijos y margen, y se conservan cantidad y precio manual. Si el ítem no está activo se muestra `El producto no está disponible en el catálogo activo` y no se muta la línea. Nunca se aplica automáticamente.
- **D6 — Cálculo y validación sin duplicar lógica.** Se reutilizan `BudgetCalculator`, `BudgetValidator` y `BudgetLineDraft.toDomain()`. La edición usa `BudgetFormDraft.applyTo(budget)` para preservar `id`, `estado`, `fechaEnvioMillis` y `fechaVencimientoMillis`; `Duplicar` usa `Budget.duplicate(newId, fechaEmisionMillis)` y `Guardar como nuevo` usa `BudgetFormDraft.toNewBudget()`. Ambos mappers generan un `UUID` nuevo por línea; el formulario recarga el draft con esos identificadores. La vigencia se valida como campo (`vigenciaText` en el draft y `vigenciaError` en `BudgetValidationResult`), sin normalización silenciosa en la UI.
- **D7 — Numeración y auditoría se dejan para F-16 (confirmado).** No se añaden `fechaModificacion`, historial de versiones ni número de copia en esta spec; por tanto no hay cambio de esquema ni migración.
- **D8 — Sin dependencias nuevas.** `gradle/libs.versions.toml` no cambia: JDK (`UUID`, `BigDecimal`), Compose Material 3 y Room ya están disponibles. El catálogo de versiones sigue siendo el único lugar declarativo.

## Archivos a crear o modificar

**Producción (crear):**

- `app/src/main/java/com/kallpa/base/domain/BudgetEditing.kt`: `Budget.canEditInPlace()` y `Budget.duplicate(newId, fechaEmisionMillis)` con `estado = BORRADOR`, fechas de envío/vencimiento nulas e `id` nuevo por línea. Lo usan `Duplicar` y `Guardar como nuevo`.

**Producción (modificar):**

- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetUiState.kt`: campo `editingBudgetId: String? = null` (`null` = creación; no nulo = edición de ese presupuesto).
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetFormDraft.kt`: extensión `BudgetFormDraft.applyTo(budget: Budget): Budget` que conserva identificador, estado y fechas, y extensión para reemplazar un `BudgetLineDraft` desde un `CatalogItem` activo; reutilizar `Budget.toDraft()` para precargar.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetState.kt`: eventos `edit(id)`, `duplicate(id)`, `saveAsNew()`, `refreshLineFromCatalog(lineId)`; rama de edición en `save(onSaved)` (validar → `applyTo` → `repository.save` → recargar); limpieza de `editingBudgetId` en `newForm()`; rechazo de edición si la policy falla; mensaje de catálogo inactivo en `uiState.message`.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetsScreen.kt`: callbacks `onEditClick(id)` y `onDuplicateClick(id)` hacia el formulario, sin cambiar `BudgetSection` ni la firma pública existente (valores por defecto).
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetDetailScreen.kt`: botón `Editar` condicionado a `canEditInPlace`, botón `Duplicar` siempre disponible y `AlertDialog` de confirmación `¿Duplicar como borrador?` con estado local `rememberSaveable`.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetListScreen.kt`: botón `Duplicar` por fila con el mismo diálogo de confirmación y semántica accesible.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetFormScreen.kt`: título dinámico `Editar presupuesto` / `Nuevo presupuesto`, botón `Guardar como nuevo` visible solo en modo edición y botón `Actualizar desde catálogo` por línea; el resto del formulario no cambia.
- `app/src/androidTest/java/com/kallpa/base/testing/FakeBudgetRepository.kt`: **sin cambios**; `save()` ya sobrescribe por `id`, suficiente para editar, duplicar y guardar como nuevo en tests.

**Tests (crear):**

- `app/src/test/java/com/kallpa/base/domain/BudgetEditPolicyTest.kt`: CA-6.
- `app/src/test/java/com/kallpa/base/domain/BudgetEditValidatorTest.kt`: CA-4 (parte unitaria).
- `app/src/test/java/com/kallpa/base/domain/BudgetTotalsRecalculationTest.kt`: CA-2 (parte unitaria).
- `app/src/test/java/com/kallpa/base/domain/BudgetDuplicateMapperTest.kt`: CA-8.
- `app/src/test/java/com/kallpa/base/domain/BudgetDuplicateUseCaseTest.kt`: CA-7 y CA-10 (parte unitaria).
- `app/src/test/java/com/kallpa/base/domain/BudgetSaveAsNewUseCaseTest.kt`: CA-17 (parte unitaria).
- `app/src/test/java/com/kallpa/base/domain/BudgetSnapshotRefreshTest.kt`: CA-18 (parte unitaria).
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetEditFormTest.kt`: CA-1, CA-3, CA-4 y CA-18 (UI).
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetDetailActionsTest.kt`: CA-6 y CA-10 (UI).
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetListActionsTest.kt`: CA-13 (listado).
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetDuplicateTest.kt`: CA-7 (UI).
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetSaveAsNewFormTest.kt`: CA-17 (UI).
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetEditRotationTest.kt`: CA-12.
- `app/src/androidTest/java/com/kallpa/base/data/BudgetEditRepositoryTest.kt`: CA-2 y CA-5.
- `app/src/androidTest/java/com/kallpa/base/data/BudgetDuplicateRepositoryTest.kt`: CA-9 y CA-14.
- `app/src/androidTest/java/com/kallpa/base/data/BudgetSaveAsNewRepositoryTest.kt`: CA-17 con Room real (ids de línea nuevos y original intacto).
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetDuplicateFailureTest.kt`: fallo al duplicar sin navegar ni mutar el formulario.
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetSaveAsNewGuardTest.kt`: doble disparo de `Guardar como nuevo` con un solo guardado.

**Tests (modificar solo lo puntual):**

- `app/src/androidTest/java/com/kallpa/base/share/BudgetPdfWriterTest.kt`: añadir `pdfReflejaEdicion` (CA-11), sin cambiar los métodos existentes; usa el mapper puro `budgetDocumentData()` compartido con la exportación real.
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetDetailTest.kt`: añadir `accionesDeEdicionYDuplicacionVisibles`; `MainMenuTest.kt` no requirió cambios. Se documenta en `review.md` sin reabrir la spec 006.
- `gradle/libs.versions.toml`: **ninguna** dependencia nueva.

## Estado y UI (Compose)

- No se introduce ViewModel, Hilt ni `Navigation Compose`. Se mantiene `rememberBudgetState` con `BudgetUiState` inmutable y eventos públicos en `BudgetState`; `section` sigue en `rememberSaveable` dentro de `BudgetsScreen` con `HUB`, `CATALOG`, `LIST`, `FORM` y `DETAIL`.
- `editingBudgetId` distingue creación de edición. `BudgetFormDraft` (ya `Serializable`, conservado por `rememberSaveable` en `rememberBudgetState`) contiene cliente, líneas, descuento, impuesto, vigencia y diálogo de cliente. El diálogo de duplicación se guarda con `rememberSaveable` local en detalle y listado (CA-12).
- Flujo de edición: `Editar` → `state.edit(id)` precarga `budget.toDraft()` y fija `editingBudgetId` → `FORM`; `Guardar` valida con `BudgetValidator`, construye `draft.applyTo(original)` y llama a `repository.save` con el mismo `id`; `Cancelar` vuelve sin escribir.
- Flujo de duplicación: `Duplicar` → diálogo → `state.duplicate(id)` persiste la copia; si el guardado termina bien, precarga su formulario y abre `FORM` con `editingBudgetId` de la copia mediante el callback `onDuplicated`. `Guardar como nuevo` usa `toNewBudget()` sobre el borrador actual, recarga el draft con los ids nuevos y deja el original intacto.
- Flujo de snapshot: `Actualizar desde catálogo` por línea busca el `CatalogItem` activo con `catalogItemId` coincidente, reemplaza solo los campos del snapshot, mantiene `cantidadText` y `precioManualText` y vuelve a calcular `state.previewTotals()`.
- Material 3: `Button`, `Card`, `AlertDialog` y `OutlinedTextField` ya en uso. Las acciones exponen `contentDescription` (`Editar presupuesto`, `Duplicar presupuesto`, `Guardar como nuevo`, `Actualizar desde catálogo`, `Confirmar duplicado`, `Cancelar duplicado`); `Editar` se oculta fuera de `borrador` (RF-1, CA-6). Los controles que sí existen y no pueden ejecutarse indican su estado en `contentDescription` (CA-13).
- El desglose en vivo usa `state.previewTotals()` y el detalle `state.totals(budget)`, de modo que lo mostrado y lo persistido salen del mismo `BudgetCalculator` (RNF-2 y RF-5).

## Estrategia de tests

- **Unitarias** (`./gradlew test`): `BudgetEditPolicyTest`, `BudgetEditValidatorTest`, `BudgetTotalsRecalculationTest`, `BudgetDuplicateMapperTest`, `BudgetDuplicateUseCaseTest`, `BudgetSaveAsNewUseCaseTest` y `BudgetSnapshotRefreshTest`, más regresión de `BudgetCalculatorTest` y `BudgetStateMachineTest`. Cubren CA-2, CA-4, CA-6, CA-7, CA-8, CA-10, CA-17 y CA-18 sin Android.
- **Compose UI** (`createComposeRule`, API v2, `./gradlew connectedAndroidTest`): `BudgetEditFormTest`, `BudgetDetailActionsTest`, `BudgetListActionsTest`, `BudgetDuplicateTest`, `BudgetSaveAsNewFormTest` y `BudgetEditRotationTest` (con `ActivityScenario`). Cubren CA-1, CA-3, CA-4, CA-6, CA-7, CA-10, CA-12, CA-13, CA-17 y CA-18, con aserciones de semántica y rotación.
- **Instrumentadas** (AVD `KallpaBase_API37`, Pixel 9 x86_64 / Google APIs): `BudgetEditRepositoryTest` y `BudgetDuplicateRepositoryTest` verifican el mismo `id` en edición, independencia de líneas, fechas inmutables y atomicidad; `BudgetPdfWriterTest.pdfReflejaEdicion` verifica la cabecera `%PDF-` y los datos recalculados (CA-11). Regresión sin editar del resto de tests de las specs 002–006 salvo las dos aserciones puntuales ya nombradas.
- **Puerta:** `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest`; salidas registradas en `review.md` durante `/spec.verify` (CA-15 y CA-16). No se ejecutan comandos en esta fase de planificación.

## Compatibilidad y riesgos

- `minSdk 24` y Material 3 se mantienen. No se piden permisos nuevos, no se modifica el manifiesto, `FileProvider`, la navegación principal ni deep links.
- Room sigue en v3: sin migración, sin tocar `ClientEntity` ni el orden de clientes; `saveBudget` ya garantiza atomicidad (CA-14). No se versionan secretos ni se toca `local.properties`.
- Riesgo de sobrescritura concurrente: la policy de solo `borrador` y la transacción lo mitigan; se prueba en `BudgetEditPolicyTest` y `BudgetEditRepositoryTest`.
- Riesgo de precio manual por debajo del costo al refrescar el snapshot: se conserva el precio manual y se reutiliza el aviso `Precio por debajo del costo` de la spec 006.
- Riesgo de catálogo desactivado: `Actualizar desde catálogo` no aplica cambios y muestra el mensaje definido, sin validar automáticamente al duplicar ni al guardar como nuevo.
- Riesgo de duplicación accidental desde el formulario: `Guardar como nuevo` crea un registro nuevo; se diferencia en la UI del `Guardar` normal y se cubre en `BudgetSaveAsNewFormTest`.
- Decisiones D2 a D7 quedan cerradas según la confirmación del producto. No quedan decisiones pendientes para `/spec.tasks`; cualquier cambio de alcance debe actualizar primero `spec.md`.
