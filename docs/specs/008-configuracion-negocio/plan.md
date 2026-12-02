# Plan técnico — 008 Configuración del negocio

- Estado: verificado
- Rama: `feature/008-configuracion-negocio`
- Fecha: 2026-12-01
- Spec: [`spec.md`](spec.md)

## Decisiones

- **Persistencia en Room, no DataStore.** Se añade una tabla de una sola fila `business_settings` (`id = 1`) al mismo `KallpaDatabase`. La numeración necesita leer el contador y guardar el presupuesto en la misma transacción; DataStore no participa de la transacción de Room y obligaría a una compensación manual. Es la única fuente de verdad local y sobrevive al cierre de la app.
- **Numeración dentro del DAO con `@Transaction`.** `BudgetDao.saveNewBudget` lee `numero_prefijo` y `siguiente_numero`, calcula el número con `BudgetNumberGenerator`, inserta cabecera y líneas e incrementa el contador en una sola transacción. Así se conserva la interfaz `BudgetRepository` y el constructor actual `RoomBudgetRepository(dao, clock)`, y no hay que tocar los siete puntos de construcción existentes ni los fakes. El índice único `index_budget_numero` actúa como red de seguridad.
- **El número vive en `Budget` con valor por defecto vacío.** `Budget.numero: String = ""` y `BudgetEntity.numero` con `@Index(unique = true)`. Un `numero` vacío significa "presupuesto nuevo": el repositorio llama a `saveNewBudget`. Editar conserva el número (`applyTo` lo copia del original); duplicar y `Guardar como nuevo` lo dejan vacío para que se asigne uno nuevo. Los fakes y previews existentes siguen compilando por el valor por defecto.
- **Formato continuo `<prefijo>-<secuencia>`.** Secuencia de al menos 4 dígitos (`P-0001`, `P-10000`), sin reinicio anual en el MVP. Es determinista, cabe en el ancho del PDF actual y evita decidir ahora el reinicio por año, que queda como decisión abierta de la spec.
- **Moneda como catálogo cerrado `CurrencyOption`.** Enum con `codigo`, `simbolo`: `USD`/`$`, `PEN`/`S/`, `ARS`/`$`, `EUR`/`€`, `BOB`/`Bs`, `BRL`/`R$`. Se persisten código y símbolo; si el código guardado no existe se cae a `USD`. El valor por defecto `USD`/`$` mantiene las salidas y los tests actuales.
- **`MoneyFormatter` delega en `CatalogPriceFormatter`.** Nuevo tipo de dominio con `symbol` (`format(cents)` y `formatPlain(cents)`), cuyo valor por defecto reproduce exactamente `$12.50` y `12.50`. `formatPlain` sustituye los `removePrefix("$")` de `CatalogState` y `BudgetFormDraft`, que hoy se romperían con otro símbolo. `CatalogPriceFormatter` y su test quedan intactos como implementación base.
- **Configuración tipada + entrada de formulario.** `BusinessSettings` guarda valores ya normalizados (`impuestoBps`, `vigenciaDias`, `siguienteNumero`, `moneda`); `BusinessSettingsInput` conserva los textos crudos del formulario y se convierte con `BusinessSettingsValidator`, que devuelve errores por campo con los mensajes exactos de la spec. Los campos opcionales vacíos se guardan como cadena vacía.
- **Precarga solo en formularios nuevos.** `BudgetState` recibe `settings: BusinessSettings = BusinessSettings.Default` y `moneyFormatter: MoneyFormatter = MoneyFormatter.Default`; `newForm` crea el borrador con impuesto y vigencia configurados. Editar parte de `Budget.toDraft()` y no aplica defaults. La configuración no se vuelve a consultar por recomposición.
- **Caché de configuración en `MainScreen`.** `MainScreen` recibe `settingsRepository: BusinessSettingsRepository = EmptyBusinessSettingsRepository`, carga una vez con `LaunchedEffect` y actualiza la caché mediante `onSaved` de la pantalla de configuración. Evita consultas repetidas y permite que los cambios se apliquen sin reiniciar.
- **Documento sin nuevas dependencias.** `BudgetDocumentData` gana `numero` y campos de emisor con valores por defecto para no romper `BudgetPdfWriterTest`; el renderer omite las líneas vacías. La verificación de contenido se hace sobre `budgetDocumentData` (datos estructurados) y sobre la validez del PDF/imagen, porque no se añade una librería de extracción de texto PDF.
- **Sin dependencias nuevas.** `room-ktx` ya está declarado y cubre las transacciones de Room. `gradle/libs.versions.toml` no cambia.

