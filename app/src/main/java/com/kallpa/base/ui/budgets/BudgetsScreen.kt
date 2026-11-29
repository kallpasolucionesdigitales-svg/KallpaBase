package com.kallpa.base.ui.budgets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.ui.catalog.CatalogScreen

@Composable
fun BudgetsScreen(catalogRepository: CatalogRepository, modifier: Modifier = Modifier) {
    var showCatalog by rememberSaveable { mutableStateOf(false) }

    if (showCatalog) {
        CatalogScreen(repository = catalogRepository, modifier = modifier)
    } else {
        BudgetsHubScreen(onCatalogClick = { showCatalog = true }, modifier = modifier)
    }
}
