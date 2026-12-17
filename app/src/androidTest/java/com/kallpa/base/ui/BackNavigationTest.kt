package com.kallpa.base.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test

class BackNavigationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun anidadoVuelveAListaYPrimerNivelSale() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Comenzar").performClick()
        composeTestRule.onNodeWithContentDescription("Presupuestos, disponible").performClick()
        composeTestRule.onNodeWithContentDescription("Abrir presupuesto").performClick()
        composeTestRule.onNodeWithText("Detalle del presupuesto").assertIsDisplayed()

        dispatchBack()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Presupuestos guardados").assertIsDisplayed()

        // En el listado (primer nivel) ya no debe quedar ningún callback de atrás propio.
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            var enabled = true
            composeTestRule.activityRule.scenario.onActivity { activity ->
                enabled = activity.onBackPressedDispatcher.hasEnabledCallbacks()
            }
            !enabled
        }

        // Desde Android 12 el atrás en la pantalla raíz delega al sistema de forma
        // asíncrona (puede finalizar la actividad o mover la tarea a segundo plano).
        // El resultado observable en ambos casos es que la app deja el primer plano.
        val leftForeground = CountDownLatch(1)
        composeTestRule.activityRule.scenario.onActivity { activity ->
            activity.lifecycle.addObserver(
                object : DefaultLifecycleObserver {
                    override fun onStop(owner: LifecycleOwner) {
                        leftForeground.countDown()
                    }
                },
            )
            activity.onBackPressedDispatcher.onBackPressed()
        }
        assertTrue(
            "El atrás en primer nivel debe sacar la app del primer plano",
            leftForeground.await(10, TimeUnit.SECONDS),
        )
    }

    private fun dispatchBack() {
        composeTestRule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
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
