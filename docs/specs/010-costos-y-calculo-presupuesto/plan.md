# Plan técnico — 010

## Decisiones

- **Modelo de cálculo cost-plus por línea.** `BudgetCalculator` se reescribe con la fórmula de RF-4. `BudgetLine` pasa a `costoBaseCents` (snapshot de `CatalogItem.precioBaseCents`), `cantidad`, `gananciaBps`, `descuentoBps`, `descuentoOverride`, `horasCents`, `tarifaHoraCents`, `insumoPapeleriaCents`. Se eliminan del presupuesto los campos de costo material/insumos/gastos fijos/margen/precio manual y los globales de descuento/impuesto. El catálogo no se modifica.
- **Totales con split de descuento.** `BudgetLineTotals` expone `baseLineaCents`, `gananciaCents`, `manoObraCents`, `insumoCents`, `costoFijoCents`, `descuentoSobreProductoCents`, `descuentoSobreCostoFijoCents`, `descuentoTotalCents`, `totalLineaCents`. `BudgetTotals` expone sumas y `totalPresupuestoCents`; sin impuesto. La fórmula de descuento no cambia (RF-7 solo agrega transparencia).
- **Sugerencia de descuento como función pura.** Nuevo `DiscountSuggestion` en dominio: dado `cantidad`, `umbral`, `descuentoSugeridoBps` y `override`, devuelve el `descuentoBps` a aplicar. `BudgetState` la invoca al agregar línea y al cambiar cantidad; una edición manual del descuento marca `descuentoOverride = true` y se respeta hasta el próximo cambio de cantidad. El umbral es global y vive en Configuración.
- **Defaults en Configuración.** `BusinessSettings` gana `gananciaBps` (3000), `descuentoBps` (1000), `umbralDescuento` (10), `horasDefaultCents` (0), `tarifaHoraDefaultCents` (0), `insumoPapeleriaDefaultCents` (0). `BudgetFormDraft.newFrom` y `CatalogItem.toDraftLine` los precargan. Cambiar Configuración no toca presupuestos guardados.
- **Impuesto eliminado por completo.** Se retiran `BusinessSettings.impuestoBps`, `impuestoPorcentajeText`, `impuestoText` de `BusinessSettingsInput`, la validación de impuesto, `SettingsField.IMPUESTO` y el campo de la UI. En el esquema se eliminan `business_settings.impuesto_bps` y `budget.impuesto_global_bps` (recreate de ambas tablas en la migración). Reactivarlo exigirá nueva spec y migración.
- **Migración v4→v5 con respaldo JSON accesible.** `MIGRATION_4_5` se implementa como clase que recibe un `LegacyBudgetBackup` (interfaz `write(db): Uri`/`File`); por defecto un escritor JSON con `Context`. Lee cabeceras + líneas viejas, serializa con `org.json` y escribe `presupuestos_legacy_<epoch>.json` en Documentos: API 29+ vía `MediaStore` (Documents/Downloads), API 24–28 vía directorio público de Documentos con `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion=28`). Solo entonces recrea `budget`/`budget_item`, recrea `business_settings` sin `impuesto_bps` y con defaults, y fija `siguiente_numero = 1`. Si el respaldo lanza, la migración falla y Room revierte: no se descarta nada. `MainActivity` registra la migración con el escritor por defecto (`applicationContext`); los tests inyectan uno fallido.
- **Sin dependencias nuevas.** `org.json` del framework Android para el JSON; `MediaStore`/`java.io` para escritura. `gradle/libs.versions.toml` sin cambios. Único añadido de manifest: permiso `WRITE_EXTERNAL_STORAGE` con `maxSdkVersion=28`.
- **Estado Compose sin ViewModel.** Se mantiene `BudgetState` `@Stable` + `BudgetFormDraft` `Serializable` + `rememberSaveable` (specs 006/007/009). Solo cambian campos y eventos.

## Archivos a crear o modificar

