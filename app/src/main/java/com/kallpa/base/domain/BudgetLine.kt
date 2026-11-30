package com.kallpa.base.domain

/**
 * Snapshot de un ítem del catálogo dentro de un presupuesto.
 * Las horas se guardan en centésimas (50 = 0,5 h) y los importes en céntimos.
 */
data class BudgetLine(
    val id: String,
    val catalogItemId: String,
    val descripcion: String,
    val cantidad: Int,
    val costoMaterialCents: Long,
    val costoInsumosCents: Long,
    val horasCents: Long,
    val tarifaHoraCents: Long,
    val gastosFijosPorHoraCents: Long,
    val margenGananciaBps: Int,
    val precioUnitarioManualCents: Long? = null,
)
