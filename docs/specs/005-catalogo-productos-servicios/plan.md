# Plan técnico — 005

## Decisiones

- **Persistencia y migración**: se mantiene Room 2.8.5 (ya versionado). `KallpaDatabase` pasa a `version = 2` y declara `MIGRATION_1_2`, que crea la tabla `catalog_item` con `id TEXT PRIMARY KEY`, `descripcion TEXT NOT NULL`, `precio_base_cents INTEGER NOT NULL` y `activo INTEGER NOT NULL DEFAULT 1`. No se tocan `ClientEntity`, `ClientDao` ni el orden `ORDER BY nombre ASC` de clientes; `exportSchema` sigue en `false`. `MainActivity` añade `.addMigrations(KallpaDatabase.MIGRATION_1_2)` para que una instalación v1 pueda abrirse.
- **Sin dependencias nuevas**: `gradle/libs.versions.toml`, `build.gradle.kts` y `app/build.gradle.kts` no cambian. Se descarta `MigrationTestHelper`: necesita los JSON de esquema exportados, y la base v1 se generó con `exportSchema = false`, así que no existen. En su lugar, `CatalogMigrationTest` crea el esquema v1 por SQL en el propio test, inserta un cliente, cierra y abre con la base v2 + migración. Esta decisión corrige RNF-3 y la verificación de CA-12 en `spec.md`.
- **Precio**: `CatalogItem.precioBaseCents: Long` (entero, céntimos). `CatalogPriceFormatter.parseCents(String)` usa `BigDecimal`, rechaza vacío, negativo y más de dos decimales; `format(Long)` compone `$` + parte entera + dos decimales de forma manual, sin `Locale`. Así F-05 podrá multiplicar por cantidad sin coma flotante. El símbolo `$` queda fijo hasta F-16.
- **Capas**: se replica el patrón de la spec 002: modelo de dominio inmutable, interfaz de repositorio, implementación Room con `withContext(Dispatchers.IO)`, casos de uso pequeños y un state holder Compose. `CatalogRepository.list()` devuelve **todos** los ítems (activos e inactivos) ordenados por descripción con `COLLATE NOCASE`; el filtrado por `activo` y por consulta es puro y vive en el dominio/state holder. No hay ViewModel, Hilt ni Navigation Compose.
- **Baja lógica**: no hay `DELETE` en el DAO. `setActive(id, active)` alimenta `DeactivateCatalogItemUseCase` y `ReactivateCatalogItemUseCase`; la fila se conserva para futuros presupuestos e historial.
- **Navegación**: `MainDestination.BUDGETS` pasa a `enabled = true`, sin indicador y con descripción `Presupuestos, disponible`. `MainScreen` recibe un `CatalogRepository` nuevo y enruta ese destino a `BudgetsScreen`, que muestra un hub con `Catálogo` disponible y `Presupuestos` deshabilitado (`Próximamente`). El hub y la pantalla de catálogo se alternan con estado local `rememberSaveable`, sin quinto destino. `Buscar` se habilita solo cuando el destino activo es `Clientes`; en `Presupuestos` se renderiza con `Buscar, no disponible`. La nota de la spec 003 se actualiza al habilitarse el destino y se documenta en `review.md`.
- **Búsqueda y rotación**: `SearchCatalogItemsUseCase` aplica `trim` + `lowercase(Locale.ROOT)` sobre la descripción y conserva el orden de entrada; no se usa FTS de Room. La consulta y el conmutador `Mostrar inactivos` viven en `CatalogScreen` con `rememberSaveable`, igual que la consulta de la spec 004, por lo que sobreviven a la rotación sin necesitar un `Saver` para objetos complejos.
- **Estado documental**: durante la planificación `spec.md` y `docs/specs/README.md` pasaron a `plan`, con F-03 en `spec` en el roadmap. Tras la verificación (T24) todos pasaron a `verificado`: F-03 de `docs/ROADMAP.md`, la tabla de navegación, `docs/specs/README.md` y `spec.md`, con el detalle en `review.md`.

## Archivos a crear o modificar

**Código de dominio (crear)**

- `app/src/main/java/com/kallpa/base/domain/CatalogItem.kt`: `id`, `descripcion`, `precioBaseCents`, `activo = true`.
- `app/src/main/java/com/kallpa/base/domain/CatalogValidator.kt`: errores `La descripción es obligatoria` y `El precio base no es válido` a partir de descripción y texto de precio.
- `app/src/main/java/com/kallpa/base/domain/CatalogPriceFormatter.kt`: `parseCents` y `format` deterministas.
- `app/src/main/java/com/kallpa/base/domain/ListCatalogItemsUseCase.kt`, `CreateCatalogItemUseCase.kt` (UUID), `UpdateCatalogItemUseCase.kt` (conserva ID), `DeactivateCatalogItemUseCase.kt`, `ReactivateCatalogItemUseCase.kt`, `SearchCatalogItemsUseCase.kt`.

**Datos (crear o modificar)**

