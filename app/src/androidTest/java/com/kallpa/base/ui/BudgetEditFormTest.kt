package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.kallpa.base.domain.Client
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.FakeBudgetRepository
import com.kallpa.base.testing.FakeBudgetSharer
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import com.kallpa.base.testing.editBudget
import com.kallpa.base.testing.editCatalogItem
import com.kallpa.base.testing.rememberTestBudgetState
import com.kallpa.base.ui.budgets.BudgetFormScreen
import com.kallpa.base.ui.budgets.BudgetState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BudgetEditFormTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()
    private val catalogRepository = FakeCatalogRepository()
    private lateinit var state: BudgetState

    @Test
    fun editaBorradorPrecargado() {
        seed()
        setForm()

        composeTestRule.onNodeWithText("Editar presupuesto").assertIsDisplayed()
        assertEquals("budget-1", state.uiState.editingBudgetId)
        composeTestRule.onNodeWithText("Cliente: Ana").assertIsDisplayed()
        assertEquals("1", editableText("Cantidad de Gorra"))
        assertEquals("30", editableText("Ganancia de Gorra"))
        assertEquals("0", editableText("Descuento de Gorra"))
        assertEquals("0.5", editableText("Horas de Gorra"))
        assertEquals("2500.00", editableText("Tarifa por hora de Gorra"))
        assertEquals("500.00", editableText("Insumo papelería de Gorra"))
        assertEquals("7", editableText("Vigencia"))
    }

    @Test
    fun cancelarConservaOriginal() {
        seed()
        setForm()
        changeQuantity("5")

        composeTestRule
            .onNodeWithContentDescription("Cancelar presupuesto")
            .performScrollTo()
            .performClick()

        val budgets = runBlocking { budgetRepository.list() }
        assertEquals(1, budgets.size)
        assertEquals(1, budgets.first().lines.first().cantidad)
    }

    @Test
    fun erroresBloqueanGuardado() {
        seed()
        setForm()
        changeQuantity("0")
        guardar()

        composeTestRule
            .onNodeWithText("La cantidad debe ser mayor a cero")
            .performScrollTo()
            .assertIsDisplayed()
        assertTrue(runBlocking { budgetRepository.list() }.single().lines.first().cantidad == 1)

        changeQuantity("1")
        setField("Ganancia de Gorra", "101")
        guardar()

        composeTestRule
            .onNodeWithText("El porcentaje debe estar entre 0 y 100")
            .performScrollTo()
            .assertIsDisplayed()
        assertTrue(runBlocking { budgetRepository.list() }.single().lines.first().cantidad == 1)
    }

    @Test
    fun vigenciaInvalidaBloqueaGuardado() {
        seed()
        setForm()
        val vigencia = composeTestRule.onNodeWithContentDescription("Vigencia")
        vigencia.performTextClearance()
        vigencia.performTextInput("0")
        guardar()

        composeTestRule
            .onNodeWithText("La vigencia debe ser mayor a cero")
            .performScrollTo()
            .assertIsDisplayed()
        assertEquals(7, runBlocking { budgetRepository.list() }.single().vigenciaDias)
    }

    @Test
    fun actualizarDesdeCatalogo() {
        seed()
        runBlocking {
            catalogRepository.save(
                editCatalogItem(
                    descripcion = "Gorra nueva",
                    precioBaseCents = 700_000L,
                ),
            )
        }
        setForm()
        changeQuantity("5")
        setField("Ganancia de Gorra", "20")
        composeTestRule
            .onNodeWithContentDescription("Actualizar desde catálogo")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        assertEquals("5", editableText("Cantidad de Gorra nueva"))
        assertEquals("20", editableText("Ganancia de Gorra nueva"))
        assertEquals("0.5", editableText("Horas de Gorra nueva"))
        assertEquals("2500.00", editableText("Tarifa por hora de Gorra nueva"))
        composeTestRule.onNodeWithText("Costo base: \$7000.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gorra nueva").assertIsDisplayed()

        runBlocking { catalogRepository.setActive("item-1", false) }
        composeTestRule.runOnIdle { state.load() }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            state.uiState.catalogItems.any { it.id == "item-1" && !it.activo }
        }
        composeTestRule
            .onNodeWithContentDescription("Actualizar desde catálogo")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText("El producto no está disponible en el catálogo activo")
            .performScrollTo()
            .assertIsDisplayed()
        assertEquals("20", editableText("Ganancia de Gorra nueva"))
    }

    private fun seed() = runBlocking {
        clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
        catalogRepository.save(editCatalogItem())
        budgetRepository.save(editBudget())
    }

    private fun setForm() {
        composeTestRule.setContent {
            MaterialTheme {
                state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                )
                BudgetFormScreen(state = state, onSaved = {}, onCancel = {})
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) { state.uiState.budgets.isNotEmpty() }
        composeTestRule.runOnIdle { state.edit("budget-1") }
        composeTestRule.waitForIdle()
    }

    private fun changeQuantity(value: String) = setField("Cantidad de Gorra", value)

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
}
