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
import com.kallpa.base.testing.rememberTestBudgetState
import com.kallpa.base.ui.budgets.BudgetDetailScreen
import com.kallpa.base.ui.budgets.BudgetState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BudgetDetailActionsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()
    private lateinit var state: BudgetState

    @Test
    fun sinEditarFueraDeBorrador() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            DomainBudgetState.entries.forEach { estado ->
                budgetRepository.save(editBudget(id = "budget-${estado.name}", estado = estado))
            }
        }
        setDetail("budget-${DomainBudgetState.ENVIADO.name}")

        DomainBudgetState.entries.filterNot { it == DomainBudgetState.BORRADOR }.forEach { estado ->
            open("budget-${estado.name}")
            composeTestRule
                .onNodeWithContentDescription("Editar presupuesto")
                .assertDoesNotExist()
            composeTestRule
                .onNodeWithContentDescription("Duplicar presupuesto")
                .performScrollTo()
                .assertIsDisplayed()
            composeTestRule.runOnIdle { state.edit("budget-${estado.name}") }
            assertNull(state.uiState.editingBudgetId)
            assertTrue(state.uiState.draft.lines.isEmpty())
        }

        open("budget-${DomainBudgetState.BORRADOR.name}")
        composeTestRule
            .onNodeWithContentDescription("Editar presupuesto")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun duplicadoOfreceAccionesDeBorrador() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            budgetRepository.save(
                editBudget(
                    id = "budget-vencido",
                    estado = DomainBudgetState.VENCIDO,
                    fechaEnvioMillis = 2_000L,
                    fechaVencimientoMillis = 3_000L,
                ),
            )
        }
        setDetail("budget-vencido")

        composeTestRule
            .onNodeWithContentDescription("Duplicar presupuesto")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithText("¿Duplicar como borrador?").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Confirmar duplicado")
            .performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { budgetRepository.list().size == 2 }
        }

        val budgets = runBlocking { budgetRepository.list() }
        val copia = budgets.first { it.id != "budget-vencido" }
        assertEquals(DomainBudgetState.BORRADOR, copia.estado)
        assertNull(copia.fechaEnvioMillis)
        assertNull(copia.fechaVencimientoMillis)
        assertEquals(copia.id, state.uiState.editingBudgetId)
        assertEquals(1, state.uiState.draft.lines.size)
        assertEquals(DomainBudgetState.VENCIDO, budgets.first { it.id == "budget-vencido" }.estado)
    }

    private fun setDetail(id: String) {
        composeTestRule.setContent {
            MaterialTheme {
                state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = FakeCatalogRepository(),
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
        open(id)
    }

    private fun open(id: String) {
        composeTestRule.runOnIdle { state.openDetail(id) }
        composeTestRule.waitForIdle()
    }
}
