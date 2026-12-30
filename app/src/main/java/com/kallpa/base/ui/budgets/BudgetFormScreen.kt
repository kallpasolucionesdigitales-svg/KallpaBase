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
    val moneyFormatter = state.moneyFormatter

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
                    contentDescription = "Agregar línea: ${item.descripcion}"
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

        Text("Totales", style = MaterialTheme.typography.titleMedium)
        Text(
            "Base: ${moneyFormatter.format(totals.baseTotalCents)}",
            modifier = Modifier.semantics { contentDescription = "Base total" },
        )
        Text(
            "Ganancia: ${moneyFormatter.format(totals.gananciaTotalCents)}",
            modifier = Modifier.semantics { contentDescription = "Ganancia total" },
        )
        Text(
            "Costos fijos: ${moneyFormatter.format(totals.costoFijoTotalCents)}",
            modifier = Modifier.semantics { contentDescription = "Costos fijos totales" },
        )
        Text(
            "Descuento sobre producto: " +
                moneyFormatter.format(totals.descuentoSobreProductoTotalCents),
            modifier = Modifier.semantics {
                contentDescription = "Descuento sobre producto total"
            },
        )
        Text(
            "Descuento sobre costo fijo: " +
                moneyFormatter.format(totals.descuentoSobreCostoFijoTotalCents),
            modifier = Modifier.semantics {
                contentDescription = "Descuento sobre costo fijo total"
            },
        )
        Text(
            "Descuento total: ${moneyFormatter.format(totals.descuentoTotalCents)}",
            modifier = Modifier.semantics { contentDescription = "Descuento total" },
        )
        Text(
            "Total presupuesto: ${moneyFormatter.format(totals.totalPresupuestoCents)}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { contentDescription = "Total presupuesto" },
        )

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
    val moneyFormatter = state.moneyFormatter
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(line.descripcion, style = MaterialTheme.typography.titleSmall)
            Text("Costo base: ${moneyFormatter.format(line.costoBaseCents)}")
            Text(
                "Base línea: ${moneyFormatter.format(totals?.baseLineaCents ?: 0L)}",
                modifier = Modifier.semantics {
                    contentDescription = "Base línea: ${line.descripcion}"
                },
            )
            Text(
                "Ganancia: ${moneyFormatter.format(totals?.gananciaCents ?: 0L)}",
                modifier = Modifier.semantics {
                    contentDescription = "Ganancia de línea: ${line.descripcion}"
                },
            )
            Text(
                "Mano de obra: ${moneyFormatter.format(totals?.manoObraCents ?: 0L)}",
                modifier = Modifier.semantics {
                    contentDescription = "Mano de obra de línea: ${line.descripcion}"
                },
            )
            Text(
                "Insumo papelería: ${moneyFormatter.format(totals?.insumoCents ?: 0L)}",
                modifier = Modifier.semantics {
                    contentDescription = "Insumo papelería de línea: ${line.descripcion}"
                },
            )
            Text(
                "Costo fijo: ${moneyFormatter.format(totals?.costoFijoCents ?: 0L)}",
                modifier = Modifier.semantics {
                    contentDescription = "Costo fijo de línea: ${line.descripcion}"
                },
            )
            Text(
                "Descuento sobre producto: " +
                    moneyFormatter.format(totals?.descuentoSobreProductoCents ?: 0L),
                modifier = Modifier.semantics {
                    contentDescription = "Descuento sobre producto de línea: ${line.descripcion}"
                },
            )
            Text(
                "Descuento sobre costo fijo: " +
                    moneyFormatter.format(totals?.descuentoSobreCostoFijoCents ?: 0L),
                modifier = Modifier.semantics {
                    contentDescription = "Descuento sobre costo fijo de línea: ${line.descripcion}"
                },
            )
            Text(
                "Total línea: ${moneyFormatter.format(totals?.totalLineaCents ?: 0L)}",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.semantics {
                    contentDescription = "Total línea: ${line.descripcion}"
                },
            )
            error?.let { ErrorText(it) }
            LineField(
                value = line.cantidadText,
                label = "Cantidad",
                description = "Cantidad de ${line.descripcion}",
                isError = error != null,
            ) { state.onLineChange(line.id, BudgetLineField.CANTIDAD, it) }
            LineField(
                value = line.gananciaText,
                label = "Ganancia (%)",
                description = "Ganancia de ${line.descripcion}",
            ) { state.onLineChange(line.id, BudgetLineField.GANANCIA, it) }
            LineField(
                value = line.descuentoText,
                label = "Descuento (%)",
                description = "Descuento de ${line.descripcion}",
            ) { state.onLineChange(line.id, BudgetLineField.DESCUENTO, it) }
            LineField(
                value = line.horasText,
                label = "Horas",
                description = "Horas de ${line.descripcion}",
            ) { state.onLineChange(line.id, BudgetLineField.HORAS, it) }
            LineField(
                value = line.tarifaHoraText,
                label = "Tarifa por hora",
                description = "Tarifa por hora de ${line.descripcion}",
            ) { state.onLineChange(line.id, BudgetLineField.TARIFA, it) }
            LineField(
                value = line.insumoText,
                label = "Insumo papelería",
                description = "Insumo papelería de ${line.descripcion}",
            ) { state.onLineChange(line.id, BudgetLineField.INSUMO, it) }
            Button(
                onClick = { state.refreshLineFromCatalog(line.id) },
                modifier = Modifier.semantics { contentDescription = "Actualizar desde catálogo" },
            ) {
                Text("Actualizar desde catálogo")
            }
            Button(
                onClick = { state.removeLine(line.id) },
                modifier = Modifier.semantics {
                    contentDescription = "Quitar línea: ${line.descripcion}"
                },
            ) {
                Text("Quitar línea")
            }
        }
    }
}

@Composable
private fun LineField(
    value: String,
    label: String,
    description: String,
    isError: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
    )
}

@Composable
private fun ErrorText(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error)
}
