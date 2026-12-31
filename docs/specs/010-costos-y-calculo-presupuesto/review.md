# Revisión — 010 Costos y cálculo de presupuestos

- Rama: `feature/010-costos-y-calculo-presupuesto`
- Fecha: 2026-12-27
- Estado: verificado

## Resumen

Se sustituye el cálculo del formulario «Nuevo presupuesto» por un modelo cost-plus por línea: `costoBaseCents` toma el snapshot de `CatalogItem.precioBaseCents`, la ganancia y el descuento son editables por línea (con sugerencia automática por umbral global y override manual), y horas, tarifa por hora e insumo papelería son costos fijos editables/removibles por línea. El desglose por línea y el panel de totales se recalculan en vivo y el descuento se muestra separado entre producto y costo fijo sin cambiar la base acordada. Se eliminan impuesto, descuento global y precio unitario manual de UI, dominio y esquema; la migración `v4→v5` genera un respaldo JSON accesible en Documentos antes de descartar presupuestos y reinicia `siguiente_numero = 1`, abortando si el respaldo falla. No se añaden dependencias (`org.json` y `MediaStore` del framework), ni ViewModel, Hilt o Navigation Compose; las firmas públicas de las pantallas 002–009 se conservan.

## Cobertura de criterios de aceptación

| CA | Verificación | Resultado |
| --- | --- | --- |
| CA-1 | `BudgetDefaultsTest.prefillDesdeConfiguracion` y `lineaPrecargaDefaultsDeConfiguracion` (unitarios); `BudgetFormTest.precargaDesdeConfiguracion` (instrumentado) | PASS |
| CA-2 | `BudgetCalculatorTest.item1Gorra` (22250 en céntimos ×100; costoFijo 12500) | PASS |
| CA-3 | `BudgetCalculatorTest.item2Remera` (103050) y `splitDescuento` | PASS |
| CA-4 | `BudgetCalculatorTest.totalPresupuestoDosLineas` (125300); `BudgetFormTest.totalesEnVivo` (instrumentado) | PASS |
| CA-5 | `DiscountSuggestionTest` (umbral 10, sugerencia 0/10, override); `BudgetFormTest.descuentoSugeridoYOverride` | PASS |
| CA-6 | `BudgetCalculatorTest.componentesEnCero`; `BudgetFormTest.removerCostoFijo` | PASS |
| CA-7 | `BudgetFormTest.sinCamposRetirados` y `camposInvalidos_muestraErrores` | PASS |
| CA-8 | `BudgetMigrationV5Test.migraConRespaldoYDescarte`, `respaldoFallidoNoDescarta` y `respaldoJsonEnDocumentos`; regresión de `SettingsMigrationTest` y `CatalogMigrationTest` | PASS |
| CA-9 | `BudgetDocumentRendererTest.desgloseNuevoConDescuentoPorLinea`, `BudgetDetailTest`, `BudgetListTest` y `BudgetCaptureTest` | PASS |
| CA-10 | `BudgetFormRotationTest.estadoSobreviveRotacion`; `SettingsRotationTest` | PASS |
| CA-11 | Puerta local y `connectedAndroidTest` en `KallpaBase_API37`, evidencia en «Verificación» | PASS |

## Supersesión de specs cerradas

- `docs/specs/006-crear-presupuesto/spec.md`: apéndice que registra que 010 supersede RF-4, RF-5 y RF-6 (fórmula anterior, precios `MAYOR` manuales con aviso «Precio por debajo del costo», descuento global y costos de catálogo por hora) y retira descuento/impuesto globales, sin reescribir sus CA cerrados ni tocar estados, numeración ni entrega.
- `docs/specs/008-configuracion-negocio/spec.md`: apéndice que registra que 010 elimina el impuesto por defecto (RF-4 y parte de RF-9) de UI, dominio y esquema, y sustituye el prefill del formulario por los nuevos valores por defecto de presupuesto, conservando moneda, numeración, vigencia y emisor.
- `docs/specs/README.md`: fila 010 en `verificado` (sin PR todavía).

## Verificación

