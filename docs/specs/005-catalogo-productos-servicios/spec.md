# 005 — Catálogo de productos/servicios

- Estado: cerrado
- Rama: `feature/005-catalogo-productos-servicios`
- PR: https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/16
- Fecha: 2026-11-29
- Relación: F-03 del roadmap (módulo `Presupuestos`), sobre la base verificada de F-01/F-11 (spec 002), F-23 (spec 003) y F-02 (spec 004). Previa a F-04.

## Contexto

Las specs 002, 003 y 004 dejaron una cartera de clientes operativa dentro del destino `Clientes`, con búsqueda, ficha de solo lectura y menú principal de cuatro destinos. El destino `Presupuestos` sigue visible pero deshabilitado con el indicador `Próximamente`, y las acciones de la barra superior permanecen deshabilitadas salvo `Buscar`, que solo tiene significado en `Clientes`.

El siguiente paso del MVP es armar presupuestos (F-04). Para no reescribir los mismos conceptos en cada presupuesto, el roadmap define F-03: un catálogo de ítems reutilizables con descripción y precio base. Esta spec entrega ese catálogo y un punto de entrada real dentro de `Presupuestos`, sin implementar todavía la creación de presupuestos.

## Problema

Hoy no existe ningún lugar para registrar los conceptos que se facturan habitualmente (productos o servicios) con su precio base. Cuando llegue F-04, el usuario tendría que teclear descripción y precio en cada presupuesto, con el consiguiente riesgo de inconsistencia y pérdida de tiempo. Además, el destino `Presupuestos` es una promesa visible sin pantalla detrás, y la acción global `Buscar` está habilitada incluso cuando no hay clientes en pantalla.

## Objetivos

- Crear un catálogo local de ítems reutilizables con descripción, precio base y estado activo/inactivo, persistido en Room.
- Ofrecer alta, edición, desactivación con confirmación, reactivación y búsqueda por descripción sin salir de la pantalla.
- Mostrar el precio con el símbolo `$` y dos decimales de forma determinista, almacenando el valor en céntimos para evitar errores de coma flotante.
- Habilitar el destino `Presupuestos` con un hub que expone `Catálogo` disponible y `Presupuestos` como `Próximamente`, manteniendo los cuatro destinos de F-23.
- Restringir `Buscar` al destino `Clientes`, deshabilitándolo en el hub.
- Migrar la base de datos de la versión 1 a la 2 sin perder los clientes existentes.
- Cubrir cada criterio de aceptación con un test unitario, Compose o instrumentado identificable, sin modificar los tests de las specs 002 y 004 salvo el ajuste puntual de `MainMenuTest`.

## No-objetivos

- No crear, editar ni duplicar presupuestos (F-04, F-06); no calcular subtotal, descuento, impuestos ni totales (F-05).
- No configurar moneda, numeración, datos del emisor ni validez por defecto (F-16). El símbolo `$` queda fijo en esta spec y se revisará cuando F-16 defina la moneda.
- No derivar el catálogo del stock (F-19) ni asociar proveedores (F-18); F-03 es independiente y podrá integrarse después.
- No añadir categorías, tipo producto/servicio, unidades ni imágenes; la descripción es el único texto de búsqueda.
- No borrar físicamente los ítems: la baja es lógica (`activo = false`) y conserva la fila para futuros presupuestos e historial (análogo a F-22 para clientes).
- No exportar ni importar el catálogo (F-14), no generar reportes (F-13) y no enviar ni generar PDF (F-09, F-10).
- No habilitar `Sincronizar`, `Reportes`, `Exportar`, `Acerca de`, `Operaciones` ni `Configuración` (F-15, F-13, F-14, F-16…F-21).
- No añadir un quinto destino, `Navigation Compose`, deep links ni back stack propio (F-23).
- No modificar el alta, edición, baja, búsqueda ni ficha de clientes de las specs 002 y 004.
- No mover `Nuevo cliente` ni introducir un FAB global.

## Requisitos funcionales