### Dominio (`app/src/main/java/com/kallpa/base/domain/`)
- `BudgetLine.kt`: nuevos campos; elimina costos/margen/precio manual.
- `Budget.kt`: elimina `descuentoGlobalBps` e `impuestoGlobalBps`.
- `BudgetCalculator.kt`: reescritura RF-4 + split RF-7.
- `BudgetTotals.kt`: nuevos desgloses de línea y globales.
- `BudgetValidator.kt`: elimina reglas de precio manual; valida cantidad ≥ 1, ganancia/descuento 0–100, horas ≥ 0, importes ≥ 0.
- `BusinessSettings.kt`: nuevos defaults + helpers de texto; elimina `impuestoBps` e `impuestoPorcentajeText`.
- `BusinessSettingsValidator.kt`: valida nuevos campos; elimina `impuestoText` y su validación; `toSettings`/`toInput` sin impuesto.
- `DiscountSuggestion.kt` (nuevo): sugerencia/override por cantidad.
- `CatalogItem.kt`: sin cambios.

### Datos (`app/src/main/java/com/kallpa/base/data/`)
- `local/BudgetItemEntity.kt`: esquema nuevo + mappers.
- `local/BudgetEntity.kt`: elimina `descuento_global_bps` e `impuesto_global_bps`; mappers.
- `local/BusinessSettingsEntity.kt`: columnas de defaults; elimina `impuesto_bps`.
- `local/KallpaDatabase.kt`: `version = 5`; `MIGRATION_4_5` con respaldo; recreate de `budget`, `budget_item` y `business_settings`; reset de numeración.
- `local/LegacyBudgetBackup.kt` (nuevo): interfaz + escritor JSON por defecto (MediaStore / Documents público).
- `local/BudgetDao.kt`: ajustes mínimos de consultas si cambian columnas; transacción de numeración intacta.
- `RoomBudgetRepository.kt`, `RoomBusinessSettingsRepository.kt`: sin cambios funcionales.

### UI presupuestos (`app/src/main/java/com/kallpa/base/ui/budgets/`)
- `BudgetFormDraft.kt`: campos nuevos; retira descuento/impuesto global y precio manual; prefill desde settings; `updatedFrom` solo actualiza descripción y costo base.
- `BudgetState.kt`: eventos `GANANCIA`, `DESCUENTO`, `HORAS`, `TARIFA`, `INSUMO`; retira globales/manual; aplica `DiscountSuggestion`; `previewTotals` nuevo.
- `BudgetFormScreen.kt`: tarjeta de línea con desglose y total; panel de totales en vivo; retira campos globales/manual.
- `BudgetDetailScreen.kt`: desglose nuevo sin impuesto.
- `BudgetListScreen.kt`: usa `totalPresupuestoCents`.
- `RememberBudgetState.kt`, `BudgetUiState.kt`, `BudgetSection.kt`: sin cambios de firma.

### UI configuración (`app/src/main/java/com/kallpa/base/ui/settings/`)
- `SettingsScreen.kt`: sección “Valores por defecto de presupuesto”; elimina campo Impuesto.
- `SettingsState.kt`: nuevos campos; elimina `IMPUESTO`.
- `SettingsUiState.kt`: `SettingsField` gana nuevos valores, elimina `IMPUESTO`.

### Documento, arranque y manifest
- `share/BudgetDocumentMapper.kt`: mapea desglose nuevo; sin impuesto.
- `share/BudgetDocumentRenderer.kt`: `BudgetDocumentData` sin `impuesto`, con filas de desglose; `draw` actualizado.
- `MainActivity.kt`: registra `MIGRATION_4_5` con escritor JSON por defecto (`applicationContext`).
- `ui/MainScreen.kt`: sin cambios de firma (verificar paso de settings).
- `AndroidManifest.xml`: permiso `WRITE_EXTERNAL_STORAGE` con `maxSdkVersion=28`.

