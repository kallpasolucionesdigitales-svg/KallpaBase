# Plan técnico — 006

- Estado: confirmado
- Rama: `feature/006-crear-presupuesto`
- Fecha: 2026-11-29
- Entrada: `spec.md` con 20 criterios de aceptación (F-04, F-05, F-07, F-08 parcial, F-09, F-10 y F-24 en una sola spec).

## Decisiones

- **Arquitectura mínima:** se replica el patrón de la spec 005 —modelo de dominio inmutable, interfaz de repositorio, casos de uso pequeños y state holder Compose con `rememberCoroutineScope`—. No se introducen ViewModel, Hilt, WorkManager ni `Navigation Compose`. La navegación interna del hub se resuelve con un enum guardado en `rememberSaveable`.
- **Cálculo determinista:** `BudgetCalculator` centraliza `G`, `H`, `I`, `J`, `gananciaMonto`, `K`, `L`, descuento, impuesto y monto final. Todos los importes son `Long` en céntimos; `BigDecimal` con `RoundingMode.HALF_UP` para los productos. Margen, descuento e impuesto se guardan en puntos base (`30 % = 3000`). Las horas se guardan como centésimas de hora (`0,5 h = 50`) para no usar `Double` ni `java.time`.
- **Redondeo:** se redondea `gananciaMonto` antes de sumarlo, de modo que `K − J = gananciaMonto` en céntimos; descuento e impuesto se redondean cada uno antes de aplicarse. Los tests de los CA-5 a CA-7 aseveran céntimos, no cadenas con separador de miles.
- **Formato monetario:** se reutiliza `CatalogPriceFormatter` (`$6500.00`) para no tener dos formateadores en la app. La notación `$6.500,00` de los criterios procede de la planilla y se trata como ilustración del valor en céntimos. **Confirmado** el 2026-11-29: se mantiene el formato global actual.
- **Vencimiento y reloj:** se define `BudgetClock` propio (`nowMillis()`, `plusDays(days, millis)`) implementado con `Calendar`, en lugar de `java.time.Clock`, para no añadir desugaring en `minSdk 24`. `fechaVencimiento` cae al final del día local de `fechaEnvio + vigenciaDias`; se considera vencido cuando `now >= fechaVencimiento`. Solo `enviado` puede vencer; el cambio se evalúa al cargar la lista o el detalle y se persiste. Sin notificaciones (F-12 sigue como Idea). **Confirmado** el 2026-11-29: vencimiento al final del día local, no 7×24 h exactos.
- **Máquina de estados:** `BudgetStateMachine` pura con las transiciones de RF-7; `rechazado` es terminal; `vencido` se obtiene por derivación temporal. La UI solo ofrece acciones válidas según el estado actual (CA-10).
- **Snapshot de línea:** `budget_item` guarda descripción, costos, horas, tarifa, gastos fijos, margen y precio unitario manual. El catálogo aporta valores iniciales mediante columnas nuevas con defaults; su formulario sigue intacto para respetar el no-objetivo de la spec. **Confirmado** el 2026-11-29: tarifa, gastos fijos y margen se editan solo en la línea del presupuesto, no en el catálogo.
- **Entrega:** interfaz `BudgetSharer` con implementación Android y doble falso en tests. Email usa `ACTION_SENDTO`/`ACTION_SEND` con `mailto:`; WhatsApp usa `ACTION_SEND` con `setPackage("com.whatsapp")`. PDF se genera con `PdfDocument` (API 19) y la imagen con `Bitmap`/`Canvas`; ambos se comparten desde `cacheDir/shared` mediante `FileProvider`. El estado `enviado` se fija solo tras responder `¿Marcar como enviado?`. **Confirmado** el 2026-11-29: «captura» es una imagen del documento generada por la app (no captura del sistema) y el marcado de `enviado` es manual.
- **Dependencias:** una sola nueva, `androidx-core-ktx` `1.19.0` (versión ya resuelta transitivamente por Compose en este repo), declarada en `gradle/libs.versions.toml` como `androidxCore` / `androidx-core-ktx` y consumida en `app/build.gradle.kts`. No se añade librería de PDF ni plugin de Parcelize.
- **Rotación:** el borrador del formulario es `Serializable` y se guarda con `rememberSaveable { mutableStateOf(draft) }`; la sección activa del hub y los flags de diálogo también se guardan. Así se cumple CA-17 sin `ViewModel` ni `Saver` personalizado.
- **Migración:** Room pasa a `version = 3` con `MIGRATION_2_3`; amplía `catalog_item` con seis columnas y crea `budget` y `budget_item`. No se alteran `ClientEntity`, `ClientDao` ni el orden de clientes. `exportSchema` sigue en `false` y el test de migración construye el esquema v2 por SQL en el propio test.
- **Documentación:** en esta fase solo se actualizan `spec.md`, `plan.md` y el índice. El roadmap y los apéndices de las specs 003, 004 y 005 se sincronizan durante `/spec.verify`, con la evidencia en `review.md`.

