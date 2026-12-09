# 009 — Shell y navegación principal v2

- Estado: verificado
- Rama: `feature/009-shell-navegacion`
- Fecha: 2026-12-06
- Relación: F-25 del roadmap (módulo `Transversal`, prioridad `MVP`). Evoluciona F-23 (spec 003) y sustituye el hub intermedio de `Presupuestos` de las specs 005 y 006. Se apoya en las specs cerradas 002, 003, 004, 005, 006, 007 y 008. No cubre Operaciones (F-18…F-21), sincronización/multiusuario (F-15) ni el flujo «Salir» (diferido).

## Contexto

La navegación principal vigente proviene de la spec 003 (F-23) y fue evolucionando con las specs posteriores. Hoy la `NavigationBar` inferior expone cuatro destinos `Clientes | Presupuestos | Operaciones (Fase 2) | Configuración`, donde:

- `Clientes` abre `ClientsScreen` con alta, edición, baja lógica, búsqueda y ficha (specs 002 y 004).
- `Presupuestos` abre un hub intermedio con dos entradas: `Catálogo` (spec 005) y `Presupuestos` (listado, formulario, detalle y entrega, specs 006 y 007).
- `Operaciones` es un destino visible pero deshabilitado con el indicador `Fase 2`.
- `Configuración` abre la configuración del negocio (spec 008).

El roadmap redefinió la navegación objetivo en F-25: barra inferior de primer nivel `Clientes | Catálogo | Presupuestos | Configuración`, con `Catálogo` fuera del hub de `Presupuestos`, `Presupuestos` abriendo su listado directamente y una pantalla de inicio con el logo Kallpa al abrir la app. La regla de habilitación de la spec 003 exige que cada destino o acción se habilite solo cuando su pantalla esté implementada y su spec verificada; las pantallas de los cuatro destinos ya están cerradas, así que esta spec puede reordenar el primer nivel sin habilitar módulos nuevos.

## Problema

- Llegar a `Catálogo` requiere entrar primero a `Presupuestos` y elegir la entrada del hub: un salto adicional frente al resto de módulos, que se abren directo desde la barra inferior.
- `Presupuestos` arranca en un hub en lugar de su listado, sumando un paso y dejando un «Volver al HUB» que ya no aporta valor.
- `Operaciones` ocupa un lugar de primer nivel que pertenece a Fase 2; comunica un módulo inexistente y desplaza a `Catálogo`.
- La app abre directamente en `Clientes`, sin una pantalla de inicio que muestre la marca Kallpa.
- El «atrás» depende de hubs intermedios y no es consistente entre destinos: unas pantallas vuelven a un hub que va a desaparecer y otras no.

## Objetivos

- Fijar la `NavigationBar` de primer nivel con exactamente cuatro destinos en orden `Clientes`, `Catálogo`, `Presupuestos`, `Configuración`, retirando `Operaciones`.
- Llevar `Catálogo` a primer nivel y abrirlo directo, sacándolo del hub de `Presupuestos`.
- Hacer que `Presupuestos` abra su listado directamente (con su acción `Nuevo presupuesto`), eliminando el hub y el «Volver al HUB».
- Mostrar una pantalla de inicio con el logo Kallpa al abrir la app.
- Definir un comportamiento de «atrás» consistente para pantallas anidadas y de primer nivel.
- Preservar la funcionalidad y los tests de las specs 002 a 008, admitiendo solo los ajustes de aserciones de navegación que exige el nuevo primer nivel.
- Mantener Material 3 y cuatro destinos, sin `Navigation Compose` salvo que la estrategia de «atrás» lo justifique (decisión abierta).

## No-objetivos

- No implementar ni habilitar `Operaciones` (F-18…F-21), sincronización, backend, roles ni clientes compartidos (F-15).
- No implementar `Salir`/`Cerrar` (queda diferido) ni `Sincronizar`, `Reportes`, `Exportar` o `Acerca de`; esas acciones siguen deshabilitadas.
- No añadir un quinto destino, deep links ni un back stack de varios niveles con `Navigation Compose` mientras no haga falta.
- No cambiar la lógica interna, repositorios, modelos ni formularios de las pantallas de las specs 002 a 008; solo se reordena su punto de entrada en la navegación.
- No introducir `ViewModel`, Hilt ni `DataStore`; no añadir dependencias salvo que se confirme `Navigation Compose` en una decisión posterior.
- No reabrir ni reescribir los criterios de aceptación de specs cerradas; sus notas de navegación se sincronizan en la documentación durante la implementación.
- No hacer `commit`, `push` ni PR en esta fase: la spec es solo el contrato.

