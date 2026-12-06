package com.kallpa.base.data

import com.kallpa.base.data.local.BudgetDao
import com.kallpa.base.data.local.BusinessSettingsDao
import com.kallpa.base.data.local.toDomain
import com.kallpa.base.data.local.toEntity
import com.kallpa.base.domain.BudgetNumberGenerator
import com.kallpa.base.domain.BusinessSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomBusinessSettingsRepository(
    private val dao: BusinessSettingsDao,
    private val budgetDao: BudgetDao,
) : BusinessSettingsRepository {
    override suspend fun get(): BusinessSettings = withContext(Dispatchers.IO) {
        dao.get()?.toDomain() ?: BusinessSettings.Default
    }

    override suspend fun save(settings: BusinessSettings) = withContext(Dispatchers.IO) {
        dao.save(settings.toEntity())
    }

    override suspend fun maxAssignedSequence(): Int = withContext(Dispatchers.IO) {
        budgetDao.numbers().mapNotNull(BudgetNumberGenerator::sequenceOf).maxOrNull() ?: 0
    }
}