- RF-1: El destino `Presupuestos` pasa a estar habilitado sin indicador `Próximamente` y muestra un hub con dos entradas: `Catálogo` (habilitada) y `Presupuestos` (deshabilitada con `Próximamente`). Al pulsar `Presupuestos` no se navega; `Operaciones` y `Configuración` permanecen deshabilitadas.
- RF-2: La pantalla `Catálogo` lista los ítems activos ordenados por descripción ascendente sin distinción de mayúsculas/minúsculas, con su precio formateado `$12.50`, y las acciones `Nuevo ítem`, `Editar` y `Desactivar`. Con la vista activa vacía se muestra `Sin ítems`.
- RF-3: El formulario de alta recorta espacios en la descripción (obligatoria) y acepta el precio como texto con hasta dos decimales y valor ≥ 0. Al guardar se persiste en céntimos con un ID UUID y la fila aparece formateada.
- RF-4: Si la descripción está en blanco o el precio no es numérico, es negativo o tiene más de dos decimales, se muestran `La descripción es obligatoria` / `El precio base no es válido` y no se guarda nada.
- RF-5: `Editar` abre el formulario precargado y, al guardar, actualiza descripción y precio conservando el mismo ID.
- RF-6: `Desactivar` pide confirmación; al confirmar, la fila deja de aparecer en la vista activa pero sigue en la base con `activo = false`. El botón `Mostrar inactivos` revela esas filas con la acción `Reactivar`, que las devuelve a la vista activa. Cancelar la confirmación no cambia el estado.
- RF-7: El campo `Buscar ítem` filtra por subcadena de la descripción con `trim` e `ignoreCase`, tanto en la vista activa como en la de inactivos; `Limpiar` aparece solo con consulta no vacía y restaura el listado; sin coincidencias se muestra `Sin resultados` en lugar del estado vacío. La consulta se conserva al rotar (`rememberSaveable`).
- RF-8: `Buscar` está habilitado con descripción `Buscar clientes` solo cuando el destino activo es `Clientes`; en `Presupuestos` aparece deshabilitado con `Buscar, no disponible`. `Sincronizar`, `Más opciones` y su overflow siguen deshabilitados.
- RF-9: Los ítems sobreviven al cierre de la aplicación y la base migra de versión 1 a 2 conservando los clientes y creando la tabla nueva con `activo = 1` por defecto.
- RF-10: Los controles del hub, del formulario, de la búsqueda y de las acciones exponen semántica accesible; los deshabilitados indican su estado en `contentDescription`.
- RF-11: Se mantiene la firma pública `ClientsScreen(repository: ClientRepository, ...)`; `MainScreen` incorpora un `CatalogRepository` como parámetro y la nota de la spec 003 se actualiza al habilitarse el destino.

## Requisitos no funcionales

- RNF-1: Room pasa a `version = 2` con `MIGRATION_1_2` que crea `catalog_item` (`id`, `descripcion`, `precio_base_cents`, `activo`). No se alteran `ClientEntity`, `ClientDao` ni el orden de clientes; `exportSchema` se mantiene en `false`.
- RNF-2: El precio se modela como `Long` en céntimos; se parsea con `BigDecimal` y se formatea de forma manual con el prefijo `$` y dos decimales, sin depender del `Locale` del dispositivo.
- RNF-3: No se añaden dependencias: `gradle/libs.versions.toml`, `build.gradle.kts` y `app/build.gradle.kts` quedan sin cambios. La migración se prueba con un test instrumentado que crea el esquema v1 por SQL, sin `MigrationTestHelper` (requiere esquemas exportados que la v1 no generó).
- RNF-4: Compatibilidad con `minSdk 24`, Material 3, tests de UI con `createComposeRule` (API v2) y `lint` sin errores nuevos.
- RNF-5: Se sigue el patrón de la spec 002 (modelo de dominio, repositorio, casos de uso, state holder Compose con `rememberCoroutineScope`); no se añaden ViewModel, Hilt ni Navigation.
- RNF-6: Los tests de las specs 002 y 004 se ejecutan sin modificación. De `MainMenuTest` solo se ajustan las aserciones afectadas por la habilitación de `Presupuestos` y la deshabilitación de `Buscar` en ese destino.
- RNF-7: La puerta es `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest` en el AVD `KallpaBase_API37` antes de cerrar la spec.

## Criterios de aceptación

