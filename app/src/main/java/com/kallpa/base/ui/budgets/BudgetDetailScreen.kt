package com.kallpa.base.ui.budgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetCalculator
import com.kallpa.base.domain.BudgetState as DomainBudgetState
import com.kallpa.base.domain.BudgetStateMachine
import com.kallpa.base.domain.canEditInPlace
import com.kallpa.base.share.BudgetAttachment
import com.kallpa.base.share.BudgetChannel

private val actionLabels = mapOf(
    DomainBudgetState.APROBADO to "Aprobar",
    DomainBudgetState.RECHAZADO to "Rechazar",
    DomainBudgetState.ENTREGADO to "Entregar",
    DomainBudgetState.FINALIZADO to "Finalizar",
)

@Composable
fun BudgetDetailScreen(
    state: BudgetState,
    onEditClick: (String) -> Unit = {},
    onDuplicateClick: (String) -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val budget = state.uiState.selectedBudget()
    if (budget == null) {
        Text("Presupuesto no disponible", modifier = modifier.padding(16.dp))
        return
    }
    val totals = state.totals(budget)
    val moneyFormatter = state.moneyFormatter

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Detalle del presupuesto", style = MaterialTheme.typography.headlineMedium)
        if (budget.numero.isNotEmpty()) {
            Text("Número: ${budget.numero}")
        }
        Text(state.uiState.clientName(budget.clienteId))
        Text("Estado: ${budget.estado.label}")
        Text("Vigencia: ${budget.vigenciaDias} días")
        Card(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                budget.lines.forEach { line ->
                    val lineTotals = BudgetCalculator.calculateLine(line)
                    Text(
                        "${line.descripcion} x ${line.cantidad}: " +
                            moneyFormatter.format(lineTotals.totalLineaCents),
                    )
                    Text("Ganancia: ${moneyFormatter.format(lineTotals.gananciaCents)}")
                    Text("Costo fijo: ${moneyFormatter.format(lineTotals.costoFijoCents)}")
                    Text("Descuento: ${moneyFormatter.format(lineTotals.descuentoTotalCents)}")
                }
            }
        }
        Text("Base: ${moneyFormatter.format(totals.baseTotalCents)}")
        Text("Ganancia: ${moneyFormatter.format(totals.gananciaTotalCents)}")
        Text("Costos fijos: ${moneyFormatter.format(totals.costoFijoTotalCents)}")
        Text("Descuento: ${moneyFormatter.format(totals.descuentoTotalCents)}")
        Text("Total presupuesto: ${moneyFormatter.format(totals.totalPresupuestoCents)}")

        EditDuplicateActions(budget, onEditClick, onDuplicateClick)
        BudgetActions(budget, state)
        DeliveryActions(budget, state)

        state.uiState.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = onBackClick,
            modifier = Modifier.semantics { contentDescription = "Volver al listado" },
        ) {
            Text("Volver al listado")
        }
    }

    if (state.uiState.pendingSendConfirmation) {
        AlertDialog(
            onDismissRequest = state::dismissSendConfirmation,
            title = { Text("¿Marcar como enviado?") },
            text = { Text("El estado cambiará a enviado y se calculará la vigencia.") },
            confirmButton = {
                Button(
                    onClick = state::confirmSend,
                    modifier = Modifier.semantics { contentDescription = "Confirmar envío" },
                ) {
                    Text("Sí, marcar")
                }
            },
            dismissButton = {
                Button(
                    onClick = state::dismissSendConfirmation,
                    modifier = Modifier.semantics { contentDescription = "No marcar envío" },
                ) {
                    Text("No")
                }
            },
        )
    }
}

@Composable
private fun EditDuplicateActions(
    budget: Budget,
    onEditClick: (String) -> Unit,
    onDuplicateClick: (String) -> Unit,
) {
    var confirmDuplicate by rememberSaveable { mutableStateOf(false) }
    if (budget.canEditInPlace()) {
        Button(
            onClick = { onEditClick(budget.id) },
            modifier = Modifier.semantics { contentDescription = "Editar presupuesto" },
        ) {
            Text("Editar presupuesto")
        }
    }
    Button(
        onClick = { confirmDuplicate = true },
        modifier = Modifier.semantics { contentDescription = "Duplicar presupuesto" },
    ) {
        Text("Duplicar presupuesto")
    }
    if (confirmDuplicate) {
        AlertDialog(
            onDismissRequest = { confirmDuplicate = false },
            title = { Text("¿Duplicar como borrador?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDuplicateClick(budget.id)
                        confirmDuplicate = false
                    },
                    modifier = Modifier.semantics { contentDescription = "Confirmar duplicado" },
                ) {
                    Text("Sí, duplicar")
                }
            },
            dismissButton = {
                Button(
                    onClick = { confirmDuplicate = false },
                    modifier = Modifier.semantics { contentDescription = "Cancelar duplicado" },
                ) {
                    Text("No")
                }
            },
        )
    }
}

@Composable
private fun BudgetActions(budget: Budget, state: BudgetState) {
    BudgetStateMachine.nextStates(budget.estado)
        .filter { it != DomainBudgetState.ENVIADO }
        .forEach { target ->
            val label = actionLabels[target].orEmpty()
            Button(
                onClick = { state.setState(budget.id, target) },
                modifier = Modifier.semantics { contentDescription = label },
            ) {
                Text(label)
            }
        }
}

@Composable
private fun DeliveryActions(budget: Budget, state: BudgetState) {
    val channels = listOf(
        "Email" to BudgetChannel.EMAIL,
        "WhatsApp" to BudgetChannel.WHATSAPP,
    )
    channels.forEach { (label, channel) ->
        Button(
            onClick = {
                if (state.share(budget, channel, BudgetAttachment.NONE)) {
                    state.confirmSendAfterShare()
                }
            },
            modifier = Modifier.semantics { contentDescription = label },
        ) {
            Text(label)
        }
    }
    Button(
        onClick = { state.share(budget, BudgetChannel.EMAIL, BudgetAttachment.PDF) },
        modifier = Modifier.semantics { contentDescription = "PDF" },
    ) {
        Text("PDF")
    }
    Button(
        onClick = { state.share(budget, BudgetChannel.EMAIL, BudgetAttachment.IMAGE) },
        modifier = Modifier.semantics { contentDescription = "Imagen" },
    ) {
        Text("Imagen")
    }
}
