package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.ui.catalog.CatalogScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CatalogListTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun listaVacia_muestraEstadoVacio() {
        composeTestRule.setContent {
            MaterialTheme {
                CatalogScreen(repository = FakeCatalogRepository())
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Catálogo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sin ítems").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nuevo ítem").assertIsDisplayed()
    }

    @Test
    fun listadoOrdenadoYFormateado() {
        val repository = FakeCatalogRepository()
        runBlocking {
            repository.save(CatalogItem(id = "1", descripcion = "Cables", precioBaseCents = 2200L))
            repository.save(CatalogItem(id = "2", descripcion = "Fletes", precioBaseCents = 1250L))
            repository.save(
                CatalogItem(id = "3", descripcion = "Anclajes", precioBaseCents = 1000L),
            )
        }

        composeTestRule.setContent {
            MaterialTheme {
                CatalogScreen(repository = repository)
            }
        }
        composeTestRule.waitForIdle()

        val topAnclajes = composeTestRule.onNodeWithText("Anclajes")
            .fetchSemanticsNode().boundsInRoot.top
        val topCables = composeTestRule.onNodeWithText("Cables")
            .fetchSemanticsNode().boundsInRoot.top
        val topFletes = composeTestRule.onNodeWithText("Fletes")
            .fetchSemanticsNode().boundsInRoot.top
        assertTrue(topAnclajes < topCables)
        assertTrue(topCables < topFletes)

        composeTestRule.onNodeWithText("\$10.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("\$22.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("\$12.50").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Editar").assertCountEquals(3)
        composeTestRule.onAllNodesWithText("Desactivar").assertCountEquals(3)
    }
}
