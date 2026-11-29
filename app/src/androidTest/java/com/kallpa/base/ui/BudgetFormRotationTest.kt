package com.kallpa.base.ui

import android.content.pm.ActivityInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

        composeTestRule.onNodeWithContentDescription("Presupuestos, disponible").performClick()
        composeTestRule.onNodeWithContentDescription("Abrir presupuestos").performClick()
        composeTestRule.onNodeWithContentDescription("Nuevo presupuesto").performClick()
        composeTestRule.onNodeWithContentDescription("Seleccionar cliente").performClick()
        composeTestRule.onNodeWithContentDescription("Seleccionar cliente: Ana").performClick()
        composeTestRule.onNodeWithContentDescription("Agregar línea: Gorra").performClick()
        val quantity = composeTestRule.onNodeWithContentDescription("Cantidad de Gorra")
        quantity.performTextClearance()
        quantity.performTextInput("3")
        val hours = composeTestRule.onNodeWithContentDescription("Horas de Gorra")
        hours.performTextClearance()
        hours.performTextInput("0.75")
        composeTestRule
            .onNodeWithContentDescription("Precio unitario de Gorra")
            .performTextInput("3000.00")
        composeTestRule.onNodeWithContentDescription("Seleccionar cliente").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithContentDescription("Seleccionar cliente: Ana")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithContentDescription("Seleccionar cliente: Ana").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cerrar").performClick()
        assertEquals("3", editableText("Cantidad de Gorra"))
        assertEquals("0.75", editableText("Horas de Gorra"))
        assertEquals("3000.00", editableText("Precio unitario de Gorra"))
        composeTestRule.onNodeWithText("Cliente: Ana").assertIsDisplayed()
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
                    precioBaseCents = 650_000L,
                    costoMaterialCents = 220_000L,
                    costoInsumosCents = 130_000L,
                    horasCents = 50L,
                    tarifaHoraCents = 250_000L,
                    gastosFijosPorHoraCents = 50_000L,
                    margenGananciaBps = 3_000,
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
