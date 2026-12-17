package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun muestraLogoYComenzar() {
        composeTestRule.setContent {
            MaterialTheme {
                HomeScreen(onStart = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Kallpa").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Comenzar")
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun comenzarEntraAlShell() {
        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(
                    repository = FakeClientRepository(),
                    catalogRepository = FakeCatalogRepository(),
                    startOnHome = true,
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Comenzar").performClick()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.CLIENTS.contentDescription)
            .assertIsDisplayed()
    }
}