## Archivos a crear o modificar

### Dominio (crear)

- `app/src/main/java/com/kallpa/base/domain/BusinessSettings.kt`: `BusinessSettings` (`id`, emisor, `CurrencyOption`, `impuestoBps`, `vigenciaDias`, `numeroPrefijo`, `siguienteNumero`), `CurrencyOption` y `BusinessSettings.Default` (`USD`/`$`, `0`, `7`, `P`, `1`, emisor vacío).
- `app/src/main/java/com/kallpa/base/domain/BusinessSettingsValidator.kt`: `BusinessSettingsInput` (textos del formulario), `BusinessSettingsValidation` (errores por campo e `isValid`), `validate(input, maxAssignedSequence)` y conversión a `BusinessSettings`. Mensajes exactos de RF-13.
- `app/src/main/java/com/kallpa/base/domain/MoneyFormatter.kt`: `MoneyFormatter(symbol)` con `format` y `formatPlain`; `MoneyFormatter.Default` con `$`.
- `app/src/main/java/com/kallpa/base/domain/BudgetNumberGenerator.kt`: `format(prefix, sequence)` con `padStart(4, '0')` y `sequenceOf(numero)` tolerante a nulos o formatos ajenos.

### Datos (crear)

- `app/src/main/java/com/kallpa/base/data/local/BusinessSettingsEntity.kt`: entidad `business_settings` con columnas de RF-2 a RF-6 y mapeos `toEntity` / `toDomain` (código de moneda desconocido → `USD`).
- `app/src/main/java/com/kallpa/base/data/local/BusinessSettingsDao.kt`: `get()` por `id = 1`, `save()` con `@Insert(REPLACE)` y `@Query` de apoyo para la numeración.
- `app/src/main/java/com/kallpa/base/data/BusinessSettingsRepository.kt`: interfaz `get()`, `save()`, `maxAssignedSequence()`; `EmptyBusinessSettingsRepository` para previews y tests.
- `app/src/main/java/com/kallpa/base/data/RoomBusinessSettingsRepository.kt`: usa `BusinessSettingsDao` y `BudgetDao`; `get()` devuelve `Default` si falta la fila; `maxAssignedSequence()` calcula el máximo con `BudgetNumberGenerator.sequenceOf` sobre los números existentes.

### UI de configuración (crear)

- `app/src/main/java/com/kallpa/base/ui/settings/SettingsUiState.kt`: `SettingsUiState(isLoading, input, validation, isSaving, message)` y `SettingsInput` serializable para `rememberSaveable`.
- `app/src/main/java/com/kallpa/base/ui/settings/SettingsState.kt`: `@Stable` con `load()`, `onFieldChange`, `onCurrencyChange`, `onSave`, `onCancel`; valida antes de persistir y notifica `onSaved(settings)`.
- `app/src/main/java/com/kallpa/base/ui/settings/RememberSettingsState.kt`: `rememberSettingsState(repository, onSaved)` con `rememberCoroutineScope` y `LaunchedEffect`.
- `app/src/main/java/com/kallpa/base/ui/settings/SettingsScreen.kt`: `Scaffold`/`Column` con secciones `Datos del negocio`, `Moneda`, `Impuesto por defecto`, `Vigencia por defecto`, `Numeración`, campos `OutlinedTextField`, selector de moneda, `Guardar` y `Cancelar`, errores y semántica accesible.

### Main (modificar)

