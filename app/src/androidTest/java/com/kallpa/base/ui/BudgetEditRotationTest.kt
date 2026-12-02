package com.kallpa.base.ui

import android.content.pm.ActivityInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.MainActivity
import com.kallpa.base.data.RoomBudgetRepository
import com.kallpa.base.data.RoomCatalogRepository
import com.kallpa.base.data.RoomClientRepository
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.Client
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.editBudget
import com.kallpa.base.testing.editCatalogItem
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test

class BudgetEditRotationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun estadoSobreviveRotacion() {
        abrirFormulario()
        val quantity = composeTestRule.onNodeWithContentDescription("Cantidad de Gorra")
        quantity.performTextClearance()
        quantity.performTextInput("3")
        composeTestRule
            .onNodeWithContentDescription("Seleccionar cliente")
            .performClick()
        composeTestRule.waitForIdle()

        rotar()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithContentDescription("Seleccionar cliente: Ana")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithContentDescription("Seleccionar cliente: Ana").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cerrar").performClick()
        assertEquals("3", editableText("Cantidad de Gorra"))
        composeTestRule.onNodeWithText("Editar presupuesto").assertIsDisplayed()
    }

    @Test
    fun dialogoDuplicadoSobreviveRotacion() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Presupuestos, disponible").performClick()
        composeTestRule.onNodeWithContentDescription("Abrir presupuestos").performClick()
        composeTestRule.onNodeWithContentDescription("Abrir presupuesto").performClick()
        composeTestRule
            .onNodeWithContentDescription("Duplicar presupuesto")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithText("¿Duplicar como borrador?").assertIsDisplayed()

        rotar()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithContentDescription("Confirmar duplicado")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithText("¿Duplicar como borrador?").assertIsDisplayed()
    }

    private fun abrirFormulario() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Presupuestos, disponible").performClick()
        composeTestRule.onNodeWithContentDescription("Abrir presupuestos").performClick()
        composeTestRule.onNodeWithContentDescription("Abrir presupuesto").performClick()
        composeTestRule
            .onNodeWithContentDescription("Editar presupuesto")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
    }

    private fun rotar() {
        composeTestRule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        composeTestRule.waitForIdle()
    }

    private fun editableText(contentDescription: String): String = composeTestRule
        .onNodeWithContentDescription(contentDescription)
        .fetchSemanticsNode()
        .config[SemanticsProperties.EditableText]
        .text

    companion object {
        private val context = InstrumentationRegistry.getInstrumentation().targetContext

        @JvmStatic
        @BeforeClass
        fun seedDatabase() = runBlocking {
            context.deleteDatabase(KallpaDatabase.DATABASE_NAME)
            val database = Room.databaseBuilder(
                context,
                KallpaDatabase::class.java,
                KallpaDatabase.DATABASE_NAME,
            ).build()
            RoomClientRepository(database.clientDao()).save(Client(id = "cli-1", nombre = "Ana"))
            RoomCatalogRepository(database.catalogDao()).save(editCatalogItem())
            RoomBudgetRepository(database.budgetDao(), FakeBudgetClock()).save(editBudget())
            database.close()
        }

        @JvmStatic
        @AfterClass
        fun cleanDatabase() {
            context.deleteDatabase(KallpaDatabase.DATABASE_NAME)
        }
    }
}
