# 008 — Configuración del negocio

- Estado: cerrado
- Rama: `feature/008-configuracion-negocio`
- PR: https://github.com/kallpasolucionesdigitales-svg/KallpaBase/pull/20
- Fecha: 2026-12-01
- Relación: F-16 del roadmap (módulo `Configuración`, prioridad `MVP`). Se apoya en las specs 002 a 007, cerradas, y en la regla de habilitación de destinos de la spec 003. No cubre F-17 (impuestos por línea) ni F-15 (multiusuario y sincronización), que siguen fuera del MVP.

## Contexto

KallpaBase ya permite gestionar clientes, catálogo y presupuestos completos: crear, calcular totales, cambiar de estado, exportar a PDF o imagen, editar borradores y duplicar. Sin embargo, cada presupuesto nace con valores fijos escritos en el código o introducidos a mano: impuesto global `0`, vigencia de `7` días, símbolo de moneda `$` y un identificador opaco sin numeración legible. El documento exportado tampoco identifica al emisor del presupuesto.

El destino `Configuración` de la navegación principal existe desde la spec 003, pero permanece deshabilitado con el indicador `Próximamente` y `contentDescription` `Configuración, no disponible, Próximamente`. La regla de habilitación de la spec 003 exige implementar la pantalla y verificar su spec antes de habilitarlo.

La persistencia local es Room (`kallpa.db`, `version = 3`) y no existe todavía una fuente única para los datos del negocio ni para la numeración. Esto obliga a repetir datos en cada presupuesto y hace imposible garantizar una secuencia de números única y trazable, que es justamente el valor de F-16.

## Problema

- El impuesto y la vigencia se cargan manualmente en cada presupuesto; un olvido produce totales o vencimientos incorrectos y obliga a corregir presupuestos ya creados.
- La moneda está fijada como `$` en el formateador de importes, sin posibilidad de configurar el símbolo del negocio, y se aplica igual a catálogo, presupuestos y documentos.
- El PDF y la imagen no muestran los datos del emisor (nombre, identificación, contacto), por lo que el documento no sirve como entrega formal sin edición externa.
- No hay numeración de presupuestos: dos presupuestos distintos no se pueden referenciar de forma legible y no existe una secuencia auditable.
- El destino `Configuración` está deshabilitado, así que no hay ningún lugar donde centralizar estos valores.

## Objetivos

- Habilitar el destino `Configuración` y ofrecer una pantalla única con secciones de emisor, moneda, impuesto por defecto, vigencia por defecto y numeración.
- Persistir una única configuración del negocio en Room (`business_settings`), con valores por defecto deterministas y lectura disponible al arrancar la app.
- Aplicar impuesto, vigencia y moneda configurados a los presupuestos **nuevos**; los presupuestos y documentos ya guardados conservan sus valores.
- Asignar a cada presupuesto nuevo un número legible y único, generado en la misma transacción que el alta y nunca reutilizado.
- Incluir en el PDF y la imagen el número del presupuesto y los datos del emisor configurados.
- Mantener el formato de importes en céntimos (`Long`) y la determinación actual: con la configuración por defecto (`USD`, `$`), las salidas existentes no cambian.
- Cubrir cada criterio de aceptación con un test unitario, Compose o instrumentado identificable, sin romper las firmas públicas de las pantallas de las specs 002 a 007.

## No-objetivos

- No implementar múltiples impuestos ni impuestos por línea (F-17); sigue habiendo un único impuesto global por presupuesto.
- No implementar sincronización, backend, clientes compartidos, roles ni auditoría multiusuario (F-15).
- No recalcular ni reescribir retroactivamente impuesto, vigencia, moneda o número de presupuestos ya existentes, salvo el backfill de numeración de la migración descrito en RNF-1.
- No añadir datos fiscales avanzados (certificados digitales, QR fiscal, códigos de barras, múltiples sucursales o empresas).
- No rediseñar el layout del PDF ni el catálogo: solo se añaden las líneas de emisor y número.
- No modificar la navegación principal más allá de habilitar el destino existente `Configuración`; no se añade un quinto destino, `Navigation Compose`, deep links ni back stack propio.
- No introducir `ViewModel`, Hilt, DataStore para la numeración ni dependencias nuevas; cualquier dependencia futura se declara en `gradle/libs.versions.toml`, nunca como literal.
- No hacer `commit`, `push` ni PR en esta fase: la spec es solo el contrato.

