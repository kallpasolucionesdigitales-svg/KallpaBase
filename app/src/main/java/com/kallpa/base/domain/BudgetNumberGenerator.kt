package com.kallpa.base.domain

/** Formato de numeración de presupuestos: `<prefijo>-<secuencia>` con al menos 4 dígitos. */
object BudgetNumberGenerator {
    private const val MIN_DIGITS = 4

    fun format(prefix: String, sequence: Int): String {
        val safeSequence = sequence.coerceAtLeast(1)
        return "$prefix-${safeSequence.toString().padStart(MIN_DIGITS, '0')}"
    }

    /** Devuelve la secuencia de un número ya persistido, o `null` si no se puede interpretar. */
    fun sequenceOf(numero: String?): Int? = numero
        ?.substringAfterLast('-', missingDelimiterValue = "")
        ?.toIntOrNull()
        ?.takeIf { it >= 1 }
}
