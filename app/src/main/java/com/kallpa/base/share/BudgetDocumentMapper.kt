package com.kallpa.base.share

import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetCalculator
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.MoneyFormatter

/** Construye los datos del documento con el mismo cálculo que el detalle (spec 010). */
fun budgetDocumentData(
    budget: Budget,
    clienteNombre: String,
    settings: BusinessSettings = BusinessSettings.Default,
    moneyFormatter: MoneyFormatter = settings.moneyFormatter(),
): BudgetDocumentData {
    val totals = BudgetCalculator.calculate(budget)
    return BudgetDocumentData(
        emisorNombre = settings.nombre,
        emisorIdentificacion = settings.identificacionFiscal,
        emisorTelefono = settings.telefono,
        emisorEmail = settings.email,
        numero = budget.numero,
        cliente = clienteNombre,
        lineas = budget.lines.mapIndexed { index, line ->
            val lineTotals = totals.lines.getOrNull(index)
            val price = lineTotals?.totalLineaCents
                ?.let(moneyFormatter::format)
                .orEmpty()
            "${line.descripcion} x ${line.cantidad}: $price"
        },
        base = moneyFormatter.format(totals.baseTotalCents),
        ganancia = moneyFormatter.format(totals.gananciaTotalCents),
        costosFijos = moneyFormatter.format(totals.costoFijoTotalCents),
        descuento = moneyFormatter.format(totals.descuentoTotalCents),
        total = moneyFormatter.format(totals.totalPresupuestoCents),
        estado = budget.estado.label,
        vigencia = "${budget.vigenciaDias} días",
    )
}
