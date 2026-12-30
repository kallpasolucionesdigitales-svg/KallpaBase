package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CurrencyOption
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SettingsPersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-settings-persistence-test.db"
    private lateinit var database: KallpaDatabase

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun configuracionSobreviveReinicio() = runBlocking {
        val settings = BusinessSettings(
            nombre = "Kallpa Soluciones",
            identificacionFiscal = "20-12345678-9",
            direccion = "Av. Siempre Viva 742",
            telefono = "999888777",
            email = "ana@example.com",
            moneda = CurrencyOption.BOB,
            gananciaBps = 3_000,
            descuentoBps = 1_000,
            umbralDescuento = 10,
            horasDefaultCents = 50L,
            tarifaHoraDefaultCents = 1_800_000L,
            insumoPapeleriaDefaultCents = 350_000L,
            vigenciaDias = 30,
            numeroPrefijo = "2026",
            siguienteNumero = 12,
        )
        repository().save(settings)
        database.close()

        assertEquals(settings, repository().get())
    }

    @Test
    fun filaPorDefectoNoSeDuplicaAlReabrir() = runBlocking {
        repository().save(BusinessSettings(nombre = "Negocio"))
        assertEquals(1, countRows())
        database.close()

        assertEquals("Negocio", repository().get().nombre)
        assertEquals(1, countRows())
    }

    private fun repository(): RoomBusinessSettingsRepository {
        if (::database.isInitialized) database.close()
        database = Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName).build()
        return RoomBusinessSettingsRepository(
            database.businessSettingsDao(),
            database.budgetDao(),
        )
    }

    private fun countRows(): Int {
        val cursor = database.openHelper.writableDatabase.query(
            "SELECT COUNT(*) FROM business_settings",
        )
        return cursor.use {
            it.moveToFirst()
            it.getInt(0)
        }
    }
}
