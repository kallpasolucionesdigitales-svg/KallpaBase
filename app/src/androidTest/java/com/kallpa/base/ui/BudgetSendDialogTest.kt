package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class BudgetSendDialogTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val budgetRepository = FakeBudgetRepository()
    private val clientRepository = FakeClientRepository()

    @Test
    fun sinAppNoMarcaEnviado() {
        setDetail(FakeBudgetSharer(available = false))

        composeTestRule.onNodeWithContentDescription("Email").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(
            "No hay aplicación disponible para compartir",
        ).assertIsDisplayed()
        composeTestRule.onNodeWithText("¿Marcar como enviado?").assertDoesNotExist()
        assertEquals(BudgetState.BORRADOR, runBlocking { budgetRepository.get("budget-1") }?.estado)
    }

    @Test
    fun conApp_confirmaYMarcaEnviado() {
        setDetail(FakeBudgetSharer(available = true))

        composeTestRule.onNodeWithContentDescription("WhatsApp").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("¿Marcar como enviado?").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Confirmar envío").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Estado: Enviado").fetchSemanticsNodes().isNotEmpty()
        }

        val saved = runBlocking { budgetRepository.get("budget-1") }
        assertNotNull(saved?.fechaEnvioMillis)
        assertNotNull(saved?.fechaVencimientoMillis)
    }

    private fun setDetail(sharer: FakeBudgetSharer) {
        runBlocking {
            clientRepository.save(
                Client(
                    id = "cli-1",
                    nombre = "Ana",
                    email = "ana@example.com",
                    telefono = "123456789",
                ),
            )
            budgetRepository.save(
                Budget(id = "budget-1", clienteId = "cli-1", fechaEmisionMillis = 1_000L),
            )
        }
        composeTestRule.setContent {
            MaterialTheme {
                val state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = FakeCatalogRepository(),
                    sharer = sharer,
                    clock = FakeBudgetClock(),
                )
                LaunchedEffect(Unit) { state.openDetail("budget-1") }
                BudgetDetailScreen(state = state, onBackClick = {})
            }
        }
        composeTestRule.waitForIdle()
    }
}
