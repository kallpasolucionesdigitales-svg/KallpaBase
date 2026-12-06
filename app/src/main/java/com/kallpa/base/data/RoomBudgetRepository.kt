package com.kallpa.base.data

import com.kallpa.base.data.local.BudgetDao
import com.kallpa.base.data.local.toDomain
import com.kallpa.base.data.local.toEntity
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetClock
import com.kallpa.base.domain.BudgetExpiration
import com.kallpa.base.domain.BudgetState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomBudgetRepository(private val dao: BudgetDao, private val clock: BudgetClock) :
    BudgetRepository {
    override suspend fun list(): List<Budget> = withContext(Dispatchers.IO) {
        dao.listBudgets().map { entity ->
            expireIfNeeded(entity.toDomain(dao.itemsFor(entity.id).map { it.toDomain() }))
        }
    }

    override suspend fun get(id: String): Budget? = withContext(Dispatchers.IO) {
        dao.getBudget(id)?.let { entity ->
            expireIfNeeded(entity.toDomain(dao.itemsFor(entity.id).map { it.toDomain() }))
        }
    }

    override suspend fun save(budget: Budget) = withContext(Dispatchers.IO) {
        val entity = budget.toEntity()
        val items = budget.lines.map { it.toEntity(budget.id) }
        if (budget.numero.isBlank()) {
            dao.saveNewBudget(entity, items)
        } else {
            dao.saveBudget(entity, items)
        }
    }

    override suspend fun updateState(
        id: String,
        state: BudgetState,
        fechaEnvioMillis: Long?,
        fechaVencimientoMillis: Long?,
    ) = withContext(Dispatchers.IO) {
        dao.updateState(id, state.name, fechaEnvioMillis, fechaVencimientoMillis)
    }

    private suspend fun expireIfNeeded(budget: Budget): Budget {
        val expired = BudgetExpiration.apply(budget, clock.nowMillis())
        if (expired.estado != budget.estado) {
            dao.updateState(
                budget.id,
                expired.estado.name,
                budget.fechaEnvioMillis,
                budget.fechaVencimientoMillis,
            )
        }
        return expired
    }
}
