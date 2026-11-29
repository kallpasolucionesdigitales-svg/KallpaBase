package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.kallpa.base.ui.budgets.BudgetsHubScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BudgetsHubTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun hub_muestraCatalogoYPresupuestosPendiente() {
        composeTestRule.setContent {
            MaterialTheme {
                BudgetsHubScreen(onCatalogClick = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription("Catálogo, disponible")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription("Presupuestos, no disponible, Próximamente")
            .assertIsDisplayed()
            .assertIsNotEnabled()
        composeTestRule.onNodeWithText("Próximamente").assertIsDisplayed()
    }

    @Test
    fun entradaPresupuestos_noNavega() {
        composeTestRule.setContent {
            MaterialTheme {
                BudgetsHubScreen(onCatalogClick = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription("Presupuestos, no disponible, Próximamente")
            .performTouchInput { click() }
        composeTestRule
            .onNodeWithContentDescription("Catálogo, disponible")
            .assertIsDisplayed()
    }

    @Test
    fun entradaCatalogo_disparaNavegacion() {
        var clicked = false
        composeTestRule.setContent {
            MaterialTheme {
                BudgetsHubScreen(onCatalogClick = { clicked = true })
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription("Catálogo, disponible")
            .performClick()

        assertTrue(clicked)
    }
}
