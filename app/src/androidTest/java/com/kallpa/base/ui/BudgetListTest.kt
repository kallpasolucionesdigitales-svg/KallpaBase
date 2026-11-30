package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTextInput
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.domain.Client
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.FakeBudgetRepository
import com.kallpa.base.testing.FakeBudgetSharer
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import com.kallpa.base.testing.rememberTestBudgetState
import com.kallpa.base.ui.budgets.BudgetListScreen
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class BudgetListTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()

    @Test
    fun listadoFiltradoPorCliente() {
        runBlocking {
            clientRepository.save(Client(id = "ana", nombre = "Ana"))
            clientRepository.save(Client(id = "luis", nombre = "Luis"))
            budgetRepository.save(budget("b1", "ana", 650_000L))
            budgetRepository.save(budget("b2", "ana", 379_500L))
            budgetRepository.save(budget("b3", "luis", 100_000L))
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
                BudgetListScreen(state = state, onNewClick = {}, onOpenClick = {}, onBackClick = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onAllNodesWithContentDescription("Abrir presupuesto")
            .assertCountEquals(3)
        composeTestRule
            .onNodeWithContentDescription("Buscar presupuesto")
            .performTextInput("Ana")
        composeTestRule.waitForIdle()

        composeTestRule
            .onAllNodesWithContentDescription("Abrir presupuesto")
            .assertCountEquals(2)
        composeTestRule
            .onAllNodesWithContentDescription("Cliente del presupuesto: Ana")
            .assertCountEquals(2)
        composeTestRule
            .onNodeWithContentDescription("Cliente del presupuesto: Luis")
            .assertDoesNotExist()
    }

    private fun budget(id: String, clienteId: String, totalCents: Long) = Budget(
        id = id,
        clienteId = clienteId,
        fechaEmisionMillis = 1_000L,
        lines = listOf(
            BudgetLine(
                id = "line-$id",
                catalogItemId = "item-1",
                descripcion = "Línea",
                cantidad = 1,
                costoMaterialCents = 0L,
                costoInsumosCents = 0L,
                horasCents = 0L,
                tarifaHoraCents = 0L,
                gastosFijosPorHoraCents = 0L,
                margenGananciaBps = 0,
                precioUnitarioManualCents = totalCents,
            ),
        ),
    )
}