## Requisitos funcionales

- RF-1: El destino `Configuración` de la barra inferior queda habilitado, sin indicador `Próximamente` y con `contentDescription` `Configuración, disponible`. Al seleccionarlo se muestra una pantalla con las secciones `Datos del negocio`, `Moneda`, `Impuesto por defecto`, `Vigencia por defecto` y `Numeración`, y las acciones `Guardar` y `Cancelar`.
- RF-2: `Datos del negocio` incluye `Nombre o razón social` (obligatorio, 1 a 80 caracteres tras `trim`), `Identificación fiscal` (opcional, máximo 30), `Dirección` (opcional, máximo 120), `Teléfono` (opcional, máximo 30) y `Email` (opcional, máximo 120). Los campos opcionales vacíos se guardan como cadena vacía.
- RF-3: `Moneda` se elige de un catálogo cerrado de códigos ISO 4217 con dos decimales: `USD` (`$`), `PEN` (`S/`), `ARS` (`$`), `EUR` (`€`), `BOB` (`Bs`) y `BRL` (`R$`). El valor por defecto es `USD` con símbolo `$`. El código y el símbolo se guardan juntos y el símbolo no es editable por separado.
- RF-4: `Impuesto por defecto` acepta un porcentaje entre `0` y `100`, con hasta dos decimales, y se persiste en puntos base (`21 %` → `2100`). El valor por defecto es `0`.
- RF-5: `Vigencia por defecto` acepta un entero entre `1` y `365` días. El valor por defecto es `7`.
- RF-6: `Numeración` incluye `Prefijo` (obligatorio, 1 a 8 caracteres `[A-Z0-9]`, por defecto `P`) y `Siguiente número` (entero `>= 1`, por defecto `1`). El número mostrado de un presupuesto tiene el formato `<prefijo>-<secuencia>` con la secuencia en al menos 4 dígitos con ceros a la izquierda (ejemplo: `P-0001`, `P-10000`).
- RF-7: Al crear un presupuesto nuevo (alta, duplicación o `Guardar como nuevo`) se le asigna el número correspondiente al `Siguiente número` configurado y se incrementa el contador en la misma transacción de Room. El número es único; un fallo en el alta no consume el número y no deja el contador incrementado.
- RF-8: Editar un presupuesto nunca cambia su número. Duplicar o guardar como nuevo asigna un número nuevo a la copia y deja intacto el número del original.
- RF-9: Al abrir el formulario de un presupuesto nuevo, `Impuesto` y `Vigencia` se precargan desde la configuración del negocio; el usuario puede sobrescribirlos para ese presupuesto sin alterar la configuración global. Un presupuesto existente conserva su impuesto, vigencia y número al abrirse para editar.
- RF-10: Todos los importes mostrados en catálogo, listado, detalle, formulario y documentos usan el símbolo de la moneda configurada. El formato sigue siendo determinista, con dos decimales y sin depender del `Locale` del dispositivo. Con la configuración por defecto (`USD`, `$`) la salida es idéntica a la actual.
- RF-11: El PDF y la imagen del presupuesto incluyen, en este orden, el nombre del negocio, la identificación fiscal, el teléfono y el email configurados (solo si no están vacíos), el número del presupuesto y luego la cabecera `Presupuesto` y el cliente. No se generan líneas vacías para campos opcionales sin datos.
- RF-12: El listado y el detalle de presupuestos muestran el número asignado. El número se mantiene visible en el detalle aunque el presupuesto cambie de estado.
- RF-13: `Guardar` valida todos los campos antes de persistir: nombre obligatorio (`El nombre del negocio es obligatorio`), longitudes máximas, email con formato válido cuando no está vacío (`El email no es válido`), impuesto en rango (`El impuesto debe estar entre 0 y 100`), vigencia en rango (`La vigencia debe estar entre 1 y 365 días`), prefijo válido (`El prefijo debe tener entre 1 y 8 letras o números`) y siguiente número mayor que el último asignado (`El siguiente número debe ser mayor al último asignado`). Si hay errores no se escribe nada en la base.
- RF-14: `Cancelar`, abandonar la pantalla o navegar a otro destino descarta los cambios no guardados. Una rotación conserva los valores en edición de todos los campos mediante `rememberSaveable`.
- RF-15: La configuración vive en una única fila (`id = 1`). En el primer arranque, o si la fila falta o está corrupta, se usan los valores por defecto de RF-2 a RF-6 y la pantalla funciona sin bloquearse; el guardado posterior crea o reemplaza la fila.
- RF-16: Los controles de la pantalla exponen semántica accesible: cada campo tiene etiqueta asociada, `Guardar` y `Cancelar` tienen etiquetas claras y los controles visibles deshabilitados indican su estado en `contentDescription`.

