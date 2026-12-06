package com.kallpa.base.ui.budgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

@Composable
fun BudgetListScreen(
    state: BudgetState,
    onNewClick: () -> Unit,
    onOpenClick: (String) -> Unit,
    onDuplicateClick: (String) -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val budgets = state.visibleBudgets(query)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Presupuestos guardados", style = MaterialTheme.typography.headlineMedium)
        state.uiState.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar presupuesto") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Buscar presupuesto" },
        )
        Button(
            onClick = onNewClick,
            modifier = Modifier.semantics { contentDescription = "Nuevo presupuesto" },
        ) {
            Text("Nuevo presupuesto")
        }
        if (budgets.isEmpty()) {
            Text("Sin presupuestos")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = budgets, key = { it.id }) { budget ->
                    BudgetRow(budget, state, onOpenClick, onDuplicateClick)
                }
            }
        }
        Button(
            onClick = onBackClick,
            modifier = Modifier.semantics { contentDescription = "Volver al hub" },
        ) {
            Text("Volver al hub")
        }
    }
}

@Composable
private fun BudgetRow(
    budget: Budget,
    state: BudgetState,
    onOpenClick: (String) -> Unit,
    onDuplicateClick: (String) -> Unit,
) {
    var confirmDuplicate by rememberSaveable { mutableStateOf(false) }
    val total = state.moneyFormatter.format(BudgetCalculator.calculate(budget).montoFinalCents)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (budget.numero.isNotEmpty()) {
                Text("Número: ${budget.numero}")
            }
            Text(
                state.uiState.clientName(budget.clienteId),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics {
                    contentDescription =
                        "Cliente del presupuesto: ${state.uiState.clientName(budget.clienteId)}"
                },
            )
            Text(budget.estado.label)
            Text("Monto final: $total")
            Button(
                onClick = { onOpenClick(budget.id) },
                modifier = Modifier.semantics { contentDescription = "Abrir presupuesto" },
            ) {
                Text("Abrir")
            }
            Button(
                onClick = { confirmDuplicate = true },
                modifier = Modifier.semantics { contentDescription = "Duplicar presupuesto" },
            ) {
                Text("Duplicar")
            }
        }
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
