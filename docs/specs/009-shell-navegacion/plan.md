# Plan técnico — 009

## Decisiones

- **Navegación por estado, sin `Navigation Compose`.** El shell tiene un solo nivel de destinos y la navegación anidada ya vive dentro de cada pantalla (`BudgetSection`). Se resuelve con `selectedDestination` + `rememberSaveable` y un `BackHandler` local en `BudgetsScreen`; así no se añaden dependencias ni un back stack paralelo al de Android. *Requiere confirmación (ver Riesgos).*
- **`Home` como compuerta dentro de `MainScreen` con `startOnHome`.** Se añade `startOnHome: Boolean = false`; `MainActivity` pasa `true`. Así el arranque real muestra el inicio con logo, los tests que invocan `MainScreen` directamente conservan el shell y `Home` es testeable con `createComposeRule`. Consecuencia: los tests que lanzan `MainActivity` (`createAndroidComposeRule<MainActivity>`) deben pulsar `Comenzar` una vez.
- **Logo Kallpa como marca temporal `Text("Kallpa")`.** No existe un asset en `app/src/main/res`; la spec permite una marca temporal con `contentDescription` `Kallpa`. Se evita inventar un recurso y, cuando producto entregue el logo, se sustituye por `Image`/`painterResource` sin cambiar los CA.
- **`Catálogo` pasa a primer nivel.** Se añade `MainDestination.CATALOG` (título `Catálogo`, `contentDescription` `Catálogo, disponible`, habilitado) que compone `CatalogScreen` directamente desde `MainScreen`. Se elimina la sección `CATALOG` del hub y la dependencia del buscador "Buscar ítem" respecto al hub.
- **`Presupuestos` abre el listado directo.** `BudgetsScreen` inicia en `BudgetSection.LIST`; se eliminan `BudgetSection.HUB`, `BudgetSection.CATALOG` y toda referencia a `BudgetsHubScreen`. `Nuevo presupuesto` sigue disponible en el listado.
- **Se retira `Operaciones` del primer nivel.** Se elimina `MainDestination.OPERATIONS` y su rama del `when`; el módulo sigue en Fase 2 (F-18…F-21) fuera de esta navegación.
- **`Atrás` consistente.** `BudgetsScreen` añade `BackHandler(enabled = section != LIST)` para volver de `FORM`/`DETAIL` a `LIST`. Los formularios de `Clientes` y `Catálogo` ya son diálogos (`AlertDialog`), así que el atrás del sistema los descarta con su `onDismissRequest`. En una pantalla principal de primer nivel no se instala `BackHandler`, por lo que el atrás sale de la app.
- **`Buscar` sigue habilitado solo en `Clientes`.** `Catálogo` y `Presupuestos` mantienen su búsqueda interna en pantalla (no se toca); la acción global no cambia de alcance.
- **Sin cambios de persistencia ni migraciones.** La navegación no toca Room, modelos ni repositorios; se preservan las firmas públicas de las pantallas de las specs 002 a 008.

## Archivos a crear o modificar

