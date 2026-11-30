# Revisión — 006 Crear presupuesto

- Rama: `feature/006-crear-presupuesto`
- Fecha: 2026-11-29
- Estado: cerrado

## Resumen

Se habilita la creación de presupuestos desde el hub y desde la ficha de cliente, con líneas tomadas del catálogo, cálculo determinista en céntimos, descuento e impuesto globales, estados con vencimiento derivado y entrega por PDF, imagen, email y WhatsApp. La base pasa a la versión 3 con `MIGRATION_2_3`, conservando clientes e ítems. Se añade `androidx-core-ktx` para `FileProvider` y `drawToBitmap`; el estado `enviado` se fija solo tras confirmación explícita. El cambio se publicó en el PR #17 y se mergeó en `main` (`56ccb5a`).

## Cobertura de criterios de aceptación

| CA | Verificación | Resultado |
| --- | --- | --- |
| CA-1 | `BudgetsHubTest`, `MainMenuTest.destinoPresupuestos_conCreacionHabilitada` | verde (`connectedAndroidTest`) |
| CA-2 | `BudgetFormTest.seleccionaClienteExistente` | verde (`connectedAndroidTest`) |
| CA-3 | `ClientDetailBudgetTest.creaPresupuestoDesdeFicha`, regresión de `ClientDetailTest` | verde (`connectedAndroidTest`) |
| CA-4 | `BudgetFormTest.lineaConSnapshotDelProducto`, `BudgetValidatorTest.cantidadValida` | verde |
| CA-5 | `BudgetCalculatorTest.calculaFilaGorraConTarifaCanonica` | verde (`./gradlew test`) |
| CA-6 | `BudgetCalculatorTest.calculaFilaAnotadorConCantidad` | verde (`./gradlew test`) |
| CA-7 | `BudgetCalculatorTest.montoFinalConDescuentoEImpuesto` | verde (`./gradlew test`) |
| CA-8 | `BudgetPriceOverrideTest.precioMayorConAviso`, `BudgetFormTest.precioManualConAviso` | verde |
| CA-9 | `BudgetValidatorTest.cantidadYPrecioInvalidos`, `BudgetFormTest.camposInvalidos_muestraErrores` | verde |
| CA-10 | `BudgetStateMachineTest.transicionesValidas`, `BudgetDetailTest.accionesPorEstado` | verde |
| CA-11 | `BudgetExpirationTest.venceSoloDesdeEnviado` | verde (`./gradlew test`) |
| CA-12 | `BudgetShareIntentFactoryTest.construyeIntents`, `BudgetSendDialogTest.sinAppNoMarcaEnviado` | verde (`connectedAndroidTest`) |
| CA-13 | `BudgetPdfWriterTest.generaPdfValido` | verde (`connectedAndroidTest`) |
| CA-14 | `BudgetCaptureTest.generaImagenNoVacia` | verde (`connectedAndroidTest`) |
| CA-15 | `BudgetMigrationTest.migraV2AV3ConservandoDatos`, `BudgetPersistenceTest.presupuestoSobreviveReinicio` | verde (`connectedAndroidTest`) |
| CA-16 | `BudgetListTest.listadoFiltradoPorCliente` | verde (`connectedAndroidTest`) |
| CA-17 | `BudgetFormRotationTest.estadoSobreviveRotacion` | verde (`connectedAndroidTest`) |
| CA-18 | Aserciones de semántica en `BudgetsHubTest`, `BudgetFormTest` y `BudgetDetailTest` | verde (`connectedAndroidTest`) |
| CA-19 | Regresión de specs 002, 003 y 005; `ClientDetailBudgetTest` y ajuste de `MainMenuTest` | verde (`connectedAndroidTest`) |
| CA-20 | Puerta local y `connectedAndroidTest` | verde |

## Cambios documentales de specs cerradas y roadmap

