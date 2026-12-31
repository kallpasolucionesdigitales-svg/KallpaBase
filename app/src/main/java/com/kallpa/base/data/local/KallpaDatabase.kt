package com.kallpa.base.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kallpa.base.domain.BudgetNumberGenerator
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CurrencyOption

@Database(
    entities = [
        ClientEntity::class,
        CatalogItemEntity::class,
        BudgetEntity::class,
        BudgetItemEntity::class,
        BusinessSettingsEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class KallpaDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun catalogDao(): CatalogDao
    abstract fun budgetDao(): BudgetDao
    abstract fun businessSettingsDao(): BusinessSettingsDao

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

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `business_settings` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`identificacion_fiscal` TEXT NOT NULL, " +
                        "`direccion` TEXT NOT NULL, " +
                        "`telefono` TEXT NOT NULL, " +
                        "`email` TEXT NOT NULL, " +
                        "`moneda_codigo` TEXT NOT NULL, " +
                        "`moneda_simbolo` TEXT NOT NULL, " +
                        "`impuesto_bps` INTEGER NOT NULL, " +
                        "`vigencia_dias` INTEGER NOT NULL, " +
                        "`numero_prefijo` TEXT NOT NULL, " +
                        "`siguiente_numero` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))",
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO `business_settings` (" +
                        "`id`, `nombre`, `identificacion_fiscal`, `direccion`, `telefono`, " +
                        "`email`, " +
                        "`moneda_codigo`, `moneda_simbolo`, `impuesto_bps`, `vigencia_dias`, " +
                        "`numero_prefijo`, `siguiente_numero`) " +
                        "VALUES (1, '', '', '', '', '', ?, ?, 0, ?, ?, 1)",
                    arrayOf<Any>(
                        CurrencyOption.USD.codigo,
                        CurrencyOption.USD.simbolo,
                        BusinessSettings.DEFAULT_VIGENCIA_DIAS,
                        BusinessSettings.DEFAULT_PREFIX,
                    ),
                )
                db.execSQL("ALTER TABLE `budget` ADD COLUMN `numero` TEXT NOT NULL DEFAULT ''")

                val ids = mutableListOf<String>()
                db.query(
                    "SELECT `id` FROM `budget` ORDER BY `fecha_emision_millis` ASC, `id` ASC",
                ).use { cursor ->
                    while (cursor.moveToNext()) ids.add(cursor.getString(0))
                }
                ids.forEachIndexed { index, id ->
                    db.execSQL(
                        "UPDATE `budget` SET `numero` = ? WHERE `id` = ?",
                        arrayOf(
                            BudgetNumberGenerator.format(
                                BusinessSettings.DEFAULT_PREFIX,
                                index + 1,
                            ),
                            id,
                        ),
                    )
                }
                val sequence = ids.size + 1
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_budget_numero` ON `budget` (`numero`)",
                )
                db.execSQL(
                    "UPDATE `business_settings` SET `siguiente_numero` = ? WHERE `id` = 1",
                    arrayOf(sequence),
                )
            }
        }
    }
}

/**
 * Migración v4→v5 (spec 010): respaldo JSON obligatorio, descarte de presupuestos,
 * esquema nuevo sin impuesto y reinicio de numeración. Si el respaldo falla, lanza
 * y Room revierte la transacción: no se descarta nada.
 */
class Migration4To5(private val backup: LegacyBudgetBackup) : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        backup.write(db)

        db.execSQL("DROP TABLE IF EXISTS `budget_item`")
        db.execSQL("DROP TABLE IF EXISTS `budget`")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `budget` (" +
                "`id` TEXT NOT NULL, " +
                "`cliente_id` TEXT NOT NULL, " +
                "`numero` TEXT NOT NULL DEFAULT '', " +
                "`estado` TEXT NOT NULL, " +
                "`fecha_emision_millis` INTEGER NOT NULL, " +
                "`fecha_envio_millis` INTEGER, " +
                "`fecha_vencimiento_millis` INTEGER, " +
                "`vigencia_dias` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_budget_numero` ON `budget` (`numero`)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `budget_item` (" +
                "`id` TEXT NOT NULL, " +
                "`budget_id` TEXT NOT NULL, " +
                "`catalog_item_id` TEXT NOT NULL, " +
                "`descripcion` TEXT NOT NULL, " +
                "`cantidad` INTEGER NOT NULL, " +
                "`costo_base_cents` INTEGER NOT NULL, " +
                "`ganancia_bps` INTEGER NOT NULL, " +
                "`descuento_bps` INTEGER NOT NULL, " +
                "`descuento_override` INTEGER NOT NULL, " +
                "`horas` INTEGER NOT NULL, " +
                "`tarifa_hora_cents` INTEGER NOT NULL, " +
                "`insumo_papeleria_cents` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )

        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `business_settings_new` (" +
                "`id` INTEGER NOT NULL, " +
                "`nombre` TEXT NOT NULL, " +
                "`identificacion_fiscal` TEXT NOT NULL, " +
                "`direccion` TEXT NOT NULL, " +
                "`telefono` TEXT NOT NULL, " +
                "`email` TEXT NOT NULL, " +
                "`moneda_codigo` TEXT NOT NULL, " +
                "`moneda_simbolo` TEXT NOT NULL, " +
                "`vigencia_dias` INTEGER NOT NULL, " +
                "`numero_prefijo` TEXT NOT NULL, " +
                "`siguiente_numero` INTEGER NOT NULL, " +
                "`ganancia_bps` INTEGER NOT NULL, " +
                "`descuento_bps` INTEGER NOT NULL, " +
                "`umbral_descuento` INTEGER NOT NULL, " +
                "`horas_default` INTEGER NOT NULL, " +
                "`tarifa_hora_default` INTEGER NOT NULL, " +
                "`insumo_papeleria_default` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "INSERT OR IGNORE INTO `business_settings_new` (" +
                "`id`, `nombre`, `identificacion_fiscal`, `direccion`, `telefono`, `email`, " +
                "`moneda_codigo`, `moneda_simbolo`, `vigencia_dias`, `numero_prefijo`, " +
                "`siguiente_numero`, `ganancia_bps`, `descuento_bps`, `umbral_descuento`, " +
                "`horas_default`, `tarifa_hora_default`, `insumo_papeleria_default`) " +
                "SELECT `id`, `nombre`, `identificacion_fiscal`, `direccion`, " +
                "`telefono`, `email`, `moneda_codigo`, `moneda_simbolo`, `vigencia_dias`, " +
                "`numero_prefijo`, " +
                "`siguiente_numero`, ?, ?, ?, 0, 0, 0 FROM `business_settings`",
            arrayOf<Any>(
                BusinessSettings.DEFAULT_GANANCIA_BPS,
                BusinessSettings.DEFAULT_DESCUENTO_BPS,
                BusinessSettings.DEFAULT_UMBRAL_DESCUENTO,
            ),
        )
        db.execSQL("DROP TABLE `business_settings`")
        db.execSQL("ALTER TABLE `business_settings_new` RENAME TO `business_settings`")
        db.execSQL("UPDATE `business_settings` SET `siguiente_numero` = 1 WHERE `id` = 1")
    }
}
