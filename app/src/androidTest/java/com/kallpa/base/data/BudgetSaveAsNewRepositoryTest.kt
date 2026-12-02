package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.editBudget
import com.kallpa.base.testing.editLine
import com.kallpa.base.ui.budgets.applyTo
import com.kallpa.base.ui.budgets.toDraft
import com.kallpa.base.ui.budgets.toNewBudget
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BudgetSaveAsNewRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-save-as-new-test.db"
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
    fun guardarComoNuevoNoMueveLineasDelOriginal() = runBlocking {
        val original = presupuestoOriginal()
        repository.save(original)
        val draft = original.toDraft().copy(
            lines = original.toDraft().lines.map { it.copy(cantidadText = "3") },
        )

        val copia = draft.toNewBudget("budget-2", 9_000L)
        repository.save(copia)

        val originalGuardado = repository.get(original.id)!!
        val copiaGuardada = repository.get(copia.id)!!
        assertEquals(2, originalGuardado.lines.size)
        assertEquals(2, copiaGuardada.lines.size)
        assertTrue(originalGuardado.lines.all { it.cantidad == 1 })
        assertTrue(copiaGuardada.lines.all { it.cantidad == 3 })
        val idsOriginal = originalGuardado.lines.map { it.id }.toSet()
        val idsCopia = copiaGuardada.lines.map { it.id }.toSet()
        assertTrue(idsOriginal.intersect(idsCopia).isEmpty())
    }

    @Test
    fun guardarDeNuevoLaCopiaConservaOriginal() = runBlocking {
        val original = presupuestoOriginal()
        repository.save(original)
        val copia = original.toDraft().toNewBudget("budget-2", 9_000L)
        repository.save(copia)

        val copiaEditada = copia.toDraft().copy(
            lines = copia.toDraft().lines.map { it.copy(cantidadText = "4") },
        ).applyTo(copia)
        repository.save(copiaEditada)

        val originalGuardado = repository.get(original.id)!!
        val copiaGuardada = repository.get(copia.id)!!
        assertEquals(2, originalGuardado.lines.size)
        assertTrue(originalGuardado.lines.all { it.cantidad == 1 })
        assertEquals(2, copiaGuardada.lines.size)
        assertTrue(copiaGuardada.lines.all { it.cantidad == 4 })
    }

    private fun presupuestoOriginal() = editBudget().copy(
        lines = listOf(
            editLine(id = "linea-1", descripcion = "Primera"),
            editLine(id = "linea-2", descripcion = "Segunda"),
        ),
    )
}