- `git diff --check`: OK (sin errores de whitespace/patch).
- Auditoría estática: sin `impuesto`, `descuentoGlobalBps` ni `precioUnitarioManual` en dominio/UI activos; `impuesto_bps`/`impuesto_global_bps` solo en el SQL de migración v4→v5 y en las aserciones legacy de los tests; `gradle/libs.versions.toml` sin cambios (spec sin dependencias nuevas).
- Puerta local (T29): `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` → **BUILD SUCCESSFUL** en 23s (64 tasks: 1 executed, 63 up-to-date). Suite unitaria: 30 suites, 70 tests, 0 fallos, 0 errores, 0 omitidos (`app/build/test-results/testDebugUnitTest/`).
- Instrumentados (T30): `adb devices` → `emulator-5554 device` (`KallpaBase_API37(AVD) - 17`, Pixel 9 x86_64 / Google APIs). `./gradlew --no-daemon connectedAndroidTest` → **BUILD SUCCESSFUL** en 4m 41s (70 tasks: 1 executed, 69 up-to-date). Resultados XML: 57 suites, 124 tests, 0 fallos, 0 errores, 0 omitidos. Único aviso: warning conocido de `protobuf`/`sun.misc.Unsafe` (no fallo).
- Reejecución tras cierre del AVD de fondo: el proceso headless `KallpaBase_API37` (PID 166347) terminó por vencimiento de su timeout de 3600 s (`exit code 137`, SIGKILL) con `adb devices` vacío. Se reinició el AVD (PID 184093) y se repitieron ambas puertas sobre el estado final del working tree, con los mismos resultados en verde registrados arriba.

## Hallazgos y correcciones durante la verificación

- **Migración v4→v5 no disparada en `BudgetMigrationV5Test`:** el helper `openV4Helper()` creaba el esquema v4 sin fijar `PRAGMA user_version = 4`, por lo que Room ejecutaba `onCreate` en lugar de `MIGRATION_4_5`. Fijar `user_version = 4` y abrir `writableDatabase` para forzar la migración resolvió los dos fallos de respaldo/descarte; el test también se ajustó a los valores de configuración conservados por la migración (`Kallpa Soluciones`, `PEN`, `PRES`, `siguiente_numero = 1`).
- **`CatalogMigrationTest`:** al migrar de v1 a v5 hacía falta encadenar `Migration4To5` con un respaldo no-op; se añadió a `.addMigrations(...)`.
- **`SettingsMigrationTest.elIndiceUnicoImpideNumerosRepetidos`:** tras la migración v4→v5 la tabla `budget` queda vacía, así que insertar `'P-0001'` una sola vez no violaba el índice; ahora se inserta primero una fila y luego una segunda con el mismo número.
- **`BudgetFormDraft.decimalToUnits`:** el `.coerceAtLeast(0L)` impedía introducir horas negativas y, por tanto, comprobar el mensaje de validación; se retiró para que el validador reporte «Las horas no pueden ser negativas».
- **Semántica y visibilidad en tests Compose:** se añadieron `contentDescription` únicos a cada desglose de línea y a cada total del panel para evitar coincidencias ambiguas en `BudgetFormTest` y permitir aserciones con `assertExists()` cuando el nodo está fuera del viewport en pantallas con scroll (`totalesEnVivo`, `removerCostoFijo`, `BudgetSaveAsNewFormTest`).
- **`BudgetFormRotationTest.estadoSobreviveRotacion`:** en landscape el botón «Seleccionar cliente» queda fuera del viewport; el test hace `performScrollTo()` antes de pulsarlo tras rotar, y conserva la comprobación de cliente, líneas, cantidades, ganancia, descuento y costos fijos.
- **`SettingsScreenTest.abreConValoresPorDefecto`:** los campos monetarios «Tarifa por hora» e «Insumo papelería» se formatean con dos decimales (`0.00`) vía `CatalogPriceFormatter.formatPlain`; se actualizaron las expectativas.

## Conclusión

Spec 010 verificada en el working tree: implementación consistente con el plan y la spec, 70 tests unitarios y 124 instrumentados en verde, puerta local en verde y supersesión de 006/008 documentada. Queda pendiente la validación humana para commit/PR y, con él, el job de CI (`build` e `instrumented-test`) requerido para cerrar la spec (T31).