- `app/src/main/java/com/kallpa/base/domain/Budget.kt`: `numero: String = ""`.
- `app/src/main/java/com/kallpa/base/domain/BudgetEditing.kt`: `duplicate` pone `numero = ""`; ningún otro campo cambia.
- `app/src/main/java/com/kallpa/base/data/local/BudgetEntity.kt`: `numero` y `@Index(value = ["numero"], unique = true)`, mapeos en ambos sentidos.
- `app/src/main/java/com/kallpa/base/data/local/BudgetDao.kt`: `@Transaction saveNewBudget(budget, items)` (lee prefijo y contador, asigna `BudgetNumberGenerator.format`, guarda y suma 1), `numbers()` y consultas de prefijo/contador; `saveBudget` existente se mantiene para ediciones.
- `app/src/main/java/com/kallpa/base/data/local/KallpaDatabase.kt`: `version = 4`, `BusinessSettingsEntity` y `BusinessSettingsDao`, `MIGRATION_3_4` descrita en RNF-1 (tabla de settings con fila por defecto, `ALTER TABLE budget ADD COLUMN numero TEXT NOT NULL DEFAULT ''`, backfill con cursor ordenado por `fecha_emision_millis, id`, índice único y contador `N + 1`).
- `app/src/main/java/com/kallpa/base/data/RoomBudgetRepository.kt`: si `budget.numero.isBlank()` llama a `dao.saveNewBudget`, si no a `dao.saveBudget`; conserva constructor y `expireIfNeeded`.
- `app/src/main/java/com/kallpa/base/share/BudgetDocumentRenderer.kt`: `BudgetDocumentData` con `numero` y emisor (valores por defecto vacíos); filas condicionales antes de `Presupuesto` y `Cliente`.
- `app/src/main/java/com/kallpa/base/share/BudgetDocumentMapper.kt`: `budgetDocumentData(budget, clienteNombre, settings, moneyFormatter)` con sobrecarga compatible; usa `MoneyFormatter` y `BudgetNumberGenerator`.
- `app/src/main/java/com/kallpa/base/MainActivity.kt`: crea `RoomBusinessSettingsRepository(database.businessSettingsDao(), database.budgetDao())`, registra `MIGRATION_3_4` y pasa el repositorio a `MainScreen`.
- `app/src/main/java/com/kallpa/base/ui/MainScreen.kt`: `SETTINGS` con `enabled = true`, sin indicador y `contentDescription` `Configuración, disponible`; caché de settings; envía `settings` a `BudgetsScreen`; renderiza `SettingsScreen` en el destino; acepta `settingsRepository` con default vacío.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetsScreen.kt` y `RememberBudgetState.kt`: parámetros `settings` y `moneyFormatter`, propagados a `BudgetState`, catálogo y documentos.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetState.kt`: defaults en `newForm`, `MoneyFormatter` en `share` y `documentData`, `settings` para el documento.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetFormDraft.kt`: fábrica `newFrom(settings, clienteId)`; `applyTo` conserva `numero`; `toNewBudget` lo deja vacío; `formatPlain` en lugar de `removePrefix("$")`.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetFormScreen.kt`, `BudgetListScreen.kt`, `BudgetDetailScreen.kt`: `moneyFormatter` recibido/leído del estado, `Número: <numero>` visible solo si no está vacío (listado y detalle), sin cambiar el resto de textos.
- `app/src/main/java/com/kallpa/base/ui/catalog/CatalogScreen.kt`, `CatalogState.kt`, `RememberCatalogState.kt`: `moneyFormatter` con default; `formatPlain` al precargar el precio en edición; `format` en el listado.

### Gradle

- `gradle/libs.versions.toml`: **ninguna dependencia nueva**. Room, coroutines y Compose UI test ya están declarados.

### Tests (crear)

- Unitarios (`app/src/test/java/com/kallpa/base/...`): `domain/BusinessSettingsValidatorTest.kt`, `domain/MoneyFormatterTest.kt`, `domain/BudgetNumberGeneratorTest.kt`, `domain/BudgetDefaultsTest.kt` y `testing/FakeBusinessSettingsRepository.kt`.
- Compose UI e instrumentados (`app/src/androidTest/java/com/kallpa/base/...`): `ui/SettingsScreenTest.kt`, `ui/SettingsFormTest.kt`, `ui/SettingsRotationTest.kt`, `ui/CurrencyDisplayTest.kt`, `data/SettingsRepositoryTest.kt`, `data/SettingsPersistenceTest.kt`, `data/SettingsMigrationTest.kt`, `data/BudgetNumberingTest.kt`, `data/BudgetNumberingRepositoryTest.kt`, `share/BudgetDocumentRendererTest.kt` y `testing/FakeBusinessSettingsRepository.kt`.

