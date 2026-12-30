package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CurrencyOption
import com.kallpa.base.testing.FakeBudgetClock
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SettingsRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-settings-repository-test.db"
    private lateinit var database: KallpaDatabase
    private lateinit var repository: RoomBusinessSettingsRepository
    private lateinit var budgetRepository: RoomBudgetRepository

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
        database = Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName).build()
        repository = RoomBusinessSettingsRepository(
            database.businessSettingsDao(),
            database.budgetDao(),
        )
        budgetRepository = RoomBudgetRepository(database.budgetDao(), FakeBudgetClock())
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun getDevuelveDefaultsSiFaltaLaFila() = runBlocking {
        assertEquals(BusinessSettings.Default, repository.get())
    }

    @Test
    fun guardaUnaSolaFilaYReemplazaValores() = runBlocking {
        val primero = BusinessSettings(
            nombre = "Kallpa Soluciones",
            identificacionFiscal = "20-12345678-9",
            telefono = "999888777",
            email = "ana@example.com",
            moneda = CurrencyOption.PEN,
            gananciaBps = 2_500,
            descuentoBps = 1_000,
            umbralDescuento = 8,
            horasDefaultCents = 50L,
            tarifaHoraDefaultCents = 250_000L,
            insumoPapeleriaDefaultCents = 50_000L,
            vigenciaDias = 15,
            numeroPrefijo = "PRES",
            siguienteNumero = 8,
        )
        repository.save(primero)
        assertEquals(primero, repository.get())

        repository.save(primero.copy(nombre = "Kallpa Actualizado", moneda = CurrencyOption.EUR))
        assertEquals("Kallpa Actualizado", repository.get().nombre)
        assertEquals(CurrencyOption.EUR, repository.get().moneda)
        assertEquals(1, rowCount())
    }

    @Test
    fun maxAssignedSequenceTomaElUltimoNumero() = runBlocking {
        repository.save(BusinessSettings(nombre = "Negocio"))
        budgetRepository.save(budget("budget-1", 1_000L))
        budgetRepository.save(budget("budget-2", 2_000L))
        assertEquals(2, repository.maxAssignedSequence())

        budgetRepository.save(budget("budget-7", 7_000L).copy(numero = "P-0007"))
        assertEquals(7, repository.maxAssignedSequence())
    }

    private fun rowCount(): Int {
        val cursor = database.openHelper.writableDatabase.query(
            "SELECT COUNT(*) FROM business_settings",
        )
        return cursor.use {
            it.moveToFirst()
            it.getInt(0)
        }
    }

    private fun budget(id: String, fechaEmisionMillis: Long) = Budget(
        id = id,
        clienteId = "cliente-1",
        fechaEmisionMillis = fechaEmisionMillis,
    )
}
