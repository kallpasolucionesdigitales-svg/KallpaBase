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
    @ColumnInfo(name = "costo_material_cents") val costoMaterialCents: Long,
    @ColumnInfo(name = "costo_insumos_cents") val costoInsumosCents: Long,
    @ColumnInfo(name = "horas") val horasCents: Long,
    @ColumnInfo(name = "tarifa_hora_cents") val tarifaHoraCents: Long,
    @ColumnInfo(name = "gastos_fijos_hora_cents") val gastosFijosPorHoraCents: Long,
    @ColumnInfo(name = "margen_ganancia_bps") val margenGananciaBps: Int,
    @ColumnInfo(name = "precio_unitario_manual_cents") val precioUnitarioManualCents: Long? = null,
)

fun BudgetLine.toEntity(budgetId: String): BudgetItemEntity = BudgetItemEntity(
    id = id,
    budgetId = budgetId,
    catalogItemId = catalogItemId,
    descripcion = descripcion,
    cantidad = cantidad,
    costoMaterialCents = costoMaterialCents,
    costoInsumosCents = costoInsumosCents,
    horasCents = horasCents,
    tarifaHoraCents = tarifaHoraCents,
    gastosFijosPorHoraCents = gastosFijosPorHoraCents,
    margenGananciaBps = margenGananciaBps,
    precioUnitarioManualCents = precioUnitarioManualCents,
)

fun BudgetItemEntity.toDomain(): BudgetLine = BudgetLine(
    id = id,
    catalogItemId = catalogItemId,
    descripcion = descripcion,
    cantidad = cantidad,
    costoMaterialCents = costoMaterialCents,
    costoInsumosCents = costoInsumosCents,
    horasCents = horasCents,
    tarifaHoraCents = tarifaHoraCents,
    gastosFijosPorHoraCents = gastosFijosPorHoraCents,
    margenGananciaBps = margenGananciaBps,
    precioUnitarioManualCents = precioUnitarioManualCents,
)