- `app/src/main/java/com/kallpa/base/data/CatalogRepository.kt`: `list()`, `get(id)`, `save(item)`, `setActive(id, active)`.
- `app/src/main/java/com/kallpa/base/data/RoomCatalogRepository.kt`: implementación con mappers y `Dispatchers.IO`.
- `app/src/main/java/com/kallpa/base/data/local/CatalogItemEntity.kt`: entidad con `@ColumnInfo(name = "precio_base_cents")` y mappers.
- `app/src/main/java/com/kallpa/base/data/local/CatalogDao.kt`: `SELECT * FROM catalog_item ORDER BY descripcion COLLATE NOCASE ASC`, `get`, `@Insert(REPLACE)` y `UPDATE catalog_item SET activo = :active WHERE id = :id` (sin `DELETE`).
- `app/src/main/java/com/kallpa/base/data/local/KallpaDatabase.kt` (modificar): entidad nueva, `version = 2`, `catalogDao()` y `MIGRATION_1_2`.
- `app/src/main/java/com/kallpa/base/MainActivity.kt` (modificar): `addMigrations`, `RoomCatalogRepository(database.catalogDao())` y nuevo parámetro de `MainScreen`.

**UI (crear o modificar)**

- `app/src/main/java/com/kallpa/base/ui/catalog/CatalogUiState.kt`: `CatalogFormState`, `CatalogField` y `CatalogUiState`.
- `app/src/main/java/com/kallpa/base/ui/catalog/CatalogState.kt` y `RememberCatalogState.kt`: state holder y `rememberCatalogState` con `LaunchedEffect(state) { state.load() }`.
- `app/src/main/java/com/kallpa/base/ui/catalog/CatalogScreen.kt`: campo `Buscar ítem`, `Limpiar`, `Mostrar inactivos`, `Nuevo ítem`, lista, diálogo de formulario y diálogo de confirmación de desactivación.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetsScreen.kt` y `BudgetsHubScreen.kt`: contenedor con `showCatalog` y hub de dos entradas.
- `app/src/main/java/com/kallpa/base/ui/MainScreen.kt` (modificar): destino habilitado, enrutado, firma con `catalogRepository` y `Buscar` por destino.

**Tests (crear o modificar)**

- `app/src/test/java/com/kallpa/base/testing/FakeCatalogRepository.kt` y `app/src/androidTest/java/com/kallpa/base/testing/FakeCatalogRepository.kt`: repositorios en memoria.
- Unitarios: `CatalogValidatorTest`, `CatalogPriceFormatterTest`, `CreateCatalogItemUseCaseTest`, `UpdateCatalogItemUseCaseTest`, `DeactivateCatalogItemUseCaseTest`, `ReactivateCatalogItemUseCaseTest` y `SearchCatalogItemsUseCaseTest`.
- Compose UI: `BudgetsHubTest`, `CatalogListTest`, `CatalogFormTest`, `CatalogDeactivateTest`, `CatalogSearchTest` y `CatalogSearchRotationTest`.
- Instrumentados: `CatalogRepositoryTest`, `CatalogPersistenceTest` y `CatalogMigrationTest` (esquema v1 por SQL).
- `app/src/androidTest/java/com/kallpa/base/ui/MainMenuTest.kt` (modificar): pasar `FakeCatalogRepository`, ajustar el conteo de `Próximamente` de 2 a 1 en el estado inicial, excluir `BUDGETS` de la comprobación de destinos deshabilitados y crear `barraSuperior_porDestino`. El resto de aserciones se conservan.

**Documentación**

- `docs/specs/005-catalogo-productos-servicios/spec.md` y `docs/specs/README.md`: estado `plan`.
- `docs/ROADMAP.md`: F-03 en `plan`.
- `docs/specs/003-menu-principal/spec.md`: nota de habilitación del destino, durante la implementación.

**Sin cambios**: `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`, `ClientsScreen.kt` y los tests de clientes de las specs 002 y 004.

## Estado y UI (Compose)

`CatalogUiState` contiene `items: List<CatalogItem>`, `form: CatalogFormState?` (`null` = cerrado), `editingId: String?`, `pendingDeactivateId: String?` e `isLoading: Boolean`. `CatalogFormState` guarda `descripcion`, `precio`, `descripcionError` y `precioError`. `CatalogField` enumera `DESCRIPCION` y `PRECIO`.

`CatalogState` es `@Stable` y lleva `@Suppress("TooManyFunctions")` justificado por un evento público por acción de UI, igual que `ClientsState`. Expone `load()`, `onNewClick()`, `onEditClick(id)`, `onFieldChange(field, value)`, `onSaveClick()`, `onCancelForm()`, `onDeactivateClick(id)`, `onConfirmDeactivate()`, `onCancelDeactivate()`, `onReactivate(id)` y `visibleItems(query, showInactive)`. El alta construye el `CatalogItem` con `UUID.randomUUID()`, `descripcion.trim()` y `CatalogPriceFormatter.parseCents`; la edición conserva `editingId`. Tras cada mutación recarga desde el repositorio.

`CatalogScreen` mantiene `query` y `showInactive` con `rememberSaveable` y usa `state.visibleItems(query, showInactive)` para pintar la lista. Material 3: `OutlinedTextField` con `label` para `Buscar ítem`, `Descripción` y `Precio base`; `Button` para `Nuevo ítem`, `Limpiar`, `Mostrar inactivos`/`Mostrar activos`, `Editar`, `Desactivar` y `Reactivar`; `LazyColumn` de tarjetas; `AlertDialog` para el formulario y otro para confirmar la desactivación; `Text("Sin ítems")`/`Text("Sin resultados")` según corresponda. Todos los controles llevan semántica accesible y los deshabilitados su `contentDescription`.

`BudgetsScreen` recuerda con `rememberSaveable` si el hub o el catálogo está visible; `BudgetsHubScreen` muestra las dos entradas con un `Button` habilitado y otro deshabilitado con `Próximamente`. `MainTopBar` recibe `searchEnabled` y sustituye el `TextButton` de `Buscar` por un `DisabledAction("Buscar", "Buscar, no disponible")` cuando el destino no es `Clientes`.

## Estrategia de tests

- **Unitarios** (`./gradlew test`): `CatalogValidatorTest` (blanco, negativo, tres decimales y caso válido); `CatalogPriceFormatterTest` (`12.50 → 1250`, `15 → 1500`, `$12.50`, `$15.00`, `$0.00`); casos de uso con `FakeCatalogRepository` para ID generado, ID conservado, baja lógica, reactivación y filtro con mayúsculas/espacios. Regresión de los tests unitarios de clientes sin cambios. Cubren CA-3 a CA-7 y CA-9.
- **Compose UI** (`createComposeRule` API v2, `./gradlew connectedAndroidTest`): `BudgetsHubTest` (CA-1); `CatalogListTest` (CA-2 y CA-3); `CatalogFormTest` (CA-4 a CA-6); `CatalogDeactivateTest` (CA-7 y CA-8); `CatalogSearchTest` (CA-9); `MainMenuTest` (CA-1 y CA-11). Se inyecta `FakeCatalogRepository` para no abrir Room. `CatalogSearchRotationTest` usa `createAndroidComposeRule<MainActivity>()`, siembra la base real con `RoomCatalogRepository`, navega a `Presupuestos` → `Catálogo`, escribe `flet`, cambia `requestedOrientation` y comprueba el campo y el filtro (CA-10); limpia la base en `@AfterClass`.
- **Instrumentados** (`./gradlew connectedAndroidTest` en `KallpaBase_API37`): `CatalogRepositoryTest` (orden `COLLATE NOCASE`, desactivación sin borrar fila); `CatalogPersistenceTest` (cerrar y reabrir la base con otro nombre de fichero); `CatalogMigrationTest` (v1 por SQL → v2 conservando el cliente y con `activo = 1` por defecto). Cubren CA-3, CA-7 y CA-12.
- **Regresión**: ejecutar sin editar `ClientListTest`, `ClientFormTest`, `ClientEditTest`, `ClientDeleteTest`, `ClientDetailTest`, `ClientSearchTest`, `ClientRepositoryTest` y `ClientPersistenceTest`. El único test existente modificado es `MainMenuTest`, en las aserciones afectadas por el hub y `Buscar`.
- **Puerta**: `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest`; salidas registradas en `review.md` durante `/spec.verify`.

## Compatibilidad y riesgos

- `minSdk 24` es compatible con Room 2.8.5 (mínimo API 23) y con `BigDecimal`; no se añaden permisos ni cambia `AndroidManifest.xml`.
- La migración v1→v2 es el mayor riesgo: el SQL del test debe reproducir exactamente el esquema v1 de `ClientEntity`, y `MainActivity` debe registrar `MIGRATION_1_2`; se valida con `CatalogMigrationTest` y no solo con `assembleDebug`.
- Habilitar `Presupuestos` con un hub (y no con la pantalla de presupuestos) obliga a ajustar la nota de la spec 003, cerrada; se registra en `review.md` para no desviar la spec de la verdad.
- `Buscar` estaba implementado como acción global habilitada; condicionarlo por destino es necesario para no romper F-02 al habilitar el hub. `MainMenuTest` es el único test previo que cambia.
- `CatalogState` replica la supresión de `TooManyFunctions` de `ClientsState`; los ficheros siguen PascalCase para cumplir la regla `filename` de ktlint.
- El símbolo `$` es ambiguo entre USD y la moneda local; se acepta hasta F-16 y se documenta como decisión deliberada.
- La rotación con `ActivityScenario` ya mostró inestabilidad puntual en el AVD durante la spec 004; si se repite, se reinicia el emulador y se repite el test sin rebajar CA-10.
- F-04 y F-05 reutilizarán este catálogo; no se añaden claves foráneas para no condicionar la baja lógica ni futuras migraciones.
