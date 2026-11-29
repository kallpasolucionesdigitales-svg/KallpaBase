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
)

fun CatalogItem.toEntity(): CatalogItemEntity = CatalogItemEntity(
    id = id,
    descripcion = descripcion,
    precioBaseCents = precioBaseCents,
    activo = activo,
)

fun CatalogItemEntity.toDomain(): CatalogItem = CatalogItem(
    id = id,
    descripcion = descripcion,
    precioBaseCents = precioBaseCents,
    activo = activo,
)
