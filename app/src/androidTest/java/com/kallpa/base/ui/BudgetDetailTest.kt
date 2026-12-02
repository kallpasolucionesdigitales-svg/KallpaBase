package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetState
import com.kallpa.base.domain.Client
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.FakeBudgetRepository
import com.kallpa.base.testing.FakeBudgetSharer
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import com.kallpa.base.testing.rememberTestBudgetState
import com.kallpa.base.ui.budgets.BudgetDetailScreen
import com.kallpa.base.ui.budgets.BudgetState as UiBudgetState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class BudgetDetailTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()
    private val detailId = MutableStateFlow("budget-ENVIADO")
    private lateinit var detailState: UiBudgetState

    @Test
    fun accionesPorEstado() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            BudgetState.entries.forEach { state ->
                budgetRepository.save(
                    Budget(
                        id = "budget-${state.name}",
                        clienteId = "cli-1",
                        estado = state,
                        fechaEmisionMillis = 1_000L,
                    ),
                )
            }
        }
        composeTestRule.setContent {
            MaterialTheme {
                val uiState = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = FakeCatalogRepository(),
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                )
                val selectedId by detailId.collectAsState()
                LaunchedEffect(selectedId) { uiState.openDetail(selectedId) }
                BudgetDetailScreen(state = uiState, onBackClick = {})
            }
        }
        composeTestRule.waitForIdle()

        setDetail(BudgetState.ENVIADO)
        onNode("Aprobar").assertIsDisplayed()
        onNode("Rechazar").assertIsDisplayed()
        onNode("Entregar").assertDoesNotExist()
        onNode("Email").assertIsDisplayed()
        onNode("WhatsApp").assertIsDisplayed()
        onNode("PDF").assertIsDisplayed()
        onNode("Imagen").assertIsDisplayed()

        setDetail(BudgetState.APROBADO)
        onNode("Entregar").assertIsDisplayed()
        onNode("Aprobar").assertDoesNotExist()

        setDetail(BudgetState.ENTREGADO)
        onNode("Finalizar").assertIsDisplayed()
        onNode("Entregar").assertDoesNotExist()

        setDetail(BudgetState.BORRADOR)
        onNode("Aprobar").assertDoesNotExist()
        onNode("Finalizar").assertDoesNotExist()

        setDetail(BudgetState.RECHAZADO)
        onNode("Aprobar").assertDoesNotExist()
        onNode("Entregar").assertDoesNotExist()
    }

    @Test
    fun accionesDeEdicionYDuplicacionVisibles() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            listOf(BudgetState.BORRADOR, BudgetState.ENVIADO).forEach { state ->
                budgetRepository.save(
                    Budget(
                        id = "budget-${state.name}",
                        clienteId = "cli-1",
                        estado = state,
                        fechaEmisionMillis = 1_000L,
                    ),
                )
            }
        }
        composeTestRule.setContent {
            MaterialTheme {
                val uiState = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = FakeCatalogRepository(),
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                )
                detailState = uiState
                BudgetDetailScreen(
                    state = uiState,
                    onEditClick = {},
                    onDuplicateClick = {},
                    onBackClick = {},
                )
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            detailState.uiState.budgets.isNotEmpty()
        }
        openDetail(BudgetState.BORRADOR)

        onNode("Editar presupuesto").performScrollTo().assertIsDisplayed()
        onNode("Duplicar presupuesto").performScrollTo().assertIsDisplayed()

        openDetail(BudgetState.ENVIADO)
        onNode("Editar presupuesto").assertDoesNotExist()
        onNode("Duplicar presupuesto").performScrollTo().assertIsDisplayed()
    }

    private fun setDetail(state: BudgetState) {
        composeTestRule.runOnIdle { detailId.value = "budget-${state.name}" }
        composeTestRule.waitForIdle()
    }

    private fun openDetail(state: BudgetState) {
        composeTestRule.runOnIdle { detailState.openDetail("budget-${state.name}") }
        composeTestRule.waitForIdle()
    }

    private fun onNode(description: String) =
        composeTestRule.onNodeWithContentDescription(description)
}
