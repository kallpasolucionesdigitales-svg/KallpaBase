package com.kallpa.base.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kallpa.base.domain.CatalogItem

@Entity(tableName = "catalog_item")
data class CatalogItemEntity(
    @PrimaryKey val id: String,
    val descripcion: String,
    @ColumnInfo(name = "precio_base_cents") val precioBaseCents: Long,
    @ColumnInfo(name = "activo", defaultValue = "1") val activo: Boolean = true,
    @ColumnInfo(
        name = "costo_material_cents",
        defaultValue = "0",
    ) val costoMaterialCents: Long = 0L,
    @ColumnInfo(name = "costo_insumos_cents", defaultValue = "0") val costoInsumosCents: Long = 0L,
    @ColumnInfo(name = "horas", defaultValue = "0") val horasCents: Long = 0L,
    @ColumnInfo(
        name = "tarifa_hora_cents",
        defaultValue = "250000",
    ) val tarifaHoraCents: Long = 250_000L,
    @ColumnInfo(name = "gastos_fijos_hora_cents", defaultValue = "50000")
    val gastosFijosPorHoraCents: Long = 50_000L,
    @ColumnInfo(name = "margen_ganancia_bps", defaultValue = "0") val margenGananciaBps: Int = 0,
)

fun CatalogItem.toEntity(): CatalogItemEntity = CatalogItemEntity(
    id = id,
    descripcion = descripcion,
    precioBaseCents = precioBaseCents,
    activo = activo,
    costoMaterialCents = costoMaterialCents,
    costoInsumosCents = costoInsumosCents,
    horasCents = horasCents,
    tarifaHoraCents = tarifaHoraCents,
    gastosFijosPorHoraCents = gastosFijosPorHoraCents,
    margenGananciaBps = margenGananciaBps,
)

fun CatalogItemEntity.toDomain(): CatalogItem = CatalogItem(
    id = id,
    descripcion = descripcion,
    precioBaseCents = precioBaseCents,
    activo = activo,
    costoMaterialCents = costoMaterialCents,
    costoInsumosCents = costoInsumosCents,
    horasCents = horasCents,
    tarifaHoraCents = tarifaHoraCents,
    gastosFijosPorHoraCents = gastosFijosPorHoraCents,
    margenGananciaBps = margenGananciaBps,
)
