package com.kallpa.base.domain

/** Desglose de una línea: G, H, I, J, ganancia, K y L de RF-4/RF-5. */
data class BudgetLineTotals(
    val materialesCents: Long,
    val manoObraCents: Long,
    val gastosFijosCents: Long,
    val costoLineaCents: Long,
    val gananciaCents: Long,
    val precioLineaCents: Long,
    val precioUnitarioCents: Long,
    val gananciaEsperadaCents: Long,
    val precioBajoCosto: Boolean,
)

/** Totales globales de RF-6: descuento antes de impuesto. */
data class BudgetTotals(
    val lines: List<BudgetLineTotals>,
    val subtotalCents: Long,
    val descuentoCents: Long,
    val impuestoCents: Long,
    val montoFinalCents: Long,
)
