package com.kallpa.base.ui.budgets

import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.CatalogPriceFormatter
import java.io.Serializable
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

enum class BudgetFormDialog { NONE, CLIENTES }

/** Borrador serializable: se conserva al rotar sin ViewModel (CA-17). */
data class BudgetFormDraft(
    val clienteId: String = "",
    val lines: List<BudgetLineDraft> = emptyList(),
    val descuentoText: String = "0",
    val impuestoText: String = "0",
    val vigenciaText: String = Budget.DEFAULT_VIGENCIA_DIAS.toString(),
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
    vigenciaDias = vigenciaText.trim().toIntOrNull() ?: 0,
    descuentoGlobalBps = percentToBps(descuentoText),
    impuestoGlobalBps = percentToBps(impuestoText),
    lines = lines.map(BudgetLineDraft::toDomain),
)

fun Budget.toDraft(): BudgetFormDraft = BudgetFormDraft(
    clienteId = clienteId,
    lines = lines.map(BudgetLine::toDraft),
    descuentoText = decimalText(descuentoGlobalBps.toLong(), 100),
    impuestoText = decimalText(impuestoGlobalBps.toLong(), 100),
    vigenciaText = vigenciaDias.toString(),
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

/** Guarda el formulario sobre el presupuesto original, conservando id, estado y fechas. */
fun BudgetFormDraft.applyTo(budget: Budget): Budget = toDomain(budget.id, budget.fechaEmisionMillis)
    .copy(
        estado = budget.estado,
        fechaEnvioMillis = budget.fechaEnvioMillis,
        fechaVencimientoMillis = budget.fechaVencimientoMillis,
    )

/** Copia del formulario como presupuesto nuevo, con un id nuevo por línea (CA-17). */
fun BudgetFormDraft.toNewBudget(id: String, fechaEmisionMillis: Long): Budget {
    val budget = toDomain(id, fechaEmisionMillis)
    return budget.copy(
        lines = budget.lines.map { it.copy(id = UUID.randomUUID().toString()) },
    )
}

/** Actualiza el snapshot desde el catálogo sin tocar cantidad ni precio manual. */
fun BudgetLineDraft.updatedFrom(item: CatalogItem?): BudgetLineDraft = when {
    item == null || !item.activo -> this
    else -> copy(
        descripcion = item.descripcion,
        costoMaterialCents = item.costoMaterialCents,
        costoInsumosCents = item.costoInsumosCents,
        horasText = decimalText(item.horasCents, 100),
        tarifaHoraText = CatalogPriceFormatter.format(item.tarifaHoraCents).removePrefix("$"),
        gastosFijosPorHoraCents = item.gastosFijosPorHoraCents,
        margenGananciaBps = item.margenGananciaBps,
    )
}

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
