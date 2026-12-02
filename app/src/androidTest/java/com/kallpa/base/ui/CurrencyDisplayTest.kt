package com.kallpa.base.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.Client
import com.kallpa.base.domain.MoneyFormatter
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.FakeBudgetRepository
import com.kallpa.base.testing.FakeBudgetSharer
import com.kallpa.base.testing.FakeCatalogRepository
import com.kallpa.base.testing.FakeClientRepository
import com.kallpa.base.testing.rememberTestBudgetState
import com.kallpa.base.ui.budgets.BudgetDetailScreen
import com.kallpa.base.ui.budgets.BudgetFormScreen
import com.kallpa.base.ui.catalog.CatalogScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CurrencyDisplayTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val clientRepository = FakeClientRepository()
    private val catalogRepository = FakeCatalogRepository()

    @Test
    fun cambiaSimboloEnPantallas() {
        runBlocking {
            clientRepository.save(Client(id = "cli-1", nombre = "Ana"))
            catalogRepository.save(gorra())
        }
        val budgetRepository = FakeBudgetRepository()
        runBlocking { budgetRepository.save(budget("budget-1", "P-0003")) }

        composeTestRule.setContent {
            MaterialTheme {
                val state = rememberTestBudgetState(
                    budgetRepository = budgetRepository,
                    clientRepository = clientRepository,
                    catalogRepository = catalogRepository,
                    sharer = FakeBudgetSharer(),
                    clock = FakeBudgetClock(),
                    moneyFormatter = MoneyFormatter("S/"),
                )
                LaunchedEffect(Unit) { state.openDetail("budget-1") }
                BudgetDetailScreen(state = state, onBackClick = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Número: P-0003").assertIsDisplayed()
        composeTestRule
            .onNodeWithText("Monto final: S/6500.00")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun monedaEnCatalogoConOtroSimbolo() {
        runBlocking { catalogRepository.save(gorra()) }

        composeTestRule.setContent {
            MaterialTheme {
                CatalogScreen(repository = catalogRepository, moneyFormatter = MoneyFormatter("S/"))
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("S/6500.00").assertIsDisplayed()
    }

    @Test
    fun formularioNuevoUsaConfiguracionYMoneda() {
        runBlocking { catalogRepository.save(gorra()) }
        val settings = BusinessSettings(impuestoBps = 2100, vigenciaDias = 15)

        composeTestRule.setContent {
            MaterialTheme {
                NewBudgetForm(settings = settings, moneyFormatter = MoneyFormatter("S/"))
            }
        }
        composeTestRule.waitForIdle()

        assertEquals("21", editableText("Impuesto"))
        assertEquals("15", editableText("Vigencia"))

        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Costo: S/5000.00").assertIsDisplayed()
        composeTestRule
            .onNodeWithText("Impuesto: S/1365.00")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText("Monto final: S/7865.00")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun monedaPorDefectoMantieneDolar() {
        runBlocking { catalogRepository.save(gorra()) }

        composeTestRule.setContent {
            MaterialTheme {
                CatalogScreen(repository = catalogRepository)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("\$6500.00").assertIsDisplayed()
    }

    @Composable
    private fun NewBudgetForm(settings: BusinessSettings, moneyFormatter: MoneyFormatter) {
        val state = rememberTestBudgetState(
            budgetRepository = FakeBudgetRepository(),
            clientRepository = clientRepository,
            catalogRepository = catalogRepository,
            sharer = FakeBudgetSharer(),
            clock = FakeBudgetClock(),
            settings = settings,
            moneyFormatter = moneyFormatter,
        )
        LaunchedEffect(Unit) { state.newForm() }
        BudgetFormScreen(state = state, onSaved = {}, onCancel = {})
    }

    private fun editableText(contentDescription: String): String = composeTestRule
        .onNodeWithContentDescription(contentDescription)
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text

    private fun gorra() = CatalogItem(
        id = "item-1",
        descripcion = "Gorra",
        precioBaseCents = 650_000L,
        costoMaterialCents = 220_000L,
        costoInsumosCents = 130_000L,
        horasCents = 50L,
        tarifaHoraCents = 250_000L,
        gastosFijosPorHoraCents = 50_000L,
        margenGananciaBps = 3_000,
    )

    private fun budget(id: String, numero: String) = Budget(
        id = id,
        clienteId = "cli-1",
        numero = numero,
        fechaEmisionMillis = 1_000L,
        lines = listOf(
            BudgetLine(
                id = "line-$id",
                catalogItemId = "item-1",
                descripcion = "Gorra",
                cantidad = 1,
                costoMaterialCents = 0L,
                costoInsumosCents = 0L,
                horasCents = 0L,
                tarifaHoraCents = 0L,
                gastosFijosPorHoraCents = 0L,
                margenGananciaBps = 0,
                precioUnitarioManualCents = 650_000L,
            ),
        ),
    )
}
