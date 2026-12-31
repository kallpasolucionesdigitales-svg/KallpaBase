package com.kallpa.base.data

import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.JsonLegacyBudgetBackup
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.data.local.LegacyBudgetBackup
import com.kallpa.base.data.local.Migration4To5
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CurrencyOption
import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BudgetMigrationV5Test {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-budget-migration-v5-test.db"
    private lateinit var helper: SupportSQLiteOpenHelper
    private lateinit var database: KallpaDatabase

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
        helper = openV4Helper()
        seedV4(helper.writableDatabase)
        helper.close()
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) database.close()
        if (::helper.isInitialized) helper.close()
        context.deleteDatabase(databaseName)
        deleteBackupFiles()
    }

    @Test
    fun migraConRespaldoYDescarte() = runBlocking {
        val backup = RecordingBackup(context)
        database = openV5(backup)
        database.openHelper.writableDatabase

        assertTrue(backup.invoked)
        assertEquals(2, backup.budgetCount)
        assertEquals(2, backup.itemCount)
        assertTrue(backup.json.contains("budget-1"))
        assertTrue(backup.json.contains("linea-b1"))

        assertEquals(0, countRows("budget"))
        assertEquals(0, countRows("budget_item"))
        assertEquals(1, nextNumber())
        assertFalse(hasColumn("business_settings", "impuesto_bps"))
        assertFalse(hasColumn("budget", "impuesto_global_bps"))
        assertTrue(hasColumn("budget_item", "costo_base_cents"))
        assertEquals(
            BusinessSettings(
                nombre = "Kallpa Soluciones",
                moneda = CurrencyOption.PEN,
                vigenciaDias = 15,
                numeroPrefijo = "PRES",
                siguienteNumero = 1,
            ),
            settingsRepository().get(),
        )
        assertEquals("Ana Pérez", RoomClientRepository(database.clientDao()).list().single().nombre)
        assertEquals(
            "Fletes",
            RoomCatalogRepository(database.catalogDao()).list().single().descripcion,
        )
    }

    @Test
    fun respaldoFallidoNoDescarta() {
        val result = runCatching {
            database = openV5(FailingBackup())
            database.openHelper.writableDatabase
        }

        assertTrue(result.isFailure)
        val legacy = openV4Helper()
        try {
            assertEquals(2, countRows(legacy.writableDatabase, "budget"))
            assertEquals(2, countRows(legacy.writableDatabase, "budget_item"))
            assertEquals(9, nextNumber(legacy.writableDatabase))
            assertTrue(hasColumn(legacy.writableDatabase, "business_settings", "impuesto_bps"))
        } finally {
            legacy.close()
        }
    }

    @Test
    fun respaldoJsonEnDocumentos() {
        val legacy = openV4Helper()
        try {
            Migration4To5(JsonLegacyBudgetBackup(context)).migrate(legacy.writableDatabase)
        } finally {
            legacy.close()
        }

        val content = readBackupFromDocuments()
        assertTrue(content.contains("budget-1"))
        assertTrue(content.contains("budget-2"))
        assertTrue(content.contains("linea-b1"))
        assertTrue(content.contains("linea-b2"))
    }

    private fun openV5(backup: LegacyBudgetBackup): KallpaDatabase =
        Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName)
            .addMigrations(Migration4To5(backup))
            .build()

    private fun settingsRepository() = RoomBusinessSettingsRepository(
        database.businessSettingsDao(),
        database.budgetDao(),
    )

    private fun countRows(table: String): Int =
        countRows(database.openHelper.writableDatabase, table)

    private fun countRows(db: SupportSQLiteDatabase, table: String): Int {
        val cursor = db.query("SELECT COUNT(*) FROM `$table`")
        return cursor.use {
            it.moveToFirst()
            it.getInt(0)
        }
    }

    private fun nextNumber(): Int = nextNumber(database.openHelper.writableDatabase)

    private fun nextNumber(db: SupportSQLiteDatabase): Int {
        val cursor = db.query("SELECT siguiente_numero FROM business_settings WHERE id = 1")
        return cursor.use {
            it.moveToFirst()
            it.getInt(0)
        }
    }

    private fun hasColumn(table: String, column: String): Boolean =
        hasColumn(database.openHelper.writableDatabase, table, column)

    private fun hasColumn(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
        val cursor = db.query("PRAGMA table_info(`$table`)")
        return cursor.use {
            while (it.moveToNext()) {
                if (it.getString(it.getColumnIndexOrThrow("name")) == column) return true
            }
            false
        }
    }

    private fun openV4Helper(): SupportSQLiteOpenHelper {
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(databaseName)
            .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                override fun onCreate(db: SupportSQLiteDatabase) = createV4Schema(db)

                override fun onUpgrade(
                    db: SupportSQLiteDatabase,
                    oldVersion: Int,
                    newVersion: Int,
                ) = Unit
            })
            .build()
        return FrameworkSQLiteOpenHelperFactory().create(configuration)
    }

    private fun createV4Schema(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS room_master_table " +
                "(id INTEGER PRIMARY KEY, identity_hash TEXT)",
        )
        db.execSQL(
            "INSERT OR REPLACE INTO room_master_table (id, identity_hash) " +
                "VALUES (42, 'v4-identity-hash')",
        )
        db.execSQL(
            "CREATE TABLE `clients` (`id` TEXT NOT NULL, `nombre` TEXT NOT NULL, " +
                "`telefono` TEXT, `email` TEXT, `direccion` TEXT, PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE TABLE `catalog_item` (`id` TEXT NOT NULL, `descripcion` TEXT NOT NULL, " +
                "`precio_base_cents` INTEGER NOT NULL, `activo` INTEGER NOT NULL DEFAULT 1, " +
                "`costo_material_cents` INTEGER NOT NULL DEFAULT 0, " +
                "`costo_insumos_cents` INTEGER NOT NULL DEFAULT 0, " +
                "`horas` INTEGER NOT NULL DEFAULT 0, " +
                "`tarifa_hora_cents` INTEGER NOT NULL DEFAULT 250000, " +
                "`gastos_fijos_hora_cents` INTEGER NOT NULL DEFAULT 50000, " +
                "`margen_ganancia_bps` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE TABLE `budget` (`id` TEXT NOT NULL, `cliente_id` TEXT NOT NULL, " +
                "`numero` TEXT NOT NULL DEFAULT '', `estado` TEXT NOT NULL, " +
                "`fecha_emision_millis` INTEGER NOT NULL, `fecha_envio_millis` INTEGER, " +
                "`fecha_vencimiento_millis` INTEGER, `vigencia_dias` INTEGER NOT NULL, " +
                "`descuento_global_bps` INTEGER NOT NULL, " +
                "`impuesto_global_bps` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        )
        db.execSQL("CREATE UNIQUE INDEX `index_budget_numero` ON `budget` (`numero`)")
        db.execSQL(
            "CREATE TABLE `budget_item` (`id` TEXT NOT NULL, `budget_id` TEXT NOT NULL, " +
                "`catalog_item_id` TEXT NOT NULL, `descripcion` TEXT NOT NULL, " +
                "`cantidad` INTEGER NOT NULL, `costo_material_cents` INTEGER NOT NULL, " +
                "`costo_insumos_cents` INTEGER NOT NULL, `horas` INTEGER NOT NULL, " +
                "`tarifa_hora_cents` INTEGER NOT NULL, " +
                "`gastos_fijos_hora_cents` INTEGER NOT NULL, " +
                "`margen_ganancia_bps` INTEGER NOT NULL, " +
                "`precio_unitario_manual_cents` INTEGER, PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE TABLE `business_settings` (`id` INTEGER NOT NULL, `nombre` TEXT NOT NULL, " +
                "`identificacion_fiscal` TEXT NOT NULL, `direccion` TEXT NOT NULL, " +
                "`telefono` TEXT NOT NULL, `email` TEXT NOT NULL, " +
                "`moneda_codigo` TEXT NOT NULL, `moneda_simbolo` TEXT NOT NULL, " +
                "`vigencia_dias` INTEGER NOT NULL, `numero_prefijo` TEXT NOT NULL, " +
                "`siguiente_numero` INTEGER NOT NULL, `impuesto_bps` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL("PRAGMA user_version = 4")
    }

    private fun seedV4(db: SupportSQLiteDatabase) {
        db.execSQL(
            "INSERT INTO `clients` (`id`, `nombre`) VALUES ('cliente-1', 'Ana Pérez')",
        )
        db.execSQL(
            "INSERT INTO `catalog_item` (`id`, `descripcion`, `precio_base_cents`) " +
                "VALUES ('item-1', 'Fletes', 1250)",
        )
        db.execSQL(
            "INSERT INTO `business_settings` (`id`, `nombre`, `identificacion_fiscal`, " +
                "`direccion`, `telefono`, `email`, `moneda_codigo`, `moneda_simbolo`, " +
                "`vigencia_dias`, `numero_prefijo`, `siguiente_numero`, `impuesto_bps`) " +
                "VALUES (1, 'Kallpa Soluciones', '', '', '', '', 'PEN', 'S/', 15, 'PRES', 9, 1800)",
        )
        listOf("budget-1" to "P-0001", "budget-2" to "P-0002").forEach { (id, number) ->
            db.execSQL(
                "INSERT INTO `budget` (`id`, `cliente_id`, `numero`, `estado`, " +
                    "`fecha_emision_millis`, `vigencia_dias`, `descuento_global_bps`, " +
                    "`impuesto_global_bps`) VALUES (?, 'cliente-1', ?, 'BORRADOR', 1000, 7, 0, 1800)",
                arrayOf(id, number),
            )
        }
        db.execSQL(
            "INSERT INTO `budget_item` (`id`, `budget_id`, `catalog_item_id`, `descripcion`, " +
                "`cantidad`, `costo_material_cents`, `costo_insumos_cents`, `horas`, " +
                "`tarifa_hora_cents`, `gastos_fijos_hora_cents`, `margen_ganancia_bps`, " +
                "`precio_unitario_manual_cents`) VALUES " +
                "('linea-b1', 'budget-1', 'item-1', 'Fletes', 1, 0, 0, 0, 0, 0, 0, 1250), " +
                "('linea-b2', 'budget-2', 'item-1', 'Fletes', 2, 0, 0, 0, 0, 0, 0, 2500)",
        )
    }

    private fun readBackupFromDocuments(): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val collection = MediaStore.Files.getContentUri("external")
            val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE 'presupuestos_legacy_%'"
            val cursor = resolver.query(
                collection,
                arrayOf(MediaStore.MediaColumns._ID),
                selection,
                null,
                null,
            ) ?: throw IOException("No se encontró el respaldo en Documentos")
            val uri = cursor.use {
                assertTrue(it.moveToFirst())
                val id = it.getLong(0)
                android.content.ContentUris.withAppendedId(collection, id)
            }
            return resolver.openInputStream(uri)!!.use { it.bufferedReader().readText() }
        }
        val directory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            "KallpaBase",
        )
        return directory.listFiles { file -> file.name.startsWith("presupuestos_legacy_") }
            ?.firstOrNull()
            ?.readText()
            ?: throw IOException("No se encontró el respaldo en Documentos")
    }

    private fun deleteBackupFiles() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val collection = MediaStore.Files.getContentUri("external")
            val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE 'presupuestos_legacy_%'"
            resolver.query(collection, arrayOf(MediaStore.MediaColumns._ID), selection, null, null)
                ?.use { cursor ->
                    val ids = mutableListOf<Long>()
                    while (cursor.moveToNext()) ids.add(cursor.getLong(0))
                    ids.forEach { id ->
                        resolver.delete(
                            android.content.ContentUris.withAppendedId(collection, id),
                            null,
                            null,
                        )
                    }
                }
        } else {
            val directory = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "KallpaBase",
            )
            directory.listFiles { file -> file.name.startsWith("presupuestos_legacy_") }
                ?.forEach(File::delete)
        }
    }

    private class RecordingBackup(private val context: Context) : LegacyBudgetBackup {
        var invoked: Boolean = false
            private set
        var budgetCount: Int = 0
            private set
        var itemCount: Int = 0
            private set
        var json: String = ""
            private set

        override fun write(db: SupportSQLiteDatabase) {
            invoked = true
            val ids = org.json.JSONArray()
            db.query("SELECT `id` FROM `budget` ORDER BY `id`").use { cursor ->
                while (cursor.moveToNext()) ids.put(cursor.getString(0))
            }
            val itemIds = org.json.JSONArray()
            db.query("SELECT `id` FROM `budget_item` ORDER BY `id`").use { cursor ->
                while (cursor.moveToNext()) itemIds.put(cursor.getString(0))
            }
            budgetCount = ids.length()
            itemCount = itemIds.length()
            json = org.json.JSONObject()
                .put("presupuestos", ids)
                .put("lineas", itemIds)
                .toString()
            File(context.cacheDir, "backup-test.json").writeText(json)
        }
    }

    private class FailingBackup : LegacyBudgetBackup {
        override fun write(db: SupportSQLiteDatabase): Unit =
            throw IOException("No se pudo escribir el respaldo")
    }
}
