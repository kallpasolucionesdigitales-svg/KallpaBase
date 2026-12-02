package com.kallpa.base.domain

/** Presupuesto persistido. Los porcentajes se guardan en puntos base (10 % = 1000). */
data class Budget(
    val id: String,
    val clienteId: String,
    val numero: String = "",
    val estado: BudgetState = BudgetState.BORRADOR,
    val fechaEmisionMillis: Long,
    val fechaEnvioMillis: Long? = null,
    val fechaVencimientoMillis: Long? = null,
    val vigenciaDias: Int = DEFAULT_VIGENCIA_DIAS,
    val descuentoGlobalBps: Int = 0,
    val impuestoGlobalBps: Int = 0,
    val lines: List<BudgetLine> = emptyList(),
) {
    companion object {
        const val DEFAULT_VIGENCIA_DIAS = 7
    }
}