## Requisitos no funcionales

- RNF-1: Room pasa a `version = 4` con `MIGRATION_3_4` no destructiva: crea `business_settings` (`id` `INTEGER` PK, `nombre`, `identificacion_fiscal`, `direccion`, `telefono`, `email`, `moneda_codigo`, `moneda_simbolo`, `impuesto_bps`, `vigencia_dias`, `numero_prefijo`, `siguiente_numero`) y añade `budget.numero` (`TEXT`) con índice único. La migración rellena `numero` de los presupuestos existentes como `<prefijo>-<secuencia>` ordenando por `fecha_emision_millis ASC, id ASC` con prefijo `P` y secuencias `0001…N`, y fija `siguiente_numero = N + 1`. No se usa `fallbackToDestructiveMigration`.
- RNF-2: Todos los importes siguen siendo `Long` en céntimos; porcentajes e impuestos se guardan en puntos base (`Int`). Se prohíbe `Float`/`Double` en importes y en porcentajes. El formateo de moneda es determinista y no cambia con el `Locale`.
- RNF-3: No se rompen las firmas públicas de las pantallas de las specs 002 a 007. La configuración se inyecta mediante parámetros nuevos con valores por defecto (`BusinessSettings`, `MoneyFormatter`); no se introducen `ViewModel`, Hilt ni `Navigation Compose`.
- RNF-4: La numeración se resuelve en una transacción de Room (`@Transaction`) que incrementa el contador y guarda cabecera y líneas. El índice único sobre `budget.numero` es la red de seguridad ante duplicados.
- RNF-5: La configuración se lee una vez por arranque y se mantiene en memoria; no se consulta en cada recomposición ni en cada cálculo de totales.
- RNF-6: Compatibilidad con `minSdk 24`, Material 3 y tests de UI con `createComposeRule` (API v2). `ktlint`, `detekt` y `lint` sin errores nuevos.
- RNF-7: Los tests existentes de las specs 001 a 007 pasan sin modificación, salvo las aserciones que enumeran destinos habilitados (`MainMenuTest`) y el texto de moneda por defecto, que sigue siendo `$`.
- RNF-8: La puerta de calidad es `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` y, al existir UI, `./gradlew connectedAndroidTest` en el AVD `KallpaBase_API37` (Pixel 9 x86_64 / Google APIs).
- RNF-9: No se versionan secretos, `local.properties` ni keystore. La configuración del negocio es dato funcional local, no credencial.

## Criterios de aceptación

