# Tareas — 010

> Orden de ejecución: dominio → datos/migración → UI → documento/arranque → tests → verificación. No marcar como completada sin la verificación indicada en verde.

## Dominio

- [x] T1 — Reemplazar el modelo de línea (`app/src/main/java/com/kallpa/base/domain/BudgetLine.kt`): campos `costoBaseCents`, `cantidad`, `gananciaBps`, `descuentoBps`, `descuentoOverride`, `horasCents`, `tarifaHoraCents`, `insumoPapeleriaCents`; eliminar costos/margen/precio manual. Verificar: compila con `./gradlew assembleDebug` tras T6.
- [x] T2 — Limpiar cabecera (`app/src/main/java/com/kallpa/base/domain/Budget.kt`): eliminar `descuentoGlobalBps` e `impuestoGlobalBps`. Verificar: `./gradlew assembleDebug` tras T6.
- [x] T3 — Reescribir cálculo y totales (`app/src/main/java/com/kallpa/base/domain/BudgetCalculator.kt`, `BudgetTotals.kt`): fórmula RF-4, split de descuento RF-7, `totalPresupuestoCents`; sin impuesto. Verificar: `BudgetCalculatorTest` (T19) → `./gradlew test`.
- [x] T4 — Crear sugerencia de descuento (`app/src/main/java/com/kallpa/base/domain/DiscountSuggestion.kt`): función pura con `cantidad`, `umbral`, `descuentoSugeridoBps`, `override`. Verificar: `DiscountSuggestionTest` (T20) → `./gradlew test`.
- [x] T5 — Actualizar validación de presupuesto (`app/src/main/java/com/kallpa/base/domain/BudgetValidator.kt`): eliminar precio manual; validar cantidad ≥ 1, ganancia/descuento 0–100, horas ≥ 0, importes ≥ 0. Verificar: `BudgetValidatorTest`/`BudgetEditValidatorTest` (T21) → `./gradlew test`.
- [x] T6 — Ampliar configuración y validador (`app/src/main/java/com/kallpa/base/domain/BusinessSettings.kt`, `BusinessSettingsValidator.kt`): defaults `gananciaBps=3000`, `descuentoBps=1000`, `umbralDescuento=10`, `horasDefaultCents=0`, `tarifaHoraDefaultCents=0`, `insumoPapeleriaDefaultCents=0`; eliminar `impuestoBps`, `impuestoPorcentajeText`, `impuestoText` y su validación. Verificar: `BusinessSettingsValidatorTest` (T21) → `./gradlew test`; `./gradlew assembleDebug`.

## Datos y migración

- [x] T7 — Recrear entidades de presupuesto (`app/src/main/java/com/kallpa/base/data/local/BudgetItemEntity.kt`, `BudgetEntity.kt`): esquema nuevo de línea; cabecera sin `descuento_global_bps` ni `impuesto_global_bps`; mappers. Verificar: `BudgetPersistenceTest` (T26) → `./gradlew connectedAndroidTest`.
- [x] T8 — Recrear entidad de configuración (`app/src/main/java/com/kallpa/base/data/local/BusinessSettingsEntity.kt`): columnas de defaults; eliminar `impuesto_bps`; mappers. Verificar: `SettingsPersistenceTest`/`SettingsRepositoryTest` (T26) → `./gradlew connectedAndroidTest`.
- [x] T9 — Crear respaldo JSON (`app/src/main/java/com/kallpa/base/data/local/LegacyBudgetBackup.kt`): interfaz `write(db)` + escritor por defecto con `Context`; `org.json`; Documentos vía `MediaStore` (API 29+) o Documents público (API 24–28); archivo `presupuestos_legacy_<epoch>.json`; lanza si no puede escribir. Verificar: `BudgetMigrationV5Test` (T25) → `./gradlew connectedAndroidTest`.
- [x] T10 — Migración v4→v5 (`app/src/main/java/com/kallpa/base/data/local/KallpaDatabase.kt`): `version = 5`; `MIGRATION_4_5` como clase con `LegacyBudgetBackup`; respaldo antes de recreate de `budget`/`budget_item`/`business_settings`; `siguiente_numero = 1`; aborta si el respaldo falla. Verificar: `BudgetMigrationV5Test.migraConRespaldoYDescarte` y `respaldoFallidoNoDescarta` (T25) → `./gradlew connectedAndroidTest`.
- [x] T11 — Ajustar DAO/repositorios (`app/src/main/java/com/kallpa/base/data/local/BudgetDao.kt`, `RoomBudgetRepository.kt`, `RoomBusinessSettingsRepository.kt`): consultas compatibles con el esquema nuevo; transacción de numeración intacta. Verificar: `BudgetNumberingTest`/`BudgetNumberingRepositoryTest` (T27) → `./gradlew connectedAndroidTest`.

