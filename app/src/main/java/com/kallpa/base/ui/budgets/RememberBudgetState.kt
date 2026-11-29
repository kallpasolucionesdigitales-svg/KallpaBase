package com.kallpa.base.ui.budgets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.kallpa.base.data.BudgetRepository
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.data.ClientRepository
import com.kallpa.base.domain.BudgetClock
import com.kallpa.base.share.BudgetDocumentRenderer
import com.kallpa.base.share.BudgetSharer

@Composable
fun rememberBudgetState(
    budgetRepository: BudgetRepository,
    clientRepository: ClientRepository,
    catalogRepository: CatalogRepository,
    sharer: BudgetSharer,
    renderer: BudgetDocumentRenderer,
    clock: BudgetClock,
): BudgetState {
    val scope = rememberCoroutineScope()
    var savedDraft by rememberSaveable { mutableStateOf(BudgetFormDraft()) }
    val state =
        remember(
            budgetRepository,
            clientRepository,
            catalogRepository,
            sharer,
            renderer,
            clock,
            scope,
        ) {
            BudgetState(
                budgetRepository = budgetRepository,
                clientRepository = clientRepository,
                catalogRepository = catalogRepository,
                sharer = sharer,
                renderer = renderer,
                clock = clock,
                scope = scope,
                initialDraft = savedDraft,
                onDraftChange = { savedDraft = it },
            )
        }
    LaunchedEffect(state) { state.load() }
    return state
}
