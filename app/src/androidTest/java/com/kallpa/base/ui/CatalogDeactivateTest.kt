package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.ui.catalog.CatalogScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CatalogDeactivateTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun desactivarReactivar() {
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

        composeTestRule.onNodeWithText("Desactivar").performClick()
        composeTestRule
            .onNodeWithText("¿Confirmar la desactivación de este ítem?")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirmar").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Fletes").assertDoesNotExist()
        composeTestRule.onNodeWithText("Sin ítems").assertIsDisplayed()
        assertFalse(runBlocking { repository.get("item-1")!!.activo })

        composeTestRule.onNodeWithContentDescription("Mostrar inactivos").performClick()
        composeTestRule.onNodeWithText("Fletes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reactivar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reactivar").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Desactivar").assertIsDisplayed()
        assertTrue(runBlocking { repository.get("item-1")!!.activo })
    }

    @Test
    fun cancelar_noCambiaEstado() {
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

        composeTestRule.onNodeWithText("Desactivar").performClick()
        composeTestRule.onNodeWithText("Cancelar").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Fletes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Desactivar").assertIsDisplayed()
        assertTrue(runBlocking { repository.get("item-1")!!.activo })
    }
}
