package com.kallpa.base.data

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.testing.FakeBudgetClock
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SettingsMigrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-settings-migration-test.db"
    private lateinit var database: KallpaDatabase

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
        createV3Schema()
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migraV3AV4ConDefaultsYBackfill() = runBlocking {
        database = openMigrated()
        val connection = database.openHelper.writableDatabase

        assertEquals(
            BusinessSettings.Default.copy(siguienteNumero = 3),
            settingsRepository().get(),
        )
        assertTrue(hasColumn(connection, "budget", "numero"))
        assertEquals("''", columnDefault(connection, "budget", "numero"))
        assertTrue(hasIndex(connection, "index_budget_numero"))
        assertEquals(3, nextNumber(connection))

        assertEquals("P-0001", number("budget-1"))
        assertEquals("P-0002", number("budget-2"))

        val budgets = RoomBudgetRepository(database.budgetDao(), FakeBudgetClock()).list()
        assertEquals(2, budgets.size)
        assertEquals("Ana Pérez", RoomClientRepository(database.clientDao()).list().single().nombre)
        assertEquals(
            "Fletes",
            RoomCatalogRepository(database.catalogDao()).list().single().descripcion,
        )
        assertEquals(1, budgets.first { it.id == "budget-1" }.lines.size)
        assertEquals(1, budgets.first { it.id == "budget-2" }.lines.size)
    }

    @Test
    fun elIndiceUnicoImpideNumerosRepetidos() = runBlocking {
        database = openMigrated()
        val result = runCatching {
            database.openHelper.writableDatabase.execSQL(
                "INSERT INTO `budget` (`id`, `cliente_id`, `numero`, `estado`, " +
                    "`fecha_emision_millis`, `vigencia_dias`, `descuento_global_bps`, " +
                    "`impuesto_global_bps`) VALUES ('budget-3', 'cliente-1', 'P-0001', " +
                    "'BORRADOR', 3000, 7, 0, 0)",
            )
        }
        assertTrue(result.isFailure)
        assertEquals(2, countRows("budget"))
    }

    private fun openMigrated(): KallpaDatabase =
        Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName)
            .addMigrations(KallpaDatabase.MIGRATION_3_4)
            .build()

    private fun settingsRepository() = RoomBusinessSettingsRepository(
        database.businessSettingsDao(),
        database.budgetDao(),
    )

    private suspend fun number(id: String): String? = database.budgetDao().getBudget(id)?.numero

    private fun nextNumber(db: SupportSQLiteDatabase): Int {
        val cursor = db.query("SELECT siguiente_numero FROM business_settings WHERE id = 1")
        return cursor.use {
            it.moveToFirst()
            it.getInt(0)
        }
    }

    private fun hasColumn(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
        val cursor = db.query("PRAGMA table_info(`$table`)")
        return cursor.use {
            while (it.moveToNext()) {
                if (it.getString(it.getColumnIndexOrThrow("name")) == column) return true
            }
            false
        }
    }

    private fun columnDefault(db: SupportSQLiteDatabase, table: String, column: String): String? {
        val cursor = db.query("PRAGMA table_info(`$table`)")
        return cursor.use {
            while (it.moveToNext()) {
                if (it.getString(it.getColumnIndexOrThrow("name")) == column) {
                    return it.getString(it.getColumnIndexOrThrow("dflt_value"))
                }
            }
            null
        }
    }

    private fun hasIndex(db: SupportSQLiteDatabase, name: String): Boolean {
        val cursor = db.query(
            "SELECT name FROM sqlite_master WHERE type = 'index' AND name = ?",
            arrayOf(name),
        )
        return cursor.use { it.moveToFirst() }
    }

    private fun countRows(table: String): Int {
        val cursor = database.openHelper.writableDatabase.query("SELECT COUNT(*) FROM `$table`")
        return cursor.use {
            it.moveToFirst()
            it.getInt(0)
        }
    }

    private fun createV3Schema() {
        val legacy = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
        try {
            legacy.execSQL(
                "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)",
            )
            legacy.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES (42, 'v3-identity-hash')",
            )
            legacy.execSQL(
                "CREATE TABLE IF NOT EXISTS `clients` (`id` TEXT NOT NULL, " +
                    "`nombre` TEXT NOT NULL, `telefono` TEXT, `email` TEXT, " +
                    "`direccion` TEXT, PRIMARY KEY(`id`))",
            )
            legacy.execSQL(
                "CREATE TABLE IF NOT EXISTS `catalog_item` (`id` TEXT NOT NULL, " +
                    "`descripcion` TEXT NOT NULL, `precio_base_cents` INTEGER NOT NULL, " +
                    "`activo` INTEGER NOT NULL DEFAULT 1, " +
                    "`costo_material_cents` INTEGER NOT NULL DEFAULT 0, " +
                    "`costo_insumos_cents` INTEGER NOT NULL DEFAULT 0, " +
                    "`horas` INTEGER NOT NULL DEFAULT 0, " +
                    "`tarifa_hora_cents` INTEGER NOT NULL DEFAULT 250000, " +
                    "`gastos_fijos_hora_cents` INTEGER NOT NULL DEFAULT 50000, " +
                    "`margen_ganancia_bps` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))",
            )
            legacy.execSQL(
                "CREATE TABLE IF NOT EXISTS `budget` (`id` TEXT NOT NULL, " +
                    "`cliente_id` TEXT NOT NULL, `estado` TEXT NOT NULL, " +
                    "`fecha_emision_millis` INTEGER NOT NULL, " +
                    "`fecha_envio_millis` INTEGER, `fecha_vencimiento_millis` INTEGER, " +
                    "`vigencia_dias` INTEGER NOT NULL, `descuento_global_bps` INTEGER NOT NULL, " +
                    "`impuesto_global_bps` INTEGER NOT NULL, PRIMARY KEY(`id`))",
            )
            legacy.execSQL(
                "CREATE TABLE IF NOT EXISTS `budget_item` (`id` TEXT NOT NULL, " +
                    "`budget_id` TEXT NOT NULL, `catalog_item_id` TEXT NOT NULL, " +
                    "`descripcion` TEXT NOT NULL, `cantidad` INTEGER NOT NULL, " +
                    "`costo_material_cents` INTEGER NOT NULL, " +
                    "`costo_insumos_cents` INTEGER NOT NULL, `horas` INTEGER NOT NULL, " +
                    "`tarifa_hora_cents` INTEGER NOT NULL, " +
                    "`gastos_fijos_hora_cents` INTEGER NOT NULL, " +
                    "`margen_ganancia_bps` INTEGER NOT NULL, " +
                    "`precio_unitario_manual_cents` INTEGER, PRIMARY KEY(`id`))",
            )

            legacy.execSQL(
                "INSERT INTO `clients` (`id`, `nombre`) VALUES ('cliente-1', 'Ana Pérez')",
            )
            legacy.execSQL(
                "INSERT INTO `catalog_item` (`id`, `descripcion`, `precio_base_cents`) " +
                    "VALUES ('item-1', 'Fletes', 1250)",
            )
            legacy.execSQL(
                "INSERT INTO `budget` (`id`, `cliente_id`, `estado`, `fecha_emision_millis`, " +
                    "`vigencia_dias`, `descuento_global_bps`, `impuesto_global_bps`) VALUES " +
                    "('budget-2', 'cliente-1', 'BORRADOR', 2000, 7, 0, 0), " +
                    "('budget-1', 'cliente-1', 'BORRADOR', 1000, 7, 0, 0)",
            )
            legacy.execSQL(
                "INSERT INTO `budget_item` (`id`, `budget_id`, `catalog_item_id`, " +
                    "`descripcion`, `cantidad`, `costo_material_cents`, " +
                    "`costo_insumos_cents`, `horas`, `tarifa_hora_cents`, " +
                    "`gastos_fijos_hora_cents`, `margen_ganancia_bps`) VALUES " +
                    "('item-b1', 'budget-1', 'item-1', 'Fletes', 1, 0, 0, 0, 0, 0, 0), " +
                    "('item-b2', 'budget-2', 'item-1', 'Fletes', 1, 0, 0, 0, 0, 0, 0)",
            )
            legacy.execSQL("PRAGMA user_version = 3")
        } finally {
            legacy.close()
        }
    }
}
