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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BudgetSaveAsNewGuardTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val clientRepository = FakeClientRepository()
    private val catalogRepository = FakeCatalogRepository()
    private val delegate = FakeBudgetRepository()
    private val blockingRepository = BlockingBudgetRepository(delegate)
    private lateinit var state: BudgetState

    @Test
    fun dobleDisparoGuardaUnaSolaCopia() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            catalogRepository.save(editCatalogItem())
            delegate.save(editBudget())
        }
        composeTestRule.setContent {
            MaterialTheme {
                state = rememberTestBudgetState(
                    budgetRepository = blockingRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(9_000L),
                )
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) { !state.uiState.isLoading }
        composeTestRule.runOnIdle { state.edit("budget-1") }

        composeTestRule.runOnIdle { state.saveAsNew() }
        composeTestRule.runOnIdle { state.saveAsNew() }
        composeTestRule.runOnIdle {
            assertEquals(1, blockingRepository.saveCount)
            assertTrue(state.uiState.isSaving)
        }

        composeTestRule.runOnIdle { blockingRepository.release() }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            blockingRepository.saveCount == 1 && !state.uiState.isSaving
        }

        composeTestRule.runOnIdle {
            assertEquals(1, blockingRepository.saveCount)
            assertEquals(2, runBlocking { delegate.list() }.size)
            val copia = state.uiState.budgets.first { it.id != "budget-1" }
            assertEquals(9_000L, copia.fechaEmisionMillis)
        }
    }

    private class BlockingBudgetRepository(private val delegate: BudgetRepository) :
        BudgetRepository {
        private val gate = CompletableDeferred<Unit>()
        var saveCount = 0

        fun release() {
            gate.complete(Unit)
        }

        override suspend fun list(): List<Budget> = delegate.list()

        override suspend fun get(id: String): Budget? = delegate.get(id)

        override suspend fun save(budget: Budget) {
            saveCount++
            gate.await()
            delegate.save(budget)
        }

        override suspend fun updateState(
            id: String,
            state: DomainBudgetState,
            fechaEnvioMillis: Long?,
            fechaVencimientoMillis: Long?,
        ) = delegate.updateState(id, state, fechaEnvioMillis, fechaVencimientoMillis)
    }
}
