package com.kallpa.base.ui.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.domain.MoneyFormatter

@Composable
fun rememberCatalogState(
    repository: CatalogRepository,
    moneyFormatter: MoneyFormatter = MoneyFormatter.Default,
): CatalogState {
    val scope = rememberCoroutineScope()
    val state = remember(repository, scope, moneyFormatter) {
        CatalogState(repository, scope, moneyFormatter)
    }
    LaunchedEffect(state) { state.load() }
    return state
}
