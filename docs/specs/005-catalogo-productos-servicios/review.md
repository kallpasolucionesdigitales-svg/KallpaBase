# Revisión — 005 Catálogo de productos/servicios

- Rama: `feature/005-catalogo-productos-servicios`
- Fecha: 2026-11-29
- Estado: cerrado

## Resumen

Se entrega el catálogo local de ítems reutilizables con precio en céntimos, alta/edición, baja lógica con confirmación, reactivación y búsqueda por descripción. El destino `Presupuestos` pasa a estar habilitado con un hub (`Catálogo` disponible y creación de presupuestos como `Próximamente`), y `Buscar` queda restringido a `Clientes`. La base migra de la versión 1 a la 2 conservando los clientes. No se añadieron dependencias.

## Cobertura de criterios de aceptación

| CA | Verificación | Resultado |
| --- | --- | --- |
| CA-1 | `BudgetsHubTest`, `MainMenuTest.destinoPresupuestos_habilitadoConHub` | verde |
| CA-2 | `CatalogListTest.listaVacia_muestraEstadoVacio` | verde |
| CA-3 | `CatalogRepositoryTest.listaOrdenadaPorDescripcion`, `CatalogListTest.listadoOrdenadoYFormateado` | verde |
| CA-4 | `CreateCatalogItemUseCaseTest.guardaConId`, `CatalogPriceFormatterTest.formateaConSimboloDolar`, `CatalogFormTest.altaValida_actualizaLista` | verde |
| CA-5 | `CatalogValidatorTest`, `CatalogFormTest.camposInvalidos_muestraErrores` | verde |
| CA-6 | `UpdateCatalogItemUseCaseTest.mantieneId`, `CatalogFormTest.edicion_actualizaLista` | verde |
| CA-7 | `DeactivateCatalogItemUseCaseTest`, `ReactivateCatalogItemUseCaseTest`, `CatalogDeactivateTest.desactivarReactivar`, `CatalogRepositoryTest.desactivacionNoBorraFila` | verde |
| CA-8 | `CatalogDeactivateTest.cancelar_noCambiaEstado` | verde |
| CA-9 | `SearchCatalogItemsUseCaseTest`, `CatalogSearchTest.busquedaYLimpiar` | verde |
| CA-10 | `CatalogSearchRotationTest.querySobreviveRotacion` | verde |
| CA-11 | `MainMenuTest.barraSuperior_porDestino`, regresión de `ClientSearchTest` sin cambios | verde |
| CA-12 | `CatalogMigrationTest.migraV1AV2ConservandoClientes`, `CatalogPersistenceTest.altaYDesactivacionSobrevivenReinicio` | verde |
| CA-13 | Puerta local y `connectedAndroidTest` completos | verde |

## Cambios documentales de specs cerradas y roadmap

- `docs/specs/003-menu-principal/spec.md`: nota en riesgos que registra la habilitación del destino `Presupuestos` con hub por la spec 005, la restricción de `Buscar` a `Clientes` y la permanencia de `Operaciones`/`Configuración` deshabilitados.
- `docs/ROADMAP.md`: F-03 pasa a `MVP` / `verificado` y la tabla de navegación muestra `Presupuestos` habilitado con hub, indicando que la entrada de creación sigue en `Próximamente` hasta F-04.
- `docs/specs/README.md` y `docs/specs/005-catalogo-productos-servicios/spec.md`: estado `verificado` tras la ejecución de la puerta; `plan.md` ya no indica que la sincronización del roadmap quedaba pendiente de otro agente.

## Verificación

- Unitarias: **24 tests, 0 fallos, 0 errores, 0 omitidos** en 13 clases (12 tests nuevos del catálogo más la regresión de clientes), ejecutados con `./gradlew test` / `:app:testDebugUnitTest`.
- Instrumentadas: `./gradlew connectedAndroidTest` en `KallpaBase_API37` → **43 tests, 0 fallos, 0 omitidos** (6m32.65s de ejecución de tests; `BUILD SUCCESSFUL in 7m 29s`). Incluye los tests sin cambios de las specs 002, 003 y 004.
- Puerta local: `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` → **BUILD SUCCESSFUL in 1m 26s** (64 tareas: 21 ejecutadas y 43 al día), con `ktlintCheck`, `detekt`, `lint`, `test` y `assembleDebug` en verde.
- CI del PR #16: run `46270932705` → **success**; jobs "Build y checks estáticos" (2m1s) y "Tests instrumentados (API 37)" (6m3s), ambos en verde.
- Merge: PR #16 mergeado en `main` con merge commit `382ce84dfb8fe5bbcc248162e3350ff9e76b01d2`.

## Hallazgos

- **Informativo — herramientas:** Gradle 9 no acepta `--tests` en las tareas lifecycle `test` / `connectedAndroidTest`; se usaron `:app:testDebugUnitTest --tests ...` y `-Pandroid.testInstrumentationRunnerArguments.class=...` para las verificaciones por clase, y los comandos canónicos sin filtro para las puertas completas.
- **Informativo — compatibilidad:** se añadió `EmptyCatalogRepository` como valor por defecto de `catalogRepository` en `MainScreen` para que `ClientSearchTest` (spec 004) siga ejecutándose sin modificación, tal como exige RNF-6. `MainActivity` y `MainMenuTest` pasan explícitamente el repositorio real/fake.
- **Informativo — rotación:** tras girar, los nodos de semántica del compose pueden aparecer con bounds cero; `CatalogSearchRotationTest` usa `waitUntil` + `assertExists` sobre el filtro, el mismo patrón que `ClientSearchRotationTest` de la spec 004, además de comprobar el valor conservado del campo.
- **Informativo — calidad:** la puerta detectó y se corrigieron un `ReturnCount` de detekt en `CatalogPriceFormatter.parseCents` (reescrito como cadena `runCatching`/`takeIf` sin cambiar la semántica) y varios avisos de ktlint por longitud y ajuste de argumentos en `CatalogState` y tests instrumentados. No se suprimieron reglas ni se añadieron dependencias.
- **Sin cambios prohibidos:** no se modificaron `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml` ni los tests de clientes; `MainMenuTest` es el único test previo ajustado.

## Conclusión

Los 13 criterios de aceptación (CA-1 a CA-13) se cumplen con la evidencia indicada: puerta local en verde, 43 tests instrumentados sin fallos y CI del PR #16 en verde. La spec 005 queda `cerrada` con PR #16 y merge commit `382ce84dfb8fe5bbcc248162e3350ff9e76b01d2`.
