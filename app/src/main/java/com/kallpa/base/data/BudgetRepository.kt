package com.kallpa.base.data

import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetState

interface BudgetRepository {
    suspend fun list(): List<Budget>
    suspend fun get(id: String): Budget?
    suspend fun save(budget: Budget)
    suspend fun updateState(
        id: String,
        state: BudgetState,
        fechaEnvioMillis: Long?,
        fechaVencimientoMillis: Long?,
    )
}

object EmptyBudgetRepository : BudgetRepository {
    override suspend fun list(): List<Budget> = emptyList()
    override suspend fun get(id: String): Budget? = null
    override suspend fun save(budget: Budget) = Unit
    override suspend fun updateState(
        id: String,
        state: BudgetState,
        fechaEnvioMillis: Long?,
        fechaVencimientoMillis: Long?,
    ) = Unit
}
