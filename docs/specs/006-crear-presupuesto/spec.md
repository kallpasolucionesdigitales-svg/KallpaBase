# 006 — Crear presupuesto

- Estado: cerrado
- Rama: `feature/006-crear-presupuesto`
- PR: https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/17
- Fecha: 2026-11-29
- Relación: F-04 (crear presupuesto), F-05 (cálculo de totales), F-07 (estados y vencimiento), F-08 (listado por cliente, alcance mínimo), F-09 (PDF), F-10 (email/WhatsApp) y F-24 (captura/imagen del presupuesto) del roadmap (módulo `Presupuestos`). Se apoya en las specs cerradas 002 (clientes y persistencia), 003 (navegación), 004 (búsqueda y ficha) y 005 (catálogo). F-16 queda pendiente.

## Contexto

Las specs 002 a 005 dejaron una cartera de clientes operativa, un menú principal de cuatro destinos, búsqueda y ficha de clientes, y un hub de `Presupuestos` con el catálogo disponible. La entrada de creación sigue deshabilitada con `Próximamente` hasta que exista esta spec.

El negocio calcula hoy los precios en la planilla `Presupuesto - Calculadora.xlsx.ods`: cada línea combina costo de materiales e insumos, mano de obra por horas y gastos fijos por hora, y le suma una ganancia porcentual propia de cada producto. Los precios `MAYOR` se escriben a mano en los comentarios. Esa planilla tiene tarifas embebidas en las fórmulas (`1500` en una fila, `2500` en las demás), un bloque alternativo que suma `K + L` y aplica el margen dos veces, y una fila sin cantidad que produce `#DIV/0!`. Esta spec traslada esa lógica al dominio de la app con reglas explícitas, sin heredar esos defectos.

## Problema

No se puede armar un presupuesto desde la aplicación: hay que hacerlo en una planilla, con cálculos manuales, tarifas escondidas en fórmulas y precios de negociación anotados en comentarios. Tampoco hay forma de saber si un presupuesto fue enviado, aprobado o venció, ni de entregarlo al cliente en PDF, imagen, email o WhatsApp. El hub de `Presupuestos` muestra una promesa (`Próximamente`) que esta spec debe resolver.

## Objetivos

- Crear presupuestos asociados a un cliente existente, desde el hub y desde la ficha del cliente, sin dar de alta clientes nuevos en el formulario.
- Armar líneas desde el catálogo con cantidad, horas y precio unitario manual opcional, guardando un snapshot de los datos del producto para que el presupuesto no cambie si el catálogo se edita después.
- Calcular costo de línea, ganancia porcentual sumada, precio final de línea, precio unitario final y monto final con descuento e impuesto globales, en céntimos y con redondeo determinista.
- Modelar los estados `borrador`, `enviado`, `aprobado`, `rechazado`, `entregado`, `finalizado` y `vencido`, con vencimiento automático desde la fecha de envío y vigencia por defecto de siete días.
- Enviar el presupuesto por email o WhatsApp y exportarlo como PDF o imagen, con el estado `enviado` fijado tras confirmación explícita del usuario.
- Persistir clientes, catálogo y presupuestos en Room mediante una migración v2→v3, y habilitar la entrada de creación del hub al verificarse la spec.
- Cubrir cada criterio de aceptación con un test unitario, Compose o instrumentado identificable, manteniendo la firma pública de `ClientsScreen` y sin modificar los tests de las specs 002, 003 y 005 salvo el añadido puntual en la ficha de cliente y el ajuste de `MainMenuTest`.

## No-objetivos

