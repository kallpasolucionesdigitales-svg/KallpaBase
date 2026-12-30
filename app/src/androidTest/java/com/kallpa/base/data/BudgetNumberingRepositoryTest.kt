package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.duplicate
import com.kallpa.base.testing.FakeBudgetClock
import com.kallpa.base.testing.editBudget
import com.kallpa.base.ui.budgets.applyTo
import com.kallpa.base.ui.budgets.toDraft
import com.kallpa.base.ui.budgets.toNewBudget
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test

class BudgetNumberingRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-numbering-repository-test.db"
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
    fun editarConservaElNumeroAsignado() = runBlocking {
        repository.save(editBudget())
        val original = repository.get("budget-1")!!
        assertEquals("P-0001", original.numero)

        val editado = original.toDraft().copy(
            lines = listOf(original.toDraft().lines.first().copy(gananciaText = "25")),
        ).applyTo(original)
        repository.save(editado)

        val guardado = repository.get("budget-1")!!
        assertEquals("P-0001", guardado.numero)
        assertEquals(2_500, guardado.lines.first().gananciaBps)
    }

    @Test
    fun duplicarAsignaUnNumeroNuevo() = runBlocking {
        repository.save(editBudget())
        val original = repository.get("budget-1")!!
        val copia = original.duplicate("budget-2", 9_000L)
        repository.save(copia)

        val originalGuardado = repository.get("budget-1")!!
        val copiaGuardada = repository.get("budget-2")!!
        assertEquals("P-0001", originalGuardado.numero)
        assertEquals("P-0002", copiaGuardada.numero)
        assertNotEquals(originalGuardado.numero, copiaGuardada.numero)
    }

    @Test
    fun guardarComoNuevoAsignaOtroNumeroSinTocarElOriginal() = runBlocking {
        repository.save(editBudget())
        val original = repository.get("budget-1")!!

        val copia = original.toDraft().toNewBudget("budget-2", 9_000L)
        repository.save(copia)

        assertEquals("P-0001", repository.get("budget-1")!!.numero)
        assertEquals("P-0002", repository.get("budget-2")!!.numero)
    }
}
