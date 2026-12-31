# 010 — Costos y cálculo de presupuestos

- Estado: verificado
- Rama: `feature/010-costos-y-calculo-presupuesto`
- Fecha: 2026-12-27
- Relación: supersede las reglas de cálculo de la spec 006 (RF-4, RF-5, RF-6) y el impuesto por defecto de la spec 008 (RF-4 y parte de RF-9). Se apoya en las specs 002–005, 007 y 009. No reabre specs cerradas; la supersesión se anota en sus notas/`review.md`.

## Contexto

El formulario “Nuevo presupuesto” actual calcula el costo de línea con materiales + insumos + horas × tarifa + gastos fijos, ignora el `precioBaseCents` del catálogo, toma la ganancia del producto y aplica un descuento global y un impuesto global. El negocio necesita un modelo cost-plus por línea: el precio base del catálogo como costo, ganancia editable, descuento por volumen sugerido, mano de obra e insumo papelería como costos fijos editables/removibles por línea, y totales en vivo. En la revisión de coherencia con sistemas genéricos de presupuestos se acordaron cuatro ajustes: naming de costo, transparencia del descuento, eliminación del impuesto y respaldo JSON accesible antes de descartar históricos.

## Problema

- El cálculo no usa el Precio Base del catálogo y no refleja cómo el negocio arma sus precios (costo + ganancia + trabajo/impresión).
- No hay valores por defecto configurables de ganancia, descuento por cantidad, horas, tarifa ni insumo papelería.
- El descuento es global y manual; no se sugiere por volumen ni es editable por línea.
- No se puede editar o remover costos fijos por línea (p. ej. quitar el insumo de papelería cuando no aplica).
- El formulario no muestra el total por línea ni el desglose de costos fijos mientras se agregan artículos.
- El impuesto global y el precio unitario manual no tienen sentido en este flujo y agregan complejidad.

## Objetivos

- Calcular cada línea como `(costoBase × cantidad × (1 + ganancia%) + costoFijo) × (1 − descuento%)`, con `costoFijo = horas × tarifa + insumoPapeleria`, en céntimos y redondeo `HALF_UP` por paso.
- Precargar ganancia, descuento sugerido, horas, tarifa e insumo desde Configuración; todo editable por línea; un componente en 0 equivale a removido.
- Mostrar en vivo el desglose por línea y los totales del presupuesto mientras se agregan/editan artículos.
- Eliminar del flujo, del dominio y del esquema el impuesto, el descuento global y el precio unitario manual.
- Descartar los presupuestos existentes en la migración v4→v5 con respaldo previo obligatorio en JSON accesible para el usuario y reiniciar la numeración.
- Cubrir cada criterio de aceptación con un test identificable y mantener la puerta de calidad verde.

## No-objetivos

- No reintroducir impuesto en esta revisión: se elimina de UI, dominio y esquema (RNF-4).
- No permitir override manual de precio unitario ni el aviso “Precio por debajo del costo”.
- No usar los campos de costo material/insumos/gastos fijos/margen del catálogo para calcular presupuestos; el catálogo no se modifica.
- No cambiar la base del descuento acordada: se mantiene sobre el total de línea incluyendo costo fijo para preservar los ejemplos validados; solo se añade transparencia (RF-7).
- No añadir líneas independientes de mano de obra/insumos, conversión multi-moneda, stock, reportes ni sincronización.
- No introducir ViewModel, Hilt, Navigation Compose ni dependencias nuevas.
- No hacer commit, push ni PR en esta fase: la spec es solo el contrato.

## Requisitos funcionales