- [x] CA-1: Dado un arranque con la base sin configuración, cuando se pulsa el destino `Configuración`, entonces se muestra la pantalla con `USD`/`$`, impuesto `0`, vigencia `7`, prefijo `P` y siguiente número `1`, y el destino expone `Configuración, disponible` sin `Próximamente`. Verificación: `SettingsScreenTest.abreConValoresPorDefecto` con `createComposeRule` → `./gradlew connectedAndroidTest`; aserción actualizada en `MainMenuTest.destinoConfiguracion_abreFormulario`.
- [x] CA-2: Dados nombre `Kallpa Soluciones`, identificación `20-12345678-9`, teléfono y email válidos, cuando se pulsa `Guardar`, entonces los datos se persisten y siguen visibles tras cerrar y reabrir la app. Verificación: `SettingsRepositoryTest.guardaUnaSolaFilaYReemplazaValores` y `SettingsPersistenceTest.configuracionSobreviveReinicio` → `./gradlew connectedAndroidTest`.
- [x] CA-3: Dado el campo `Nombre o razón social` vacío o de 81 caracteres, cuando se pulsa `Guardar`, entonces aparece `El nombre del negocio es obligatorio` o el mensaje de longitud, no se persiste ningún cambio y la configuración anterior sigue intacta. Verificación: `BusinessSettingsValidatorTest.nombreObligatorioYLongitud` → `./gradlew test`; `SettingsFormTest.nombreInvalidoBloqueaGuardado` → `connectedAndroidTest`.
- [x] CA-4: Dado un email no vacío con formato inválido (`sin-arroba`), cuando se pulsa `Guardar`, entonces aparece `El email no es válido` y no se escribe en la base; un email vacío se acepta. Verificación: `BusinessSettingsValidatorTest.emailOpcionalValido` → `./gradlew test`; `SettingsFormTest.emailInvalidoBloqueaGuardado` → `connectedAndroidTest`.
- [x] CA-5: Dado `Moneda = PEN` guardada, cuando se abre el catálogo, un presupuesto nuevo y su detalle, entonces todos los importes se muestran con `S/` y los totales en céntimos no cambian; con `USD` se sigue mostrando `$`. Verificación: `MoneyFormatterTest.formateaSegunConfiguracion` → `./gradlew test`; `CurrencyDisplayTest.cambiaSimboloEnPantallas` → `connectedAndroidTest`.
- [x] CA-6: Dado impuesto por defecto `21` y vigencia `15` guardados, cuando se abre el formulario de un presupuesto nuevo, entonces `Impuesto` muestra `21` y `Vigencia` muestra `15`, y al agregar una línea el impuesto calculado es el 21 %; un presupuesto creado antes conserva su impuesto y vigencia originales. Verificación: `BudgetDefaultsTest.prefillDesdeConfiguracion` → `./gradlew test`; `BudgetFormTest.formularioNuevoPrecargaImpuestoYVigencia` → `connectedAndroidTest`.
- [x] CA-7: Dado un impuesto `-1`, `100.01` o `21.999`, cuando se pulsa `Guardar`, entonces aparece `El impuesto debe estar entre 0 y 100` y no se persiste nada; `0`, `21` y `21.5` se aceptan y se guardan como `0`, `2100` y `2150` puntos base. Verificación: `BusinessSettingsValidatorTest.impuestoEnRango` → `./gradlew test`; `SettingsFormTest.impuestoInvalidoBloqueaGuardado` → `connectedAndroidTest`.
- [x] CA-8: Dado vigencia `0`, `366` o no numérica, cuando se pulsa `Guardar`, entonces aparece `La vigencia debe estar entre 1 y 365 días` y no se persiste nada; `1`, `7` y `365` se aceptan. Verificación: `BusinessSettingsValidatorTest.vigenciaEnRango` → `./gradlew test`; `SettingsFormTest.vigenciaInvalidaBloqueaGuardado` → `connectedAndroidTest`.
- [x] CA-9: Dada la configuración por defecto, cuando se crean dos presupuestos nuevos, entonces reciben `P-0001` y `P-0002`, el contador queda en `3` y el listado y el detalle muestran el número asignado. Verificación: `BudgetNumberGeneratorTest.secuenciaYFormato` → `./gradlew test`; `BudgetNumberingTest.asignaNumerosConsecutivos` → `connectedAndroidTest`.
- [x] CA-10: Dados dos altas simultáneas de presupuesto, cuando ambas terminan, entonces obtienen números distintos y consecutivos, no existe violación del índice único y el contador coincide con el último número asignado más uno. Verificación: `BudgetNumberingTest.dosAltasConcurrentesNoDuplicanNumeros` → `./gradlew connectedAndroidTest`.
- [x] CA-11: Dado un fallo forzado al insertar las líneas de un presupuesto nuevo, cuando la transacción se revierte, entonces no queda cabecera ni número asignado y el siguiente presupuesto usa el mismo número que se habría asignado. Verificación: `BudgetNumberingTest.rollbackNoConsumeElContador` → `./gradlew connectedAndroidTest`.
- [x] CA-12: Dado un presupuesto `P-0003`, cuando se edita su borrador y se guarda, entonces conserva `P-0003`; cuando se duplica, entonces el original sigue en `P-0003` y la copia recibe el siguiente número libre. Verificación: `BudgetNumberingRepositoryTest.editarConservaElNumeroAsignado` y `BudgetNumberingRepositoryTest.duplicarAsignaUnNumeroNuevo` → `./gradlew connectedAndroidTest`.
- [x] CA-13: Dado que ya existe el número `P-0007`, cuando se intenta guardar `Siguiente número = 7`, entonces aparece `El siguiente número debe ser mayor al último asignado` y no se persiste; `8` o mayor se acepta. Verificación: `BusinessSettingsValidatorTest.siguienteNumeroMayorAlUltimo` → `./gradlew test`; `SettingsFormTest.siguienteNumeroInvalidoBloqueaGuardado` → `connectedAndroidTest`.
- [x] CA-14: Dado un prefijo vacío, `p-1`, `P 1` o de 9 caracteres, cuando se pulsa `Guardar`, entonces aparece `El prefijo debe tener entre 1 y 8 letras o números` y no se persiste; `P`, `PRES` y `2026` se aceptan. Verificación: `BusinessSettingsValidatorTest.prefijoValido` → `./gradlew test`; `SettingsFormTest.prefijoInvalidoBloqueaGuardado` → `connectedAndroidTest`.
- [x] CA-15: Dados nombre, identificación, teléfono y email configurados, cuando se exporta el presupuesto `P-0004` a PDF e imagen, entonces el documento contiene esos datos del emisor, el número `P-0004`, la cabecera `Presupuesto` y el cliente, y el PDF comienza con `%PDF-`. Verificación: `BudgetDocumentRendererTest.incluyeNumeroYEmisorConfigurados` → `./gradlew connectedAndroidTest`.
- [x] CA-16: Dados identificación, teléfono y email vacíos, cuando se exporta el documento, entonces se muestra solo el nombre del negocio y el número, sin líneas vacías ni textos `null`. Verificación: `BudgetDocumentRendererTest.omiteDatosOpcionalesVacios` → `./gradlew connectedAndroidTest`.
- [x] CA-17: Dada una base `version = 3` con clientes, catálogo, dos presupuestos y sin `business_settings`, cuando se abre con la versión 4, entonces la migración crea la configuración por defecto, asigna `P-0001` y `P-0002` ordenando por emisión e `id`, fija `siguiente_numero = 3` y conserva todos los datos previos. Verificación: `SettingsMigrationTest.migraV3AV4ConDefaultsYBackfill` → `./gradlew connectedAndroidTest`.
- [x] CA-18: Dado el formulario de configuración con cambios sin guardar, cuando se rota el dispositivo, entonces se conservan todos los valores en edición; cuando se pulsa `Cancelar` o se navega a otro destino, entonces la base mantiene la configuración anterior y los cambios se descartan. Verificación: `SettingsRotationTest.estadoSobreviveRotacion` y `SettingsScreenTest.cancelarDescartaCambios` → `./gradlew connectedAndroidTest`.
- [x] CA-19: Dada la pantalla de configuración, cuando se inspecciona la semántica, entonces cada campo tiene etiqueta asociada, `Guardar` y `Cancelar` son accesibles y todo control visible deshabilitado indica su estado en `contentDescription`. Verificación: `SettingsScreenTest.semanticaAccesible` → `./gradlew connectedAndroidTest`.
- [x] CA-20: Dado el cambio completo, cuando se ejecutan la puerta local y los instrumentados, entonces `./gradlew --no-daemon ktlintCheck detekt lint test assembleDebug` termina en `BUILD SUCCESSFUL`, `./gradlew connectedAndroidTest` pasa con 0 fallos y los tests de las specs 001 a 007 pasan con los ajustes permitidos en RNF-7. Verificación: salidas de ambos comandos registradas en `review.md` durante `/spec.verify`.