- No aplicar descuento automático por cantidad ni tablas de tramos: el precio `MAYOR` se escribe a mano por línea.
- No calcular la ganancia como margen sobre precio de venta (`J / (1 - margen)`); es un monto que se suma al costo (`J + J * margen`).
- No portar el bloque alternativo N–T de la planilla (`O = K + L`, doble margen) ni dejar divisiones por cero.
- No editar ni duplicar el contenido de un presupuesto ya guardado (F-06); solo se permiten cambios de estado.
- No configurar moneda, numeración, datos del emisor, Plantilla de documento ni vigencia global por defecto (F-16): el símbolo `$` sigue fijo y la vigencia de siete días es un valor inicial editable por presupuesto.
- No aplicar impuestos distintos por línea (F-17), generar reportes (F-13), exportar CSV (F-14), enviar notificaciones o recordatorios (F-12), sincronizar ni definir roles (F-15).
- No usar stock, proveedores ni maquinaria en el presupuesto (F-18, F-19, F-20, F-21).
- No añadir un quinto destino, `Navigation Compose`, deep links ni back stack propio (F-23).
- No modificar el alta, edición, baja, búsqueda ni ficha existente de clientes más allá de añadir la acción `Nuevo presupuesto`; no modificar el alta, edición ni desactivación del catálogo.
- No hacer `commit`, `push` ni PR en esta fase: la spec es solo el contrato.

## Requisitos funcionales

- RF-1: El hub de `Presupuestos` pasa a mostrar `Catálogo` y `Presupuestos` habilitados; la entrada de creación pierde el indicador `Próximamente`. `Operaciones` y `Configuración` siguen deshabilitados, y `Buscar` sigue habilitado solo en `Clientes`.
- RF-2: El formulario de creación exige seleccionar un cliente existente mediante el listado/búsqueda de la spec 004. La ficha de cliente incorpora la acción `Nuevo presupuesto`, que abre el formulario con ese cliente preseleccionado sin modificar los datos del cliente.
- RF-3: Cada línea se añade desde un ítem activo del catálogo y guarda `descripcion`, `costoMaterialCents`, `costoInsumosCents`, `horas`, `tarifaHoraCents`, `gastosFijosPorHoraCents` y `margenGananciaBps`. La cantidad es editable y debe ser ≥ 1; las horas y la tarifa por hora son editables en la línea y la tarifa se toma del producto como valor inicial.
- RF-4: El cálculo por línea es: `G = cantidad * (costoMaterial + costoInsumos)`; `H = horas * tarifaHora`; `I = horas * gastosFijosPorHora`; `J = G + H + I`; `gananciaMonto = J * margenGananciaBps / 10000`; `K = J + gananciaMonto` (precio final de línea); `L = K / cantidad` (precio unitario final, solo para presentación). El desglose muestra `Ganancia (n %)` y su monto.
- RF-5: El usuario puede escribir un `precioUnitarioManual` por línea. Si lo hace, `K = cantidad * precioUnitarioManual`, la ganancia esperada del producto queda como referencia informativa y se muestra el aviso `Precio por debajo del costo` cuando el precio manual es menor que `J / cantidad`, permitiendo guardar igual.
- RF-6: El presupuesto tiene `descuentoGlobal` e `impuestoGlobal` porcentuales configurables. El `montoFinal = (ΣK - descuentoGlobal) * (1 + impuestoGlobal / 100)`, con descuento aplicado antes del impuesto. Se muestran subtotal, descuento, impuesto y monto final.
- RF-7: El estado inicial es `borrador`. Las transiciones permitidas son `borrador → enviado`, `enviado → aprobado`, `enviado → rechazado`, `aprobado → entregado`, `entregado → finalizado`. Las acciones no permitidas no se ofrecen en la UI y se rechazan en el dominio.
- RF-8: Al marcar como enviado se fija `fechaEnvio` y se calcula `fechaVencimiento = fechaEnvio + vigenciaDias` (por defecto 7, editable). Solo un presupuesto en estado `enviado` pasa a `vencido` cuando la fecha/hora actual supera `fechaVencimiento`; los estados aprobado, rechazado, entregado y finalizado nunca vencen, y `borrador` no vence porque aún no hay fecha de envío.
- RF-9: La entrega ofrece email y WhatsApp con texto del presupuesto y, opcionalmente, PDF o imagen. Android lanza el intent correspondiente con el destinatario del cliente; después se pregunta `¿Marcar como enviado?` y solo al confirmar se aplica RF-8. Si no hay aplicación disponible, se muestra un mensaje y no se cambia el estado.
- RF-10: Se genera un PDF con cliente, líneas, subtotal, descuento, impuesto, monto final, estado y vigencia, y una imagen (captura) del mismo documento, ambos compartibles desde la app.
- RF-11: El hub muestra los presupuestos guardados filtrables por cliente, con cliente, estado y monto final; al abrir uno se ve su detalle y las acciones de estado y entrega.
- RF-12: Los presupuestos sobreviven al cierre de la app. La base migra de versión 2 a 3 conservando clientes e ítems del catálogo, ampliando `catalog_item` con los campos de costo, horas, tarifa, gastos fijos y margen, y creando las tablas `budget` y `budget_item`.
- RF-13: Todos los controles del formulario, listado, detalle y diálogos exponen semántica accesible; los deshabilitados indican su estado en `contentDescription`. La consulta, la línea en edición y el estado del diálogo se conservan al rotar mediante `rememberSaveable`.

