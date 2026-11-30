package com.kallpa.base.domain

import java.math.BigDecimal
import java.math.RoundingMode

/** Cálculo determinista de RF-4 a RF-6: importes en céntimos y porcentajes en puntos base. */
object BudgetCalculator {
    private const val BPS_DIVISOR = 10_000
    private const val HOURS_DIVISOR = 100

    fun calculate(budget: Budget): BudgetTotals {
        val lines = budget.lines.map(::calculateLine)
        val subtotal = lines.fold(0L) { acc, line -> acc + line.precioLineaCents }
        val descuento = percentage(subtotal, budget.descuentoGlobalBps)
        val baseImponible = subtotal - descuento
        val impuesto = percentage(baseImponible, budget.impuestoGlobalBps)
        return BudgetTotals(
            lines = lines,
            subtotalCents = subtotal,
            descuentoCents = descuento,
            impuestoCents = impuesto,
            montoFinalCents = baseImponible + impuesto,
        )
    }

    fun calculateLine(line: BudgetLine): BudgetLineTotals {
        val materiales = multiply(
            line.cantidad.toLong(),
            line.costoMaterialCents + line.costoInsumosCents,
        )
        val manoObra = scaledProduct(line.horasCents, line.tarifaHoraCents, HOURS_DIVISOR)
        val gastos = scaledProduct(line.horasCents, line.gastosFijosPorHoraCents, HOURS_DIVISOR)
        val costo = materiales + manoObra + gastos
        val ganancia = percentage(costo, line.margenGananciaBps)
        val precio = line.precioUnitarioManualCents
            ?.let { multiply(line.cantidad.toLong(), it) }
            ?: costo + ganancia
        val cantidadSegura = line.cantidad.coerceAtLeast(1)
        return BudgetLineTotals(
            materialesCents = materiales,
            manoObraCents = manoObra,
            gastosFijosCents = gastos,
            costoLineaCents = costo,
            gananciaCents = ganancia,
            precioLineaCents = precio,
            precioUnitarioCents = divide(precio, cantidadSegura),
            gananciaEsperadaCents = ganancia,
            precioBajoCosto =
            line.precioUnitarioManualCents?.let { it < divide(costo, cantidadSegura) }
                ?: false,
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