## Pruebas requeridas

- Unitarias: `BusinessSettingsValidatorTest` (nombre, longitudes, email, impuesto, vigencia, prefijo y siguiente número), `MoneyFormatterTest` (símbolo por moneda y formato determinista con céntimos), `BudgetNumberGeneratorTest` (formato `P-0001`, secuencia y contador) y `BudgetDefaultsTest` (prefill de impuesto y vigencia sin tocar presupuestos existentes). Ejecutar con `./gradlew test`.
- Compose UI: `SettingsScreenTest` (valores por defecto, validaciones, cancelar y semántica), `SettingsFormTest` (errores por campo y bloqueo de guardado), `SettingsRotationTest` (estado en edición), `CurrencyDisplayTest` y la ampliación de `BudgetFormTest` para el prefill; `createComposeRule` API v2. Ejecutar con `./gradlew connectedAndroidTest`.
- Instrumentadas: `SettingsRepositoryTest` (persistencia y fila única), `SettingsPersistenceTest` (sobrevive al cierre), `SettingsMigrationTest` (migración 3→4 con backfill), `BudgetNumberingTest` (secuencia, concurrencia y rollback), `BudgetNumberingRepositoryTest` (edición y duplicado) y `BudgetDocumentRendererTest` (emisor, número y campos opcionales). Regresión sin cambios funcionales de `ClientListTest`, `ClientFormTest`, `ClientEditTest`, `ClientDeleteTest`, `ClientDetailTest`, `ClientSearchTest`, `ClientRepositoryTest`, `ClientPersistenceTest`, `CatalogListTest`, `CatalogFormTest`, `CatalogDeactivateTest`, `CatalogSearchTest`, `CatalogRepositoryTest`, `CatalogMigrationTest`, `BudgetsHubTest`, `BudgetFormTest`, `BudgetListTest`, `BudgetDetailTest`, `BudgetMigrationTest`, `BudgetPersistenceTest`, `BudgetEditRepositoryTest`, `BudgetDuplicateRepositoryTest`, `BudgetSaveAsNewRepositoryTest` y `BudgetPdfWriterTest`, con la única excepción de las aserciones de navegación y moneda indicadas en RNF-7. Ejecutar con `./gradlew connectedAndroidTest` en `KallpaBase_API37`.