## Requisitos funcionales

- RF-1: La `NavigationBar` inferior muestra exactamente cuatro destinos, en este orden: `Clientes`, `Catálogo`, `Presupuestos`, `Configuración`. `Operaciones` no aparece en la barra.
- RF-2: Los cuatro destinos están habilitados, sin indicador `Próximamente`/`Fase 2`, y exponen `contentDescription` con el nombre del destino y estado `disponible`. `Clientes` es el destino seleccionado tras entrar al shell.
- RF-3: `Catálogo` es un destino de primer nivel: al seleccionarlo se abre `CatalogScreen` directamente (listado, búsqueda, alta, edición y desactivación de la spec 005), sin pasar por `Presupuestos` y sin «Volver al HUB».
- RF-4: `Presupuestos` abre su listado directamente (`BudgetList`) con la acción `Nuevo presupuesto`; no existe hub intermedio ni entrada `Catálogo` dentro de `Presupuestos`.
- RF-5: Al abrir la app en frío se muestra una pantalla de inicio (`Home`) con el logo Kallpa (un acceso con `contentDescription` que incluya `Kallpa`) y la acción `Comenzar`; al pulsarla se entra al shell con `Clientes` seleccionado. `Home` no es un destino de la `NavigationBar` (decisión abierta: inicio persistente vs. splash; ver Riesgos).
- RF-6: Cambiar de destino muestra la pantalla principal de ese destino y actualiza el título de la `TopAppBar`. La selección de destino y la pantalla interna activa se conservan al rotar (`rememberSaveable`).
- RF-7: El «atrás» del sistema es consistente: en pantallas anidadas (formulario, detalle, alta de línea) vuelve a la pantalla principal de su destino; en una pantalla principal de primer nivel sale de la app (comportamiento estándar de Android) y nunca vuelve a un hub eliminado.
- RF-8: La `TopAppBar` muestra el título del destino activo y mantiene las acciones `Buscar`, `Sincronizar` y el overflow `Reportes`/`Exportar`/`Acerca de`. `Buscar` está habilitado con `Buscar clientes` solo en `Clientes` y deshabilitado en el resto con `Buscar, no disponible`; `Sincronizar` y el overflow siguen deshabilitados con su estado en `contentDescription`.
- RF-9: Los cuatro destinos, el logo, `Comenzar` y las acciones de la barra superior exponen semántica accesible; el destino seleccionado se anuncia como tal y los controles deshabilitados indican su estado.
- RF-10: Se mantienen las firmas públicas de las pantallas de las specs 002 a 008 (`ClientsScreen`, `CatalogScreen`, listado/formulario/detalle de presupuestos, `SettingsScreen`). `MainScreen` concentra el cableado de repositorios y callbacks; no se introduce `Navigation Compose` salvo decisión confirmada.

## Requisitos no funcionales

- RNF-1: Usar `Scaffold`, `TopAppBar` y `NavigationBar` de Material 3, compatible con `minSdk 24` y Compose; tests de UI con `createComposeRule` (API v2).
- RNF-2: Sin dependencias nuevas por defecto: `gradle/libs.versions.toml` y `app/build.gradle.kts` no cambian. Si se adopta `Navigation Compose`, se declara en el catálogo, nunca como literal, y se registra en `plan.md`.
- RNF-3: Se preservan las firmas públicas de las pantallas; el shell pasa repositorios y callbacks a cada composable sin alterar su lógica. No se añaden `ViewModel`, Hilt ni `DataStore`.
- RNF-4: Los tests de las specs 002 a 008 pasan sin cambios funcionales. Solo se ajustan las aserciones que enumeran destinos de la barra (`MainMenuTest`), las del hub que desaparece (`BudgetsHubTest` o su reemplazo) y las que referencian `Operaciones`; los ajustes se documentan en `review.md`.
- RNF-5: `ktlint`, `detekt` y `lint` sin errores nuevos; puerta local `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest` en el AVD `KallpaBase_API37` (Pixel 9 x86_64 / Google APIs).
- RNF-6: No se versionan secretos, `local.properties` ni keystore; la navegación no toca datos persistentes ni migraciones.

