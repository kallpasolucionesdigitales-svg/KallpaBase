package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.kallpa.base.domain.BudgetState
import com.kallpa.base.domain.Client
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.FakeBudgetRepository
import com.kallpa.base.testing.FakeBudgetSharer
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import com.kallpa.base.testing.editBudget
import com.kallpa.base.testing.rememberTestBudgetState
import com.kallpa.base.ui.budgets.BudgetListScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BudgetListActionsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()
    private val duplicated = mutableListOf<String>()

    @Test
    fun duplicarPorFilaConConfirmacion() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            budgetRepository.save(editBudget(id = "budget-borrador"))
            budgetRepository.save(
                editBudget(id = "budget-enviado", estado = BudgetState.ENVIADO),
            )
        }
        composeTestRule.setContent {
            MaterialTheme {
                val state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = FakeCatalogRepository(),
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                )
                BudgetListScreen(
                    state = state,
                    onNewClick = {},
                    onOpenClick = {},
                    onDuplicateClick = duplicated::add,
                    onBackClick = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onAllNodesWithContentDescription("Duplicar presupuesto")
            .assertCountEquals(2)
        composeTestRule
            .onAllNodesWithContentDescription("Abrir presupuesto")
            .assertCountEquals(2)
        composeTestRule
            .onAllNodesWithContentDescription("Duplicar presupuesto")[0]
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithText("¿Duplicar como borrador?").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Cancelar duplicado")
            .performClick()
        assertEquals(0, duplicated.size)

        composeTestRule
            .onAllNodesWithContentDescription("Duplicar presupuesto")[0]
            .performScrollTo()
            .performClick()
        composeTestRule
            .onNodeWithContentDescription("Confirmar duplicado")
            .performClick()
        assertEquals(1, duplicated.size)
    }
}