## Requisitos no funcionales

- RNF-1: Room pasa a `version = 3` con `MIGRATION_2_3` registrada en `MainActivity`. `catalog_item` gana `costo_material_cents`, `costo_insumos_cents`, `horas`, `tarifa_hora_cents`, `gastos_fijos_hora_cents` y `margen_ganancia_bps` con valores por defecto compatibles con la planilla (tarifa 250000 céntimos, gastos 50000 céntimos, margen 0, horas 0). No se alteran `ClientEntity` ni el orden de clientes; no se añaden claves foráneas; `exportSchema` sigue en `false`.
- RNF-2: Todos los importes se modelan como `Long` en céntimos. El cálculo usa `BigDecimal` con `RoundingMode.HALF_UP`; el margen se almacena en puntos base para evitar coma flotante. Se redondea primero `gananciaMonto` y después se suma, de modo que `K - J = gananciaMonto` en céntimos. El formato `$` con dos decimales es determinista, sin depender del `Locale`.
- RNF-3: Se mantiene la firma pública `ClientsScreen(repository: ClientRepository, ...)`. `MainScreen` recibe además un `BudgetRepository` y un callback para crear presupuesto desde la ficha. No se introducen ViewModel, Hilt ni `Navigation Compose`; el hub usa estado local.
- RNF-4: La base de la spec no añade dependencias. La entrega declara `androidx-core-ktx` en `gradle/libs.versions.toml` para `FileProvider` y `drawToBitmap`, con `FileProvider` en el manifest y `file_paths.xml`; cualquier dependencia se declara en el catálogo, nunca como literal.
- RNF-5: El reloj se inyecta como `Clock` para testear el vencimiento con fecha falsa. El estado `vencido` se evalúa al abrir o actualizar la pantalla y se persiste entonces; no se añaden `WorkManager`, alarmas ni notificaciones.
- RNF-6: El envío se abstrae tras una interfaz `BudgetSharer` con implementación Android y doble falso en tests, de forma que se puedan verificar intents y adjuntos sin depender de apps externas instaladas.
- RNF-7: Compatibilidad con `minSdk 24`, Material 3 y tests de UI con `createComposeRule` (API v2). `ktlint`, `detekt`, `lint` y `assembleDebug` sin errores nuevos.
- RNF-8: Los tests de las specs 002, 003 y 005 se ejecutan sin modificación, salvo `CatalogMigrationTest`, que debe registrar también `MIGRATION_2_3` porque la base pasa de la versión 2 a la 3. De la spec 004 solo se añade el test de la nueva acción en la ficha; de `MainMenuTest` solo se ajustan las aserciones afectadas por la habilitación de la entrada de creación.
- RNF-9: La puerta es `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest` en el AVD `KallpaBase_API37` antes de cerrar la spec.

## Criterios de aceptación

