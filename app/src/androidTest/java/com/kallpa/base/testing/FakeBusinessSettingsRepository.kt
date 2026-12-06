package com.kallpa.base.testing

import com.kallpa.base.data.BusinessSettingsRepository
import com.kallpa.base.domain.BusinessSettings

class FakeBusinessSettingsRepository(
    var settings: BusinessSettings = BusinessSettings.Default,
    var maxSequence: Int = 0,
    var failSave: Boolean = false,
) : BusinessSettingsRepository {
    var savedSettings: BusinessSettings? = null
        private set

    override suspend fun get(): BusinessSettings = settings

    override suspend fun save(settings: BusinessSettings) {
        if (failSave) error("fallo de guardado simulado")
        this.settings = settings
        savedSettings = settings
    }

    override suspend fun maxAssignedSequence(): Int = maxSequence
}