- [x] CA-1: Dado el arranque de la aplicación, cuando se selecciona `Presupuestos`, entonces se muestra el hub con `Catálogo` habilitado y `Presupuestos` deshabilitado con `Próximamente`, y al pulsar esta última no se navega; `Operaciones` y `Configuración` siguen deshabilitadas. Verificación: `BudgetsHubTest` y `MainMenuTest.destinoPresupuestos_habilitadoConHub` con `createComposeRule` → `./gradlew connectedAndroidTest`.
- [x] CA-2: Dado el catálogo vacío, cuando se abre `Catálogo`, entonces se muestra `Sin ítems` y el botón `Nuevo ítem`. Verificación: `CatalogListTest.listaVacia_muestraEstadoVacio` → `connectedAndroidTest`.
- [x] CA-3: Dados los ítems `Cables`, `Fletes` y `Anclajes` guardados en ese orden de inserción, cuando se abre el catálogo, entonces aparecen `Anclajes`, `Cables`, `Fletes` con precios como `$12.50` y las acciones `Editar`/`Desactivar` visibles. Verificación: `CatalogRepositoryTest.listaOrdenadaPorDescripcion` + `CatalogListTest.listadoOrdenadoYFormateado` → `./gradlew test` y `connectedAndroidTest`.
- [x] CA-4: Dada la alta con descripción `  Fletes  ` y precio `12.50`, cuando se guarda, entonces se persiste `Fletes` con `1250` céntimos, aparece como `$12.50` y el ID no está vacío. Verificación: `CreateCatalogItemUseCaseTest.guardaConId` y `CatalogPriceFormatterTest.formateaConSimboloDolar` → `./gradlew test`; `CatalogFormTest.altaValida_actualizaLista` → `connectedAndroidTest`.
- [x] CA-5: Dada la descripción en blanco o un precio `12.345` o `-1`, cuando se intenta guardar, entonces se muestran los mensajes de error correspondientes y el repositorio sigue sin ese ítem. Verificación: `CatalogValidatorTest` con casos de descripción y precio → `./gradlew test`; `CatalogFormTest.camposInvalidos_muestraErrores` → `connectedAndroidTest`.
- [x] CA-6: Dado `Fletes` con precio `$12.50`, cuando se edita a `Fletes urgentes` con precio `15` y se guarda, entonces se muestran `Fletes urgentes` y `$15.00` conservando el ID original. Verificación: `UpdateCatalogItemUseCaseTest.mantieneId` → `./gradlew test`; `CatalogFormTest.edicion_actualizaLista` → `connectedAndroidTest`.
- [x] CA-7: Dado `Fletes` activo, cuando se pulsa `Desactivar` y se confirma, entonces desaparece de la vista activa, la fila permanece en la base con `activo = false`, `Mostrar inactivos` la revela y `Reactivar` la devuelve a la vista activa. Verificación: `DeactivateCatalogItemUseCaseTest.desactivaConservaFila` y `ReactivateCatalogItemUseCaseTest.reactiva` → `./gradlew test`; `CatalogDeactivateTest.desactivarReactivar` y `CatalogRepositoryTest.desactivacionNoBorraFila` → `connectedAndroidTest`.
- [x] CA-8: Dado `Fletes` activo, cuando se pulsa `Desactivar` y se cancela, entonces sigue visible y activo. Verificación: `CatalogDeactivateTest.cancelar_noCambiaEstado` → `connectedAndroidTest`.
- [x] CA-9: Dados `Anclajes`, `Cables` y `Fletes`, cuando se escribe `  flet  ` en `Buscar ítem`, entonces solo se ve `Fletes`; con `zzz` se ve `Sin resultados` y no `Sin ítems`; al pulsar `Limpiar` vuelven los tres. Verificación: `SearchCatalogItemsUseCaseTest.filtraPorDescripcionIgnorandoMayusculasYEspacios` → `./gradlew test`; `CatalogSearchTest.busquedaYLimpiar` → `connectedAndroidTest`.
- [x] CA-10: Dada la consulta `flet` activa, cuando se rota el dispositivo, entonces el campo conserva `flet` y el listado sigue filtrado. Verificación: `CatalogSearchRotationTest.querySobreviveRotacion` con `ActivityScenario` → `connectedAndroidTest` en `KallpaBase_API37`.
- [x] CA-11: Dado el hub de `Presupuestos` activo, cuando se inspecciona la barra superior, entonces `Buscar` está deshabilitado con descripción `Buscar, no disponible`; al volver a `Clientes` sigue habilitado con `Buscar clientes`. Verificación: `MainMenuTest.barraSuperior_porDestino` → `connectedAndroidTest`, con regresión de `ClientSearchTest` sin cambios.
- [x] CA-12: Dada una base de datos v1 con un cliente guardado, cuando se abre la app con la base v2, entonces el cliente se conserva, la tabla `catalog_item` existe con `activo INTEGER NOT NULL DEFAULT 1`, y un alta y una desactivación sobreviven al cierre y reapertura. Verificación: `CatalogMigrationTest.migraV1AV2ConservandoClientes` (esquema v1 creado por SQL en el propio test) y `CatalogPersistenceTest.altaYDesactivacionSobrevivenReinicio` → `connectedAndroidTest`.
- [x] CA-13: Dado el cambio completo, cuando se ejecutan la puerta local y los instrumentados, entonces `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` termina en `BUILD SUCCESSFUL` y `./gradlew connectedAndroidTest` pasa con 0 fallos en `KallpaBase_API37`, incluidos los tests sin cambios de las specs 002, 003 y 004. Verificación: salidas de ambos comandos registradas en `review.md` durante `/spec.verify`.