## UI presupuestos

- [x] T12 — Rehacer borrador y mappers (`app/src/main/java/com/kallpa/base/ui/budgets/BudgetFormDraft.kt`): campos de línea nuevos; prefill desde settings; `updatedFrom` solo descripción/costo base; eliminar globales/manual; `Serializable`. Verificar: `BudgetDefaultsTest` (T21) → `./gradlew test`; `BudgetFormRotationTest` (T23) → `./gradlew connectedAndroidTest`.
- [x] T13 — Rehacer estado del formulario (`app/src/main/java/com/kallpa/base/ui/budgets/BudgetState.kt`): eventos `GANANCIA`, `DESCUENTO`, `HORAS`, `TARIFA`, `INSUMO`; aplicar `DiscountSuggestion` al agregar/cambiar cantidad; override al editar descuento; `previewTotals` nuevo; retirar globales/manual. Verificar: `BudgetFormTest` (T23) → `./gradlew connectedAndroidTest`.
- [x] T14 — Rehacer pantalla de formulario (`app/src/main/java/com/kallpa/base/ui/budgets/BudgetFormScreen.kt`): tarjeta con desglose y total de línea; panel de totales en vivo con split; retirar descuento/impuesto global y precio manual; semántica accesible. Verificar: `BudgetFormTest.totalesEnVivo`, `descuentoSugeridoYOverride`, `removerCostoFijo`, `sinCamposRetirados` (T23) → `./gradlew connectedAndroidTest`.
- [x] T15 — Actualizar detalle y listado (`app/src/main/java/com/kallpa/base/ui/budgets/BudgetDetailScreen.kt`, `BudgetListScreen.kt`): desglose nuevo sin impuesto; `totalPresupuestoCents`. Verificar: `BudgetDetailTest`/`BudgetListTest` (T24) → `./gradlew connectedAndroidTest`.

## UI configuración

- [x] T16 — Actualizar pantalla/estado de configuración (`app/src/main/java/com/kallpa/base/ui/settings/SettingsScreen.kt`, `SettingsState.kt`, `SettingsUiState.kt`): sección “Valores por defecto de presupuesto”; nuevos `SettingsField`; eliminar `IMPUESTO` y su campo; rotación conservada. Verificar: `SettingsScreenTest`/`SettingsFormTest`/`SettingsRotationTest` (T24) → `./gradlew connectedAndroidTest`.

## Documento y arranque

- [x] T17 — Actualizar documento (`app/src/main/java/com/kallpa/base/share/BudgetDocumentMapper.kt`, `BudgetDocumentRenderer.kt`): `BudgetDocumentData` sin `impuesto`, con filas de desglose; mapeo de totales nuevo. Verificar: `BudgetDocumentRendererTest.desgloseNuevo` (T28) → `./gradlew connectedAndroidTest`.
- [x] T18 — Registrar migración y permiso (`app/src/main/java/com/kallpa/base/MainActivity.kt`, `app/src/main/AndroidManifest.xml`): `MIGRATION_4_5` con escritor JSON por defecto (`applicationContext`); permiso `WRITE_EXTERNAL_STORAGE` `maxSdkVersion=28`. Verificar: `./gradlew assembleDebug`; `BudgetMigrationV5Test` (T25) → `./gradlew connectedAndroidTest`.

## Tests unitarios

