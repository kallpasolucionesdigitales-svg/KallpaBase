package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.kallpa.base.data.BudgetRepository
import com.kallpa.base.domain.Budget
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
import com.kallpa.base.ui.budgets.BudgetState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BudgetDuplicateFailureTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val clientRepository = FakeClientRepository()
    private val catalogRepository = FakeCatalogRepository()
    private val delegate = FakeBudgetRepository()
    private val failingRepository = FailingBudgetRepository(delegate)
    private lateinit var state: BudgetState

    @Test
    fun falloNoNavegaNiMutaFormulario() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            catalogRepository.save(editCatalogItem())
            delegate.save(editBudget())
        }
        var navegado = false
        composeTestRule.setContent {
            MaterialTheme {
                state = rememberTestBudgetState(
                    budgetRepository = failingRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(9_000L),
                )
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) { !state.uiState.isLoading }

        composeTestRule.runOnIdle {
            state.duplicate("budget-1") { navegado = true }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            state.uiState.message != null && !state.uiState.isSaving
        }

        composeTestRule.runOnIdle {
            assertFalse(navegado)
            assertNull(state.uiState.editingBudgetId)
            assertTrue(state.uiState.draft.lines.isEmpty())
            assertEquals(1, state.uiState.budgets.size)
            assertEquals(1, delegate.listBlocking().size)
            assertEquals(
                "No se pudo duplicar el presupuesto",
                state.uiState.message,
            )
        }
    }

    private fun FakeBudgetRepository.listBlocking(): List<Budget> = runBlocking { list() }

    private class FailingBudgetRepository(private val delegate: BudgetRepository) :
        BudgetRepository {
        override suspend fun list(): List<Budget> = delegate.list()

        override suspend fun get(id: String): Budget? = delegate.get(id)

        override suspend fun save(budget: Budget) = throw IllegalStateException("fallo forzado")

        override suspend fun updateState(
            id: String,
            state: DomainBudgetState,
            fechaEnvioMillis: Long?,
            fechaVencimientoMillis: Long?,
        ) = delegate.updateState(id, state, fechaEnvioMillis, fechaVencimientoMillis)
    }
}
