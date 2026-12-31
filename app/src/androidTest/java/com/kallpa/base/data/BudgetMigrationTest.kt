package com.kallpa.base.data

import android.content.Context
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.data.local.LegacyBudgetBackup
import com.kallpa.base.data.local.Migration4To5
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BudgetMigrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-migration-test.db"
    private lateinit var database: KallpaDatabase

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
        createV2Schema()
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migraV2AV3ConservandoDatos() = runBlocking {
        database = Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName)
            .addMigrations(
                KallpaDatabase.MIGRATION_2_3,
                KallpaDatabase.MIGRATION_3_4,
                Migration4To5(object : LegacyBudgetBackup {
                    override fun write(db: androidx.sqlite.db.SupportSQLiteDatabase) = Unit
                }),
            )
            .build()

        assertEquals("Ana Pérez", RoomClientRepository(database.clientDao()).list().single().nombre)
        val item = RoomCatalogRepository(database.catalogDao()).list().single()
        assertEquals("Fletes", item.descripcion)
        assertEquals(250_000L, item.tarifaHoraCents)
        assertEquals(50_000L, item.gastosFijosPorHoraCents)
        assertEquals(0L, item.costoMaterialCents)

        val connection = database.openHelper.writableDatabase
        assertTrue(hasTable(connection, "budget"))
        assertTrue(hasTable(connection, "budget_item"))
        assertTrue(hasTable(connection, "business_settings"))
        assertTrue(hasColumn(connection, "budget", "numero"))
    }

    private fun hasColumn(
        db: androidx.sqlite.db.SupportSQLiteDatabase,
        table: String,
        column: String,
    ): Boolean {
        val cursor = db.query("PRAGMA table_info(`$table`)")
        return cursor.use {
            while (it.moveToNext()) {
                if (it.getString(it.getColumnIndexOrThrow("name")) == column) return true
            }
            false
        }
    }

    private fun createV2Schema() {
        val legacy = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
        try {
            legacy.execSQL(
                "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)",
            )
            legacy.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES (42, 'v2-identity-hash')",
            )
            legacy.execSQL(
                "CREATE TABLE IF NOT EXISTS `clients` (`id` TEXT NOT NULL, " +
                    "`nombre` TEXT NOT NULL, `telefono` TEXT, `email` TEXT, " +
                    "`direccion` TEXT, PRIMARY KEY(`id`))",
            )
            legacy.execSQL(
                "CREATE TABLE IF NOT EXISTS `catalog_item` (`id` TEXT NOT NULL, " +
                    "`descripcion` TEXT NOT NULL, `precio_base_cents` INTEGER NOT NULL, " +
                    "`activo` INTEGER NOT NULL DEFAULT 1, PRIMARY KEY(`id`))",
            )
            legacy.execSQL(
                "INSERT INTO `clients` (`id`, `nombre`) VALUES ('cliente-1', 'Ana Pérez')",
            )
            legacy.execSQL(
                "INSERT INTO `catalog_item` (`id`, `descripcion`, `precio_base_cents`) " +
                    "VALUES ('item-1', 'Fletes', 1250)",
            )
            legacy.execSQL("PRAGMA user_version = 2")
        } finally {
            legacy.close()
        }
    }

    private fun hasTable(db: androidx.sqlite.db.SupportSQLiteDatabase, name: String): Boolean {
        val cursor = db.query(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name = ?",
            arrayOf(name),
        )
        return cursor.use { it.moveToFirst() }
    }
}