- [x] CA-1: Dado el hub de `Presupuestos`, cuando se abre, entonces `Catálogo` y `Presupuestos` están habilitados sin `Próximamente` en la creación; `Operaciones` y `Configuración` siguen deshabilitados y `Buscar` sigue disponible solo en `Clientes`. Verificación: `BudgetsHubTest` y `MainMenuTest.destinoPresupuestos_conCreacionHabilitada` con `createComposeRule` → `./gradlew connectedAndroidTest`.
- [x] CA-2: Dado el formulario de creación, cuando se elige un cliente del listado, entonces el presupuesto queda asociado a ese `clienteId` y no se da de alta ningún cliente nuevo. Verificación: `BudgetFormTest.seleccionaClienteExistente` → `connectedAndroidTest`.
- [x] CA-3: Dado un cliente con ficha abierta, cuando se pulsa `Nuevo presupuesto`, entonces el formulario abre con ese cliente preseleccionado y los datos del cliente permanecen sin cambios. Verificación: `ClientDetailBudgetTest.creaPresupuestoDesdeFicha` → `connectedAndroidTest`, con regresión de `ClientDetailTest` sin editar.
- [x] CA-4: Dado un ítem activo del catálogo con costo, horas, tarifa, gastos fijos y margen propios, cuando se agrega a la línea, entonces la línea muestra esos valores como snapshot y exige `cantidad >= 1`. Verificación: `BudgetFormTest.lineaConSnapshotDelProducto` → `connectedAndroidTest`; `BudgetValidatorTest.cantidadValida` → `./gradlew test`.
- [x] CA-5: Dada una línea con `cantidad = 1`, `costoMaterial = 220000`, `costoInsumos = 130000`, `horas = 0,5`, `tarifaHora = 250000`, `gastosFijosPorHora = 50000` y margen 30 %, cuando se calcula, entonces `J = 500000` céntimos, `Ganancia (30 %) = 150000`, `K = 650000` (`$6.500,00`) y `L = 650000` (`$6.500,00`). Verificación: `BudgetCalculatorTest.calculaFilaGorraConTarifaCanonica` → `./gradlew test`.
- [x] CA-6: Dada una línea con `cantidad = 10`, `G = 3300000`, `H = 125000`, `I = 25000` y margen 10 %, cuando se calcula, entonces `J = 3450000`, `Ganancia (10 %) = 345000`, `K = 3795000` (`$37.950,00`) y `L = 379500` (`$3.795,00`). Verificación: `BudgetCalculatorTest.calculaFilaAnotadorConCantidad` → `./gradlew test`.
- [x] CA-7: Dado un presupuesto con dos líneas de `K = 650000` y `K = 3795000`, descuento global 10 % e impuesto global 18 %, cuando se calcula, entonces el monto final es `4720590` céntimos (`$47.205,90`) y el redondeo es `HALF_UP` en cada paso. Verificación: `BudgetCalculatorTest.montoFinalConDescuentoEImpuesto` → `./gradlew test`.
- [x] CA-8: Dado el precio manual `$3.000,00` por unidad en una línea de 10 unidades cuyo costo por unidad es `$3.450,00`, cuando se guarda, entonces `K = $30.000,00`, aparece `Precio por debajo del costo` y el presupuesto se persiste con el override. Verificación: `BudgetPriceOverrideTest.precioMayorConAviso` → `./gradlew test`; `BudgetFormTest.precioManualConAviso` → `connectedAndroidTest`.
- [x] CA-9: Dada una cantidad `0` o un precio manual no numérico, cuando se intenta guardar, entonces se muestran `La cantidad debe ser mayor a cero` / `El precio unitario no es válido`, no se guarda nada y no aparece `#DIV/0!`. Verificación: `BudgetValidatorTest.cantidadYPrecioInvalidos` → `./gradlew test`; `BudgetFormTest.camposInvalidos_muestraErrores` → `connectedAndroidTest`.
- [x] CA-10: Dado un presupuesto en `borrador`, cuando se envía y se confirma `¿Marcar como enviado?`, entonces pasa a `enviado` con `fechaEnvio` y `fechaVencimiento = fechaEnvio + 7 días`; las acciones `Aprobar` y `Rechazar` aparecen solo desde `enviado`, `Entregar` solo desde `aprobado` y `Finalizar` solo desde `entregado`. Verificación: `BudgetStateMachineTest.transicionesValidas` → `./gradlew test`; `BudgetDetailTest.accionesPorEstado` → `connectedAndroidTest`.
- [x] CA-11: Dado un presupuesto `enviado` con `Clock` falso, cuando la hora actual supera `fechaVencimiento`, entonces pasa a `vencido`; uno `aprobado` con la misma fecha no vence y uno `borrador` sin `fechaEnvio` nunca vence. Verificación: `BudgetExpirationTest.venceSoloDesdeEnviado` con reloj inyectado → `./gradlew test`.
- [x] CA-12: Dado un cliente con email y teléfono, cuando se elige `Email` o `WhatsApp`, entonces el intent construido lleva el destinatario correcto y el texto del presupuesto; si no hay app disponible se muestra un mensaje y el estado no cambia. Verificación: `BudgetShareIntentFactoryTest.construyeIntents` → `connectedAndroidTest`; `BudgetSendDialogTest.sinAppNoMarcaEnviado` → `connectedAndroidTest`.
- [x] CA-13: Dado un presupuesto guardado, cuando se exporta a PDF, entonces se genera un archivo con cabecera `%PDF-` que contiene cliente, líneas, subtotal, descuento, impuesto, monto final, estado y vigencia, y se comparte mediante `FileProvider`. Verificación: `BudgetPdfWriterTest.generaPdfValido` → `connectedAndroidTest`.
- [x] CA-14: Dado un presupuesto guardado, cuando se exporta como captura, entonces se genera un bitmap no vacío del documento y se ofrece compartirlo como imagen. Verificación: `BudgetCaptureTest.generaImagenNoVacia` → `connectedAndroidTest`.
- [x] CA-15: Dados clientes e ítems en una base v2, cuando se abre con la v3, entonces se conservan, `catalog_item` tiene las columnas nuevas con los valores por defecto y existen `budget` y `budget_item`; un presupuesto guardado sobrevive al cierre y reapertura. Verificación: `BudgetMigrationTest.migraV2AV3ConservandoDatos` (esquema v2 creado por SQL en el test) y `BudgetPersistenceTest.presupuestoSobreviveReinicio` → `connectedAndroidTest`.
- [x] CA-16: Dado un cliente con varios presupuestos, cuando se abre el hub y se filtra por ese cliente, entonces se listan solo los suyos con estado y monto final. Verificación: `BudgetListTest.listadoFiltradoPorCliente` → `connectedAndroidTest`.
- [x] CA-17: Dado el formulario con una línea en edición, cuando se rota el dispositivo, entonces se conservan cliente, líneas, cantidad, horas, precio manual y diálogo abierto. Verificación: `BudgetFormRotationTest.estadoSobreviveRotacion` con `ActivityScenario` → `connectedAndroidTest` en `KallpaBase_API37`.
- [x] CA-18: Dado el cambio completo, cuando se inspeccionan los controles, entonces todos exponen semántica accesible y los deshabilitados indican su estado en `contentDescription`. Verificación: aserciones de semántica en `BudgetsHubTest`, `BudgetFormTest` y `BudgetDetailTest` → `connectedAndroidTest`.
- [x] CA-19: Dado el cambio completo, cuando se ejecutan los tests existentes, entonces los de las specs 002, 003 y 005 pasan sin modificación, salvo el registro de `MIGRATION_2_3` en `CatalogMigrationTest`; solo se añade `ClientDetailBudgetTest` y se ajustan las aserciones de `MainMenuTest`. Verificación: `./gradlew connectedAndroidTest` en `KallpaBase_API37`.
- [x] CA-20: Dado el cambio completo, cuando se ejecutan la puerta local y los instrumentados, entonces `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` termina en `BUILD SUCCESSFUL` y `./gradlew connectedAndroidTest` pasa con 0 fallos. Verificación: salidas de ambos comandos registradas en `review.md` durante `/spec.verify`.