### Tests (modificar)

- `ui/MainMenuTest.kt`: `Configuración` habilitado, `Próximamente` con conteo 0 y el nuevo `contentDescription`; el resto de destinos no cambia.
- `ui/BudgetFormTest.kt`: nuevo caso de precarga con impuesto/vigencia configurados; las aserciones actuales con `$` y `0` siguen vigentes.
- `data/CatalogMigrationTest.kt` y `data/BudgetMigrationTest.kt`: registrar `MIGRATION_3_4` para que la base de prueba llegue a `version = 4`; el fixture v2 sigue siendo válido y la migración crea la configuración por defecto.
- `share/BudgetPdfWriterTest.kt`: sin cambios obligatorios por los valores por defecto de `BudgetDocumentData`; se mantiene como regresión.

## Estado y UI (Compose)

- **Configuración:** `SettingsScreen` usa `rememberSettingsState(repository, onSaved)`. El estado es `SettingsUiState` con `SettingsInput` serializable (nombre, identificación, dirección, teléfono, email, moneda, impuesto, vigencia, prefijo, siguiente número). Cada `OutlinedTextField` tiene etiqueta y `contentDescription`; los errores se muestran bajo el campo con `MaterialTheme.colorScheme.error`. `Guardar` se deshabilita mientras `isSaving`; `Cancelar` descarta el borrador. La rotación se resuelve con `rememberSaveable` sobre `SettingsInput`.
- **MainScreen:** `remember(settingsRepository) { mutableStateOf(BusinessSettings.Default) }` + `LaunchedEffect` para la carga inicial. `SettingsScreen` recibe `onSaved = { settings = it; formatter = it.moneyFormatter() }`. El destino `Configuración` deja de ser `enabled = false` y pierde el indicador `Próximamente`; los demás destinos y acciones no cambian.
- **Presupuestos:** `MainScreen` pasa `settings` y `moneyFormatter` a `BudgetsScreen`; `BudgetState.newForm` construye `BudgetFormDraft.newFrom(settings, clienteId)` con `impuestoText` y `vigenciaText` formateados desde bps/días. El formulario existente no cambia su estructura: solo cambian los valores iniciales y el formateo de importes.
- **Moneda:** `BudgetFormScreen`, `BudgetListScreen`, `BudgetDetailScreen`, `CatalogScreen`, `BudgetState.share` y `budgetDocumentData` usan `MoneyFormatter`. `CatalogPriceFormatter` se mantiene como base del formateador por defecto; no se introduce `Float`/`Double` ni `NumberFormat` dependiente de `Locale`.
- **Número y emisor:** listado y detalle muestran `Número: P-0003` cuando el número no está vacío. `BudgetDocumentData` añade `numero`, `emisorNombre`, `emisorIdentificacion`, `emisorTelefono` y `emisorEmail`; el renderer pinta solo los no vacíos, en el orden de RF-11.
- **Accesibilidad:** labels en todos los campos, `contentDescription` en `Guardar`/`Cancelar`, en el selector de moneda y en los controles deshabilitados, siguiendo el patrón de `ClientsScreen` y `MainScreen`.

## Estrategia de tests

