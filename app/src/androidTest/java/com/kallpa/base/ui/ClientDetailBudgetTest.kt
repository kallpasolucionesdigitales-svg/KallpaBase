package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.kallpa.base.domain.Client
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.FakeBudgetRepository
import com.kallpa.base.testing.FakeBudgetSharer
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ClientDetailBudgetTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun creaPresupuestoDesdeFicha() {
        val clientRepository = FakeClientRepository()
        val client = Client(
            id = "cli-1",
            nombre = "Ana",
            email = "ana@example.com",
            telefono = "123456789",
            direccion = "Calle 1",
        )
        runBlocking { clientRepository.save(client) }

        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(
                    repository = clientRepository,
                    catalogRepository = FakeCatalogRepository(),
                    budgetRepository = FakeBudgetRepository(),
                    budgetSharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Ver ficha").performClick()
        composeTestRule.onNodeWithContentDescription("Nuevo presupuesto").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Cliente: Ana").assertIsDisplayed()
        assertEquals(client, runBlocking { clientRepository.get("cli-1") })
    }
}
