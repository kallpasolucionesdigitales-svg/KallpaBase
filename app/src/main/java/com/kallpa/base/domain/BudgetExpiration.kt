package com.kallpa.base.domain

/** RF-8: solo un presupuesto `enviado` puede vencer, y solo al superar su fecha de vencimiento. */
object BudgetExpiration {
    fun isExpired(budget: Budget, nowMillis: Long): Boolean =
        budget.estado == BudgetState.ENVIADO &&
            budget.fechaVencimientoMillis?.let { nowMillis >= it } == true

    fun apply(budget: Budget, nowMillis: Long): Budget =
        if (isExpired(budget, nowMillis)) budget.copy(estado = BudgetState.VENCIDO) else budget
}
