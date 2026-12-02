package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
    fun lineaConSnapshotDelProducto() {
        runBlocking { catalogRepository.save(gorra()) }
        setForm()

        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Gorra").assertIsDisplayed()
        composeTestRule.onNodeWithText("Costo: $5000.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ganancia (30 %): $1500.00").assertIsDisplayed()
    }

    @Test
    fun precioManualConAviso() {
        runBlocking { catalogRepository.save(gorra()) }
        setForm()

        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        composeTestRule
            .onNodeWithContentDescription("Precio unitario de Gorra")
            .performTextInput("3000.00")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Precio por debajo del costo").assertIsDisplayed()
    }

    @Test
    fun camposInvalidos_muestraErrores() {
        runBlocking { catalogRepository.save(gorra()) }
        setForm()

        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        val quantity = composeTestRule.onNodeWithContentDescription("Cantidad de Gorra")
        quantity.performTextClearance()
        quantity.performTextInput("0")
        composeTestRule
            .onNodeWithContentDescription("Guardar presupuesto")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText("La cantidad debe ser mayor a cero")
            .performScrollTo()
            .assertIsDisplayed()
        assertTrue(runBlocking { budgetRepository.list() }.isEmpty())

        quantity.performTextClearance()
        quantity.performTextInput("1")
        composeTestRule
            .onNodeWithContentDescription("Precio unitario de Gorra")
            .performTextInput("abc")
        composeTestRule
            .onNodeWithContentDescription("Guardar presupuesto")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText("El precio unitario no es válido")
            .performScrollTo()
            .assertIsDisplayed()
        assertTrue(runBlocking { budgetRepository.list() }.isEmpty())
    }

    @Test
    fun formularioNuevoPrecargaImpuestoYVigencia() {
        composeTestRule.setContent {
            MaterialTheme {
                val state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                    settings = BusinessSettings(impuestoBps = 2150, vigenciaDias = 30),
                )
                LaunchedEffect(Unit) { state.newForm() }
                BudgetFormScreen(state = state, onSaved = {}, onCancel = {})
            }
        }
        composeTestRule.waitForIdle()

        assertEquals("21.5", editableText("Impuesto"))
        assertEquals("30", editableText("Vigencia"))
    }

    private fun editableText(contentDescription: String): String = composeTestRule
        .onNodeWithContentDescription(contentDescription)
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text

    private fun setForm() {
        composeTestRule.setContent {
            MaterialTheme {
                val state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                )
                BudgetFormScreen(state = state, onSaved = {}, onCancel = {})
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun gorra() = CatalogItem(
        id = "item-1",
        descripcion = "Gorra",
        precioBaseCents = 650_000L,
        costoMaterialCents = 220_000L,
        costoInsumosCents = 130_000L,
        horasCents = 50L,
        tarifaHoraCents = 250_000L,
        gastosFijosPorHoraCents = 50_000L,
        margenGananciaBps = 3_000,
    )
}
