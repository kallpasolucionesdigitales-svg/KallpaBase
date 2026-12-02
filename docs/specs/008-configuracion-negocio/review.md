# Review — 008 Configuración del negocio

- Fecha: 2026-12-02
- Rama: `feature/008-configuracion-negocio`
- Spec: [`spec.md`](spec.md)
- Alcance revisado: implementación de producto y tests para F-16 (`configuracion-negocio`), sin commit ni push.

## Verificación ejecutada

| Comando | Resultado | Evidencia |
| --- | --- | --- |
| `./gradlew --no-daemon compileDebugKotlin` | PASS | `BUILD SUCCESSFUL` |
| `./gradlew --no-daemon compileDebugAndroidTestKotlin` | PASS | `BUILD SUCCESSFUL` |
| `./gradlew --no-daemon test` | PASS | `BUILD SUCCESSFUL`; 64 tests unitarios, 0 failures, 0 errors, 0 skipped (`app/build/test-results/testDebugUnitTest/*.xml`) |
| `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` | PASS | `BUILD SUCCESSFUL`; lint `0 errors, 18 warnings, 1 hint`; APK debug generado en `app/build/outputs/apk/debug/app-debug.apk` |
| `./gradlew --no-daemon connectedAndroidTest` (AVD `KallpaBase_API37`) | PASS | `BUILD SUCCESSFUL`; 116 tests instrumentados, 0 failures, 0 errors, 0 skipped (`app/build/outputs/androidTest-results/connected/debug/*.xml`) |

## Cobertura de criterios de aceptación

| CA | Estado | Evidencia principal |
| --- | --- | --- |
| CA-1 Configuración visible y habilitada | Cumple | `MainMenuTest.destinoConfiguracion_abreFormulario`, `SettingsScreenTest.abreConValoresPorDefecto` |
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
| CA-13 Prefijo válido | Cumple | `BusinessSettingsValidatorTest.prefijoValido`, `SettingsFormTest.prefijoInvalidoBloqueaGuardado` |
| CA-14 Siguiente número mayor al último asignado | Cumple | `BusinessSettingsValidatorTest.siguienteNumeroMayorAlUltimo`, `SettingsFormTest.siguienteNumeroInvalidoBloqueaGuardado` |
| CA-15 Documento incluye emisor y número | Cumple | `BudgetDocumentRendererTest.incluyeNumeroYEmisorConfigurados/omiteDatosOpcionalesVacios/renderPdfGeneraArchivoValido` |
| CA-16 PDF conservado | Cumple | `BudgetPdfWriterTest.generaPdfValido/pdfReflejaEdicion` (regresión) |
| CA-17 Migración conserva datos y backfill | Cumple | `SettingsMigrationTest.migraV3AV4ConDefaultsYBackfill/elIndiceUnicoImpideNumerosRepetidos`, `CatalogMigrationTest`, `BudgetMigrationTest` actualizados con `MIGRATION_3_4` |
| CA-18 Rotación conserva configuración | Cumple | `SettingsRotationTest.estadoSobreviveRotacion` |
| CA-19 Semántica accesible | Cumple | `SettingsScreenTest.semanticaAccesible` |
| CA-20 Puerta de calidad y regresión | Cumple | Gate local en verde + `connectedAndroidTest` completo en verde (116 tests) |

## Hallazgos y ajustes durante verificación

- **Detekt/ktlint**: se corrigieron hallazgos en `BudgetDao` (`TooManyFunctions` suprimido con justificación), `BusinessSettingsValidator` (complejidad/returns extraídos) y formato de tests/archivos nuevos. Sin hallazgos abiertos.
- **Migración 3→4**: el backfill se ajustó para leer IDs antes de actualizar y evitar mutar mientras se itera el cursor. El test de migración reveló que, tras backfill, `siguiente_numero` debe quedar en `N+1`; se corrigió la expectativa del test y la migración ya lo persistía correctamente.
- **`MainMenuTest`**: actualizado por habilitar Configuración (`Próximamente` pasa a 0, nuevo contentDescription y caso de apertura de pantalla).

## Riesgos / notas

- No se ejecutó CI de PR (no se hizo commit/push). Falta crear/actualizar PR y verificar checks verdes.
- Los tests instrumentados se ejecutaron en emulador `KallpaBase_API37` arrancado localmente para la verificación; el proceso del emulador se detuvo al finalizar.
- La configuración se cachea en `MainScreen` por sesión (RNF-5). El cambio se refleja al guardar mediante callback; no hay observación reactiva Room Flow, lo cual es consistente con la decisión de spec.
- La numeración usa transacción Room + índice único; la prueba de concurrencia cubre dos altas concurrentes en el mismo proceso/DB de test.

## Conclusión

Implementación funcionalmente completa para la spec 008 según los CA verificados localmente. Queda pendiente el flujo de PR/CI y cierre formal (`verificado`/`cerrado`) cuando el PR esté verde.
