package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.ui.catalog.CatalogScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CatalogSearchTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun busquedaYLimpiar() {
        val repository = FakeCatalogRepository()
        runBlocking {
            repository.save(
                CatalogItem(id = "1", descripcion = "Anclajes", precioBaseCents = 1000L),
            )
            repository.save(CatalogItem(id = "2", descripcion = "Cables", precioBaseCents = 2200L))
            repository.save(CatalogItem(id = "3", descripcion = "Fletes", precioBaseCents = 1250L))
        }
        composeTestRule.setContent {
            MaterialTheme {
                CatalogScreen(repository = repository)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Buscar ítem").performTextInput("  flet  ")

        composeTestRule.onNodeWithText("Fletes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Anclajes").assertDoesNotExist()
        composeTestRule.onNodeWithText("Cables").assertDoesNotExist()
        composeTestRule.onNodeWithText("Sin resultados").assertDoesNotExist()

        composeTestRule.onNodeWithContentDescription("Buscar ítem").performTextClearance()
        composeTestRule.onNodeWithContentDescription("Buscar ítem").performTextInput("zzz")

        composeTestRule.onNodeWithText("Sin resultados").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sin ítems").assertDoesNotExist()

        composeTestRule.onNodeWithText("Limpiar").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Anclajes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cables").assertIsDisplayed()
        composeTestRule.onNodeWithText("Fletes").assertIsDisplayed()
        val query = composeTestRule.onNodeWithContentDescription("Buscar ítem")
            .fetchSemanticsNode().config[SemanticsProperties.EditableText].text
        assertEquals("", query)
    }
}
