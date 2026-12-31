package com.kallpa.base.domain

data class BudgetValidationResult(
    val isValid: Boolean,
    val clienteError: String? = null,
    val linesError: String? = null,
    val vigenciaError: String? = null,
    val lineErrors: Map<String, String> = emptyMap(),
) {
    fun errorFor(lineId: String): String? = lineErrors[lineId]
}

/** Reglas de entrada del presupuesto antes de persistirlo (spec 010). */
object BudgetValidator {
    const val CANTIDAD_ERROR = "La cantidad debe ser mayor a cero"
    const val CLIENTE_ERROR = "Seleccione un cliente"
    const val LINES_ERROR = "Agregue al menos una línea"
    const val VIGENCIA_ERROR = "La vigencia debe ser mayor a cero"
    const val PORCENTAJE_ERROR = "El porcentaje debe estar entre 0 y 100"
    const val HORAS_ERROR = "Las horas no pueden ser negativas"
    const val IMPORTE_ERROR = "El importe no es válido"

    fun validate(budget: Budget): BudgetValidationResult {
        val clienteError = budget.clienteId.takeIf { it.isBlank() }?.let { CLIENTE_ERROR }
        val linesError = budget.lines.takeIf { it.isEmpty() }?.let { LINES_ERROR }
        val vigenciaError = validateVigencia(budget.vigenciaDias)
        val lineErrors = budget.lines.mapNotNull { line ->
            validateLine(line)?.let { line.id to it }
        }.toMap()
        return BudgetValidationResult(
            isValid = clienteError == null &&
                linesError == null &&
                vigenciaError == null &&
                lineErrors.isEmpty(),
            clienteError = clienteError,
            linesError = linesError,
            vigenciaError = vigenciaError,
            lineErrors = lineErrors,
        )
    }

    internal fun validateLine(line: BudgetLine): String? = when {
        line.cantidad < 1 -> CANTIDAD_ERROR
        line.gananciaBps !in 0..10_000 -> PORCENTAJE_ERROR
        line.descuentoBps !in 0..10_000 -> PORCENTAJE_ERROR
        line.horasCents < 0 -> HORAS_ERROR
        line.costoBaseCents < 0 ||
            line.tarifaHoraCents < 0 ||
            line.insumoPapeleriaCents < 0 -> IMPORTE_ERROR
        else -> null
    }

    fun validateVigencia(dias: Int): String? = if (dias < 1) VIGENCIA_ERROR else null
}
