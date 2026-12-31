package com.kallpa.base.data

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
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

class CatalogMigrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-catalog-migration-test.db"
    private lateinit var database: KallpaDatabase

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
        createV1Schema()
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) {
            database.close()
        }
        context.deleteDatabase(databaseName)
    }

    private fun createV1Schema() {
        val legacyDatabase = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
        try {
            legacyDatabase.execSQL(
                "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)",
            )
            legacyDatabase.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES (42, 'v1-identity-hash')",
            )
            legacyDatabase.execSQL(
                "CREATE TABLE IF NOT EXISTS `clients` (`id` TEXT NOT NULL, " +
                    "`nombre` TEXT NOT NULL, `telefono` TEXT, `email` TEXT, " +
                    "`direccion` TEXT, PRIMARY KEY(`id`))",
            )
            legacyDatabase.execSQL(
                "INSERT INTO `clients` (`id`, `nombre`) VALUES ('cliente-1', 'Ana Pérez')",
            )
            legacyDatabase.execSQL("PRAGMA user_version = 1")
        } finally {
            legacyDatabase.close()
        }
    }

    @Test
    fun migraV1AV2ConservandoClientes() = runBlocking {
        database = Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName)
            .addMigrations(
                KallpaDatabase.MIGRATION_1_2,
                KallpaDatabase.MIGRATION_2_3,
                KallpaDatabase.MIGRATION_3_4,
                Migration4To5(object : LegacyBudgetBackup {
                    override fun write(db: SupportSQLiteDatabase) = Unit
                }),
            )
            .build()

        assertEquals("Ana Pérez", RoomClientRepository(database.clientDao()).list().single().nombre)

        val connection = database.openHelper.writableDatabase
        val columns = connection.query("PRAGMA table_info(`catalog_item`)")
        columns.use { cursor ->
            var found = false
            while (cursor.moveToNext()) {
                if (cursor.getString(cursor.getColumnIndexOrThrow("name")) == "activo") {
                    assertEquals("INTEGER", cursor.getString(cursor.getColumnIndexOrThrow("type")))
                    assertEquals(1, cursor.getInt(cursor.getColumnIndexOrThrow("notnull")))
                    assertEquals("1", cursor.getString(cursor.getColumnIndexOrThrow("dflt_value")))
                    found = true
                }
            }
            assertTrue(found)
        }

        connection.execSQL(
            "INSERT INTO `catalog_item` (`id`, `descripcion`, `precio_base_cents`) " +
                "VALUES ('item-1', 'Fletes', 1250)",
        )
        val activo = connection.query("SELECT activo FROM catalog_item WHERE id = 'item-1'")
        activo.use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
    }
}