## Pruebas requeridas

- Unitarias: `BudgetCalculatorTest` (fórmulas de línea, redondeo y monto final), `BudgetValidatorTest`, `BudgetPriceOverrideTest`, `BudgetStateMachineTest`, `BudgetExpirationTest` con `Clock` falso y `CatalogCostFieldsTest`. Ejecutar con `./gradlew test`.
- Compose UI: `BudgetsHubTest`, `BudgetFormTest`, `BudgetFormRotationTest`, `BudgetListTest`, `BudgetDetailTest`, `BudgetSendDialogTest`, `ClientDetailBudgetTest` y `MainMenuTest` con `createComposeRule` (API v2). Ejecutar con `./gradlew connectedAndroidTest`.
- Instrumentadas: `BudgetRepositoryTest`, `BudgetPersistenceTest`, `BudgetMigrationTest` (esquema v2 creado por SQL en el propio test), `BudgetShareIntentFactoryTest`, `BudgetPdfWriterTest` y `BudgetCaptureTest` en el AVD `KallpaBase_API37` (Pixel 9 x86_64 / Google APIs). Regresión sin editar de `ClientListTest`, `ClientFormTest`, `ClientEditTest`, `ClientDeleteTest`, `ClientDetailTest`, `ClientSearchTest`, `ClientRepositoryTest`, `ClientPersistenceTest`, `CatalogListTest`, `CatalogFormTest`, `CatalogDeactivateTest`, `CatalogSearchTest`, `CatalogRepositoryTest` y `CatalogMigrationTest`.

