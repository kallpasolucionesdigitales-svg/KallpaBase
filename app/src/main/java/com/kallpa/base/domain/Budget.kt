package com.kallpa.base.domain

/** Presupuesto persistido (spec 010). Sin descuento ni impuesto globales. */
data class Budget(
    val id: String,
    val clienteId: String,
    val numero: String = "",
    val estado: BudgetState = BudgetState.BORRADOR,
    val fechaEmisionMillis: Long,
    val fechaEnvioMillis: Long? = null,
    val fechaVencimientoMillis: Long? = null,
    val vigenciaDias: Int = DEFAULT_VIGENCIA_DIAS,
    val lines: List<BudgetLine> = emptyList(),
) {
    companion object {
        const val DEFAULT_VIGENCIA_DIAS = 7
    }
}
