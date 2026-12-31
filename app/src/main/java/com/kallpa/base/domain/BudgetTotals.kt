package com.kallpa.base.domain

/** Desglose de una línea según RF-4/RF-7 de la spec 010. */
data class BudgetLineTotals(
    val baseLineaCents: Long,
    val gananciaCents: Long,
    val manoObraCents: Long,
    val insumoCents: Long,
    val costoFijoCents: Long,
    val descuentoSobreProductoCents: Long,
    val descuentoSobreCostoFijoCents: Long,
    val descuentoTotalCents: Long,
    val totalLineaCents: Long,
)

/** Totales globales de la spec 010: sin impuesto; el descuento es por línea. */
data class BudgetTotals(
    val lines: List<BudgetLineTotals>,
    val baseTotalCents: Long,
    val gananciaTotalCents: Long,
    val costoFijoTotalCents: Long,
    val descuentoSobreProductoTotalCents: Long,
    val descuentoSobreCostoFijoTotalCents: Long,
    val descuentoTotalCents: Long,
    val totalPresupuestoCents: Long,
)