- [x] T19 — Reescribir `BudgetCalculatorTest` (`app/src/test/java/com/kallpa/base/domain/BudgetCalculatorTest.kt`): ítem 1 = 22250, ítem 2 = 103050, total = 125300 (céntimos ×100), split de descuento, componentes en 0, redondeo `HALF_UP`. Verificar: `./gradlew test`.
- [x] T20 — Crear `DiscountSuggestionTest` (`app/src/test/java/com/kallpa/base/domain/DiscountSuggestionTest.kt`): umbral ≥ 10, sugerencia 0/10, override respetado hasta cambio de cantidad. Verificar: `./gradlew test`.
- [x] T21 — Reescribir validadores y mappers (`app/src/test/java/com/kallpa/base/domain/BudgetValidatorTest.kt`, `BudgetEditValidatorTest.kt`, `BusinessSettingsValidatorTest.kt`, `BudgetDefaultsTest.kt`, `BudgetTotalsRecalculationTest.kt`, `BudgetDuplicateMapperTest.kt`, `BudgetSnapshotRefreshTest.kt`): nuevos campos, prefill, sin precio manual ni impuesto. Verificar: `./gradlew test`.
- [x] T22 — Eliminar tests obsoletos (`app/src/test/java/com/kallpa/base/domain/BudgetPriceOverrideTest.kt` y casos de impuesto/descuento global/precio manual en los tests anteriores). Verificar: `./gradlew test` sin referencias a campos eliminados.

## Tests Compose UI

- [x] T23 — Actualizar formulario y rotación (`app/src/androidTest/java/com/kallpa/base/ui/BudgetFormTest.kt`, `BudgetFormRotationTest.kt`): prefill, totales en vivo, descuento sugerido/override, remover costo fijo, campos retirados, rotación con nuevos campos. Verificar: `./gradlew connectedAndroidTest`.
- [x] T24 — Actualizar configuración, detalle, listado y moneda (`app/src/androidTest/java/com/kallpa/base/ui/SettingsScreenTest.kt`, `SettingsFormTest.kt`, `SettingsRotationTest.kt`, `BudgetDetailTest.kt`, `BudgetListTest.kt`, `CurrencyDisplayTest.kt`): nueva sección sin impuesto, desglose nuevo, `totalPresupuestoCents`. Verificar: `./gradlew connectedAndroidTest`.

## Tests instrumentados

- [x] T25 — Crear `BudgetMigrationV5Test` (`app/src/androidTest/java/com/kallpa/base/data/BudgetMigrationV5Test.kt`): esquema v4 por SQL, respaldo JSON accesible, descarte, `siguiente_numero = 1`, settings sin `impuesto_bps`, fallo de respaldo sin descarte. Verificar: `./gradlew connectedAndroidTest`.
- [x] T26 — Actualizar persistencia y configuración (`app/src/androidTest/java/com/kallpa/base/data/BudgetPersistenceTest.kt`, `SettingsPersistenceTest.kt`, `SettingsRepositoryTest.kt`): nuevos campos, sin impuesto. Verificar: `./gradlew connectedAndroidTest`.
- [x] T27 — Actualizar numeración y repositorios de edición (`app/src/androidTest/java/com/kallpa/base/data/BudgetNumberingTest.kt`, `BudgetNumberingRepositoryTest.kt`, `BudgetEditRepositoryTest.kt`, `BudgetDuplicateRepositoryTest.kt`, `BudgetSaveAsNewRepositoryTest.kt`): reinicio de contador, fixtures nuevos. Verificar: `./gradlew connectedAndroidTest`.
- [x] T28 — Actualizar renderer y fixtures (`app/src/androidTest/java/com/kallpa/base/share/BudgetDocumentRendererTest.kt`, `app/src/androidTest/java/com/kallpa/base/testing/BudgetEditFixtures.kt`, `BudgetTestHarness.kt`, dobles `Fake*`): desglose nuevo sin impuesto, campos nuevos. Verificar: `./gradlew connectedAndroidTest`.

## Verificación final

- [x] T29 — Puerta local completa. Verificar: `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` → `BUILD SUCCESSFUL` sin warnings nuevos.
- [x] T30 — Instrumentados en AVD `KallpaBase_API37` (Pixel 9 x86_64 / Google APIs). Verificar: `adb devices` con `emulator-5554 device` y `./gradlew connectedAndroidTest` → 0 fallos.
- [ ] T31 — Registrar evidencia y supersesión: salidas de T29/T30 en `review.md` durante `/spec.verify`; anotar en notas/`review.md` de 006 y 008 que 010 supersede cálculo e impuesto. Verificar: `review.md` completo y CI del PR en verde (jobs `build` e `instrumented-test`).
  - Parte local completada: `review.md` con evidencia de T29/T30 y apéndices de supersesión en `docs/specs/006-crear-presupuesto/spec.md` y `docs/specs/008-configuracion-negocio/spec.md`. CI del PR queda pendiente de la creación del PR tras validación humana (no se hace commit ni push).
