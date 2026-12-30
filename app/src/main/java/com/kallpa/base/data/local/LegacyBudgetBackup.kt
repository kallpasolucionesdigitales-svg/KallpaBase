package com.kallpa.base.data.local

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.File
import java.io.IOException
import org.json.JSONArray
import org.json.JSONObject

/** Respaldo obligatorio de presupuestos legacy antes de la migración v4→v5 (RF-11, spec 010). */
interface LegacyBudgetBackup {
    /** Escribe el respaldo; lanza si no puede hacerlo, abortando la migración sin descartar datos. */
    fun write(db: SupportSQLiteDatabase)
}

/**
 * Respaldo JSON accesible para el usuario en Documentos.
 * API 29+ vía MediaStore; API 24–28 vía Documents público (WRITE_EXTERNAL_STORAGE).
 */
class JsonLegacyBudgetBackup(private val context: Context) : LegacyBudgetBackup {
    override fun write(db: SupportSQLiteDatabase) {
        val json = buildJson(db).toString(2)
        val name = "presupuestos_legacy_${System.currentTimeMillis()}.json"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            writeMediaStore(name, json)
        } else {
            writeLegacy(name, json)
        }
    }

    private fun buildJson(db: SupportSQLiteDatabase): JSONObject {
        val budgets = JSONArray()
        db.query("SELECT * FROM budget ORDER BY fecha_emision_millis ASC, id ASC").use { cursor ->
            while (cursor.moveToNext()) {
                val budget = rowToJson(cursor)
                budget.put(
                    "lineas",
                    linesFor(db, cursor.getString(cursor.getColumnIndexOrThrow("id"))),
                )
                budgets.put(budget)
            }
        }
        return JSONObject().put("presupuestos", budgets)
    }

    private fun linesFor(db: SupportSQLiteDatabase, budgetId: String): JSONArray {
        val items = JSONArray()
        db.query(
            "SELECT * FROM budget_item WHERE budget_id = ? ORDER BY descripcion ASC",
            arrayOf(budgetId),
        ).use { cursor ->
            while (cursor.moveToNext()) items.put(rowToJson(cursor))
        }
        return items
    }

    private fun rowToJson(cursor: android.database.Cursor): JSONObject = JSONObject().apply {
        for (index in 0 until cursor.columnCount) {
            put(cursor.getColumnName(index), cursorValue(cursor, index))
        }
    }

    private fun cursorValue(cursor: android.database.Cursor, index: Int): Any? =
        when (cursor.getType(index)) {
            android.database.Cursor.FIELD_TYPE_NULL -> JSONObject.NULL
            android.database.Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index)
            android.database.Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(index)
            else -> cursor.getString(index)
        }

    private fun writeMediaStore(name: String, json: String) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOCUMENTS + "/KallpaBase",
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Files.getContentUri("external"), values)
            ?: throw IOException("No se pudo crear el respaldo en Documentos")
        runCatching {
            val stream = requireNotNull(resolver.openOutputStream(uri)) {
                "No se pudo escribir el respaldo"
            }
            stream.use { it.write(json.toByteArray()) }
        }.onFailure {
            resolver.delete(uri, null, null)
            throw IOException("Fallo al escribir el respaldo", it)
        }
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
    }

    private fun writeLegacy(name: String, json: String) {
        val directory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            "KallpaBase",
        )
        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("No se pudo crear el directorio de respaldo")
        }
        runCatching { File(directory, name).writeText(json) }
            .onFailure { throw IOException("Fallo al escribir el respaldo", it) }
    }
}
