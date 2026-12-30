package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.BudgetCalculator
import com.kallpa.base.domain.duplicate
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.editBudget
import com.kallpa.base.testing.editLine
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BudgetDuplicateRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-duplicate-test.db"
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
    fun lineasSinReferenciasCompartidas() = runBlocking {
        val original = editBudget()
        repository.save(original)
        val copia = original.duplicate("budget-2", 9_000L)
        repository.save(copia)

        repository.save(
            copia.copy(lines = listOf(copia.lines.first().copy(cantidad = 5))),
        )

        val guardados = repository.list()
        assertEquals(2, guardados.size)
        assertEquals(1, guardados.first { it.id == original.id }.lines.first().cantidad)
        assertEquals(5, guardados.first { it.id == copia.id }.lines.first().cantidad)
        assertEquals(
            BudgetCalculator.calculate(original).totalPresupuestoCents,
            BudgetCalculator.calculate(guardados.first { it.id == original.id })
                .totalPresupuestoCents,
        )
        assertTrue(
            BudgetCalculator.calculate(original).totalPresupuestoCents !=
                BudgetCalculator.calculate(guardados.first { it.id == copia.id })
                    .totalPresupuestoCents,
        )
    }

    @Test
    fun transaccionAtomica() = runBlocking {
        val original = editBudget().copy(
            lines = listOf(
                editLine(id = "linea-1", descripcion = "Primera"),
                editLine(id = "linea-2", descripcion = "Segunda"),
            ),
        )
        repository.save(original)
        val copia = original.duplicate("budget-2", 9_000L)
        database.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER fail_second_line BEFORE INSERT ON budget_item " +
                "WHEN new.descripcion = 'Segunda' " +
                "BEGIN SELECT RAISE(ABORT, 'forced failure'); END",
        )

        val resultado = runCatching { repository.save(copia) }

        assertTrue(resultado.isFailure)
        assertEquals(1, repository.list().size)
        assertNull(database.budgetDao().getBudget(copia.id))
        assertTrue(database.budgetDao().itemsFor(copia.id).isEmpty())
        assertEquals(2, repository.get(original.id)!!.lines.size)
    }
}
