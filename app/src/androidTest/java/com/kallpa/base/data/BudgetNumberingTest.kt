package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.testing.FakeBudgetClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BudgetNumberingTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-numbering-test.db"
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
    fun asignaNumerosConsecutivos() = runBlocking {
        repository.save(budget("budget-1"))
        repository.save(budget("budget-2"))
        repository.save(budget("budget-3"))

        assertEquals(listOf("P-0001", "P-0002", "P-0003"), numbers())
    }

    @Test
    fun dosAltasConcurrentesNoDuplicanNumeros() = runBlocking {
        coroutineScope {
            val primero = async(Dispatchers.IO) { repository.save(budget("budget-1")) }
            val segundo = async(Dispatchers.IO) { repository.save(budget("budget-2")) }
            primero.await()
            segundo.await()
        }

        assertEquals(listOf("P-0001", "P-0002"), numbers())
    }

    @Test
    fun rollbackNoConsumeElContador() = runBlocking {
        repository.save(budget("budget-1"))
        database.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER aborta_falla BEFORE INSERT ON budget_item " +
                "WHEN new.descripcion = 'FALLA' " +
                "BEGIN SELECT RAISE(ABORT, 'forced failure'); END",
        )

        val fallido = runCatching { repository.save(budget("budget-2", descripcion = "FALLA")) }
        assertTrue(fallido.isFailure)
        assertEquals(listOf("P-0001"), numbers())

        repository.save(budget("budget-3"))
        assertEquals(listOf("P-0001", "P-0002"), numbers())
    }

    private fun numbers(): List<String> = runBlocking {
        repository.list().map { it.numero }.sorted()
    }

    private fun budget(id: String, descripcion: String = "Gorra") = Budget(
        id = id,
        clienteId = "cliente-1",
        fechaEmisionMillis = 1_000L,
        lines = listOf(
            BudgetLine(
                id = "line-$id",
                catalogItemId = "item-1",
                descripcion = descripcion,
                cantidad = 1,
                costoMaterialCents = 0L,
                costoInsumosCents = 0L,
                horasCents = 0L,
                tarifaHoraCents = 0L,
                gastosFijosPorHoraCents = 0L,
                margenGananciaBps = 0,
                precioUnitarioManualCents = 100L,
            ),
        ),
    )
}
