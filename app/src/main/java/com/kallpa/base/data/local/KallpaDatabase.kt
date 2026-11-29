package com.kallpa.base.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ClientEntity::class, CatalogItemEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class KallpaDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun catalogDao(): CatalogDao

    companion object {
        const val DATABASE_NAME = "kallpa.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `catalog_item` (" +
                        "`id` TEXT NOT NULL, " +
                        "`descripcion` TEXT NOT NULL, " +
                        "`precio_base_cents` INTEGER NOT NULL, " +
                        "`activo` INTEGER NOT NULL DEFAULT 1, " +
                        "PRIMARY KEY(`id`))",
                )
            }
        }
    }
}