- `docs/ROADMAP.md`: F-04, F-05, F-07, F-08 (alcance mínimo), F-09, F-10 y la nueva F-24 pasan a `MVP` y apuntan a la spec 006; F-06 queda como siguiente funcionalidad. La tabla «Navegación principal» refleja el hub con `Catálogo` y `Presupuestos` habilitados y la decisión «PDF y envío» ya no los sitúa en Fase 2.
- `docs/specs/003-menu-principal/spec.md`: apéndice que registra la habilitación de la creación dentro del hub sin añadir un quinto destino; `Operaciones` y `Configuración` siguen deshabilitados.
- `docs/specs/004-listado-busqueda-clientes/spec.md`: apéndice que registra `Nuevo presupuesto` en la ficha, con el cliente preseleccionado y sin tocar sus datos.
- `docs/specs/005-catalogo-productos-servicios/spec.md`: apéndice que registra las seis columnas nuevas y `MIGRATION_2_3`, sin cambios en el alta, edición ni desactivación.
- `docs/specs/README.md` e índice: la fila 006 pasa a `cerrado` con enlace al PR #17.

## Verificación

- Unitarias: **39 tests, 0 fallos, 0 errores, 0 omitidos** (`./gradlew test` / `:app:testDebugUnitTest`).
- Puerta local: `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` → **BUILD SUCCESSFUL in 1m 4s** (64 tareas: 3 ejecutadas y 61 al día), con `ktlintCheck`, `detekt`, `lint`, `test` y `assembleDebug` en verde.
- Instrumentadas: `./gradlew --no-daemon connectedAndroidTest` en `KallpaBase_API37` → **BUILD SUCCESSFUL in 4m 5s**, **62 tests, 0 fallos, 0 errores, 0 omitidos**. Una ejecución intermedia quedó invalidada porque el emulador se desconectó (`adb: device offline`); se reinició el AVD y la ejecución final fue verde.
- `git diff --check`: limpio.
- CI del PR #17 (run `46310981603`): "Build y checks estáticos" en 3m0s y "Tests instrumentados (API 37)" en 7m4s, ambos en verde. Merge en `main` como `56ccb5a`.

## Hallazgos

- **Corrección — compatibilidad Compose 1.13:** `performTextClearance()` devuelve `Unit`, por lo que no se encadena con `performTextInput()`; se separan las llamadas en los tests del formulario.
- **Corrección — semántica duplicada:** el botón del hub y la pestaña inferior compartían `contentDescription = "Presupuestos, disponible"`. El botón pasa a `"Abrir presupuestos"` para que los localizadores sean inequívocos.
- **Corrección — migración en test:** `CatalogMigrationTest` registra también `MIGRATION_2_3`; sin ella Room exige una ruta 1→3 al abrir una base v1. Es la única modificación a un test de una spec cerrada, documentada en RNF-8 y CA-19.
- **Corrección — estado de detalle:** `BudgetDetailTest` usa un único `setContent` con un `MutableStateFlow` que selecciona el presupuesto; la API v2 de `createComposeRule` no permite varias llamadas a `setContent` en un mismo test.
- **Corrección — rotación:** `BudgetFormRotationTest` usa la `MainActivity` real con repositorios Room sembrados, como los tests de rotación existentes, en lugar de llamar a `setContent` sobre una actividad que ya publicó contenido.
- **Corrección — guardado en el formulario:** el botón `Guardar presupuesto` queda fuera del viewport al añadir líneas; los tests lo alcanzan con `performScrollTo()` antes de `performClick()`. Sin el desplazamiento, el nodo tenía límites cero y el clic no llegaba a `state.save`.
- **Corrección — estabilidad del state holder en tests:** `rememberTestBudgetState` recuerda el `BudgetSharer` y el `BudgetClock` inyectados para que una recomposición no reconstruya `BudgetState` y descarte el borrador.
- **Determinismo:** los importes se guardan en céntimos `Long` y se calculan con `BigDecimal`/`HALF_UP`; la notación `$6.500,00` de los CA es ilustrativa y la app usa el formateador global `$6500.00`, según lo confirmado en `plan.md`.

## Conclusión

Los 20 criterios de aceptación están verificados y las 20 tareas completadas. El PR #17 fue mergeado en `main` (`56ccb5a`) con CI en verde, por lo que la spec pasa a `cerrado`.
