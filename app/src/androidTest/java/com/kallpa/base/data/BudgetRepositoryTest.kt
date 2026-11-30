package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetState
import com.kallpa.base.testing.FakeBudgetClock
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class BudgetRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-repository-test.db"
    private val clock = FakeBudgetClock()
    private lateinit var database: KallpaDatabase
    private lateinit var repository: RoomBudgetRepository

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
        database = Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName).build()
        repository = RoomBudgetRepository(database.budgetDao(), clock)
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun guardaListaYActualizaEstado() = runBlocking {
        repository.save(budget(BudgetState.BORRADOR))
        assertEquals(1, repository.list().size)

        repository.updateState("budget-1", BudgetState.ENVIADO, 5_000L, 10_000L)
        val enviado = repository.get("budget-1")
        assertEquals(BudgetState.ENVIADO, enviado?.estado)
        assertEquals(5_000L, enviado?.fechaEnvioMillis)
        assertEquals(10_000L, enviado?.fechaVencimientoMillis)
    }

    @Test
    fun vencimientoSePersisteAlCargar() = runBlocking {
        val vencimiento = clock.plusDays(7, clock.nowMillis())
        repository.save(budget(BudgetState.ENVIADO).copy(fechaVencimientoMillis = vencimiento))
        clock.advanceTo(vencimiento + 1)

        assertEquals(BudgetState.VENCIDO, repository.list().single().estado)
        assertEquals(BudgetState.VENCIDO, repository.get("budget-1")?.estado)
    }

    private fun budget(estado: BudgetState) = Budget(
        id = "budget-1",
        clienteId = "cliente-1",
        estado = estado,
        fechaEmisionMillis = 1_000L,
        vigenciaDias = 7,
    )
}