## Criterios de aceptación

- [ ] CA-1: Dado un arranque en frío, cuando se inicia la app, entonces se muestra `Home` con el logo Kallpa y la acción `Comenzar`; al pulsar `Comenzar` se ve el shell con los cuatro destinos y `Clientes` seleccionado. Verificación: `HomeScreenTest.muestraLogoYComenzar` y `MainMenuTest.arranque_muestraShellConClientes` con `createComposeRule` → `./gradlew connectedAndroidTest`.
- [ ] CA-2: Dado el shell, cuando se inspecciona la `NavigationBar`, entonces aparecen exactamente `Clientes`, `Catálogo`, `Presupuestos`, `Configuración` en ese orden, no aparece `Operaciones` y los cuatro están habilitados con `contentDescription` `…, disponible`. Verificación: `MainMenuTest.menuInicial_cuatroDestinosSinOperaciones` → `./gradlew connectedAndroidTest`.
- [ ] CA-3: Dado el shell, cuando se pulsa `Catálogo`, entonces se abre `CatalogScreen` directamente (listado y búsqueda del catálogo) sin pasar por `Presupuestos` y sin `Volver al HUB`. Verificación: `MainMenuTest.catalogoAbreDirecto` y regresión de `CatalogListTest` → `./gradlew connectedAndroidTest`.
- [ ] CA-4: Dado el shell, cuando se pulsa `Presupuestos`, entonces se abre el listado de presupuestos directamente, sin hub intermedio, y la acción `Nuevo presupuesto` está disponible. Verificación: `MainMenuTest.presupuestosAbreListado` y regresión de `BudgetListTest` → `./gradlew connectedAndroidTest`.
- [ ] CA-5: Dado el shell, cuando se recorre `Catálogo → Presupuestos → Configuración → Clientes`, entonces cada destino muestra su pantalla principal y su título en la `TopAppBar`, y `Catálogo` ya no aparece dentro de `Presupuestos`. Verificación: `MainMenuTest.recorridoDestinosYTitulos` → `./gradlew connectedAndroidTest`.
- [ ] CA-6: Dado un destino con su pantalla interna abierta (p. ej. un formulario del catálogo o el detalle de un presupuesto), cuando se rota el dispositivo, entonces se conservan el destino seleccionado y la pantalla interna. Verificación: `NavigationRotationTest.estadoSobreviveRotacion` con `ActivityScenario` → `./gradlew connectedAndroidTest` en `KallpaBase_API37`.
- [ ] CA-7: Dado un formulario o detalle abierto desde un destino, cuando se pulsa atrás, entonces se vuelve a la pantalla principal de ese destino; dado un destino de primer nivel en su pantalla principal, cuando se pulsa atrás, entonces sale de la app y no navega a un hub eliminado. Verificación: `BackNavigationTest.anidadoVuelveAListaYPrimerNivelSale` → `./gradlew connectedAndroidTest`.
- [ ] CA-8: Dado el shell, cuando se cambia de destino, entonces la `TopAppBar` muestra el título correspondiente y `Buscar` está habilitado con `Buscar clientes` solo en `Clientes` y deshabilitado en el resto con `Buscar, no disponible`; `Sincronizar` y el overflow siguen deshabilitados. Verificación: `MainMenuTest.barraSuperior_porDestino` → `./gradlew connectedAndroidTest`.
- [ ] CA-9: Dada la `NavigationBar` y la `TopAppBar`, cuando se inspecciona la semántica, entonces cada destino tiene etiqueta, el seleccionado se anuncia como tal, el logo y `Comenzar` son accesibles y todo control deshabilitado indica su estado en `contentDescription`. Verificación: `MainMenuTest.semanticaAccesible` → `./gradlew connectedAndroidTest`.
- [ ] CA-10: Dado el cambio completo, cuando se ejecutan los tests existentes, entonces las specs 002 a 008 pasan sin cambios funcionales, con únicamente los ajustes de aserciones de navegación permitidos en RNF-4, y las pantallas conservan alta/edición/baja/búsqueda de clientes, catálogo, presupuestos y configuración. Verificación: `./gradlew connectedAndroidTest` en `KallpaBase_API37`.
- [ ] CA-11: Dado el cambio completo, cuando se ejecuta la puerta local, entonces `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` termina en `BUILD SUCCESSFUL` y `./gradlew connectedAndroidTest` pasa con 0 fallos. Verificación: salidas de ambos comandos registradas en `review.md` durante `/spec.verify`.