- `app/src/main/java/com/kallpa/base/ui/MainScreen.kt`: reescribir `MainDestination` a `CLIENTS`, `CATALOG`, `BUDGETS`, `SETTINGS`; añadir `startOnHome` y `showHome` (`rememberSaveable`); mapear `CATALOG -> CatalogScreen(catalogRepository, moneyFormatter)`; quitar `OPERATIONS`; dejar `Buscar` habilitado solo en `CLIENTS`.
- `app/src/main/java/com/kallpa/base/ui/HomeScreen.kt` (**nuevo**): composable sin estado con la marca Kallpa (`Text` + `contentDescription = "Kallpa"`) y el botón `Comenzar` que invoca `onStart`; semántica accesible.
- `app/src/main/java/com/kallpa/base/MainActivity.kt`: pasar `startOnHome = true` a `MainScreen`; sin más cambios de cableado.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetsScreen.kt`: `section` inicia en `BudgetSection.LIST`; quitar ramas `HUB`/`CATALOG`; `onCancel` del formulario vuelve a `LIST`; añadir `BackHandler` para `FORM`/`DETAIL` → `LIST`; quitar el import de `CatalogScreen` (el catálogo ya no se compone aquí).
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetSection.kt`: reducir el enum a `LIST`, `FORM`, `DETAIL`.
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetListScreen.kt`: eliminar el botón `Volver al hub` y el parámetro `onBackClick` (el listado es ahora pantalla principal de primer nivel).
- `app/src/main/java/com/kallpa/base/ui/budgets/BudgetsHubScreen.kt` (**eliminar**): el hub ya no existe.
- `app/src/androidTest/java/com/kallpa/base/ui/MainMenuTest.kt`: actualizar a cuatro destinos sin `Operaciones`; reemplazar las aserciones del hub por apertura directa de `Catálogo` y `Presupuestos`; añadir títulos por destino, semántica y el flujo de `Home` + `Comenzar`.
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetsHubTest.kt` (**eliminar**): su pantalla deja de existir; la cobertura de entrada a presupuestos pasa a `MainMenuTest`.
- `app/src/androidTest/java/com/kallpa/base/ui/CatalogSearchRotationTest.kt`: navegar a `Catálogo` directo (quitar el paso por `Presupuestos`) y pulsar `Comenzar` tras el arranque.
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetFormRotationTest.kt`: pulsar `Comenzar` y quitar el paso `Abrir presupuestos` (el listado es directo).
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetEditRotationTest.kt`: pulsar `Comenzar` y quitar el paso `Abrir presupuestos` en los helpers que abren el formulario/detalle.
- `app/src/androidTest/java/com/kallpa/base/ui/SettingsRotationTest.kt` y `app/src/androidTest/java/com/kallpa/base/ui/ClientSearchRotationTest.kt`: añadir el toque de `Comenzar` tras lanzar `MainActivity`.
- `app/src/androidTest/java/com/kallpa/base/ui/BudgetListTest.kt` y `BudgetListActionsTest.kt`: quitar el argumento `onBackClick` y cualquier aserción sobre `Volver al hub`.
- `app/src/androidTest/java/com/kallpa/base/ui/HomeScreenTest.kt` (**nuevo**): logo y `Comenzar` con `createComposeRule`; transición al shell con `MainScreen(startOnHome = true)`.
- `app/src/androidTest/java/com/kallpa/base/ui/NavigationRotationTest.kt` (**nuevo**): conservar destino y pantalla interna ante rotación con `ActivityScenario`.
- `app/src/androidTest/java/com/kallpa/base/ui/BackNavigationTest.kt` (**nuevo**): atrás anidado vuelve a la lista y primer nivel sale de la app.
- `gradle/libs.versions.toml`: **ninguna** dependencia nueva (se usa `androidx.activity.compose.BackHandler`, ya disponible por `setContent`).
- `app/src/main/res`: **sin cambios**; la marca Kallpa es temporal en Compose, no un asset.

## Estado y UI (Compose)

- **Estado del shell (`MainScreen`):** `selectedDestination: MainDestination` (`rememberSaveable`, por defecto `CLIENTS`), `showHome: Boolean` (`rememberSaveable`, inicializado con `startOnHome`), `searchRequest: Int` y `pendingBudgetClientId: String?` (sin cambios). Mientras `showHome` sea `true` se compone `HomeScreen(onStart = { showHome = false })`; al pulsar `Comenzar` se muestra el `Scaffold` con `Clientes` seleccionado.
- **Enum `MainDestination`:** cuatro entradas `CLIENTS("Clientes")`, `CATALOG("Catálogo")`, `BUDGETS("Presupuestos")`, `SETTINGS("Configuración")`, todas `enabled = true`, `indicator = null` y `contentDescription = "<título>, disponible"`. El orden del enum define el orden de la `NavigationBar`.
- **Composables Material 3:** `Scaffold`, `TopAppBar` (título por destino, `Buscar`/`Sincronizar`/overflow sin cambios), `NavigationBar` + `NavigationBarItem` (ícono alfabético actual y `alwaysShowLabel`), `Button` para `Comenzar`. `HomeScreen` usa `Column`/`Spacer` centrados con `Text("Kallpa")` y su `contentDescription`.
- **Navegación anidada (`BudgetsScreen`):** `section` (`rememberSaveable`, inicial `LIST`) con `LIST`, `FORM`, `DETAIL`; `BackHandler(enabled = section != LIST)` devuelve a `LIST`. `Clientes` y `Catálogo` mantienen sus formularios como diálogos, sin `BackHandler` adicional.
- **Semántica:** `contentDescription` de destinos, `Comenzar`, logo y acciones; `NavigationBarItem` anuncia selección; controles deshabilitados mantienen su descripción de estado.

## Estrategia de tests

