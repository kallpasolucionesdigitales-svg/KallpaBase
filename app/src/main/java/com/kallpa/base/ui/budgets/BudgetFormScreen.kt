package com.kallpa.base.ui.budgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kallpa.base.domain.BudgetLineTotals

@Composable
fun BudgetFormScreen(
    state: BudgetState,
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val draft = state.uiState.draft
    val validation = state.uiState.validation
    val totals = state.previewTotals()
    val clientName = state.uiState.clientName(draft.clienteId)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val titulo = if (state.uiState.editingBudgetId == null) {
            "Nuevo presupuesto"
        } else {
            "Editar presupuesto"
        }
        Text(titulo, style = MaterialTheme.typography.headlineMedium)
        Button(
            onClick = state::openClientPicker,
            modifier = Modifier.semantics { contentDescription = "Seleccionar cliente" },
        ) {
            Text("Cliente: $clientName")
        }
        validation?.clienteError?.let { ErrorText(it) }

        Text("Catálogo activo", style = MaterialTheme.typography.titleMedium)
        state.uiState.catalogItems.filter { it.activo }.forEach { item ->
            Button(
                onClick = { state.addLine(item) },
                modifier = Modifier.semantics {
                    contentDescription =
                        "Agregar línea: ${item.descripcion}"
                },
            ) {
                Text("Agregar ${item.descripcion}")
            }
        }

        Text("Líneas", style = MaterialTheme.typography.titleMedium)
        validation?.linesError?.let { ErrorText(it) }
        draft.lines.forEachIndexed { index, line ->
            BudgetLineEditor(
                line = line,
                totals = totals.lines.getOrNull(index),
                error = validation?.errorFor(line.id),
                state = state,
            )
        }

        OutlinedTextField(
            value = draft.descuentoText,
            onValueChange = { state.onGlobalChange(BudgetGlobalField.DESCUENTO, it) },
            label = { Text("Descuento (%)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Descuento" },
        )
        OutlinedTextField(
            value = draft.impuestoText,
            onValueChange = { state.onGlobalChange(BudgetGlobalField.IMPUESTO, it) },
            label = { Text("Impuesto (%)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Impuesto" },
        )
        OutlinedTextField(
            value = draft.vigenciaText,
            onValueChange = { state.onGlobalChange(BudgetGlobalField.VIGENCIA, it) },
            label = { Text("Vigencia (días)") },
            singleLine = true,
            isError = validation?.vigenciaError != null,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Vigencia" },
        )
        validation?.vigenciaError?.let { ErrorText(it) }

        val moneyFormatter = state.moneyFormatter
        Text("Subtotal: ${moneyFormatter.format(totals.subtotalCents)}")
        Text("Ganancia: ${moneyFormatter.format(totals.lines.sumOf { it.gananciaCents })}")
        Text("Descuento: ${moneyFormatter.format(totals.descuentoCents)}")
        Text("Impuesto: ${moneyFormatter.format(totals.impuestoCents)}")
        Text("Monto final: ${moneyFormatter.format(totals.montoFinalCents)}")

        Button(
            onClick = { state.save(onSaved) },
            enabled = !state.uiState.isSaving,
            modifier = Modifier.semantics { contentDescription = "Guardar presupuesto" },
        ) {
            Text("Guardar presupuesto")
        }
        if (state.uiState.editingBudgetId != null) {
            Button(
                onClick = state::saveAsNew,
                enabled = !state.uiState.isSaving,
                modifier = Modifier.semantics { contentDescription = "Guardar como nuevo" },
            ) {
                Text("Guardar como nuevo")
            }
        }
        state.uiState.message?.let { ErrorText(it) }
        Button(
            onClick = onCancel,
            modifier = Modifier.semantics { contentDescription = "Cancelar presupuesto" },
        ) {
            Text("Cancelar")
        }
    }

    if (draft.dialog == BudgetFormDialog.CLIENTES) {
        AlertDialog(
            onDismissRequest = state::closeClientPicker,
            title = { Text("Seleccionar cliente") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.uiState.clients.forEach { client ->
                        Button(
                            onClick = { state.selectClient(client.id) },
                            modifier = Modifier.semantics {
                                contentDescription = "Seleccionar cliente: ${client.nombre}"
                            },
                        ) {
                            Text(client.nombre)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = state::closeClientPicker) { Text("Cerrar") }
            },
        )
    }
}

@Composable
private fun BudgetLineEditor(
    line: BudgetLineDraft,
    totals: BudgetLineTotals?,
    error: String?,
    state: BudgetState,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(line.descripcion, style = MaterialTheme.typography.titleSmall)
            val moneyFormatter = state.moneyFormatter
            Text("Costo: ${moneyFormatter.format(totals?.costoLineaCents ?: 0L)}")
            val ganancia = moneyFormatter.format(totals?.gananciaCents ?: 0L)
            Text("Ganancia (${line.margenGananciaBps / 100} %): $ganancia")
            if (totals?.precioBajoCosto == true) {
                Text("Precio por debajo del costo", color = MaterialTheme.colorScheme.error)
            }
            error?.let { ErrorText(it) }
            OutlinedTextField(
                value = line.cantidadText,
                onValueChange = { state.onLineChange(line.id, BudgetLineField.CANTIDAD, it) },
                label = { Text("Cantidad") },
                singleLine = true,
                isError = error != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Cantidad de ${line.descripcion}" },
            )
            OutlinedTextField(
                value = line.horasText,
                onValueChange = { state.onLineChange(line.id, BudgetLineField.HORAS, it) },
                label = { Text("Horas") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Horas de ${line.descripcion}" },
            )
            OutlinedTextField(
                value = line.tarifaHoraText,
                onValueChange = { state.onLineChange(line.id, BudgetLineField.TARIFA, it) },
                label = { Text("Tarifa por hora") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Tarifa por hora de ${line.descripcion}" },
            )
            OutlinedTextField(
                value = line.precioManualText,
                onValueChange = { state.onLineChange(line.id, BudgetLineField.PRECIO_MANUAL, it) },
                label = { Text("Precio unitario MAYOR") },
                singleLine = true,
                isError = error != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Precio unitario de ${line.descripcion}" },
            )
            Button(
                onClick = { state.refreshLineFromCatalog(line.id) },
                modifier = Modifier.semantics { contentDescription = "Actualizar desde catálogo" },
            ) {
                Text("Actualizar desde catálogo")
            }
            Button(
                onClick = { state.removeLine(line.id) },
                modifier = Modifier.semantics {
                    contentDescription =
                        "Quitar línea: ${line.descripcion}"
                },
            ) {
                Text("Quitar línea")
            }
        }
    }
}

@Composable
private fun ErrorText(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error)
}
