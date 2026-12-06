package com.kallpa.base.ui.budgets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.kallpa.base.data.BudgetRepository
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.data.ClientRepository
import com.kallpa.base.data.EmptyBudgetRepository
import com.kallpa.base.data.EmptyClientRepository
import com.kallpa.base.domain.BudgetClock
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.MoneyFormatter
import com.kallpa.base.domain.SystemBudgetClock
import com.kallpa.base.share.BudgetDocumentRenderer
import com.kallpa.base.share.BudgetSharer
import com.kallpa.base.share.EmptyBudgetSharer
import com.kallpa.base.ui.catalog.CatalogScreen

@Composable
fun BudgetsScreen(
    catalogRepository: CatalogRepository,
    clientRepository: ClientRepository = EmptyClientRepository,
    budgetRepository: BudgetRepository = EmptyBudgetRepository,
    budgetSharer: BudgetSharer = EmptyBudgetSharer,
    clock: BudgetClock = SystemBudgetClock,
    settings: BusinessSettings = BusinessSettings.Default,
    moneyFormatter: MoneyFormatter = MoneyFormatter.Default,
    initialClientId: String? = null,
    onInitialClientConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val renderer = remember(context) { BudgetDocumentRenderer(context) }
    val state = rememberBudgetState(
        budgetRepository = budgetRepository,
        clientRepository = clientRepository,
        catalogRepository = catalogRepository,
        sharer = budgetSharer,
        renderer = renderer,
        clock = clock,
        settings = settings,
        moneyFormatter = moneyFormatter,
    )
    var section by rememberSaveable { mutableStateOf(BudgetSection.HUB) }

    LaunchedEffect(initialClientId) {
        if (initialClientId != null) {
            state.newForm(initialClientId)
            section = BudgetSection.FORM
            onInitialClientConsumed()
        }
    }

    when (section) {
        BudgetSection.HUB -> BudgetsHubScreen(
            onCatalogClick = { section = BudgetSection.CATALOG },
            onBudgetsClick = { section = BudgetSection.LIST },
            modifier = modifier,
        )
        BudgetSection.CATALOG -> CatalogScreen(
            repository = catalogRepository,
            modifier = modifier,
            moneyFormatter = moneyFormatter,
        )
        BudgetSection.LIST -> BudgetListScreen(
            state = state,
            onNewClick = {
                state.newForm()
                section = BudgetSection.FORM
            },
            onOpenClick = { id ->
                state.openDetail(id)
                section = BudgetSection.DETAIL
            },
            onDuplicateClick = { id ->
                state.duplicate(id) { section = BudgetSection.FORM }
            },
            onBackClick = { section = BudgetSection.HUB },
            modifier = modifier,
        )
        BudgetSection.FORM -> BudgetFormScreen(
            state = state,
            onSaved = { section = BudgetSection.LIST },
            onCancel = { section = BudgetSection.HUB },
            modifier = modifier,
        )
        BudgetSection.DETAIL -> BudgetDetailScreen(
            state = state,
            onEditClick = { id ->
                state.edit(id)
                section = BudgetSection.FORM
            },
            onDuplicateClick = { id ->
                state.duplicate(id) { section = BudgetSection.FORM }
            },
            onBackClick = { section = BudgetSection.LIST },
            modifier = modifier,
        )
    }
}
