package com.kallpa.base.domain

/**
 * Snapshot de un ítem del catálogo dentro de un presupuesto (spec 010).
 * El costo unitario es [costoBaseCents], tomado de `CatalogItem.precioBaseCents`.
 * Las horas se guardan en centésimas (50 = 0,5 h) y los importes en céntimos.
 * Los porcentajes se guardan en puntos base (30 % = 3000).
 */
data class BudgetLine(
    val id: String,
    val catalogItemId: String,
    val descripcion: String,
    val cantidad: Int,
    val costoBaseCents: Long,
    val gananciaBps: Int = 0,
    val descuentoBps: Int = 0,
    val descuentoOverride: Boolean = false,
    val horasCents: Long = 0L,
    val tarifaHoraCents: Long = 0L,
    val insumoPapeleriaCents: Long = 0L,
)
