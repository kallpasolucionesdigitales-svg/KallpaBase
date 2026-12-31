package com.kallpa.base.ui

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
import com.kallpa.base.data.RoomCatalogRepository
import com.kallpa.base.data.RoomClientRepository
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.Client
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test

class BudgetFormRotationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun estadoSobreviveRotacion() {
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Comenzar").performClick()
        composeTestRule.onNodeWithContentDescription("Presupuestos, disponible").performClick()
        composeTestRule.onNodeWithContentDescription("Nuevo presupuesto").performClick()
        composeTestRule.onNodeWithContentDescription("Seleccionar cliente").performClick()
        composeTestRule.onNodeWithContentDescription("Seleccionar cliente: Ana").performClick()
        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        setField("Cantidad de Gorra", "3")
        setField("Ganancia de Gorra", "25")
        setField("Descuento de Gorra", "5")
        setField("Horas de Gorra", "0.75")
        setField("Tarifa por hora de Gorra", "3000.00")
        setField("Insumo papelería de Gorra", "3500.00")
        composeTestRule.waitForIdle()

        composeTestRule.rotarALandscape()
        composeTestRule
            .onNodeWithContentDescription("Seleccionar cliente")
            .performScrollTo()
            .performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithContentDescription("Seleccionar cliente: Ana")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithContentDescription("Seleccionar cliente: Ana").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cerrar").performClick()
        assertEquals("3", editableText("Cantidad de Gorra"))
        assertEquals("25", editableText("Ganancia de Gorra"))
        assertEquals("5", editableText("Descuento de Gorra"))
        assertEquals("0.75", editableText("Horas de Gorra"))
        assertEquals("3000.00", editableText("Tarifa por hora de Gorra"))
        assertEquals("3500.00", editableText("Insumo papelería de Gorra"))
        composeTestRule.onNodeWithText("Cliente: Ana").assertIsDisplayed()

        setField("Cantidad de Gorra", "10")
        assertEquals("10", editableText("Descuento de Gorra"))
    }

    private fun setField(description: String, value: String) {
        val field = composeTestRule.onNodeWithContentDescription(description)
        field.performScrollTo()
        field.performTextClearance()
        field.performTextInput(value)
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
            RoomCatalogRepository(database.catalogDao()).save(
                CatalogItem(
                    id = "item-1",
                    descripcion = "Gorra",
                    precioBaseCents = 150_000L,
                ),
            )
            database.close()
        }

        @JvmStatic
        @AfterClass
        fun cleanDatabase() {
            context.deleteDatabase(KallpaDatabase.DATABASE_NAME)
        }
    }
}
