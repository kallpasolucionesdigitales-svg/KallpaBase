package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.BudgetCalculator
import com.kallpa.base.domain.BudgetState
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.editBudget
import com.kallpa.base.ui.budgets.applyTo
import com.kallpa.base.ui.budgets.toDraft
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class BudgetEditRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-edit-test.db"
    private lateinit var database: KallpaDatabase
    private lateinit var repository: RoomBudgetRepository

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
        database = Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName).build()
        repository = RoomBudgetRepository(database.budgetDao(), FakeBudgetClock())
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun guardarMismoIdRecalcula() = runBlocking {
        val original = editBudget()
        repository.save(original)
        val draft = original.toDraft().copy(
            lines = listOf(original.toDraft().lines.first().copy(cantidadText = "2")),
        )

        repository.save(draft.applyTo(original))

        val budgets = repository.list()
        assertEquals(1, budgets.size)
        val guardado = budgets.single()
        assertEquals(original.id, guardado.id)
        assertEquals(2, guardado.lines.first().cantidad)
        assertEquals(
            BudgetCalculator.calculate(draft.applyTo(original)).totalPresupuestoCents,
            BudgetCalculator.calculate(guardado).totalPresupuestoCents,
        )
    }

    @Test
    fun edicionNoTocaFechasNiEstado() = runBlocking {
        val original = editBudget(fechaEnvioMillis = null)
        repository.save(original)
        val draft = original.toDraft().copy(clienteId = "cliente-nuevo")

        repository.save(draft.applyTo(original))

        val guardado = repository.get(original.id)!!
        assertEquals(BudgetState.BORRADOR, guardado.estado)
        assertEquals(original.fechaEmisionMillis, guardado.fechaEmisionMillis)
        assertEquals(original.fechaEnvioMillis, guardado.fechaEnvioMillis)
        assertEquals(original.fechaVencimientoMillis, guardado.fechaVencimientoMillis)
    }
}