- RF-1: Configuración gana la sección “Valores por defecto de presupuesto” con: Ganancia (%) default 30; Descuento por cantidad (%) default 10; Umbral de cantidad default 10; Horas por defecto default 0; Tarifa por hora default 0; Insumo papelería default 0. Validación: porcentajes 0–100 con hasta 2 decimales; umbral entero ≥ 1; horas ≥ 0 con hasta 2 decimales; importes ≥ 0. Guardar/Cancelar y rotación como en la spec 008.
- RF-2: El impuesto se elimina por completo: campo “Impuesto por defecto” en Configuración, impuesto global en el formulario, `impuestoBps` en el dominio y las columnas `business_settings.impuesto_bps` y `budget.impuesto_global_bps` en el esquema (RNF-4). No se muestra ni se calcula.
- RF-3: Al agregar un ítem activo del catálogo a una línea se guarda snapshot de `descripcion` y `costoBaseCents` (tomado de `CatalogItem.precioBaseCents`), y se precargan ganancia, horas, tarifa e insumo desde Configuración. La cantidad inicial es 1.
- RF-4: Cálculo por línea, en céntimos, `HALF_UP` en cada paso:
  - `baseLinea = costoBaseCents × cantidad`
  - `conGanancia = baseLinea × (1 + gananciaBps / 10000)`
  - `costoFijo = horas × tarifaHora + insumoPapeleria` (horas en centésimas; cada término es 0 si su componente está en 0)
  - `totalLinea = (conGanancia + costoFijo) × (1 − descuentoBps / 10000)`
  - `totalPresupuesto = Σ totalLinea`
- RF-5: Descuento por línea editable. Sugerencia automática: al agregar la línea o cambiar la cantidad, si `cantidad >= umbral` se propone el descuento de Configuración; si `cantidad < umbral` se propone 0. Una edición manual del descuento se marca como override y se respeta hasta que la cantidad vuelva a cambiar. El umbral y el porcentaje sugerido vienen de Configuración.
- RF-6: Costos fijos por línea: horas, tarifa por hora e insumo papelería (único monto editable con descripción). Precargados desde Configuración y editables por línea. Dejar un componente en 0 lo remueve del cálculo; no hay interruptores.
- RF-7: Transparencia del descuento: la línea muestra por separado el descuento aplicado sobre `conGanancia` y el aplicado sobre `costoFijo` (cuánto “come” de mano de obra/insumo), además del descuento total de la línea. La fórmula no cambia.
- RF-8: La tarjeta de línea muestra: descripción, cantidad, ganancia %, descuento %, horas, tarifa, insumo, costo fijo desglosado, base, ganancia en monto, descuento total y Total línea. El panel de totales muestra: suma de bases, ganancia total, costos fijos totales, descuentos totales (con su split producto/costo fijo) y Total presupuesto. Todo se recalcula en vivo.
- RF-9: Se eliminan del formulario el descuento global, el impuesto global y el precio unitario manual. Se conservan cliente, vigencia, estados, numeración, entrega PDF/imagen y rotación (`rememberSaveable`).
- RF-10: PDF, imagen, detalle y listado reflejan el desglose nuevo (base, ganancia, costo fijo, descuento, total línea, total presupuesto) sin impuesto.
- RF-11: Migración v4→v5: antes de descartar, se genera un respaldo JSON legible de los presupuestos existentes (cabecera + líneas) en una ubicación accesible para el usuario (Documentos); si el respaldo falla, la migración no descarta datos. Luego se recrean `budget` y `budget_item` con el esquema nuevo, se recrea `business_settings` sin `impuesto_bps` y con los defaults, se reinicia `siguiente_numero = 1` y se conservan clientes, catálogo y el resto de la configuración.

## Requisitos no funcionales

