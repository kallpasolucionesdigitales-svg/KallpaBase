package com.kallpa.base.ui.budgets

import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.CatalogPriceFormatter
import com.kallpa.base.domain.MoneyFormatter
import java.io.Serializable
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

enum class BudgetFormDialog { NONE, CLIENTES }

/** Borrador serializable: se conserva al rotar sin ViewModel (CA-10, spec 010). */
data class BudgetFormDraft(
    val clienteId: String = "",
    val lines: List<BudgetLineDraft> = emptyList(),
    val vigenciaText: String = Budget.DEFAULT_VIGENCIA_DIAS.toString(),
    val dialog: BudgetFormDialog = BudgetFormDialog.NONE,
) : Serializable {
    companion object {
        private const val serialVersionUID: Long = 1L

        /** Formulario nuevo con vigencia precargada desde la configuración (RF-9). */
        fun newFrom(settings: BusinessSettings, clienteId: String): BudgetFormDraft =
            BudgetFormDraft(
                clienteId = clienteId,
                vigenciaText = settings.vigenciaDias.toString(),
            )
    }
}

data class BudgetLineDraft(
    val id: String,
    val catalogItemId: String,
    val descripcion: String,
    val cantidadText: String = "1",
    val costoBaseCents: Long = 0L,
    val gananciaText: String = "0",
    val descuentoText: String = "0",
    val descuentoOverride: Boolean = false,
    val horasText: String = "0",
    val tarifaHoraText: String = "0",
    val insumoText: String = "0",
) : Serializable {
    private companion object {
        const val serialVersionUID: Long = 1L
    }
}

fun CatalogItem.toDraftLine(
    id: String,
    settings: BusinessSettings,
    moneyFormatter: MoneyFormatter = MoneyFormatter.Default,
): BudgetLineDraft = BudgetLineDraft(
    id = id,
    catalogItemId = this.id,
    descripcion = descripcion,
    costoBaseCents = precioBaseCents,
    gananciaText = settings.gananciaPorcentajeText(),
    descuentoText = "0",
    descuentoOverride = false,
    horasText = decimalText(settings.horasDefaultCents, 100),
    tarifaHoraText = moneyFormatter.formatPlain(settings.tarifaHoraDefaultCents),
    insumoText = moneyFormatter.formatPlain(settings.insumoPapeleriaDefaultCents),
)

fun BudgetFormDraft.toDomain(id: String, fechaEmisionMillis: Long): Budget = Budget(
    id = id,
    clienteId = clienteId.trim(),
    fechaEmisionMillis = fechaEmisionMillis,
    vigenciaDias = vigenciaText.trim().toIntOrNull() ?: 0,
    lines = lines.map(BudgetLineDraft::toDomain),
)

fun Budget.toDraft(moneyFormatter: MoneyFormatter = MoneyFormatter.Default): BudgetFormDraft =
    BudgetFormDraft(
        clienteId = clienteId,
        lines = lines.map { it.toDraft(moneyFormatter) },
        vigenciaText = vigenciaDias.toString(),
    )

private fun BudgetLineDraft.toDomain(): BudgetLine = BudgetLine(
    id = id,
    catalogItemId = catalogItemId,
    descripcion = descripcion,
    cantidad = cantidadText.trim().toIntOrNull() ?: 0,
    costoBaseCents = costoBaseCents,
    gananciaBps = percentToBps(gananciaText),
    descuentoBps = percentToBps(descuentoText),
    descuentoOverride = descuentoOverride,
    horasCents = decimalToUnits(horasText, 100),
    tarifaHoraCents = CatalogPriceFormatter.parseCents(tarifaHoraText) ?: 0L,
    insumoPapeleriaCents = CatalogPriceFormatter.parseCents(insumoText) ?: 0L,
)

/** Guarda el formulario sobre el presupuesto original, conservando id, número, estado y fechas. */
fun BudgetFormDraft.applyTo(budget: Budget): Budget = toDomain(budget.id, budget.fechaEmisionMillis)
    .copy(
        numero = budget.numero,
        estado = budget.estado,
        fechaEnvioMillis = budget.fechaEnvioMillis,
        fechaVencimientoMillis = budget.fechaVencimientoMillis,
    )

/** Copia del formulario como presupuesto nuevo, con un id nuevo por línea. */
fun BudgetFormDraft.toNewBudget(id: String, fechaEmisionMillis: Long): Budget {
    val budget = toDomain(id, fechaEmisionMillis)
    return budget.copy(
        lines = budget.lines.map { it.copy(id = UUID.randomUUID().toString()) },
    )
}

/** Actualiza el snapshot desde el catálogo sin tocar cantidad, ganancia, descuento ni costos fijos. */
fun BudgetLineDraft.updatedFrom(item: CatalogItem?): BudgetLineDraft = when {
    item == null || !item.activo -> this
    else -> copy(descripcion = item.descripcion, costoBaseCents = item.precioBaseCents)
}

private fun BudgetLine.toDraft(moneyFormatter: MoneyFormatter): BudgetLineDraft = BudgetLineDraft(
    id = id,
    catalogItemId = catalogItemId,
    descripcion = descripcion,
    cantidadText = cantidad.toString(),
    costoBaseCents = costoBaseCents,
    gananciaText = decimalText(gananciaBps.toLong(), 100),
    descuentoText = decimalText(descuentoBps.toLong(), 100),
    descuentoOverride = descuentoOverride,
    horasText = decimalText(horasCents, 100),
    tarifaHoraText = moneyFormatter.formatPlain(tarifaHoraCents),
    insumoText = moneyFormatter.formatPlain(insumoPapeleriaCents),
)

private fun percentToBps(input: String): Int = decimalToUnits(input, 100).toInt()

private fun decimalToUnits(input: String, units: Int): Long = runCatching {
    BigDecimal(input.trim())
        .multiply(BigDecimal(units))
        .setScale(0, RoundingMode.HALF_UP)
        .longValueExact()
}.getOrDefault(0L)

private fun decimalText(units: Long, divisor: Int): String = BigDecimal(units)
    .divide(BigDecimal(divisor), 2, RoundingMode.HALF_UP)
    .toString()
    .trimEnd('0')
    .trimEnd('.')
    .ifEmpty { "0" }