## Pruebas requeridas

- Unitarias: `CatalogValidatorTest`, `CreateCatalogItemUseCaseTest`, `UpdateCatalogItemUseCaseTest`, `DeactivateCatalogItemUseCaseTest`, `ReactivateCatalogItemUseCaseTest`, `SearchCatalogItemsUseCaseTest` y `CatalogPriceFormatterTest`, con `FakeCatalogRepository` en memoria. Más regresión de `ClientValidatorTest`, `CreateClientUseCaseTest`, `UpdateClientUseCaseTest`, `DeleteClientUseCaseTest` y `SearchClientsUseCaseTest`. Ejecutar con `./gradlew test`.
- Compose UI: `BudgetsHubTest`, `CatalogListTest`, `CatalogFormTest`, `CatalogDeactivateTest`, `CatalogSearchTest` y `CatalogSearchRotationTest` con `createComposeRule` (API v2). Ajustar únicamente las aserciones de `MainMenuTest` afectadas por el hub y por `Buscar`. Ejecutar con `./gradlew connectedAndroidTest`.
- Instrumentadas: `CatalogRepositoryTest`, `CatalogPersistenceTest` y `CatalogMigrationTest` contra Room real, en el AVD `KallpaBase_API37` (Pixel 9 x86_64 / Google APIs); regresión sin editar de `ClientListTest`, `ClientFormTest`, `ClientEditTest`, `ClientDeleteTest`, `ClientDetailTest`, `ClientSearchTest`, `ClientRepositoryTest` y `ClientPersistenceTest`.

## Riesgos y decisiones abiertas

- **Decisión confirmada**: el catálogo entra por un hub en `Presupuestos`; la spec 003 (cerrada) debe actualizar su nota de riesgos al habilitarse el destino y el cambio se documenta en `review.md`.
- **Decisión confirmada**: símbolo `$` fijo y dos decimales hasta que F-16 defina moneda; riesgo de ambigüedad entre USD y moneda local, aceptado para esta spec.
- **Decisión confirmada**: baja lógica con `Mostrar inactivos` y `Reactivar` en lugar de baja física; evita perder referencias futuras de F-04/F-08.
- **Decisión confirmada**: búsqueda incluida desde esta spec, limitada a la descripción; no se añaden filtros por precio, estado ni categoría.
- **Decisión de documento**: F-03 pasa a prioridad `MVP` en `docs/ROADMAP.md` para reflejar que se ejecuta antes que F-04; la tabla seguía marcándolo como `Fase 2`.
- El orden `ORDER BY descripcion COLLATE NOCASE ASC` se fija en CA-3; cualquier normalización posterior obliga a actualizar el criterio antes de implementar.
- La migración v1→v2 es el punto de mayor riesgo: se comprueba con `CatalogMigrationTest` que crea el esquema v1 por SQL, no solo con `assembleDebug`.
- La rotación se verifica con `ActivityScenario`; se mantiene esa estrategia y, si resulta inestable en el AVD durante `/spec.verify`, se reevaluará sin rebajar CA-10.
- El precio en céntimos con `BigDecimal` evita errores de coma flotante cuando F-05 multiplique por cantidad; no se añaden dependencias de dinero.
- **Cierre (PR #16):** la columna Spec de F-03 quedó `cerrado` con PR #16 y CI verde (run `46270932705`); el hub de `Presupuestos` está habilitado con `Catálogo` disponible y la entrada de creación sigue deshabilitada hasta F-04.
- **Actualización (spec 006, F-04/F-05):** la entrada `Presupuestos` del hub quedó habilitada y los ítems del catálogo ampliaron su snapshot con `costoMaterialCents`, `costoInsumosCents`, `horasCents`, `tarifaHoraCents`, `gastosFijosPorHoraCents` y `margenGananciaBps` mediante `MIGRATION_2_3`. El alta, edición, desactivación, búsqueda y orden del catálogo no cambian; los CA de esta spec cerrada no se reescriben y la migración se comprueba en `BudgetMigrationTest` (detalle en `docs/specs/006-crear-presupuesto/review.md`).
- **Actualización (spec 009, F-25):** `Catálogo` deja de abrirse desde el hub de `Presupuestos` y pasa a ser un destino de primer nivel (`MainDestination.CATALOG`) que compone `CatalogScreen` directamente. Se conserva la firma pública `CatalogScreen(repository, modifier, moneyFormatter)` y la lógica de la spec 005; solo cambia su punto de entrada y desaparece el «Volver al HUB». El detalle está en `docs/specs/009-shell-navegacion/`.
