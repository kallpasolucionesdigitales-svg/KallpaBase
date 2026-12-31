package com.kallpa.base.domain

import java.math.BigDecimal
import java.math.RoundingMode

/** Cálculo determinista de la spec 010: importes en céntimos y porcentajes en puntos base. */
object BudgetCalculator {
    private const val BPS_DIVISOR = 10_000
    private const val HOURS_DIVISOR = 100

    fun calculate(budget: Budget): BudgetTotals {
        val lines = budget.lines.map(::calculateLine)
        return BudgetTotals(
            lines = lines,
            baseTotalCents = lines.sumOf { it.baseLineaCents },
            gananciaTotalCents = lines.sumOf { it.gananciaCents },
            costoFijoTotalCents = lines.sumOf { it.costoFijoCents },
            descuentoSobreProductoTotalCents = lines.sumOf { it.descuentoSobreProductoCents },
            descuentoSobreCostoFijoTotalCents = lines.sumOf { it.descuentoSobreCostoFijoCents },
            descuentoTotalCents = lines.sumOf { it.descuentoTotalCents },
            totalPresupuestoCents = lines.sumOf { it.totalLineaCents },
        )
    }

    fun calculateLine(line: BudgetLine): BudgetLineTotals {
        val base = multiply(line.cantidad.toLong(), line.costoBaseCents)
        val ganancia = percentage(base, line.gananciaBps)
        val conGanancia = base + ganancia
        val manoObra = scaledProduct(line.horasCents, line.tarifaHoraCents, HOURS_DIVISOR)
        val insumo = line.insumoPapeleriaCents
        val costoFijo = manoObra + insumo
        val descuentoProducto = percentage(conGanancia, line.descuentoBps)
        val descuentoCostoFijo = percentage(costoFijo, line.descuentoBps)
        val descuentoTotal = descuentoProducto + descuentoCostoFijo
        val total = conGanancia + costoFijo - descuentoTotal
        return BudgetLineTotals(
            baseLineaCents = base,
            gananciaCents = ganancia,
            manoObraCents = manoObra,
            insumoCents = insumo,
            costoFijoCents = costoFijo,
            descuentoSobreProductoCents = descuentoProducto,
            descuentoSobreCostoFijoCents = descuentoCostoFijo,
            descuentoTotalCents = descuentoTotal,
            totalLineaCents = total,
        )
    }

    private fun percentage(value: Long, bps: Int): Long =
        divide(multiply(value, bps.toLong()), BPS_DIVISOR)

    private fun scaledProduct(left: Long, right: Long, divisor: Int): Long =
        divide(multiply(left, right), divisor)

    private fun multiply(left: Long, right: Long): Long =
        BigDecimal(left).multiply(BigDecimal(right)).longValueExact()

    private fun divide(value: Long, divisor: Int): Long = BigDecimal(value)
        .divide(BigDecimal(divisor), RoundingMode.HALF_UP)
        .longValueExact()
}
