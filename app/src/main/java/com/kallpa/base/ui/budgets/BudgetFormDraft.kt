package com.kallpa.base.ui.budgets

import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.CatalogPriceFormatter
import java.io.Serializable
import java.math.BigDecimal
import java.math.RoundingMode

enum class BudgetFormDialog { NONE, CLIENTES }

/** Borrador serializable: se conserva al rotar sin ViewModel (CA-17). */
data class BudgetFormDraft(
    val clienteId: String = "",
    val lines: List<BudgetLineDraft> = emptyList(),
    val descuentoText: String = "0",
    val impuestoText: String = "0",
    val vigenciaDias: Int = Budget.DEFAULT_VIGENCIA_DIAS,
    val dialog: BudgetFormDialog = BudgetFormDialog.NONE,
) : Serializable {
    private companion object {
        const val serialVersionUID: Long = 1L
    }
}

data class BudgetLineDraft(
    val id: String,
    val catalogItemId: String,
    val descripcion: String,
    val cantidadText: String = "1",
    val costoMaterialCents: Long = 0L,
    val costoInsumosCents: Long = 0L,
    val horasText: String = "0",
    val tarifaHoraText: String = "0",
    val gastosFijosPorHoraCents: Long = 0L,
    val margenGananciaBps: Int = 0,
    val precioManualText: String = "",
) : Serializable {
    private companion object {
        const val serialVersionUID: Long = 1L
    }
}

fun CatalogItem.toDraftLine(id: String): BudgetLineDraft = BudgetLineDraft(
    id = id,
    catalogItemId = this.id,
    descripcion = descripcion,
    costoMaterialCents = costoMaterialCents,
    costoInsumosCents = costoInsumosCents,
    horasText = decimalText(horasCents, 100),
    tarifaHoraText = CatalogPriceFormatter.format(tarifaHoraCents).removePrefix("$"),
    gastosFijosPorHoraCents = gastosFijosPorHoraCents,
    margenGananciaBps = margenGananciaBps,
)

fun BudgetFormDraft.toDomain(id: String, fechaEmisionMillis: Long): Budget = Budget(
    id = id,
    clienteId = clienteId.trim(),
    fechaEmisionMillis = fechaEmisionMillis,
    vigenciaDias = vigenciaDias.coerceAtLeast(1),
    descuentoGlobalBps = percentToBps(descuentoText),
    impuestoGlobalBps = percentToBps(impuestoText),
    lines = lines.map(BudgetLineDraft::toDomain),
)

fun Budget.toDraft(): BudgetFormDraft = BudgetFormDraft(
    clienteId = clienteId,
    lines = lines.map(BudgetLine::toDraft),
    descuentoText = decimalText(descuentoGlobalBps.toLong(), 100),
    impuestoText = decimalText(impuestoGlobalBps.toLong(), 100),
    vigenciaDias = vigenciaDias,
)

private fun BudgetLineDraft.toDomain(): BudgetLine = BudgetLine(
    id = id,
    catalogItemId = catalogItemId,
    descripcion = descripcion,
    cantidad = cantidadText.trim().toIntOrNull() ?: 0,
    costoMaterialCents = costoMaterialCents,
    costoInsumosCents = costoInsumosCents,
    horasCents = decimalToUnits(horasText, 100),
    tarifaHoraCents = CatalogPriceFormatter.parseCents(tarifaHoraText) ?: 0L,
    gastosFijosPorHoraCents = gastosFijosPorHoraCents,
    margenGananciaBps = margenGananciaBps,
    precioUnitarioManualCents = CatalogPriceFormatter.parseCents(precioManualText),
)

private fun BudgetLine.toDraft(): BudgetLineDraft = BudgetLineDraft(
    id = id,
    catalogItemId = catalogItemId,
    descripcion = descripcion,
    cantidadText = cantidad.toString(),
    costoMaterialCents = costoMaterialCents,
    costoInsumosCents = costoInsumosCents,
    horasText = decimalText(horasCents, 100),
    tarifaHoraText = CatalogPriceFormatter.format(tarifaHoraCents).removePrefix("$"),
    gastosFijosPorHoraCents = gastosFijosPorHoraCents,
    margenGananciaBps = margenGananciaBps,
    precioManualText = precioUnitarioManualCents?.let {
        CatalogPriceFormatter.format(it).removePrefix("$")
    }.orEmpty(),
)

private fun percentToBps(input: String): Int = decimalToUnits(input, 100).toInt()

private fun decimalToUnits(input: String, units: Int): Long = runCatching {
    BigDecimal(input.trim())
        .multiply(BigDecimal(units))
        .setScale(0, RoundingMode.HALF_UP)
        .longValueExact()
        .coerceAtLeast(0L)
}.getOrDefault(0L)

private fun decimalText(units: Long, divisor: Int): String = BigDecimal(units)
    .divide(BigDecimal(divisor), 2, RoundingMode.HALF_UP)
    .toString()
    .trimEnd('0')
    .trimEnd('.')
    .ifEmpty { "0" }
