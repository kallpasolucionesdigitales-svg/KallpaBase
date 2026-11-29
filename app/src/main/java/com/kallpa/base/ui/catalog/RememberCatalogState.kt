package com.kallpa.base.ui.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.kallpa.base.data.CatalogRepository

@Composable
fun rememberCatalogState(repository: CatalogRepository): CatalogState {
    val scope = rememberCoroutineScope()
    val state = remember(repository, scope) { CatalogState(repository, scope) }
    LaunchedEffect(state) { state.load() }
    return state
}