- **Unitarias (JUnit, `./gradlew test`):** no aplica lógica de negocio nueva. Se mantienen intactos los tests de dominio de las specs 002 a 008. Si al implementar se extrae un helper puro de destinos, se cubre con un `NavigationStateTest`; no es obligatorio para el plan mínimo.
- **Compose UI (`createComposeRule`, `./gradlew connectedAndroidTest`):**
  - `HomeScreenTest`: la marca `Kallpa` y `Comenzar` son visibles/accesibles; con `MainScreen(startOnHome = true)` al pulsar `Comenzar` aparece el shell con `Clientes` seleccionado (CA-1).
  - `MainMenuTest`: cuatro destinos en orden sin `Operaciones` (CA-2), `Catálogo` abre directo (CA-3), `Presupuestos` abre listado con `Nuevo presupuesto` (CA-4), recorrido y títulos (CA-5), `Buscar` por destino y `Sincronizar`/overflow deshabilitados (CA-8), semántica (CA-9).
- **Instrumentadas (`createAndroidComposeRule<MainActivity>` / `ActivityScenario`, `./gradlew connectedAndroidTest` en `KallpaBase_API37`):**
  - `NavigationRotationTest`: abrir un formulario de catálogo o el detalle de un presupuesto, rotar y conservar destino + pantalla (CA-6).
  - `BackNavigationTest`: desde un formulario/detalle el atrás vuelve a la lista; en una pantalla principal de primer nivel el atrás sale de la app y no navega a un hub (CA-7).
  - Regresión con ajustes de navegación permitidos: `CatalogSearchRotationTest`, `BudgetFormRotationTest`, `BudgetEditRotationTest`, `SettingsRotationTest`, `ClientSearchRotationTest` (toque de `Comenzar` y pasos de hub eliminados), `BudgetListTest`/`BudgetListActionsTest` (sin `onBackClick`), y el resto de specs 002–008 sin cambios funcionales (CA-10). Se elimina `BudgetsHubTest`.
  - Puerta completa (CA-11): `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest`.

## Compatibilidad y riesgos

- **`minSdk 24` y permisos:** sin cambios; no se añaden permisos ni APIs por encima de `minSdk`. `BackHandler` y Material 3 ya están disponibles.
- **Persistencia/migraciones:** ninguna; no se toca Room ni `BusinessSettings`. Los tests de migración de las specs 002–008 siguen igual.
- **Dependencias:** ninguna nueva por defecto. Si se confirma `Navigation Compose` para el atrás, habría que declarar `androidx.navigation:navigation-compose` en `gradle/libs.versions.toml` y `app/build.gradle.kts`; el plan mínimo no lo requiere.
- **Impacto en CI:** el cambio de mayor superficie es que los tests que lanzan `MainActivity` ven ahora `Home` y deben pulsar `Comenzar`; es un ajuste de navegación acotado a cinco archivos. Si se prefiere evitar ese toque, la alternativa es un arranque sin `Comenzar` (splash automático), que contradice RF-5 y exigiría actualizar la spec.
- **Deletes:** `BudgetsHubScreen.kt` y `BudgetsHubTest.kt` se eliminan; hay que comprobar que ningún otro archivo los importe (`grep` mostró solo `BudgetsScreen` y `BudgetsHubTest`).
- **Riesgo de regresión en presupuestos:** `BudgetsScreen` y `BudgetListScreen` cambian su navegación interna; los tests que renderizan pantallas directamente (`BudgetFormTest`, `BudgetDetailTest`, etc.) no dependen del hub, pero se corren completos para confirmar.
- **Logo:** si producto entrega el asset, se sustituye la marca temporal por `Image(painterResource(R.drawable.ic_kallpa_logo), contentDescription = "Kallpa")`; los CA no cambian.
- **Documentación a sincronizar durante la implementación:** tabla de navegación de `docs/ROADMAP.md` y notas de las specs 003/005/006 (cerradas) para reflejar el nuevo primer nivel; el detalle se registra en `review.md`.

## Decisiones que requieren confirmación humana (antes de `/spec.tasks`)

1. **`Home` real vs. splash:** se propone `Home` con `Comenzar` como compuerta en `MainScreen` (producción `startOnHome = true`). Alternativa: splash automático sin toque, que reduce el cambio en cinco tests pero contradice RF-5.
2. **`Navigation Compose`:** se propone no adoptarlo (estado + `BackHandler`). Confirmar si se prefiere un back stack formal.
3. **`Operaciones`:** confirmar su retiro definitivo de la barra (no queda como destino deshabilitado).
4. **`Buscar`:** confirmar que sigue habilitado solo en `Clientes` y no se extiende a `Catálogo`/`Presupuestos`.
5. **Logo:** confirmar la marca temporal `Text("Kallpa")` o el aporte del asset definitivo.
