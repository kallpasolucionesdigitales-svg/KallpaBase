package com.kallpa.base.testing

import com.kallpa.base.data.BudgetRepository
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetState

class FakeBudgetRepository : BudgetRepository {
    private val budgets = linkedMapOf<String, Budget>()

    override suspend fun list(): List<Budget> = budgets.values.toList()

    override suspend fun get(id: String): Budget? = budgets[id]

    override suspend fun save(budget: Budget) {
        budgets[budget.id] = budget
    }

    override suspend fun updateState(
        id: String,
        state: BudgetState,
        fechaEnvioMillis: Long?,
        fechaVencimientoMillis: Long?,
    ) {
        budgets[id]?.let { budget ->
            budgets[id] = budget.copy(
                estado = state,
                fechaEnvioMillis = fechaEnvioMillis,
                fechaVencimientoMillis = fechaVencimientoMillis,
            )
        }
    }
}
