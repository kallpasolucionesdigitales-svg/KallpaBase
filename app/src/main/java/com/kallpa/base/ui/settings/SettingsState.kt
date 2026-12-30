package com.kallpa.base.ui.settings

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kallpa.base.data.BusinessSettingsRepository
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.BusinessSettingsInput
import com.kallpa.base.domain.BusinessSettingsValidation
import com.kallpa.base.domain.BusinessSettingsValidator
import com.kallpa.base.domain.CurrencyOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class SettingsState internal constructor(
    private val repository: BusinessSettingsRepository,
    private val scope: CoroutineScope,
    private val initialInput: BusinessSettingsInput? = null,
    private val onInputChange: (BusinessSettingsInput) -> Unit = {},
    private val onSaved: (BusinessSettings) -> Unit = {},
) {
    var uiState by mutableStateOf(SettingsUiState(input = initialInput ?: BusinessSettingsInput()))
        private set

    private var maxAssignedSequence = 0

    fun load() {
        scope.launch {
            maxAssignedSequence = runCatching { repository.maxAssignedSequence() }.getOrDefault(0)
            if (uiState.isLoading && initialInput == null) {
                val settings = repository.get()
                setInput(BusinessSettingsValidator.toInput(settings))
            }
            uiState = uiState.copy(isLoading = false)
        }
    }

    fun onFieldChange(field: SettingsField, value: String) {
        setInput(updateField(uiState.input, field, value))
        uiState = uiState.copy(validation = BusinessSettingsValidation(), message = null)
    }

    fun onCurrencyChange(moneda: CurrencyOption) {
        setInput(uiState.input.copy(moneda = moneda))
        uiState = uiState.copy(message = null)
    }

    fun save() {
        if (uiState.isSaving) return
        val input = uiState.input
        val validation = BusinessSettingsValidator.validate(input, maxAssignedSequence)
        uiState = uiState.copy(validation = validation)
        if (!validation.isValid) return
        uiState = uiState.copy(isSaving = true, message = null)
        scope.launch {
            val settings = BusinessSettingsValidator.toSettings(input)
            runCatching { repository.save(settings) }
                .onSuccess {
                    setInput(BusinessSettingsValidator.toInput(settings))
                    uiState = uiState.copy(
                        isSaving = false,
                        message = "Configuración guardada",
                    )
                    onSaved(settings)
                }
                .onFailure {
                    uiState = uiState.copy(
                        isSaving = false,
                        message = "No se pudo guardar la configuración",
                    )
                }
        }
    }

    fun cancel() {
        if (uiState.isSaving) return
        scope.launch {
            val settings = repository.get()
            setInput(BusinessSettingsValidator.toInput(settings))
            uiState = uiState.copy(
                validation = BusinessSettingsValidation(),
                message = null,
            )
        }
    }

    private fun setInput(input: BusinessSettingsInput) {
        uiState = uiState.copy(input = input)
        onInputChange(input)
    }
}

private typealias FieldSetter = BusinessSettingsInput.(String) -> BusinessSettingsInput

private val fieldSetters: Map<SettingsField, FieldSetter> = mapOf(
    SettingsField.NOMBRE to { copy(nombre = it) },
    SettingsField.IDENTIFICACION to { copy(identificacionFiscal = it) },
    SettingsField.DIRECCION to { copy(direccion = it) },
    SettingsField.TELEFONO to { copy(telefono = it) },
    SettingsField.EMAIL to { copy(email = it) },
    SettingsField.VIGENCIA to { copy(vigenciaText = it) },
    SettingsField.PREFIJO to { copy(prefijo = it) },
    SettingsField.SIGUIENTE to { copy(siguienteNumeroText = it) },
    SettingsField.GANANCIA to { copy(gananciaText = it) },
    SettingsField.DESCUENTO to { copy(descuentoText = it) },
    SettingsField.UMBRAL to { copy(umbralText = it) },
    SettingsField.HORAS to { copy(horasText = it) },
    SettingsField.TARIFA to { copy(tarifaHoraText = it) },
    SettingsField.INSUMO to { copy(insumoText = it) },
)

private fun updateField(
    input: BusinessSettingsInput,
    field: SettingsField,
    value: String,
): BusinessSettingsInput = fieldSetters.getValue(field).invoke(input, value)
