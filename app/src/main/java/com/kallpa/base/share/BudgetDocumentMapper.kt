package com.kallpa.base.share

import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetCalculator
import com.kallpa.base.domain.CatalogPriceFormatter

/** Construye los datos del documento con el mismo cálculo que el detalle (CA-11). */
fun budgetDocumentData(budget: Budget, clienteNombre: String): BudgetDocumentData {
    val totals = BudgetCalculator.calculate(budget)
    return BudgetDocumentData(
        cliente = clienteNombre,
        lineas = budget.lines.mapIndexed { index, line ->
            val lineTotals = totals.lines.getOrNull(index)
            val price = lineTotals?.precioLineaCents
                ?.let(CatalogPriceFormatter::format)
                .orEmpty()
            "${line.descripcion} x ${line.cantidad}: $price"
        },
        subtotal = CatalogPriceFormatter.format(totals.subtotalCents),
        descuento = CatalogPriceFormatter.format(totals.descuentoCents),
        impuesto = CatalogPriceFormatter.format(totals.impuestoCents),
        montoFinal = CatalogPriceFormatter.format(totals.montoFinalCents),
        estado = budget.estado.label,
        vigencia = "${budget.vigenciaDias} días",
    )
}