## Riesgos y decisiones abiertas

- **Decisión confirmada:** la ganancia es un porcentaje del producto que se convierte en un monto y se suma al costo de la línea; queda descartado el cálculo como margen sobre precio de venta.
- **Decisión confirmada:** no hay descuento automático por cantidad. Los precios `MAYOR` se escriben a mano y se avisa si quedan bajo costo, reproduciendo los comentarios de la planilla sin crear reglas de tramos.
- **Decisión confirmada:** la tarifa por hora y los gastos fijos por hora son características editables del producto, no literales en la fórmula; se corrige la inconsistencia `1500`/`2500` de la planilla y se descarta el bloque N–T.
- **Decisión confirmada:** los estados incluyen `borrador` y `rechazado` además de los cinco solicitados, alineando F-07 con el roadmap.
- **Decisión confirmada:** todo el alcance vive en una sola spec 006 con un solo PR; se acepta el mayor volumen de criterios y de superficie de regresión.
- **Decisión de documento:** F-04, F-05, F-07, F-08 (parcial), F-09, F-10 y la nueva F-24 pasan a `MVP` en `docs/ROADMAP.md` y apuntan a esta spec; la decisión «PDF y envío en Fase 2» se reescribe. F-16 sigue pendiente para la configuración global de moneda, numeración y vigencia por defecto.
- **Decisión de documento:** al habilitarse la creación se actualizan la tabla «Navegación principal» del roadmap y las notas de las specs 003, 004 y 005 (cerradas), sin reabrirlas; el detalle se registra en `review.md`.
- **Supuesto a confirmar durante `/spec.plan`:** `fechaVencimiento` se considera agotada al final del día local; se usa `Clock` inyectable para que el criterio sea determinista en tests.
- **Supuesto a confirmar durante `/spec.plan`:** «captura de pantalla» significa una imagen del documento del presupuesto, no una captura del sistema; así se evitan permisos y barras de estado.
- **Supuesto a confirmar durante `/spec.plan`:** marcar `enviado` es manual porque Android no confirma la entrega real del intent; el estado nunca se fija solo por lanzar el intent.
- **Riesgo:** `FileProvider` y `androidx-core-ktx` añaden una dependencia y entradas al manifest frente al «sin dependencias nuevas» de las specs anteriores; se documenta en `plan.md` y se declara en `libs.versions.toml`.
- **Riesgo:** el vencimiento se evalúa al abrir la app, sin `WorkManager`; no hay recordatorio automático y F-12 permanece como Idea.
- **Riesgo:** extender `catalog_item` toca una spec cerrada (005) y obliga a un apéndice y a `MIGRATION_2_3` probada con esquema v2 construido por SQL.
- **Riesgo:** la generación de PDF y bitmap puede variar entre dispositivos; se verifica en `KallpaBase_API37` y se mantiene el formato determinista en céntimos, sin depender de `Locale`.
- **Actualización (spec 009, F-25):** el hub intermedio de `Presupuestos` y su «Volver al HUB» desaparecen; el destino `Presupuestos` abre directamente `BudgetListScreen` y conserva la acción `Nuevo presupuesto`. El «atrás» anidado (formulario/detalle → listado) se resuelve con `BackHandler`. Las firmas públicas de las pantallas de presupuestos no cambian y los CA de esta spec cerrada no se reescriben; el detalle está en `docs/specs/009-shell-navegacion/`.
