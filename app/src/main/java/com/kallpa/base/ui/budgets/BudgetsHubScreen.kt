package com.kallpa.base.ui.budgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun BudgetsHubScreen(onCatalogClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Presupuestos",
            style = MaterialTheme.typography.headlineMedium,
        )
        Button(
            onClick = onCatalogClick,
            modifier = Modifier.semantics { contentDescription = "Catálogo, disponible" },
        ) {
            Text("Catálogo")
        }
        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.semantics {
                contentDescription = "Presupuestos, no disponible, Próximamente"
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Presupuestos")
                Text("Próximamente")
            }
        }
    }
}
