# Review — 007 Editar y duplicar presupuestos

- Fecha: 2026-12-02
- Rama: `feature/007-editar-duplicar-presupuestos`
- Revisor: agente de implementación + revisión SDD
- Alcance revisado: `spec.md`, `plan.md`, `tasks.md`, código de producción, tests unitarios e instrumentados y artefactos de la puerta local y de `connectedAndroidTest`. No se hizo commit ni push.

## Resumen

La implementación cubre los 18 criterios de aceptación y corrige los hallazgos de la revisión anterior. La suite queda en **84 tests instrumentados, 0 fallos**, **48 tests unitarios, 0 fallos**, y la puerta `ktlintCheck detekt lint test assembleDebug` termina en `BUILD SUCCESSFUL` con detekt 0 hallazgos y lint 0 errores.

Correcciones aplicadas:

1. `Guardar como nuevo` usa `BudgetFormDraft.toNewBudget()`, que genera un `id` nuevo por línea, y recarga el draft desde la copia para que una edición posterior no reutilice identificadores del original.
2. `duplicate()` persiste primero y solo después muta el formulario y navega; un fallo muestra `No se pudo duplicar el presupuesto` sin tocar `draft`, `editingBudgetId` ni el listado.
3. La vigencia se valida como campo (`vigenciaText` + `vigenciaError`) y su error se muestra junto al campo, igual que cantidad y precio.
4. `isSaving` protege `save`, `saveAsNew` y `duplicate` contra doble disparo y errores de persistencia; los botones se deshabilitan mientras se guarda.
5. `BudgetPdfWriterTest.pdfReflejaEdicion` usa el mapper real `budgetDocumentData()` compartido con la exportación.
6. `plan.md`, `spec.md`, `tasks.md` y este `review.md` reflejan el comportamiento real (`Editar` oculto, `MainMenuTest` sin cambios).

## Hallazgos

### Bloqueante

Ninguno.

### Alto

Ninguno.

### Medio

Ninguno.

### Bajo

Ninguno abierto.

### Resueltos respecto de la revisión anterior

| Severidad previa | Hallazgo | Corrección | Evidencia |
| --- | --- | --- | --- |
| Bloqueante | `saveAsNew()` reutilizaba ids de línea y Room re-parentaba las líneas del original | `BudgetFormDraft.toNewBudget()` con `UUID` por línea + `setDraft(copy.toDraft())` tras guardar | `BudgetSaveAsNewRepositoryTest.guardarComoNuevoNoMueveLineasDelOriginal` y `guardarDeNuevoLaCopiaConservaOriginal` |
| Alto | `duplicate()` mutaba la UI antes de persistir y sin manejo de error | Persistencia primero, callback `onDuplicated` y `runCatching` con mensaje | `BudgetDuplicateFailureTest.falloNoNavegaNiMutaFormulario` |
| Medio | Vigencia normalizada de forma silenciosa y validada por `uiState.message` | `vigenciaText` en el draft, `vigenciaError` en `BudgetValidationResult`, error junto al campo | `BudgetEditValidatorTest.camposInvalidosBloqueanGuardado`, `BudgetEditFormTest.vigenciaInvalidaBloqueaGuardado` |
| Bajo | `saveAsNew()` sin guardia de doble disparo | `isSaving` en `BudgetUiState` y botones deshabilitados | `BudgetSaveAsNewGuardTest.dobleDisparoGuardaUnaSolaCopia` |
| Bajo | Test PDF reimplementaba `documentData` | Mapper puro `budgetDocumentData()` reutilizado por `BudgetState` y por el test | `BudgetPdfWriterTest.pdfReflejaEdicion` |
| Bajo | CA-13: plan hablaba de deshabilitar `Editar` | `Editar` se oculta fuera de `borrador`; `plan.md` y `spec.md` alineados con RF-1/CA-6 | `BudgetDetailActionsTest.sinEditarFueraDeBorrador` |
| Bajo | T23 declaraba un cambio inexistente en `MainMenuTest` | T23 corregida; solo se añadió un test en `BudgetDetailTest` | `tasks.md:25` |

## Cobertura de criterios de aceptación

