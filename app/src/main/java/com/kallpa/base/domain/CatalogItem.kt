package com.kallpa.base.domain

data class CatalogItem(
    val id: String,
    val descripcion: String,
    val precioBaseCents: Long,
    val activo: Boolean = true,
)