- RNF-1: Importes `Long` en céntimos; porcentajes `Int` en puntos base; horas en centésimas. `BigDecimal` + `RoundingMode.HALF_UP`; prohibido `Float`/`Double`. Redondeo por paso determinista, independiente de `Locale`.
- RNF-2: Naming: en el dominio de presupuestos el costo unitario se llama `costoBaseCents` (snapshot de `CatalogItem.precioBaseCents`). El catálogo conserva `precioBaseCents` (spec 005 cerrada); la UI de presupuesto lo etiqueta “Costo base”. Se documenta el mapeo para evitar ambigüedad costo vs precio de venta.
- RNF-3: Room `version = 5`, `MIGRATION_4_5` no destructiva hasta completar el respaldo (RF-11). `business_settings` se recrea sin `impuesto_bps` y con columnas de defaults (`ganancia_bps`, `descuento_bps`, `umbral_descuento`, `horas_default`, `tarifa_hora_default`, `insumo_papeleria_default`), conservando el resto de valores. `budget_item` se recrea con: `id`, `budget_id`, `catalog_item_id`, `descripcion`, `cantidad`, `costo_base_cents`, `ganancia_bps`, `descuento_bps`, `descuento_override`, `horas`, `tarifa_hora_cents`, `insumo_papeleria_cents`. `budget` se recrea sin `descuento_global_bps` ni `impuesto_global_bps`.
- RNF-4: Eliminación de impuesto: se retiran `BusinessSettings.impuestoBps`, `impuestoPorcentajeText`, la validación de impuesto y las columnas `business_settings.impuesto_bps` y `budget.impuesto_global_bps`. Reactivarlo en el futuro requerirá una nueva spec y migración.
- RNF-5: Respaldo previo: archivo JSON determinista `presupuestos_legacy_<epoch>.json` en Documentos, accesible para el usuario. En API 29+ se escribe vía `MediaStore` (colección Documents/Downloads); en API 24–28 se usa el directorio público de Documentos con `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion=28`). Generado antes de DROP/recreate; la migración aborta si no puede escribir el respaldo. Sin dependencias nuevas: `org.json` del framework para serializar.
- RNF-6: Sin ViewModel/Hilt/Navigation Compose; estado local + `rememberSaveable` como en specs previas. Las firmas públicas de las pantallas 002–009 no se rompen; los parámetros nuevos llevan valores por defecto.
- RNF-7: minSdk 24, Material 3, tests de UI con `createComposeRule` (API v2). Sin dependencias nuevas; cualquier versión se declara en `gradle/libs.versions.toml`.
- RNF-8: Puerta de calidad: `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y `./gradlew connectedAndroidTest` en el AVD `KallpaBase_API37` (Pixel 9 x86_64 / Google APIs).

## Criterios de aceptación

- [x] CA-1: Dada Configuración con ganancia 30, descuento 10, umbral 10, horas 0.5, tarifa 18000 e insumo 3500, cuando se abre “Nuevo presupuesto” y se agrega un ítem, entonces la línea precarga esos valores y el `costoBaseCents` del catálogo. Verificación: `BudgetDefaultsTest` → `./gradlew test`; `BudgetFormTest.precargaDesdeConfiguracion` → `./gradlew connectedAndroidTest`.
- [x] CA-2: Dado ítem 1 con costoBase 1500, cantidad 5, ganancia 30 %, sin descuento, horas 0.5, tarifa 18000 e insumo 3500, cuando se calcula, entonces costoFijo = 12500 y totalLinea = 22250 (en céntimos ×100). Verificación: `BudgetCalculatorTest.item1Gorra` → `./gradlew test`.
- [x] CA-3: Dado ítem 2 con costoBase 8500, cantidad 10, ganancia 20 %, descuento 10 % y los mismos costos fijos, cuando se calcula, entonces totalLinea = 103050 y el desglose muestra por separado el descuento sobre conGanancia y sobre costoFijo. Verificación: `BudgetCalculatorTest.item2Remera` y `BudgetCalculatorTest.splitDescuento` → `./gradlew test`.
- [x] CA-4: Dadas las dos líneas anteriores, cuando se muestra el panel de totales, entonces Total presupuesto = 125300 y los totales se actualizan en vivo al editar cantidad, ganancia, descuento o costos fijos. Verificación: `BudgetFormTest.totalesEnVivo` → `./gradlew connectedAndroidTest`.
- [x] CA-5: Dada cantidad 9 con umbral 10, cuando se agrega/edita la línea, entonces el descuento sugerido es 0; al subir a 10, sugerido 10; si el usuario edita el descuento, el override se respeta hasta un nuevo cambio de cantidad. Verificación: `DiscountSuggestionTest` → `./gradlew test`; `BudgetFormTest.descuentoSugeridoYOverride` → `./gradlew connectedAndroidTest`.
- [x] CA-6: Dada una línea con insumo 3500, cuando se deja en 0, entonces costoFijo excluye el insumo y el total se recalcula; ídem con horas o tarifa en 0. Verificación: `BudgetCalculatorTest.componentesEnCero` → `./gradlew test`; `BudgetFormTest.removerCostoFijo` → `./gradlew connectedAndroidTest`.
- [x] CA-7: Dado el formulario, cuando se inspecciona, entonces no existen descuento global, impuesto global ni precio unitario manual; sí cliente, vigencia y guardar. Verificación: `BudgetFormTest.sinCamposRetirados` → `./gradlew connectedAndroidTest`.
- [x] CA-8: Dada una base v4 con presupuestos, cuando migra a v5, entonces se genera un respaldo JSON accesible en Documentos, se descartan los presupuestos, `siguiente_numero = 1`, `business_settings` queda sin `impuesto_bps` y clientes/catálogo/resto de configuración se conservan; si el respaldo falla, no se descarta nada. Verificación: `BudgetMigrationV5Test.migraConRespaldoYDescarte` y `BudgetMigrationV5Test.respaldoFallidoNoDescarta` → `./gradlew connectedAndroidTest`.
- [x] CA-9: Dado un presupuesto nuevo guardado, cuando se exporta PDF/imagen y se abre detalle/listado, entonces muestran el desglose nuevo sin impuesto y con el número asignado. Verificación: `BudgetDocumentRendererTest.desgloseNuevo` → `./gradlew connectedAndroidTest`; `BudgetDetailTest`/`BudgetListTest` → `./gradlew connectedAndroidTest`.
- [x] CA-10: Dado el formulario con líneas en edición, cuando se rota el dispositivo, entonces se conservan cliente, líneas, cantidad, ganancia, descuento, override y costos fijos. Verificación: `BudgetFormRotationTest` → `./gradlew connectedAndroidTest`.
- [x] CA-11: Dado el cambio completo, cuando se ejecutan la puerta local y los instrumentados, entonces `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` termina en BUILD SUCCESSFUL y `./gradlew connectedAndroidTest` pasa con 0 fallos. Verificación: salidas registradas en `review.md` durante `/spec.verify`.

## Pruebas requeridas

- Unitarias: `BudgetCalculatorTest` (fórmula nueva, split de descuento, componentes en 0, redondeo), `DiscountSuggestionTest` (umbral, sugerencia, override), `BudgetDefaultsTest` (prefill), `BusinessSettingsValidatorTest` (nuevos campos). Se reemplazan los tests de precio manual, impuesto y descuento global de las specs 006/008. Ejecutar con `./gradlew test`.
- Compose UI: `BudgetFormTest` (prefill, totales en vivo, descuento sugerido/override, remover costo fijo, campos retirados), `SettingsFormTest`/`SettingsScreenTest` (nueva sección, impuesto oculto), `BudgetFormRotationTest`, `BudgetDetailTest`, `BudgetListTest` y regresión de `CurrencyDisplayTest`; `createComposeRule` API v2. Ejecutar con `./gradlew connectedAndroidTest`.
- Instrumentadas: `BudgetMigrationV5Test` (respaldo + descarte + fallo de respaldo), `BudgetPersistenceTest`, `BudgetNumberingTest` (reinicio), `BudgetDocumentRendererTest` y regresión de clientes/catálogo/settings. Ejecutar con `./gradlew connectedAndroidTest` en `KallpaBase_API37`.

## Riesgos y decisiones abiertas

- **Decisión confirmada:** el descuento se aplica sobre el total de línea incluyendo costo fijo (preserva los ejemplos 22250 / 103050 / 125300). La erosión de margen se mitiga con el split visible (RF-7); cambiar la base del descuento requeriría nueva decisión y rompería los ejemplos.
- **Decisión confirmada:** naming `costoBaseCents` en presupuestos; el catálogo queda intacto.
- **Decisión confirmada:** el impuesto se elimina por completo (UI, dominio y esquema); reactivarlo requerirá nueva spec y migración.
- **Decisión confirmada:** descarte de históricos con respaldo obligatorio previo en JSON accesible para el usuario (Documentos); la migración aborta si el respaldo falla.
- **Decisión confirmada:** el umbral de descuento es global y se configura en Configuración (no por catálogo).
- **Riesgo:** escribir el respaldo en Documentos exige `MediaStore` en API 29+ y permiso `WRITE_EXTERNAL_STORAGE` en API 24–28; probar ambos caminos y el fallo de escritura.
- **Riesgo:** reiniciar la numeración a 1 puede colisionar con referencias externas a números viejos; el respaldo mitiga la trazabilidad.
- **Riesgo:** retirar impuesto/override rompe tests de 006/008; se reemplazan explícitamente y se anota la supersesión.
