package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.kallpa.base.ui.budgets.BudgetsHubScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BudgetsHubTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun hub_muestraCatalogoYPresupuestosHabilitados() {
        composeTestRule.setContent {
            MaterialTheme {
                BudgetsHubScreen(onCatalogClick = {}, onBudgetsClick = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription("Catálogo, disponible")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription("Abrir presupuestos")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule.onNodeWithText("Próximamente").assertDoesNotExist()
    }

    @Test
    fun entradaPresupuestos_disparaNavegacion() {
        var clicked = false
        composeTestRule.setContent {
            MaterialTheme {
                BudgetsHubScreen(onCatalogClick = {}, onBudgetsClick = { clicked = true })
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription("Abrir presupuestos")
            .performClick()

        assertTrue(clicked)
    }

    @Test
    fun entradaCatalogo_disparaNavegacion() {
        var clicked = false
        composeTestRule.setContent {
            MaterialTheme {
                BudgetsHubScreen(onCatalogClick = { clicked = true }, onBudgetsClick = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription("Catálogo, disponible")
            .performClick()

        assertTrue(clicked)
    }
}