## Riesgos y decisiones abiertas

- **Decisión propuesta:** la configuración se guarda en una tabla Room de una sola fila (`business_settings`) y no en DataStore, para que la numeración y el alta del presupuesto compartan transacción y para mantener una única fuente de verdad local. Requiere confirmación humana antes de `/spec.plan`.
- **Decisión propuesta:** la numeración es continua, `<prefijo>-<secuencia>` con 4 dígitos y sin reinicio anual en el MVP. El reinicio por año o un formato con año (`P-2026-0001`) queda como decisión abierta; si producto lo pide, se actualiza esta spec antes de implementar.
- **Decisión propuesta:** el catálogo de monedas del MVP se limita a seis ISO 4217 con dos decimales (`USD`, `PEN`, `ARS`, `EUR`, `BOB`, `BRL`); monedas sin decimales como `CLP` o `PYG` quedan fuera y requerirían una spec propia de formateo.
- **Decisión propuesta:** los presupuestos existentes reciben numeración retroactiva durante la migración (`P-0001…P-N`) para no dejar números nulos; el impuesto y la vigencia históricos no se tocan.
- **Decisión propuesta:** la moneda es global y solo afecta a la visualización; los importes persistidos siguen en céntimos de la moneda configurada y no se convierten entre monedas.
- **Riesgo:** el backfill de numeración en dispositivos con muchos presupuestos puede alargar la migración; se ordena de forma determinista y se mide con un fixture representativo en `SettingsMigrationTest`.
- **Riesgo:** cambiar el símbolo de moneda puede romper aserciones existentes que esperan `$`; la configuración por defecto `USD` mantiene las salidas actuales y cualquier ajuste se limita a RNF-7.
- **Riesgo:** dos altas concurrentes podrían duplicar un número si el contador se leyera fuera de la transacción; se mitiga con `@Transaction`, índice único y `BudgetNumberingTest.dosAltasConcurrentesNoDuplicanNumeros`.
- **Riesgo:** el alcance puede crecer hacia impuestos por línea (F-17) o roles (F-15); ambas funcionalidades quedan explícitamente fuera y exigirían sus propias specs.
- **Abierto:** si los datos del emisor deben incluir más campos legales (régimen fiscal, logo, dirección completa por partes) y si son obligatorios según el país; el MVP usa los cinco campos de RF-2 y solo exige el nombre.
- **Abierto:** si el impuesto por defecto debe poder quedar "sin impuesto" en lugar de `0`; el MVP usa `0` como ausencia de impuesto y lo muestra como `0`.
- **Abierto:** si el número debe ser buscable o editable manualmente; el MVP solo lo muestra y lo genera la app, sin edición ni búsqueda por número.
