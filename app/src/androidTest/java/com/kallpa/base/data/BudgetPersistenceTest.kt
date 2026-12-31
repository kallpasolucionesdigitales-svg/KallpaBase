package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.testing.FakeBudgetClock
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class BudgetPersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-persistence-test.db"
    private val clock = FakeBudgetClock()

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun presupuestoSobreviveReinicio() = runBlocking {
        val database = Room.databaseBuilder(
            context,
            KallpaDatabase::class.java,
            databaseName,
        ).build()
        val repository = RoomBudgetRepository(database.budgetDao(), clock)
        repository.save(budget())
        database.close()

        val reopened = Room.databaseBuilder(
            context,
            KallpaDatabase::class.java,
            databaseName,
        ).build()
        val restored = RoomBudgetRepository(reopened.budgetDao(), clock).get("budget-1")
        assertEquals("cliente-1", restored?.clienteId)
        assertEquals(1, restored?.lines?.size)
        assertEquals(650_000L, restored?.lines?.first()?.costoBaseCents)
        assertEquals(3_000, restored?.lines?.first()?.gananciaBps)
        assertEquals(50L, restored?.lines?.first()?.horasCents)
        assertEquals(250_000L, restored?.lines?.first()?.tarifaHoraCents)
        assertEquals(50_000L, restored?.lines?.first()?.insumoPapeleriaCents)
        reopened.close()
    }

    private fun budget() = Budget(
        id = "budget-1",
        clienteId = "cliente-1",
        fechaEmisionMillis = 1_000L,
        lines = listOf(
            BudgetLine(
                id = "line-1",
                catalogItemId = "item-1",
                descripcion = "Gorra",
                cantidad = 1,
                costoBaseCents = 650_000L,
                gananciaBps = 3_000,
                horasCents = 50L,
                tarifaHoraCents = 250_000L,
                insumoPapeleriaCents = 50_000L,
            ),
        ),
    )
}
