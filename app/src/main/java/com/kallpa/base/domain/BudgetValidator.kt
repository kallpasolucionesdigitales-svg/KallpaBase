package com.kallpa.base.domain

data class BudgetValidationResult(
    val isValid: Boolean,
    val clienteError: String? = null,
    val linesError: String? = null,
    val lineErrors: Map<String, String> = emptyMap(),
) {
    fun errorFor(lineId: String): String? = lineErrors[lineId]
}

/** Reglas de entrada del presupuesto antes de persistirlo (CA-4, CA-8 y CA-9). */
object BudgetValidator {
    const val CANTIDAD_ERROR = "La cantidad debe ser mayor a cero"
    const val PRECIO_ERROR = "El precio unitario no es válido"
    const val CLIENTE_ERROR = "Seleccione un cliente"
    const val LINES_ERROR = "Agregue al menos una línea"

    fun validate(
        budget: Budget,
        invalidPriceLineIds: Set<String> = emptySet(),
    ): BudgetValidationResult {
        val clienteError = budget.clienteId.takeIf { it.isBlank() }?.let { CLIENTE_ERROR }
        val linesError = budget.lines.takeIf { it.isEmpty() }?.let { LINES_ERROR }
        val lineErrors = budget.lines.mapNotNull { line ->
            val error = when {
                line.cantidad < 1 -> CANTIDAD_ERROR
                line.id in invalidPriceLineIds -> PRECIO_ERROR
                line.precioUnitarioManualCents?.let { it < 0 } == true -> PRECIO_ERROR
                else -> null
            }
            error?.let { line.id to it }
        }.toMap()
        return BudgetValidationResult(
            isValid = clienteError == null && linesError == null && lineErrors.isEmpty(),
            clienteError = clienteError,
            linesError = linesError,
            lineErrors = lineErrors,
        )
    }

    /** Un campo vacío es válido; un texto no numérico o negativo no lo es. */
    fun validateManualPrice(input: String): String? = when {
        input.isBlank() -> null
        CatalogPriceFormatter.parseCents(input) == null -> PRECIO_ERROR
        else -> null
    }
}
