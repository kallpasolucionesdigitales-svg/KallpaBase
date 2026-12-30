package com.kallpa.base.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kallpa.base.data.BusinessSettingsRepository
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CurrencyOption

@Composable
fun SettingsScreen(
    repository: BusinessSettingsRepository,
    onSaved: (BusinessSettings) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state = rememberSettingsState(repository, onSaved)
    SettingsContent(
        uiState = state.uiState,
        onFieldChange = state::onFieldChange,
        onCurrencyChange = state::onCurrencyChange,
        onSave = state::save,
        onCancel = state::cancel,
        modifier = modifier,
    )
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    onFieldChange: (SettingsField, String) -> Unit,
    onCurrencyChange: (CurrencyOption) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = uiState.input
    val validation = uiState.validation

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Configuración", style = MaterialTheme.typography.headlineMedium)
        if (uiState.isLoading) {
            Text("Cargando configuración...")
            return@Column
        }

        SectionTitle("Datos del negocio")
        SettingField(
            label = "Nombre o razón social",
            value = input.nombre,
            error = validation.nombreError,
            description = "Nombre o razón social",
            onValueChange = { onFieldChange(SettingsField.NOMBRE, it) },
        )
        SettingField(
            label = "Identificación fiscal",
            value = input.identificacionFiscal,
            error = validation.identificacionError,
            description = "Identificación fiscal",
            onValueChange = { onFieldChange(SettingsField.IDENTIFICACION, it) },
        )
        SettingField(
            label = "Dirección",
            value = input.direccion,
            error = validation.direccionError,
            description = "Dirección",
            onValueChange = { onFieldChange(SettingsField.DIRECCION, it) },
        )
        SettingField(
            label = "Teléfono",
            value = input.telefono,
            error = validation.telefonoError,
            description = "Teléfono",
            onValueChange = { onFieldChange(SettingsField.TELEFONO, it) },
        )
        SettingField(
            label = "Email",
            value = input.email,
            error = validation.emailError,
            description = "Email",
            onValueChange = { onFieldChange(SettingsField.EMAIL, it) },
        )

        SectionTitle("Moneda")
        CurrencySelector(
            selected = input.moneda,
            onCurrencyChange = onCurrencyChange,
        )

        SectionTitle("Vigencia por defecto")
        SettingField(
            label = "Vigencia (días)",
            value = input.vigenciaText,
            error = validation.vigenciaError,
            description = "Vigencia",
            onValueChange = { onFieldChange(SettingsField.VIGENCIA, it) },
        )

        SectionTitle("Numeración")
        SettingField(
            label = "Prefijo",
            value = input.prefijo,
            error = validation.prefijoError,
            description = "Prefijo",
            onValueChange = { onFieldChange(SettingsField.PREFIJO, it) },
        )
        SettingField(
            label = "Siguiente número",
            value = input.siguienteNumeroText,
            error = validation.siguienteNumeroError,
            description = "Siguiente número",
            onValueChange = { onFieldChange(SettingsField.SIGUIENTE, it) },
        )

        SectionTitle("Valores por defecto de presupuesto")
        SettingField(
            label = "Ganancia (%)",
            value = input.gananciaText,
            error = validation.gananciaError,
            description = "Ganancia",
            onValueChange = { onFieldChange(SettingsField.GANANCIA, it) },
        )
        SettingField(
            label = "Descuento por cantidad (%)",
            value = input.descuentoText,
            error = validation.descuentoError,
            description = "Descuento",
            onValueChange = { onFieldChange(SettingsField.DESCUENTO, it) },
        )
        SettingField(
            label = "Umbral de cantidad",
            value = input.umbralText,
            error = validation.umbralError,
            description = "Umbral de descuento",
            onValueChange = { onFieldChange(SettingsField.UMBRAL, it) },
        )
        SettingField(
            label = "Horas por defecto",
            value = input.horasText,
            error = validation.horasError,
            description = "Horas",
            onValueChange = { onFieldChange(SettingsField.HORAS, it) },
        )
        SettingField(
            label = "Tarifa por hora",
            value = input.tarifaHoraText,
            error = validation.tarifaError,
            description = "Tarifa por hora",
            onValueChange = { onFieldChange(SettingsField.TARIFA, it) },
        )
        SettingField(
            label = "Insumo papelería",
            value = input.insumoText,
            error = validation.insumoError,
            description = "Insumo papelería",
            onValueChange = { onFieldChange(SettingsField.INSUMO, it) },
        )

        uiState.message?.let { message ->
            Text(
                text = message,
                color = if (message == "Configuración guardada") {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }

        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
            modifier = Modifier.semantics { contentDescription = "Guardar configuración" },
        ) {
            Text("Guardar")
        }
        Button(
            onClick = onCancel,
            enabled = !uiState.isSaving,
            modifier = Modifier.semantics { contentDescription = "Cancelar configuración" },
        ) {
            Text("Cancelar")
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun SettingField(
    label: String,
    value: String,
    error: String?,
    description: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
    )
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

@Composable
private fun CurrencySelector(
    selected: CurrencyOption,
    onCurrencyChange: (CurrencyOption) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    OutlinedButton(
        onClick = { expanded = true },
        modifier = Modifier.semantics { contentDescription = "Moneda" },
    ) {
        Text("Moneda: ${selected.codigo} (${selected.simbolo})")
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        CurrencyOption.entries.forEach { option ->
            DropdownMenuItem(
                text = { Text("${option.codigo} (${option.simbolo})") },
                onClick = {
                    onCurrencyChange(option)
                    expanded = false
                },
                modifier = Modifier.semantics {
                    contentDescription = "${option.codigo}, moneda"
                },
            )
        }
    }
}
