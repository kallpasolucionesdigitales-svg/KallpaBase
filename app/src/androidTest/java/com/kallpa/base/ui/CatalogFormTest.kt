package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CatalogFormTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun altaValida_actualizaLista() {
        val repository = FakeCatalogRepository()
        composeTestRule.setContent {
            MaterialTheme {
                CatalogScreen(repository = repository)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Nuevo ítem").performClick()
        composeTestRule.onNodeWithContentDescription("Descripción").performTextInput("  Fletes  ")
        composeTestRule.onNodeWithContentDescription("Precio base").performTextInput("12.50")
        composeTestRule.onNodeWithText("Guardar").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Fletes").assertIsDisplayed()
        composeTestRule.onNodeWithText("\$12.50").assertIsDisplayed()
        val saved = runBlocking { repository.list().single() }
        assertEquals("Fletes", saved.descripcion)
        assertEquals(1250L, saved.precioBaseCents)
        assertTrue(saved.id.isNotBlank())
    }

    @Test
    fun camposInvalidos_muestraErrores() {
        val repository = FakeCatalogRepository()
        composeTestRule.setContent {
            MaterialTheme {
                CatalogScreen(repository = repository)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Nuevo ítem").performClick()
        composeTestRule.onNodeWithContentDescription("Descripción").performTextInput("   ")
        composeTestRule.onNodeWithContentDescription("Precio base").performTextInput("12.345")
        composeTestRule.onNodeWithText("Guardar").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("La descripción es obligatoria").assertIsDisplayed()
        composeTestRule.onNodeWithText("El precio base no es válido").assertIsDisplayed()
        assertTrue(runBlocking { repository.list().isEmpty() })

        composeTestRule.onNodeWithText("Cancelar").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Sin ítems").assertIsDisplayed()
    }

    @Test
    fun edicion_actualizaLista() {
        val repository = FakeCatalogRepository()
        runBlocking {
            repository.save(
                CatalogItem(id = "item-1", descripcion = "Fletes", precioBaseCents = 1250L),
            )
        }
        composeTestRule.setContent {
            MaterialTheme {
                CatalogScreen(repository = repository)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Editar").performClick()
        composeTestRule.onNodeWithContentDescription("Descripción").performTextClearance()
        composeTestRule
            .onNodeWithContentDescription("Descripción")
            .performTextInput("Fletes urgentes")
        composeTestRule.onNodeWithContentDescription("Precio base").performTextClearance()
        composeTestRule.onNodeWithContentDescription("Precio base").performTextInput("15")
        composeTestRule.onNodeWithText("Guardar").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Fletes urgentes").assertIsDisplayed()
        composeTestRule.onNodeWithText("\$15.00").assertIsDisplayed()
        val saved = runBlocking { repository.list().single() }
        assertEquals("item-1", saved.id)
        assertEquals(1500L, saved.precioBaseCents)
    }
}
