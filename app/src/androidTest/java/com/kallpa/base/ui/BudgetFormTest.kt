package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.Client
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.FakeBudgetRepository
import com.kallpa.base.testing.FakeBudgetSharer
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import com.kallpa.base.testing.rememberTestBudgetState
import com.kallpa.base.ui.budgets.BudgetFormScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BudgetFormTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()
    private val catalogRepository = FakeCatalogRepository()

    @Test
    fun seleccionaClienteExistente() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana", email = "ana@example.com"))
            catalogRepository.save(gorra())
        }
        setForm()

        composeTestRule.onNodeWithContentDescription("Seleccionar cliente").performClick()
        composeTestRule
            .onNodeWithContentDescription("Seleccionar cliente: Ana")
            .performClick()
        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        composeTestRule
            .onNodeWithContentDescription("Guardar presupuesto")
            .performScrollTo()
            .performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { budgetRepository.list().size == 1 }
        }

        val budgets = runBlocking { budgetRepository.list() }
        assertEquals(1, budgets.size)
        assertEquals("cli-1", budgets.first().clienteId)
        assertTrue(runBlocking { clientRepository.list() }.any { it.id == "cli-1" })
    }

    @Test
    fun precargaDesdeConfiguracion() {
        runBlocking { catalogRepository.save(gorra()) }
        setForm(configuredSettings())

        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(
            "Costo base: \$1500.00",
        ).performScrollTo().assertIsDisplayed()
        assertEquals("1", editableText("Cantidad de Gorra"))
        assertEquals("30", editableText("Ganancia de Gorra"))
        assertEquals("0", editableText("Descuento de Gorra"))
        assertEquals("0.5", editableText("Horas de Gorra"))
        assertEquals("18000.00", editableText("Tarifa por hora de Gorra"))
        assertEquals("3500.00", editableText("Insumo papelería de Gorra"))
        assertDescribedText("Base línea: Gorra", "Base línea: \$1500.00")
        assertDescribedText("Ganancia de línea: Gorra", "Ganancia: \$450.00")
        assertDescribedText("Mano de obra de línea: Gorra", "Mano de obra: \$9000.00")
        assertDescribedText("Insumo papelería de línea: Gorra", "Insumo papelería: \$3500.00")
        assertDescribedText("Costo fijo de línea: Gorra", "Costo fijo: \$12500.00")
        assertDescribedText("Total línea: Gorra", "Total línea: \$14450.00")
    }

    @Test
    fun totalesEnVivo() {
        runBlocking {
            catalogRepository.save(gorra())
            catalogRepository.save(remera())
        }
        setForm(configuredSettings())

        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        setField("Cantidad de Gorra", "5")
        composeTestRule.onNodeWithContentDescription("Agregar línea: Remera").performClick()
        setField("Cantidad de Remera", "10")
        setField("Ganancia de Remera", "20")
        composeTestRule.waitForIdle()

        assertDescribedText("Total línea: Gorra", "Total línea: \$22250.00")
        assertDescribedText(
            "Descuento sobre producto de línea: Remera",
            "Descuento sobre producto: \$10200.00",
        )
        assertDescribedText(
            "Descuento sobre costo fijo de línea: Remera",
            "Descuento sobre costo fijo: \$1250.00",
        )
        assertDescribedText("Descuento total", "Descuento total: \$11450.00")
        assertDescribedText("Total línea: Remera", "Total línea: \$103050.00")
        assertDescribedText("Base total", "Base: \$92500.00")
        assertDescribedText("Ganancia total", "Ganancia: \$19250.00")
        assertDescribedText("Costos fijos totales", "Costos fijos: \$25000.00")
        assertDescribedText("Total presupuesto", "Total presupuesto: \$125300.00")
        composeTestRule
            .onNodeWithContentDescription("Total presupuesto")
            .performScrollTo()
            .assertIsDisplayed()

        setField("Cantidad de Remera", "9")
        assertDescribedText("Total presupuesto", "Total presupuesto: \$126550.00")
    }

    @Test
    fun descuentoSugeridoYOverride() {
        runBlocking { catalogRepository.save(remera()) }
        setForm(configuredSettings())

        composeTestRule.onNodeWithContentDescription("Agregar línea: Remera").performClick()
        setField("Cantidad de Remera", "9")
        assertEquals("0", editableText("Descuento de Remera"))

        setField("Cantidad de Remera", "10")
        assertEquals("10", editableText("Descuento de Remera"))

        setField("Descuento de Remera", "15")
        assertEquals("15", editableText("Descuento de Remera"))

        setField("Cantidad de Remera", "12")
        assertEquals("10", editableText("Descuento de Remera"))

        setField("Cantidad de Remera", "8")
        assertEquals("0", editableText("Descuento de Remera"))
    }

    @Test
    fun removerCostoFijo() {
        runBlocking { catalogRepository.save(gorra()) }
        setForm(configuredSettings())

        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        setField("Cantidad de Gorra", "5")
        setField("Insumo papelería de Gorra", "0")
        composeTestRule.waitForIdle()

        assertDescribedText("Insumo papelería de línea: Gorra", "Insumo papelería: \$0.00")
        assertDescribedText("Costo fijo de línea: Gorra", "Costo fijo: \$9000.00")
        assertDescribedText("Total línea: Gorra", "Total línea: \$18750.00")

        setField("Horas de Gorra", "0")
        composeTestRule.waitForIdle()

        assertDescribedText("Mano de obra de línea: Gorra", "Mano de obra: \$0.00")
        assertDescribedText("Costo fijo de línea: Gorra", "Costo fijo: \$0.00")
        assertDescribedText("Total línea: Gorra", "Total línea: \$9750.00")
    }

    @Test
    fun sinCamposRetirados() {
        runBlocking { catalogRepository.save(gorra()) }
        setForm()

        composeTestRule.onNodeWithContentDescription("Seleccionar cliente").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Vigencia").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Guardar presupuesto").assertIsDisplayed()
        assertEquals(0, nodesWithDescription("Impuesto"))
        assertEquals(0, nodesWithDescription("Precio unitario de Gorra"))
        assertEquals(0, nodesWithDescription("Descuento"))
    }

    @Test
    fun camposInvalidos_muestraErrores() {
        runBlocking { catalogRepository.save(gorra()) }
        setForm()

        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        setField("Cantidad de Gorra", "0")
        guardar()
        composeTestRule
            .onNodeWithText("La cantidad debe ser mayor a cero")
            .performScrollTo()
            .assertIsDisplayed()
        assertTrue(runBlocking { budgetRepository.list() }.isEmpty())

        setField("Cantidad de Gorra", "1")
        setField("Ganancia de Gorra", "101")
        guardar()
        composeTestRule
            .onNodeWithText("El porcentaje debe estar entre 0 y 100")
            .performScrollTo()
            .assertIsDisplayed()
        assertTrue(runBlocking { budgetRepository.list() }.isEmpty())

        setField("Ganancia de Gorra", "30")
        setField("Horas de Gorra", "-1")
        guardar()
        composeTestRule
            .onNodeWithText("Las horas no pueden ser negativas")
            .performScrollTo()
            .assertIsDisplayed()
        assertTrue(runBlocking { budgetRepository.list() }.isEmpty())
    }

    @Test
    fun formularioNuevoPrecargaVigencia() {
        composeTestRule.setContent {
            MaterialTheme {
                val state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                    settings = BusinessSettings(vigenciaDias = 30),
                )
                LaunchedEffect(Unit) { state.newForm() }
                BudgetFormScreen(state = state, onSaved = {}, onCancel = {})
            }
        }
        composeTestRule.waitForIdle()

        assertEquals("30", editableText("Vigencia"))
    }

    private fun setForm(settings: BusinessSettings = BusinessSettings.Default) {
        composeTestRule.setContent {
            MaterialTheme {
                val state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                    settings = settings,
                )
                BudgetFormScreen(state = state, onSaved = {}, onCancel = {})
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun configuredSettings() = BusinessSettings(
        nombre = "Kallpa Soluciones",
        vigenciaDias = 15,
        gananciaBps = 3_000,
        descuentoBps = 1_000,
        umbralDescuento = 10,
        horasDefaultCents = 50L,
        tarifaHoraDefaultCents = 1_800_000L,
        insumoPapeleriaDefaultCents = 350_000L,
    )

    private fun setField(description: String, value: String) {
        val field = composeTestRule.onNodeWithContentDescription(description)
        field.performScrollTo()
        field.performTextClearance()
        field.performTextInput(value)
    }

    private fun guardar() {
        composeTestRule
            .onNodeWithContentDescription("Guardar presupuesto")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
    }

    private fun editableText(contentDescription: String): String = composeTestRule
        .onNodeWithContentDescription(contentDescription)
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text

    private fun assertDescribedText(description: String, text: String) {
        val node = composeTestRule.onNodeWithContentDescription(description)
        node.assertExists()
        assertEquals(
            text,
            node.fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text },
        )
    }

    private fun nodesWithDescription(description: String): Int = composeTestRule
        .onAllNodesWithContentDescription(description)
        .fetchSemanticsNodes()
        .size

    private fun gorra() = CatalogItem(
        id = "item-1",
        descripcion = "Gorra",
        precioBaseCents = 150_000L,
    )

    private fun remera() = CatalogItem(
        id = "item-2",
        descripcion = "Remera",
        precioBaseCents = 850_000L,
    )
}