### Tests
- Unitarios (`app/src/test/.../domain/`): reescribir `BudgetCalculatorTest`, `BudgetDefaultsTest`, `BusinessSettingsValidatorTest`, `BudgetValidatorTest`, `BudgetTotalsRecalculationTest`, `BudgetDuplicateMapperTest`, `BudgetSnapshotRefreshTest`, `BudgetEditValidatorTest`; nuevo `DiscountSuggestionTest`; eliminar `BudgetPriceOverrideTest` y casos de impuesto.
- Compose UI (`app/src/androidTest/.../ui/`): actualizar `BudgetFormTest`, `SettingsFormTest`, `SettingsScreenTest`, `SettingsRotationTest`, `BudgetFormRotationTest`, `BudgetDetailTest`, `BudgetListTest`, `CurrencyDisplayTest`.
- Instrumentados (`app/src/androidTest/.../data/` y `share/`): nuevo `BudgetMigrationV5Test` (respaldo JSON accesible, descarte, fallo de respaldo, settings sin impuesto); actualizar `BudgetPersistenceTest`, `SettingsPersistenceTest`, `SettingsRepositoryTest`, `BudgetNumberingTest`, `BudgetNumberingRepositoryTest`, `BudgetDocumentRendererTest`, `BudgetEditRepositoryTest`, `BudgetDuplicateRepositoryTest`, `BudgetSaveAsNewRepositoryTest`.
- Fixtures/dobles: `testing/BudgetEditFixtures.kt`, `testing/BudgetTestHarness.kt`, `FakeBudgetRepository`, `FakeBusinessSettingsRepository` según nuevos campos.

## Estado y UI (Compose)

- `BudgetFormDraft` y `BudgetLineDraft` siguen siendo `Serializable` para `rememberSaveable`; se añaden `gananciaText`, `descuentoText`, `descuentoOverride`, `horasText`, `tarifaHoraText`, `insumoText` por línea y se eliminan los globales/manual.
- `BudgetState` mantiene un evento público por acción; `onLineChange(CANTIDAD)` recalcula sugerencia salvo override; `onLineChange(DESCUENTO)` marca override.
- Material 3: `OutlinedTextField` para cada campo, `Card` por línea, `Text` para desglose y totales; semántica `contentDescription` por control (RF-8, CA-7, CA-10).
- `SettingsState`/`SettingsUiState` análogos con los nuevos campos; rotación conservada; sin campo de impuesto.

## Estrategia de tests

- **Unitarios (`./gradlew test`):** fórmula y redondeo (CA-2/3), split de descuento (CA-3), componentes en 0 (CA-6), sugerencia/override (CA-5), prefill (CA-1), validación de nuevos campos, retiro de precio manual e impuesto.
- **Compose UI (`./gradlew connectedAndroidTest`):** prefill y totales en vivo (CA-1/4), descuento sugerido/override (CA-5), remover costo fijo (CA-6), campos retirados (CA-7), rotación (CA-10), detalle/listado/documento (CA-9), configuración nueva sección sin impuesto.
- **Instrumentados (`./gradlew connectedAndroidTest` en `KallpaBase_API37`):** migración v4→v5 con respaldo JSON accesible y descarte, fallo de respaldo sin descarte, settings sin `impuesto_bps` (CA-8), persistencia, numeración reiniciada, renderer con desglose nuevo (CA-9).
- **Puerta completa (CA-11):** `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` + `connectedAndroidTest`; salidas a `review.md` en `/spec.verify`.

## Compatibilidad y riesgos

- **minSdk 24 / Material 3 / createComposeRule v2:** sin dependencias nuevas; `org.json` y `MediaStore` del framework.
- **Scoped storage:** API 29+ usa `MediaStore`; API 24–28 requiere `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion=28`). Probar ambos caminos y el fallo de escritura; la migración aborta sin descartar si el respaldo falla.
- **Migración destructiva controlada:** el respaldo se escribe antes de DROP/recreate; si falla, Room revierte y la DB queda en v4.
- **Reinicio de numeración a 1:** puede colisionar con referencias externas a números viejos; el respaldo JSON mitiga la trazabilidad.
- **Eliminación de impuesto:** rompe tests de 006/008 que lo usan; se reemplazan/eliminan explícitamente y se anota la supersesión. Reactivarlo exigirá nueva spec y migración.
- **Catálogo intacto:** los campos de costo del catálogo dejan de alimentar presupuestos pero no se eliminan ni se cambia su UI.
- **CI:** mantener verde `.github/workflows/android.yml` (jobs `build` e `instrumented-test`).

## Decisiones confirmadas

1. **Respaldo:** JSON accesible para el usuario en Documentos (MediaStore en API 29+, Documents público con permiso en API 24–28).
2. **Impuesto:** eliminado por completo de UI, dominio y esquema.
3. **Umbral de descuento:** global, configurado en Configuración (no por catálogo).
