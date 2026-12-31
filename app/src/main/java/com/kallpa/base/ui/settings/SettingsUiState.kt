package com.kallpa.base.ui.settings

import com.kallpa.base.domain.BusinessSettingsInput
import com.kallpa.base.domain.BusinessSettingsValidation

enum class SettingsField {
    NOMBRE,
    IDENTIFICACION,
    DIRECCION,
    TELEFONO,
    EMAIL,
    VIGENCIA,
    PREFIJO,
    SIGUIENTE,
    GANANCIA,
    DESCUENTO,
    UMBRAL,
    HORAS,
    TARIFA,
    INSUMO,
}

data class SettingsUiState(
    val isLoading: Boolean = true,
    val input: BusinessSettingsInput = BusinessSettingsInput(),
    val validation: BusinessSettingsValidation = BusinessSettingsValidation(),
    val isSaving: Boolean = false,
    val message: String? = null,
)