## Archivos a crear o modificar

**Dominio (crear)**

- `app/src/main/java/com/kallpa/base/domain/Budget.kt`: id, `clienteId`, estado, fechas de emisión/envío/vencimiento, vigencia, descuento, impuesto y líneas.
- `app/src/main/java/com/kallpa/base/domain/BudgetLine.kt`: snapshot del producto, cantidad, horas en centésimas, precio unitario manual opcional.
- `app/src/main/java/com/kallpa/base/domain/BudgetState.kt`: enum de los siete estados.
- `app/src/main/java/com/kallpa/base/domain/BudgetTotals.kt`: resultado del cálculo por línea y del presupuesto.
- `app/src/main/java/com/kallpa/base/domain/BudgetCalculator.kt`: fórmulas de RF-4/RF-5/RF-6 con `BigDecimal`/`HALF_UP`.
- `app/src/main/java/com/kallpa/base/domain/BudgetValidator.kt`: cliente obligatorio, líneas no vacías, cantidad ≥ 1, precio manual numérico y aviso de precio bajo costo.
- `app/src/main/java/com/kallpa/base/domain/BudgetStateMachine.kt` y `BudgetExpiration.kt`: transiciones y vencimiento con `BudgetClock`.
- `app/src/main/java/com/kallpa/base/domain/BudgetClock.kt`: reloj inyectable basado en `Calendar`.

**Datos (crear o modificar)**

- `app/src/main/java/com/kallpa/base/data/BudgetRepository.kt` y `RoomBudgetRepository.kt`: `list()`, `get(id)`, `save(budget)`, `updateState(id, state, fechaEnvio, fechaVencimiento)`.
- `app/src/main/java/com/kallpa/base/data/local/BudgetEntity.kt`, `BudgetItemEntity.kt`, `BudgetDao.kt`: tablas `budget` y `budget_item`, sin FK, con mappers a dominio.
- `app/src/main/java/com/kallpa/base/data/local/KallpaDatabase.kt` (modificar): entidades nuevas, `version = 3`, `budgetDao()` y `MIGRATION_2_3`.
- `app/src/main/java/com/kallpa/base/domain/CatalogItem.kt` y `app/src/main/java/com/kallpa/base/data/local/CatalogItemEntity.kt` (modificar): seis campos nuevos con valores por defecto (`tarifaHoraCents = 250000`, `gastosFijosPorHoraCents = 50000`, resto en cero).
- `app/src/main/java/com/kallpa/base/MainActivity.kt` (modificar): registrar `MIGRATION_1_2` y `MIGRATION_2_3`, crear `RoomBudgetRepository` y `AndroidBudgetSharer`, pasarlos a `MainScreen`.

**Compartir y exportar (crear)**

- `app/src/main/java/com/kallpa/base/share/BudgetSharer.kt`: interfaz y modelos `BudgetChannel` (`EMAIL`, `WHATSAPP`) y `BudgetAttachment` (`NONE`, `PDF`, `IMAGE`).
- `app/src/main/java/com/kallpa/base/share/AndroidBudgetSharer.kt`: intents, `FileProvider`, resolución de apps instaladas y copia de archivos a `cacheDir/shared`.
- `app/src/main/java/com/kallpa/base/share/BudgetDocumentRenderer.kt`: genera el PDF y el bitmap desde `BudgetDocumentData` con `Canvas`/`Paint`, sin dependencias nuevas.
- `app/src/main/AndroidManifest.xml` (modificar) y `app/src/main/res/xml/file_paths.xml` (crear): proveedor de archivos con autoridad `${applicationId}.fileprovider`.

