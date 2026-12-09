package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainMenuTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun arranque_muestraShellConClientes() {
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

        composeTestRule.onNodeWithContentDescription("Kallpa").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Comenzar").assertIsEnabled().performClick()
        composeTestRule.waitForIdle()

        MainDestination.entries.forEach { destination ->
            composeTestRule
                .onNodeWithContentDescription(destination.contentDescription)
                .assertIsDisplayed()
        }
        composeTestRule
            .onNodeWithContentDescription(MainDestination.CLIENTS.contentDescription)
            .assertIsSelected()
        composeTestRule.onNodeWithText("Sin clientes").assertIsDisplayed()
    }

    @Test
    fun menuInicial_cuatroDestinosSinOperaciones() {
        setShell()

        assertEquals(
            listOf("Clientes", "Catálogo", "Presupuestos", "Configuración"),
            MainDestination.entries.map { it.title },
        )
        MainDestination.entries.forEach { destination ->
            composeTestRule
                .onNodeWithContentDescription(destination.contentDescription)
                .assertIsDisplayed()
                .assertIsEnabled()
        }
        composeTestRule
            .onNodeWithContentDescription(MainDestination.CLIENTS.contentDescription)
            .assertIsSelected()
        composeTestRule.onAllNodesWithText("Operaciones").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Fase 2").assertCountEquals(0)
    }

    @Test
    fun catalogoAbreDirecto() {
        setShell()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.CATALOG.contentDescription)
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.CATALOG.contentDescription)
            .assertIsSelected()
        composeTestRule.onNodeWithContentDescription("Título, Catálogo").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Buscar ítem").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Nuevo ítem").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Volver al hub").assertCountEquals(0)
    }

    @Test
    fun presupuestosAbreListado() {
        setShell()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.BUDGETS.contentDescription)
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.BUDGETS.contentDescription)
            .assertIsSelected()
        composeTestRule.onNodeWithText("Presupuestos guardados").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Nuevo presupuesto")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule.onAllNodesWithText("Volver al hub").assertCountEquals(0)
        composeTestRule.onNodeWithContentDescription("Abrir presupuestos").assertDoesNotExist()
    }

    @Test
    fun recorridoDestinosYTitulos() {
        setShell()

        navigateAndAssert(MainDestination.CATALOG, "Catálogo")
        navigateAndAssert(MainDestination.BUDGETS, "Presupuestos")
        navigateAndAssert(MainDestination.SETTINGS, "Configuración")
        navigateAndAssert(MainDestination.CLIENTS, "Clientes")
    }

    @Test
    fun barraSuperior_porDestino() {
        setShell()

        composeTestRule
            .onNodeWithContentDescription("Buscar clientes")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription("Sincronizar, no disponible")
            .assertIsDisplayed()
            .assertIsNotEnabled()

        listOf(MainDestination.CATALOG, MainDestination.BUDGETS, MainDestination.SETTINGS)
            .forEach { destination ->
                composeTestRule
                    .onNodeWithContentDescription(destination.contentDescription)
                    .performClick()
                composeTestRule
                    .onNodeWithContentDescription("Buscar, no disponible")
                    .assertIsDisplayed()
                    .assertIsNotEnabled()
            }

        composeTestRule
            .onNodeWithContentDescription(MainDestination.CLIENTS.contentDescription)
            .performClick()
        composeTestRule
            .onNodeWithContentDescription("Buscar clientes")
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun semanticaAccesible() {
        setShell()

        MainDestination.entries.forEach { destination ->
            composeTestRule
                .onNodeWithContentDescription(destination.contentDescription)
                .assertIsDisplayed()
        }
        composeTestRule
            .onNodeWithContentDescription(MainDestination.CLIENTS.contentDescription)
            .assertIsSelected()
        composeTestRule
            .onNodeWithContentDescription("Sincronizar, no disponible")
            .assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription("Más opciones").performClick()
        listOf("Reportes", "Exportar", "Acerca de").forEach { label ->
            composeTestRule
                .onNodeWithContentDescription("$label, no disponible")
                .assertIsDisplayed()
                .assertIsNotEnabled()
        }
    }

    private fun setShell() {
        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(
                    repository = FakeClientRepository(),
                    catalogRepository = FakeCatalogRepository(),
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun navigateAndAssert(destination: MainDestination, title: String) {
        composeTestRule
            .onNodeWithContentDescription(destination.contentDescription)
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithContentDescription(destination.contentDescription)
            .assertIsSelected()
        composeTestRule.onNodeWithContentDescription("Título, $title").assertIsDisplayed()
    }
}
