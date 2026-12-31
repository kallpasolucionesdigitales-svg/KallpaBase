package com.kallpa.base.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kallpa.base.domain.BudgetLine

@Entity(tableName = "budget_item")
data class BudgetItemEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "budget_id") val budgetId: String,
    @ColumnInfo(name = "catalog_item_id") val catalogItemId: String,
    val descripcion: String,
    val cantidad: Int,
    @ColumnInfo(name = "costo_base_cents") val costoBaseCents: Long,
    @ColumnInfo(name = "ganancia_bps") val gananciaBps: Int,
    @ColumnInfo(name = "descuento_bps") val descuentoBps: Int,
    @ColumnInfo(name = "descuento_override") val descuentoOverride: Boolean,
    @ColumnInfo(name = "horas") val horasCents: Long,
    @ColumnInfo(name = "tarifa_hora_cents") val tarifaHoraCents: Long,
    @ColumnInfo(name = "insumo_papeleria_cents") val insumoPapeleriaCents: Long,
)

fun BudgetLine.toEntity(budgetId: String): BudgetItemEntity = BudgetItemEntity(
    id = id,
    budgetId = budgetId,
    catalogItemId = catalogItemId,
    descripcion = descripcion,
    cantidad = cantidad,
    costoBaseCents = costoBaseCents,
    gananciaBps = gananciaBps,
    descuentoBps = descuentoBps,
    descuentoOverride = descuentoOverride,
    horasCents = horasCents,
    tarifaHoraCents = tarifaHoraCents,
    insumoPapeleriaCents = insumoPapeleriaCents,
)

fun BudgetItemEntity.toDomain(): BudgetLine = BudgetLine(
    id = id,
    catalogItemId = catalogItemId,
    descripcion = descripcion,
    cantidad = cantidad,
    costoBaseCents = costoBaseCents,
    gananciaBps = gananciaBps,
    descuentoBps = descuentoBps,
    descuentoOverride = descuentoOverride,
    horasCents = horasCents,
    tarifaHoraCents = tarifaHoraCents,
    insumoPapeleriaCents = insumoPapeleriaCents,
)
