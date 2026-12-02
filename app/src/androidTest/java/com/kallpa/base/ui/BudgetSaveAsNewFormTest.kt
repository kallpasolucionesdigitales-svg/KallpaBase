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
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class BudgetSaveAsNewFormTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()
    private val catalogRepository = FakeCatalogRepository()
    private lateinit var state: BudgetState

    @Test
    fun creaCopiaDesdeFormulario() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            clientRepository.save(Client(id = "cli-2", nombre = "Luis"))
            catalogRepository.save(editCatalogItem())
            budgetRepository.save(editBudget())
        }
        composeTestRule.setContent {
            MaterialTheme {
                state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(9_000L),
                )
                BudgetFormScreen(state = state, onSaved = {}, onCancel = {})
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) { state.uiState.budgets.isNotEmpty() }
        composeTestRule.runOnIdle { state.edit("budget-1") }
        composeTestRule.waitForIdle()

        val quantity = composeTestRule.onNodeWithContentDescription("Cantidad de Gorra")
        quantity.performTextClearance()
        quantity.performTextInput("3")
        composeTestRule
            .onNodeWithContentDescription("Guardar como nuevo")
            .performScrollTo()
            .performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { budgetRepository.list().size == 2 }
        }

        val budgets = runBlocking { budgetRepository.list() }
        val copia = budgets.first { it.id != "budget-1" }
        val original = budgets.first { it.id == "budget-1" }
        assertNotEquals(original.id, copia.id)
        assertEquals(3, copia.lines.first().cantidad)
        assertEquals("cli-1", copia.clienteId)
        assertEquals(1, original.lines.first().cantidad)
        assertEquals("cli-1", original.clienteId)
        assertEquals(copia.id, state.uiState.editingBudgetId)
        assertNotEquals(original.lines.first().id, copia.lines.first().id)
        assertEquals(copia.lines.first().id, state.uiState.draft.lines.first().id)
        assertEquals("3", editableText("Cantidad de Gorra"))
        composeTestRule.onNodeWithText("Editar presupuesto").performScrollTo().assertIsDisplayed()
    }

    private fun editableText(contentDescription: String): String = composeTestRule
        .onNodeWithContentDescription(contentDescription)
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text
}