- **Unitarios (`./gradlew test`):** `BusinessSettingsValidatorTest` cubre nombre obligatorio/longitud, email opcional, impuesto 0–100 con dos decimales, vigencia 1–365, prefijo `[A-Z0-9]{1,8}` y `siguienteNumero > maxAssigned`; `MoneyFormatterTest` verifica `$`, `S/`, `€` y `formatPlain` sin símbolo; `BudgetNumberGeneratorTest` verifica `P-0001`, `P-10000` y el parseo de secuencia; `BudgetDefaultsTest` verifica la precarga desde settings sin tocar presupuestos existentes.
- **Compose UI (`./gradlew connectedAndroidTest`, `createComposeRule` API v2):** `SettingsScreenTest` (valores por defecto, semántica, cancelar), `SettingsFormTest` (cada mensaje de error y bloqueo de guardado), `SettingsRotationTest` (rotación con cambios sin guardar), `CurrencyDisplayTest` (símbolo `S/` en catálogo, formulario y detalle) y el nuevo caso de `BudgetFormTest` (prefill de impuesto/vigencia). Usan `FakeBusinessSettingsRepository` y `FakeBudgetRepository`/`FakeClientRepository` existentes.
- **Instrumentados de datos (`./gradlew connectedAndroidTest`):** `SettingsRepositoryTest` (fila única, guardado y recarga), `SettingsPersistenceTest` (cierre y reapertura de la base), `SettingsMigrationTest` (fixture v3 con clientes, catálogo y dos presupuestos; verifica defaults, backfill `P-0001`/`P-0002`, índice único, datos intactos y `siguiente_numero = 3`), `BudgetNumberingTest` (consecutivos, dos altas concurrentes con `coroutineScope` + `Dispatchers.IO`, y rollback usando un trigger SQLite de prueba que aborta el insert de una línea `FALLA` para comprobar que el contador no se consume) y `BudgetNumberingRepositoryTest` (editar conserva número, duplicar y guardar como nuevo asignan uno nuevo).
- **Documento:** `BudgetDocumentRendererTest` verifica que `budgetDocumentData` incluye número y emisor configurados, omite campos opcionales vacíos y que `renderPdf` produce un archivo con cabecera `%PDF-` y no vacío. No se añade extracción de texto PDF; la comprobación de contenido se hace sobre el modelo de datos y la validez del archivo, manteniendo `BudgetPdfWriterTest` como regresión.
- **Regresión:** `MainMenuTest` actualizado a `Configuración` habilitada; `BudgetMigrationTest`/`CatalogMigrationTest` con la migración 3→4 registrada; el resto de specs 001 a 007 se ejecuta sin cambios funcionales. Puerta final: `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest` en `KallpaBase_API37`.

## Compatibilidad y riesgos

- **Migración y API 24:** el backfill se implementa con cursor y `UPDATE` fila a fila, sin `ROW_NUMBER()` (no disponible de forma fiable en el SQLite de API 24). El `ALTER TABLE ... ADD COLUMN ... NOT NULL DEFAULT ''` se ejecuta antes del índice único; si el backfill fallara, la migración aborta en lugar de crear números duplicados. Se prueba con un fixture v3 representativo.
- **Numeración:** el contador se incrementa solo dentro de `@Transaction`; un fallo al insertar líneas revierte el incremento. El índice único evita duplicados si dos altas compiten. Secuencias por encima de 9999 producen 5 dígitos (`P-10000`), aceptado por RF-6.
- **Regresión de formato:** el default `USD`/`$` conserva las salidas actuales y `CatalogPriceFormatterTest`; cualquier test que asuma `$` sigue verde. `formatPlain` corrige los `removePrefix("$")` existentes para monedas como `S/` o `€`.
- **Constructor de `RoomBudgetRepository`:** se mantiene `(dao, clock)` para no tocar los tests ni `MainActivity` más allá de la migración; la asignación de número queda encapsulada en el DAO.
- **Carga inicial de settings:** hasta que termina `repository.get()`, `MainScreen` usa `BusinessSettings.Default`; si el usuario abriera un formulario en ese instante vería los defaults. La ventana es de una lectura local y el test de precarga espera a que `SettingsState`/`MainScreen` terminen la carga.
- **Documento:** no se añade extracción de texto PDF; la verificación combina el mapper y la validez del archivo. El layout existente se mantiene y solo se añaden filas al principio.
- **Datos del emisor:** el nombre es obligatorio al guardar, pero el default de la fila es vacío (primer arranque); el renderer omite el nombre vacío para no imprimir `null` ni líneas en blanco.
- **Alcance:** no se tocan impuestos por línea (F-17), sincronización/roles (F-15), stock, proveedores ni navegación con `Navigation Compose`.
- **Requiere confirmación humana antes de `/spec.tasks`:** persistencia en Room frente a DataStore, numeración continua sin año (`P-0001`), catálogo cerrado de seis monedas con dos decimales y backfill retroactivo de presupuestos existentes. Si producto prefiere `P-2026-0001` o monedas sin decimales, se actualiza la spec 008 antes de implementar.