**UI (crear o modificar)**

- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetSection.kt`: enum `HUB`, `CATALOG`, `LIST`, `FORM`, `DETAIL`.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetFormDraft.kt`: borrador `Serializable` con cliente, líneas, descuento, impuesto, vigencia y diálogo activo.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetUiState.kt`, `BudgetState.kt`, `RememberBudgetState.kt`: estado y eventos de carga, guardado, filtro, cambios de estado y envío.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetsScreen.kt` y `BudgetsHubScreen.kt` (modificar): entrada de creación habilitada, enrutado por `BudgetSection` y listado filtrable.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetListScreen.kt`, `BudgetFormScreen.kt`, `BudgetDetailScreen.kt` (crear): listado, formulario y detalle con acciones de estado y entrega.
- `app/src/main/java/com/kallpa/base/ui/clients/ClientsScreen.kt` (modificar): sobrecarga interna con `onNewBudgetClick: (String) -> Unit`; la firma pública `ClientsScreen(repository, ...)` se conserva con valor por defecto.
- `app/src/main/java/com/kallpa/base/ui/MainScreen.kt` (modificar): parámetros `budgetRepository` y `onNewBudgetFromClient`, sin cambiar `Buscar` ni los cuatro destinos.

**Gradle y catálogo**

- `gradle/libs.versions.toml` (modificar): `androidxCore = "1.19.0"` y `androidx-core-ktx`.
- `app/build.gradle.kts` (modificar): `implementation(libs.androidx.core.ktx)`.

**Tests (crear o modificar)**

- Unitarios en `app/src/test/java/com/kallpa/base/testing/`: `FakeBudgetRepository`, `FakeBudgetClock`, `FakeBudgetSharer`; y `BudgetCalculatorTest`, `BudgetValidatorTest`, `BudgetStateMachineTest`, `BudgetExpirationTest`, `CatalogCostFieldsTest`.
- Instrumentados en `app/src/androidTest/java/com/kallpa/base/testing/` y paquetes de feature: `BudgetRepositoryTest`, `BudgetPersistenceTest`, `BudgetMigrationTest`, `BudgetShareIntentFactoryTest`, `BudgetPdfWriterTest`, `BudgetCaptureTest`, además de los fakes correspondientes.
- Compose UI: `BudgetsHubTest` y `MainMenuTest` (modificar), `BudgetFormTest`, `BudgetFormRotationTest`, `BudgetListTest`, `BudgetDetailTest`, `BudgetSendDialogTest`, `ClientDetailBudgetTest` (crear).

**Sin cambios:** `ClientEntity`, `ClientDao`, `CatalogDao`, las consultas y el orden de clientes y catálogo, los tests de las specs 002, 003 y 005, `AndroidManifest.xml` salvo el `FileProvider`, y el resto de `libs.versions.toml`.

## Estado y UI (Compose)

`BudgetsScreen` recibe `clientRepository`, `catalogRepository`, `budgetRepository`, `budgetSharer` y `clock`, y mantiene `section: BudgetSection` con `rememberSaveable`. `HUB` muestra `Catálogo`, `Presupuestos` (ahora habilitado) y el listado; `CATALOG` delega en el `CatalogScreen` existente; `LIST`, `FORM` y `DETAIL` renderizan las pantallas nuevas sin quinto destino.

`BudgetFormScreen` guarda un `BudgetFormDraft` serializable: `clienteId`, lista de líneas con todos los valores como texto/enteros, `descuento`, `impuesto`, `vigenciaDias` y `dialog` activo. `BudgetValidator` convierte el borrador a dominio al guardar; los errores se muestran en cada campo y `BudgetCalculator` alimenta un resumen en vivo con subtotal, ganancia, descuento, impuesto y monto final.

`BudgetState` es `@Stable` con `@Suppress("TooManyFunctions")` justificado por un evento público por acción de UI, igual que `CatalogState`. Expone `load()`, `save(draft)`, `selectClient(id)`, `setState(id, state)`, `markSent(id)` y `visibleBudgets(query)`. `RememberBudgetState` usa `rememberCoroutineScope` y `LaunchedEffect(state) { state.load() }`, igual que el patrón de la spec 005.

`BudgetListScreen` usa `LazyColumn` de tarjetas con cliente, estado, monto final y campo `Buscar presupuesto` con `rememberSaveable`. `BudgetDetailScreen` muestra el desglose y solo los botones válidos para el estado, más `Email`, `WhatsApp`, `PDF` e `Imagen`. Todos los controles llevan `contentDescription`; los deshabilitados indican su motivo. Material 3: `OutlinedTextField`, `Button`, `Card`, `LazyColumn` y `AlertDialog`, sin FAB global.

## Estrategia de tests

- **Unitarios** (`./gradlew test`): `BudgetCalculatorTest` cubre CA-5, CA-6, CA-7 y CA-8 en céntimos; `BudgetValidatorTest` cubre CA-4 y CA-9; `BudgetStateMachineTest` cubre CA-10; `BudgetExpirationTest` usa `FakeBudgetClock` para CA-11; `CatalogCostFieldsTest` verifica los defaults de las columnas nuevas. Regresión de los tests unitarios de clientes y catálogo sin cambios.
- **Compose UI** (`createComposeRule`, API v2, `./gradlew connectedAndroidTest`): `BudgetsHubTest` y `MainMenuTest` (CA-1 y CA-19), `BudgetFormTest` (CA-2, CA-4, CA-8, CA-9, CA-18), `BudgetFormRotationTest` con `ActivityScenario` (CA-17), `BudgetListTest` (CA-16), `BudgetDetailTest` (CA-10 y CA-18), `BudgetSendDialogTest` y `ClientDetailBudgetTest` (CA-3 y CA-12). Se inyectan repositorios y sharer falsos; no se abre Room.
- **Instrumentados** (AVD `KallpaBase_API37`): `BudgetRepositoryTest`, `BudgetPersistenceTest` y `BudgetMigrationTest` con esquema v2 construido por SQL (CA-15); `BudgetShareIntentFactoryTest` verifica `mailto:`, paquete de WhatsApp y adjuntos (CA-12); `BudgetPdfWriterTest` comprueba la cabecera `%PDF-` y el contenido (CA-13); `BudgetCaptureTest` comprueba bitmap no vacío (CA-14).
- **Regresión:** ejecutar sin editar los tests de las specs 002, 003 y 005; solo se añade `ClientDetailBudgetTest` y se ajustan las aserciones de `MainMenuTest` y `BudgetsHubTest` afectadas por la habilitación de la creación.
- **Puerta:** `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest`; salidas registradas en `review.md` durante `/spec.verify`.

## Compatibilidad y riesgos

- `minSdk 24`: se evita `java.time` y cualquier API superior; `PdfDocument` existe desde API 19 y `Calendar` desde API 1. No se requiere desugaring.
- `FileProvider` añade una entrada al manifest y un archivo `res/xml/file_paths.xml`; la autoridad usa `${applicationId}` para no colisionar. No se pide permiso de almacenamiento porque los archivos viven en `cacheDir`.
- El vencimiento no tiene alarma ni notificación: se evalúa al abrir la app. Es una limitación aceptada en esta spec; F-12 sigue como Idea.
- Extender `catalog_item` toca la spec cerrada 005: requiere apéndice y una migración probada con esquema v2 por SQL, no solo `assembleDebug`.
- El alcance es mayor que el de specs anteriores (una sola spec con siete funcionalidades); el riesgo es una superficie de regresión más amplia y un PR más grande. Se mitiga con fakes y con la ejecución íntegra de la regresión.
- La generación de PDF y bitmap depende de fuentes del dispositivo; se verifica en `KallpaBase_API37` y se mantiene el formato de importes determinista, sin depender de `Locale`.
- La rotación ya mostró inestabilidad puntual en el AVD durante la spec 004; si `BudgetFormRotationTest` falla de forma intermitente, se reinicia el emulador y se repite sin rebajar CA-17.

### Decisiones confirmadas antes de implementar

Confirmadas por el usuario el 2026-11-29; se conservan las opciones propuestas en este plan, por lo que no fue necesario modificar `spec.md`.

1. Formato monetario: `$6500.00` reutilizando `CatalogPriceFormatter`.
2. Tarifa, gastos fijos y margen: editables solo en la línea del presupuesto.
3. Vencimiento al final del día local.
4. «Captura de pantalla» como imagen del documento generada por la app.
5. Estado `enviado` fijado manualmente tras confirmación.
