package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import org.junit.Rule
import org.junit.Test

class MainMenuTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun menuInicial_muestraCuatroDestinos() {
        val repository = FakeClientRepository()

        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(repository = repository, catalogRepository = FakeCatalogRepository())
            }
        }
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
    fun destinoDeshabilitado_noNavega() {
        val repository = FakeClientRepository()

        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(repository = repository, catalogRepository = FakeCatalogRepository())
            }
        }
        composeTestRule.waitForIdle()

        MainDestination.entries.filter {
            it != MainDestination.BUDGETS && !it.enabled
        }.forEach { destination ->
            composeTestRule
                .onNodeWithContentDescription(destination.contentDescription)
                .performTouchInput { click() }
            composeTestRule
                .onNodeWithContentDescription(MainDestination.CLIENTS.contentDescription)
                .assertIsSelected()
            composeTestRule.onNodeWithText("Sin clientes").assertIsDisplayed()
        }
    }

    @Test
    fun destinosFuturos_visiblesYDeshabilitados() {
        val repository = FakeClientRepository()

        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(repository = repository, catalogRepository = FakeCatalogRepository())
            }
        }
        composeTestRule.waitForIdle()

        MainDestination.entries.filter {
            it != MainDestination.BUDGETS && !it.enabled
        }.forEach { destination ->
            composeTestRule
                .onNodeWithContentDescription(destination.contentDescription)
                .assertIsDisplayed()
                .assertIsNotEnabled()
        }
        composeTestRule.onAllNodesWithText("Próximamente").assertCountEquals(0)
        composeTestRule.onNodeWithText("Fase 2").assertIsDisplayed()
    }

    @Test
    fun destinoPresupuestos_habilitadoConHub() {
        val repository = FakeClientRepository()

        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(repository = repository, catalogRepository = FakeCatalogRepository())
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.BUDGETS.contentDescription)
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        composeTestRule
            .onNodeWithContentDescription("Catálogo, disponible")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription("Abrir presupuestos")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription("Abrir presupuestos")
            .performClick()
        composeTestRule
            .onNodeWithText("Presupuestos guardados")
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription(MainDestination.BUDGETS.contentDescription)
            .assertIsSelected()
        composeTestRule
            .onNodeWithContentDescription(MainDestination.OPERATIONS.contentDescription)
            .assertIsNotEnabled()
        composeTestRule
            .onNodeWithContentDescription(MainDestination.SETTINGS.contentDescription)
            .assertIsEnabled()
    }

    @Test
    fun destinoPresupuestos_conCreacionHabilitada() {
        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(
                    repository = FakeClientRepository(),
                    catalogRepository = FakeCatalogRepository(),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.BUDGETS.contentDescription)
            .performClick()
        composeTestRule
            .onNodeWithContentDescription("Abrir presupuestos")
            .performClick()
        composeTestRule
            .onNodeWithContentDescription("Nuevo presupuesto")
            .performClick()

        composeTestRule.onNodeWithText("Catálogo activo").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Próximamente").assertCountEquals(0)
    }

    @Test
    fun destinoConfiguracion_abreFormulario() {
        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(
                    repository = FakeClientRepository(),
                    catalogRepository = FakeCatalogRepository(),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.SETTINGS.contentDescription)
            .assertIsEnabled()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(MainDestination.SETTINGS.contentDescription)
            .assertIsSelected()
        composeTestRule.onNodeWithContentDescription("Título, Configuración").assertIsDisplayed()
        composeTestRule.onNodeWithText("Datos del negocio").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Nombre o razón social")
            .assertIsDisplayed()
    }

    @Test
    fun barraSuperior_estadoInicial() {
        val repository = FakeClientRepository()

        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(repository = repository, catalogRepository = FakeCatalogRepository())
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Título, Clientes").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Buscar clientes")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription("Sincronizar, no disponible")
            .assertIsDisplayed()
            .assertIsNotEnabled()

        composeTestRule.onNodeWithContentDescription("Más opciones").performClick()
        listOf("Reportes", "Exportar", "Acerca de").forEach { label ->
            composeTestRule
                .onNodeWithContentDescription("$label, no disponible")
                .assertIsDisplayed()
                .assertIsNotEnabled()
        }
    }

    @Test
    fun barraSuperior_porDestino() {
        val repository = FakeClientRepository()

        composeTestRule.setContent {
            MaterialTheme {
                MainScreen(repository = repository, catalogRepository = FakeCatalogRepository())
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription("Buscar clientes")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeTestRule
            .onNodeWithContentDescription(MainDestination.BUDGETS.contentDescription)
            .performClick()
        composeTestRule
            .onNodeWithContentDescription("Buscar, no disponible")
            .assertIsDisplayed()
            .assertIsNotEnabled()
        composeTestRule
            .onNodeWithContentDescription(MainDestination.CLIENTS.contentDescription)
            .performClick()
        composeTestRule
            .onNodeWithContentDescription("Buscar clientes")
            .assertIsDisplayed()
            .assertIsEnabled()
    }
}