| CA | Estado | Evidencia | Nota |
| --- | --- | --- | --- |
| CA-1 | Cumple | `BudgetEditFormTest.editaBorradorPrecargado` | Cliente, cantidad, descuento, impuesto y vigencia precargados; `editingBudgetId` correcto. |
| CA-2 | Cumple | `BudgetEditRepositoryTest.guardarMismoIdRecalcula`; `BudgetTotalsRecalculationTest.recalculaTrasEditar` | Mismo `id`, un solo registro y totales recalculados en céntimos. |
| CA-3 | Cumple | `BudgetEditFormTest.cancelarConservaOriginal` | No se persiste y el original conserva cantidad y cliente. |
| CA-4 | Cumple | `BudgetEditValidatorTest.camposInvalidosBloqueanGuardado`; `BudgetEditFormTest.erroresBloqueanGuardado` y `vigenciaInvalidaBloqueaGuardado` | Cantidad, precio manual y vigencia bloquean el guardado con mensaje de campo. |
| CA-5 | Cumple | `BudgetEditRepositoryTest.edicionNoTocaFechasNiEstado` | Se conservan estado y fechas. |
| CA-6 | Cumple | `BudgetEditPolicyTest.soloBorradorEditable`; `BudgetDetailActionsTest.sinEditarFueraDeBorrador` | Siete estados cubiertos; `Editar` no se renderiza fuera de borrador. |
| CA-7 | Cumple | `BudgetDuplicateUseCaseTest.duplicaSinTocarOriginal`; `BudgetDuplicateTest.confirmacionCreaBorrador` | Copia persistida antes de abrir el formulario; original intacto. |
| CA-8 | Cumple | `BudgetDuplicateMapperTest.copiaCompletaIndependiente` | Copia snapshot, fechas y ids nuevos. |
| CA-9 | Cumple | `BudgetDuplicateRepositoryTest.lineasSinReferenciasCompartidas` | Editar la copia no altera el original en Room. |
| CA-10 | Cumple | `BudgetDuplicateUseCaseTest.duplicaVencidoComoBorrador`; `BudgetDetailActionsTest.duplicadoOfreceAccionesDeBorrador` | El duplicado nace como borrador sin fecha de envío. |
| CA-11 | Cumple | `BudgetPdfWriterTest.pdfReflejaEdicion` | Usa `budgetDocumentData()` real; cabecera `%PDF-` y totales editados. |
| CA-12 | Cumple | `BudgetEditRotationTest.estadoSobreviveRotacion` y `dialogoDuplicadoSobreviveRotacion` | Rotación real con `ActivityScenario`; draft y diálogo conservados. |
| CA-13 | Cumple | `BudgetDetailActionsTest`, `BudgetListActionsTest`; `plan.md`/`spec.md` alineados | `Editar` oculto fuera de borrador; etiquetas accesibles en las acciones visibles. |
| CA-14 | Cumple | `BudgetDuplicateRepositoryTest.transaccionAtomica` | Fallo forzado en la segunda línea sin cabecera ni líneas huérfanas. |
| CA-15 | Cumple | Regresión completa en verde | 84 tests instrumentados sin fallos; `MainMenuTest` sin cambios. |
| CA-16 | Cumple | Ver sección Verificación | Gate local y suite instrumentada en verde. |
| CA-17 | Cumple | `BudgetSaveAsNewUseCaseTest.guardaCopiaSinTocarOriginal`; `BudgetSaveAsNewFormTest.creaCopiaDesdeFormulario`; `BudgetSaveAsNewRepositoryTest` | Ids de línea nuevos, draft recargado y original con sus líneas y totales intactos en Room. |
| CA-18 | Cumple | `BudgetSnapshotRefreshTest`; `BudgetEditFormTest.actualizarDesdeCatalogo` | Conserva cantidad y precio manual; mensaje si el ítem está inactivo. |

## Verificación

| Comando | Resultado | Evidencia |
| --- | --- | --- |
| `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` | PASS | `BUILD SUCCESSFUL`; detekt `0 number of total findings`; lint `0 errors, 17 warnings, 1 hint`; 48 tests unitarios con `failures="0" errors="0"`; `app/build/outputs/apk/debug/app-debug.apk` generado. |
| `./gradlew --no-daemon connectedAndroidTest` en `KallpaBase_API37` | PASS | `TEST-KallpaBase_API37(AVD) - 17.xml`: `<testsuites tests="84" failures="0" errors="0" skipped="0">`. Incluye los tests nuevos `BudgetSaveAsNewRepositoryTest`, `BudgetDuplicateFailureTest` y `BudgetSaveAsNewGuardTest`. |

Comprobaciones adicionales:

- Room permanece en `version = 3`; solo `MIGRATION_1_2` y `MIGRATION_2_3`, sin `MIGRATION_3_4`.
- `gradle/libs.versions.toml` no cambió; no hay dependencias nuevas ni literales de versión.
- `git status` solo muestra fuentes, tests y documentación de la spec; `build/` está ignorado, sin secretos, keystore ni `local.properties`.
- Se mantiene `minSdk 24`, Material 3 y `createComposeRule`/`createAndroidComposeRule` API v2; no se introducen ViewModel, Hilt ni `Navigation Compose`.
- `BudgetFormDraft` sigue siendo `Serializable`; `vigenciaText` se conserva al rotar.

## Conclusión

La spec 007 **queda cerrada**. No quedan hallazgos abiertos y los 18 CA tienen evidencia automatizada. El PR [#19](https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/19) se mergeó en `main` (`fd754e8`) con los dos jobs de `Android CI` en verde en el run `46778863436` (`Build y checks estáticos` 2m32s e `Tests instrumentados (API 37)` 8m16s).

Riesgo residual menor: si la composición se destruye mientras un guardado está en curso, `rememberCoroutineScope` cancela la corrutina; Room mantiene la transacción atómica y el estado se reconstruye al volver, pero no hay reintento automático. No afecta a los CA y queda fuera del alcance de esta spec.
