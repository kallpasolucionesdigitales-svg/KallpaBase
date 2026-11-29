package com.kallpa.base.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ClientEntity::class,
        CatalogItemEntity::class,
        BudgetEntity::class,
        BudgetItemEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class KallpaDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun catalogDao(): CatalogDao
    abstract fun budgetDao(): BudgetDao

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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                listOf(
                    "ALTER TABLE `catalog_item` ADD COLUMN `costo_material_cents` INTEGER NOT NULL DEFAULT 0",
                    "ALTER TABLE `catalog_item` ADD COLUMN `costo_insumos_cents` INTEGER NOT NULL DEFAULT 0",
                    "ALTER TABLE `catalog_item` ADD COLUMN `horas` INTEGER NOT NULL DEFAULT 0",
                    "ALTER TABLE `catalog_item` ADD COLUMN `tarifa_hora_cents` INTEGER NOT NULL DEFAULT 250000",
                    "ALTER TABLE `catalog_item` ADD COLUMN `gastos_fijos_hora_cents` INTEGER NOT NULL DEFAULT 50000",
                    "ALTER TABLE `catalog_item` ADD COLUMN `margen_ganancia_bps` INTEGER NOT NULL DEFAULT 0",
                ).forEach(db::execSQL)
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `budget` (" +
                        "`id` TEXT NOT NULL, " +
                        "`cliente_id` TEXT NOT NULL, " +
                        "`estado` TEXT NOT NULL, " +
                        "`fecha_emision_millis` INTEGER NOT NULL, " +
                        "`fecha_envio_millis` INTEGER, " +
                        "`fecha_vencimiento_millis` INTEGER, " +
                        "`vigencia_dias` INTEGER NOT NULL, " +
                        "`descuento_global_bps` INTEGER NOT NULL, " +
                        "`impuesto_global_bps` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `budget_item` (" +
                        "`id` TEXT NOT NULL, " +
                        "`budget_id` TEXT NOT NULL, " +
                        "`catalog_item_id` TEXT NOT NULL, " +
                        "`descripcion` TEXT NOT NULL, " +
                        "`cantidad` INTEGER NOT NULL, " +
                        "`costo_material_cents` INTEGER NOT NULL, " +
                        "`costo_insumos_cents` INTEGER NOT NULL, " +
                        "`horas` INTEGER NOT NULL, " +
                        "`tarifa_hora_cents` INTEGER NOT NULL, " +
                        "`gastos_fijos_hora_cents` INTEGER NOT NULL, " +
                        "`margen_ganancia_bps` INTEGER NOT NULL, " +
                        "`precio_unitario_manual_cents` INTEGER, " +
                        "PRIMARY KEY(`id`))",
                )
            }
        }
    }
}
