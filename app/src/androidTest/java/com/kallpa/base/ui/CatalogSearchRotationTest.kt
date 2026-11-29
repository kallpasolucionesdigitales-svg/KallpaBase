package com.kallpa.base.ui

import android.content.pm.ActivityInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.MainActivity
import com.kallpa.base.data.RoomCatalogRepository
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.CatalogItem
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test

class CatalogSearchRotationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun querySobreviveRotacion() {
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Presupuestos, disponible").performClick()
        composeTestRule.onNodeWithContentDescription("Catálogo, disponible").performClick()
        composeTestRule.onNodeWithContentDescription("Buscar ítem").performTextInput("flet")
        composeTestRule.onNodeWithText("Fletes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Anclajes").assertDoesNotExist()

        composeTestRule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Fletes").fetchSemanticsNodes().isNotEmpty()
        }

        val query = composeTestRule.onNodeWithContentDescription("Buscar ítem")
            .fetchSemanticsNode().config[SemanticsProperties.EditableText].text
        assertEquals("flet", query)
        composeTestRule.onNodeWithText("Fletes").assertExists()
        composeTestRule.onNodeWithText("Anclajes").assertDoesNotExist()
    }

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
            )
                .addMigrations(KallpaDatabase.MIGRATION_1_2)
                .build()
            val repository = RoomCatalogRepository(database.catalogDao())
            repository.save(
                CatalogItem(id = "1", descripcion = "Anclajes", precioBaseCents = 1000L),
            )
            repository.save(CatalogItem(id = "2", descripcion = "Cables", precioBaseCents = 2200L))
            repository.save(CatalogItem(id = "3", descripcion = "Fletes", precioBaseCents = 1250L))
            database.close()
        }

        @JvmStatic
        @AfterClass
        fun cleanDatabase() {
            context.deleteDatabase(KallpaDatabase.DATABASE_NAME)
        }
    }
}
