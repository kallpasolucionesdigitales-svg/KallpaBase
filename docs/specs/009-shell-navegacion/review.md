# Revisión — 009 Shell y navegación principal v2

- Rama: `feature/009-shell-navegacion`
- Fecha: 2026-12-08
- Estado: verificado

## Resumen

Se reordena el primer nivel de navegación a `Clientes | Catálogo | Presupuestos | Configuración`, se retira `Operaciones` de la barra y se añade un `Home` con la marca Kallpa y la acción `Comenzar` antes del shell. `Catálogo` deja de ser una subpantalla del hub de `Presupuestos` y pasa a abrirse directo; `Presupuestos` abre su listado directamente y se elimina el hub y el «Volver al HUB». La navegación sigue por estado (`rememberSaveable`) sin `Navigation Compose`, y el «atrás» anidado de presupuestos se resuelve con `BackHandler`. No se añaden dependencias, no cambian repositorios, modelos ni migraciones, y se conservan las firmas públicas de las pantallas de las specs 002 a 008.

## Cobertura de criterios de aceptación

| CA | Verificación | Resultado |
| --- | --- | --- |
| CA-1 | `HomeScreenTest.muestraLogoYComenzar`, `HomeScreenTest.comenzarEntraAlShell`, `MainMenuTest.arranque_muestraShellConClientes` (instrumentados) | PASS |
| CA-2 | `MainMenuTest.menuInicial_cuatroDestinosSinOperaciones` | PASS |
| CA-3 | `MainMenuTest.catalogoAbreDirecto`; regresión catálogo (`Catalog*` instrumentados) | PASS |
| CA-4 | `MainMenuTest.presupuestosAbreListado`; regresión `BudgetListTest`/`BudgetListActionsTest` | PASS |
| CA-5 | `MainMenuTest.recorridoDestinosYTitulos` | PASS |
| CA-6 | `NavigationRotationTest.estadoSobreviveRotacion`; ajustes de rotación `CatalogSearchRotationTest`, `BudgetFormRotationTest`, `BudgetEditRotationTest`, `SettingsRotationTest`, `ClientSearchRotationTest` | PASS |
| CA-7 | `BackNavigationTest.anidadoVuelveAListaYPrimerNivelSale` | PASS |
| CA-8 | `MainMenuTest.barraSuperior_porDestino` | PASS |
| CA-9 | `MainMenuTest.semanticaAccesible` (+ `HomeScreenTest` marca/`Comenzar` accesibles) | PASS |
| CA-10 | Regresión specs 002–008 en `test` + `connectedAndroidTest` (solo ajustes de navegación de RNF-4) | PASS |
| CA-11 | Puerta local y `connectedAndroidTest` en verde | PASS |

## Cambios documentales de specs cerradas y roadmap

- `docs/ROADMAP.md`: F-25 pasa a `verificado` apuntando a `docs/specs/009-shell-navegacion/spec.md`; la tabla «Navegación principal» refleja el primer nivel `Clientes | Catálogo | Presupuestos | Configuración`, `Catálogo` como destino directo, `Presupuestos` con listado directo y `Operaciones` fuera de la barra mientras siga en Fase 2; las decisiones derivadas registran el `Home` con `Comenzar` y el «atrás» con `BackHandler`.
- `docs/specs/003-menu-principal/spec.md`: apéndice que registra el nuevo primer nivel, la salida de `Catálogo` del hub, el listado directo de `Presupuestos`, el `Home` y el «atrás» con `BackHandler`, sin reescribir sus CA cerrados.
- `docs/specs/005-catalogo-productos-servicios/spec.md`: apéndice que registra que `Catálogo` pasa a `MainDestination.CATALOG` y se compone directo, conservando la firma pública y la lógica de la spec 005.
- `docs/specs/006-crear-presupuesto/spec.md`: apéndice que registra la desaparición del hub y del «Volver al HUB», el listado directo y el «atrás» anidado, sin tocar las firmas públicas ni sus CA cerrados.
- `docs/specs/README.md`: la fila 009 queda en `verificado` (sin PR todavía).

## Verificación

- `git diff --check`: OK (sin errores de whitespace/patch).
- Auditoría estática de consistencia: OK (sin refs a `BudgetsHubScreen`/`BudgetSection.HUB|CATALOG`/`Volver al hub` en `app/src`; sin `Operaciones` en código; sin `navigation-compose`; firmas públicas preservadas; tests que lanzan `MainActivity` pulsan `Comenzar`).
- Puerta local: `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` → **BUILD SUCCESSFUL** en 59s (64 tasks: 5 executed, 59 up-to-date).
- Instrumentadas (intento 1): `./gradlew connectedAndroidTest` en `KallpaBase_API37(AVD) - 17` (`emulator-5554`) terminó con **exit code 143** durante `:app:connectedDebugAndroidTest`, sin `BUILD SUCCESSFUL/FAILED` ni reporte de tests en `app/build/outputs/androidTest-results/connected/debug/` (ejecución inconclusa; no se atribuye a un test concreto).
- Instrumentadas (reintento, evidencia válida): `./gradlew connectedAndroidTest` en `KallpaBase_API37(AVD) - 17` (`emulator-5554`) → **BUILD SUCCESSFUL** en 8m 53s (70 tasks: 1 executed, 69 up-to-date). Único aviso: warning conocido de `protobuf`/`sun.misc.Unsafe` (no fallo).

## Hallazgos

- **Corrección — firma de `HomeScreen`:** `ktlint` exige la firma corta en una sola línea (`fun HomeScreen(onStart: () -> Unit, modifier: Modifier = Modifier)`), no partida en varias.
- **Corrección — «atrás» asíncrono en Android 12+:** el `BackNavigationTest` no puede leer `isFinishing` justo después de `onBackPressedDispatcher.onBackPressed()`, porque `Activity.onBackPressed()` delega al sistema (`ActivityClient.onBackPressed`) y el cierre ocurre después. El test registra un `DefaultLifecycleObserver` y espera a `onStop`, resultado común tanto si la actividad termina como si la tarea pasa a segundo plano.
- **Corrección — detalle scrollable:** `NavigationRotationTest` y `BackNavigationTest` comprueban el encabezado visible `Detalle del presupuesto` en lugar de `Editar presupuesto`, que queda fuera del viewport por ser una pantalla con scroll.
- **Ajuste de tests por RNF-4:** `MainMenuTest` se reescribe (cuatro destinos, apertura directa y semántica), `BudgetsHubTest` se elimina, `BudgetListTest`/`BudgetListActionsTest` dejan de pasar `onBackClick`, y los tests de rotación que lanzan `MainActivity` pulsan `Comenzar` y navegan directo, sin el paso por el hub.
- **Incidencia de verificación (infra):** la primera corrida de `connectedAndroidTest` terminó con exit 143 sin reporte; el reintento en el mismo AVD completó en verde. Se registra la rerun como evidencia válida.

## Conclusión

Spec 009 verificada en el working tree: implementación consistente con el plan, puerta local en verde y `connectedAndroidTest` en verde en `KallpaBase_API37`. Queda pendiente commit/PR (CI del PR) para cierre.