## Pruebas requeridas

- Unitarias: no aplica lógica de negocio nueva; se mantienen los tests unitarios existentes de las specs 002 a 008. Si el shell introduce un state holder propio, se cubre con un test de estado (`NavigationStateTest`) ejecutado con `./gradlew test`.
- Compose UI: `HomeScreenTest` (logo y `Comenzar`), `MainMenuTest` (cuatro destinos sin `Operaciones`, apertura directa de `Catálogo` y `Presupuestos`, títulos, `Buscar` por destino y semántica), `NavigationRotationTest` (estado ante rotación) y `BackNavigationTest` (atrás anidado y de primer nivel) con `createComposeRule` (API v2). Ejecutar con `./gradlew connectedAndroidTest`.
- Instrumentadas: `connectedAndroidTest` en `KallpaBase_API37`, con regresión de `ClientListTest`, `ClientFormTest`, `ClientEditTest`, `ClientDeleteTest`, `ClientDetailTest`, `ClientSearchTest`, `ClientRepositoryTest`, `ClientPersistenceTest`, `CatalogListTest`, `CatalogFormTest`, `CatalogDeactivateTest`, `CatalogSearchTest`, `CatalogRepositoryTest`, `CatalogMigrationTest`, `BudgetListTest`, `BudgetFormTest`, `BudgetDetailTest`, `BudgetEditRepositoryTest`, `BudgetDuplicateRepositoryTest`, `BudgetSaveAsNewRepositoryTest`, `BudgetMigrationTest`, `BudgetPersistenceTest` y `Settings*` de la spec 008, sin cambios funcionales salvo las aserciones de navegación de RNF-4.

## Riesgos y decisiones abiertas

- **Decisión propuesta (Home):** `Home` es una pantalla de inicio con logo y `Comenzar`, no un destino de la barra inferior. Alternativas a confirmar: splash automático que avanza al cargar, o `Home` persistente con accesos directos a los cuatro módulos. La decisión cambia CA-1 y debe cerrarse antes de `/spec.plan`.
- **Decisión propuesta (atrás):** se mantiene navegación por estado con `BackHandler` para pantallas anidadas, sin `Navigation Compose`. Si el «atrás» consistente requiere un back stack real, se adopta `Navigation Compose` y se declara en `libs.versions.toml`; confirmar antes de implementar.
- **Decisión propuesta (Operaciones):** se retira `Operaciones` de la barra al no ser parte de la navegación de primer nivel del MVP; el módulo sigue en Fase 2 (F-18…F-21). Confirmar que no debe quedar visible como destino deshabilitado.
- **Decisión propuesta (Buscar):** `Buscar` sigue habilitado solo en `Clientes`, aunque `Catálogo` y `Presupuestos` tienen búsqueda propia en pantalla. Confirmar si el nuevo primer nivel exige habilitarlo en otros destinos.
- **Riesgo:** eliminar el hub de `Presupuestos` toca aserciones de `BudgetsHubTest`, `MainMenuTest` y notas de las specs 003/005/006 cerradas; el alcance de los ajustes se limita a RNF-4 y se documenta en `review.md` y en la tabla de navegación de `docs/ROADMAP.md` durante la implementación.
- **Riesgo:** `CatalogScreen` y las pantallas de presupuestos hoy ofrecen un «volver» hacia el hub; al pasar a primer nivel hay que retirar esa acción sin romper sus flujos ni sus tests.
- **Riesgo:** el logo Kallpa requiere un recurso de imagen que aún puede no existir; si no está disponible, se usa una marca temporal (`Text`/`Icon` con `contentDescription` `Kallpa`) y se sustituye al incorporar el asset, sin cambiar los CA.
- **Abierto:** si `Home` debe mostrar estado de carga inicial o los últimos presupuestos/clientes; el MVP propuesto solo muestra logo y `Comenzar`.
- **Abierto:** si el orden de destinos debe permitir reordenar `Catálogo` y `Presupuestos`; la spec fija el orden del roadmap.
- **Abierto:** manejo del «Salir/Cerrar» diferido: no se implementa en esta spec y queda para una spec posterior.
