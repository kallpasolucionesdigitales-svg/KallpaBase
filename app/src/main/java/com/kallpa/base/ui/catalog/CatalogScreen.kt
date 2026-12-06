package com.kallpa.base.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.MoneyFormatter

@Composable
fun CatalogScreen(
    repository: CatalogRepository,
    modifier: Modifier = Modifier,
    moneyFormatter: MoneyFormatter = MoneyFormatter.Default,
) {
    val state = rememberCatalogState(repository, moneyFormatter)
    var query by rememberSaveable { mutableStateOf("") }
    var showInactive by rememberSaveable { mutableStateOf(false) }

    CatalogContent(
        uiState = state.uiState,
        visibleItems = state.visibleItems(query, showInactive),
        moneyFormatter = moneyFormatter,
        query = query,
        showInactive = showInactive,
        onQueryChange = { query = it },
        onClearQuery = { query = "" },
        onToggleInactive = { showInactive = !showInactive },
        onNewClick = state::onNewClick,
        onEditClick = state::onEditClick,
        onDeactivateClick = state::onDeactivateClick,
        onReactivate = state::onReactivate,
        onFieldChange = state::onFieldChange,
        onSaveClick = state::onSaveClick,
        onCancelForm = state::onCancelForm,
        onConfirmDeactivate = state::onConfirmDeactivate,
        onCancelDeactivate = state::onCancelDeactivate,
        modifier = modifier,
    )
}

@Composable
private fun CatalogContent(
    uiState: CatalogUiState,
    visibleItems: List<CatalogItem>,
    moneyFormatter: MoneyFormatter,
    query: String,
    showInactive: Boolean,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onToggleInactive: () -> Unit,
    onNewClick: () -> Unit,
    onEditClick: (String) -> Unit,
    onDeactivateClick: (String) -> Unit,
    onReactivate: (String) -> Unit,
    onFieldChange: (CatalogField, String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelForm: () -> Unit,
    onConfirmDeactivate: () -> Unit,
    onCancelDeactivate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inactiveToggleLabel = if (showInactive) "Mostrar activos" else "Mostrar inactivos"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Catálogo",
            style = MaterialTheme.typography.headlineMedium,
        )
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Buscar ítem") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Buscar ítem" },
        )
        if (query.isNotBlank()) {
            Button(
                onClick = onClearQuery,
                modifier = Modifier.semantics { contentDescription = "Limpiar búsqueda" },
            ) {
                Text("Limpiar")
            }
        }
        Button(
            onClick = onToggleInactive,
            modifier = Modifier.semantics { contentDescription = inactiveToggleLabel },
        ) {
            Text(inactiveToggleLabel)
        }
        Button(
            onClick = onNewClick,
            modifier = Modifier.semantics { contentDescription = "Nuevo ítem" },
        ) {
            Text("Nuevo ítem")
        }
        when {
            visibleItems.isEmpty() && query.isBlank() && !uiState.isLoading -> {
                Text("Sin ítems")
            }
            visibleItems.isEmpty() && !uiState.isLoading -> {
                Text("Sin resultados")
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = visibleItems, key = { it.id }) { item ->
                        CatalogRow(
                            item = item,
                            moneyFormatter = moneyFormatter,
                            onEditClick = onEditClick,
                            onDeactivateClick = onDeactivateClick,
                            onReactivate = onReactivate,
                        )
                    }
                }
            }
        }
    }

    uiState.form?.let { form ->
        CatalogFormDialog(
            form = form,
            isEditing = uiState.editingId != null,
            onFieldChange = onFieldChange,
            onSaveClick = onSaveClick,
            onCancelClick = onCancelForm,
        )
    }

    if (uiState.pendingDeactivateId != null) {
        AlertDialog(
            onDismissRequest = onCancelDeactivate,
            title = { Text("Desactivar ítem") },
            text = { Text("¿Confirmar la desactivación de este ítem?") },
            confirmButton = {
                Button(onClick = onConfirmDeactivate) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                Button(onClick = onCancelDeactivate) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun CatalogRow(
    item: CatalogItem,
    moneyFormatter: MoneyFormatter,
    onEditClick: (String) -> Unit,
    onDeactivateClick: (String) -> Unit,
    onReactivate: (String) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = item.descripcion, style = MaterialTheme.typography.titleMedium)
            Text(text = moneyFormatter.format(item.precioBaseCents))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onEditClick(item.id) }) {
                    Text("Editar")
                }
                if (item.activo) {
                    Button(onClick = { onDeactivateClick(item.id) }) {
                        Text("Desactivar")
                    }
                } else {
                    Button(onClick = { onReactivate(item.id) }) {
                        Text("Reactivar")
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogFormDialog(
    form: CatalogFormState,
    isEditing: Boolean,
    onFieldChange: (CatalogField, String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelClick,
        title = { Text(if (isEditing) "Editar ítem" else "Nuevo ítem") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.descripcion,
                    onValueChange = { onFieldChange(CatalogField.DESCRIPCION, it) },
                    label = { Text("Descripción") },
                    isError = form.descripcionError != null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Descripción" },
                )
                form.descripcionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                OutlinedTextField(
                    value = form.precio,
                    onValueChange = { onFieldChange(CatalogField.PRECIO, it) },
                    label = { Text("Precio base") },
                    isError = form.precioError != null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Precio base" },
                )
                form.precioError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Spacer(Modifier.height(4.dp))
            }
        },
        confirmButton = {
            Button(onClick = onSaveClick) {
                Text("Guardar")
            }
        },
        dismissButton = {
            Button(onClick = onCancelClick) {
                Text("Cancelar")
            }
        },
    )
}
