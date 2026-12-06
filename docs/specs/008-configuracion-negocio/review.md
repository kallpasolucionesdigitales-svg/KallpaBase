# Review — 008 Configuración del negocio

- Fecha: 2026-12-06
- Rama: `feature/008-configuracion-negocio`
- Spec: [`spec.md`](spec.md)
- PR: [#20](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/20)
- Alcance revisado: implementación de producto, tests, migración 3→4, diagnóstico de CI y cierre documental de F-16 (`configuracion-negocio`).

## Verificación ejecutada

| Comando | Resultado | Evidencia |
| --- | --- | --- |
| `./gradlew --no-daemon compileDebugKotlin` | PASS | `BUILD SUCCESSFUL` |
| `./gradlew --no-daemon compileDebugAndroidTestKotlin` | PASS | `BUILD SUCCESSFUL` |
| `./gradlew --no-daemon test` | PASS | `BUILD SUCCESSFUL`; 64 tests unitarios, 0 failures, 0 errors, 0 skipped (`app/build/test-results/testDebugUnitTest/*.xml`) |
| `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` | PASS | `BUILD SUCCESSFUL`; lint `0 errors, 18 warnings, 1 hint`; APK debug generado en `app/build/outputs/apk/debug/app-debug.apk` |
| `./gradlew --no-daemon connectedAndroidTest` (AVD `KallpaBase_API37`) | PASS | `BUILD SUCCESSFUL`; 116 tests instrumentados, 0 failures, 0 errors, 0 skipped (`app/build/outputs/androidTest-results/connected/debug/*.xml`) |
| CI PR #20, run `47683768070` | PASS | «Build y checks estáticos» 2m3s y «Tests instrumentados (API 37)» 8m2s, ambos `success` |
| CI: logcat del runner | PASS | `run started: 116 tests` y `run finished: 116 tests, 0 failed, 0 ignored` (artefacto `instrumented-results`, `logcat-instrumented.txt`) |

## Cobertura de criterios de aceptación

| CA | Estado | Evidencia principal |
| --- | --- | --- |
| CA-1 Configuración visible y habilitada | Cumple | `SettingsScreenTest.abreConValoresPorDefecto`, `MainMenuTest.destinoConfiguracion_abreFormulario` |
| CA-2 Datos del emisor persistidos | Cumple | `SettingsRepositoryTest.guardaUnaSolaFilaYReemplazaValores`, `SettingsPersistenceTest.configuracionSobreviveReinicio` |
| CA-3 Nombre obligatorio | Cumple | `BusinessSettingsValidatorTest.nombreObligatorioYLongitud`, `SettingsFormTest.nombreInvalidoBloqueaGuardado` |
| CA-4 Email opcional válido | Cumple | `BusinessSettingsValidatorTest.emailOpcionalValido`, `SettingsFormTest.emailInvalidoBloqueaGuardado` |
| CA-5 Moneda se aplica donde corresponde | Cumple | `MoneyFormatterTest.formateaSegunConfiguracion`, `CurrencyDisplayTest.cambiaSimboloEnPantallas/monedaEnCatalogoConOtroSimbolo/monedaPorDefectoMantieneDolar` |
| CA-6 Impuesto y vigencia por defecto en nuevo presupuesto | Cumple | `BudgetDefaultsTest.prefillDesdeConfiguracion/presupuestoExistenteConservaSusValores`, `BudgetFormTest.formularioNuevoPrecargaImpuestoYVigencia`, `CurrencyDisplayTest.formularioNuevoUsaConfiguracionYMoneda` |
| CA-7 Validación de impuesto | Cumple | `BusinessSettingsValidatorTest.impuestoEnRango`, `SettingsFormTest.impuestoInvalidoBloqueaGuardado` |
| CA-8 Validación de vigencia | Cumple | `BusinessSettingsValidatorTest.vigenciaEnRango`, `SettingsFormTest.vigenciaInvalidaBloqueaGuardado` |
| CA-9 Numeración consecutiva | Cumple | `BudgetNumberGeneratorTest.secuenciaYFormato`, `BudgetNumberingTest.asignaNumerosConsecutivos` |
| CA-10 Numeración sin duplicados en concurrencia | Cumple | `BudgetNumberingTest.dosAltasConcurrentesNoDuplicanNumeros` |
| CA-11 Rollback no consume contador | Cumple | `BudgetNumberingTest.rollbackNoConsumeElContador` |
| CA-12 Editar/duplicar conservan o asignan número | Cumple | `BudgetNumberingRepositoryTest.editarConservaElNumeroAsignado/duplicarAsignaUnNumeroNuevo/guardarComoNuevoAsignaOtroNumeroSinTocarElOriginal` |
| CA-13 Siguiente número mayor al último asignado | Cumple | `BusinessSettingsValidatorTest.siguienteNumeroMayorAlUltimo`, `SettingsFormTest.siguienteNumeroInvalidoBloqueaGuardado` |
| CA-14 Prefijo válido | Cumple | `BusinessSettingsValidatorTest.prefijoValido`, `SettingsFormTest.prefijoInvalidoBloqueaGuardado` |
| CA-15 Documento incluye emisor y número | Cumple | `BudgetDocumentRendererTest.incluyeNumeroYEmisorConfigurados/renderPdfGeneraArchivoValido` |
| CA-16 Campos opcionales vacíos omitidos | Cumple | `BudgetDocumentRendererTest.omiteDatosOpcionalesVacios` |
| CA-17 Migración conserva datos y backfill | Cumple | `SettingsMigrationTest.migraV3AV4ConDefaultsYBackfill/elIndiceUnicoImpideNumerosRepetidos`, `CatalogMigrationTest`, `BudgetMigrationTest` actualizados con `MIGRATION_3_4` |
| CA-18 Rotación conserva y cancelar descarta | Cumple | `SettingsRotationTest.estadoSobreviveRotacion`, `SettingsScreenTest.cancelarDescartaCambios` |
| CA-19 Semántica accesible | Cumple | `SettingsScreenTest.semanticaAccesible` |
| CA-20 Puerta de calidad y regresión | Cumple | Gate local en verde + `connectedAndroidTest` completo en verde (116 tests) + CI del PR #20 en verde |

## Hallazgos y ajustes durante verificación

- **Detekt/ktlint**: se corrigieron hallazgos en `BudgetDao` (`TooManyFunctions` suprimido con justificación), `BusinessSettingsValidator` (complejidad/returns extraídos) y formato de tests/archivos nuevos. Sin hallazgos abiertos.
- **Migración 3→4**: el backfill se ajustó para leer IDs antes de actualizar y evitar mutar mientras se itera el cursor. El test de migración reveló que, tras backfill, `siguiente_numero` debe quedar en `N+1`; se corrigió la expectativa del test y la migración ya lo persistía correctamente.
- **`MainMenuTest`**: actualizado por habilitar Configuración (`Próximamente` pasa a 0, nuevo contentDescription y caso de apertura de pantalla).
- **Referencias de tests en `spec.md`**: se alinearon los nombres citados en los CA con los métodos reales de los tests (por ejemplo `migraV3AV4ConDefaultsYBackfill`, `dosAltasConcurrentesNoDuplicanNumeros`).
- **Cuelgue de CI en `connectedAndroidTest`**: los dos primeros runs se cancelaron sin llegar a ejecutar Gradle. La causa no era un test colgado sino el input `script` de `reactivecircus/android-emulator-runner`, que ejecuta cada línea con `sh -c`: la continuación `\` dejaba `adb logcat` en primer plano y Gradle nunca arrancaba. Se movió la lógica a `.github/scripts/instrumented-tests.sh`, invocado como una sola línea, con timeout por test (`timeout_msec=180000`), tope de 30 min para Gradle, logcat filtrado y subida de artefactos (`logcat-instrumented.txt`, resultados XML y `ps`/`dumpsys`). Con el arreglo, el run `47683768070` completó los 116 tests en 8m2s.
- **Guardas de CI permanentes**: se conservan `timeout-minutes: 60` en el job, el timeout por test de 3 min y el tope de Gradle como red de seguridad ante futuros cuelgues.

## Riesgos / notas

- El PR #20 quedó **verde y listo para merge**, pero no se mergeó: el merge es una decisión humana posterior.
- La verificación instrumentada se repitió localmente con la imagen exacta de CI (`android-37.0 google_apis` r08, `-gpu swiftshader_indirect`) y en CI; ambas corridas dan 116 tests, 0 fallos.
- La configuración se cachea en `MainScreen` por sesión (RNF-5). El cambio se refleja al guardar mediante callback; no hay observación reactiva Room Flow, lo cual es consistente con la decisión de spec.
- La numeración usa transacción Room + índice único; la prueba de concurrencia cubre dos altas concurrentes en el mismo proceso/DB de test.
- Los emuladores locales usados para la reproducción se detuvieron al finalizar.

## Conclusión

Implementación completa para la spec 008 con los 20 CA verificados y CI del PR #20 en verde. La spec queda `cerrado` a nivel documental; el merge del PR #20 queda pendiente de confirmación humana.
