package com.kallpa.base.data

import com.kallpa.base.domain.BusinessSettings

interface BusinessSettingsRepository {
    suspend fun get(): BusinessSettings
    suspend fun save(settings: BusinessSettings)
    suspend fun maxAssignedSequence(): Int
}

object EmptyBusinessSettingsRepository : BusinessSettingsRepository {
    override suspend fun get(): BusinessSettings = BusinessSettings.Default

    override suspend fun save(settings: BusinessSettings) = Unit

    override suspend fun maxAssignedSequence(): Int = 0
}
