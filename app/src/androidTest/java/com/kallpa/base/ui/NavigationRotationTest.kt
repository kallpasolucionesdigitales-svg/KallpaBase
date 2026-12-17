package com.kallpa.base.ui

import android.content.pm.ActivityInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test

class NavigationRotationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun estadoSobreviveRotacion() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Comenzar").performClick()
        composeTestRule.onNodeWithContentDescription("Presupuestos, disponible").performClick()
        composeTestRule.onNodeWithContentDescription("Abrir presupuesto").performClick()
        composeTestRule.onNodeWithText("Detalle del presupuesto").assertIsDisplayed()

        composeTestRule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithText("Detalle del presupuesto")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule
            .onNodeWithContentDescription("Presupuestos, disponible")
            .assertIsSelected()
        composeTestRule.onNodeWithText("Detalle del presupuesto").assertIsDisplayed()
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
