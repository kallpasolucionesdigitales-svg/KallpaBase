package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.kallpa.base.domain.BudgetState as DomainBudgetState
import com.kallpa.base.domain.Client
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.FakeBudgetRepository
import com.kallpa.base.testing.FakeBudgetSharer
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import com.kallpa.base.testing.editBudget
import com.kallpa.base.testing.editCatalogItem
import com.kallpa.base.testing.rememberTestBudgetState
import com.kallpa.base.ui.budgets.BudgetDetailScreen
import com.kallpa.base.ui.budgets.BudgetState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BudgetDuplicateTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()
    private val catalogRepository = FakeCatalogRepository()
    private lateinit var state: BudgetState

    @Test
    fun confirmacionCreaBorrador() {
        val original = editBudget(
            id = "budget-aprobado",
            estado = DomainBudgetState.APROBADO,
            fechaEnvioMillis = 2_000L,
            fechaVencimientoMillis = 3_000L,
        )
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            catalogRepository.save(editCatalogItem())
            budgetRepository.save(original)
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
                BudgetDetailScreen(
                    state = state,
                    onEditClick = state::edit,
                    onDuplicateClick = state::duplicate,
                    onBackClick = {},
                )
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) { state.uiState.budgets.isNotEmpty() }
        composeTestRule.runOnIdle { state.openDetail(original.id) }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription("Duplicar presupuesto")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithText("¿Duplicar como borrador?").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Confirmar duplicado")
            .performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            state.uiState.budgets.size == 2 && state.uiState.editingBudgetId != null
        }

        val budgets = runBlocking { budgetRepository.list() }
        val copia = budgets.first { it.id != original.id }
        assertEquals(DomainBudgetState.BORRADOR, copia.estado)
        assertEquals(9_000L, copia.fechaEmisionMillis)
        assertNull(copia.fechaEnvioMillis)
        assertNull(copia.fechaVencimientoMillis)
        assertEquals(original.lines.first().descripcion, copia.lines.first().descripcion)
        assertNotEquals(original.lines.first().id, copia.lines.first().id)
        assertEquals(DomainBudgetState.APROBADO, budgets.first { it.id == original.id }.estado)
        assertEquals(copia.id, state.uiState.editingBudgetId)
        assertTrue(state.uiState.draft.lines.isNotEmpty())
    }
}
