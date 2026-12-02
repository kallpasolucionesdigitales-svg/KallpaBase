package com.kallpa.base.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.kallpa.base.data.BudgetRepository
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.data.ClientRepository
import com.kallpa.base.domain.BudgetClock
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.MoneyFormatter
import com.kallpa.base.share.BudgetDocumentRenderer
import com.kallpa.base.share.BudgetSharer
import com.kallpa.base.ui.budgets.BudgetState
import com.kallpa.base.ui.budgets.rememberBudgetState

@Composable
fun rememberTestBudgetState(
    budgetRepository: BudgetRepository,
    clientRepository: ClientRepository,
    catalogRepository: CatalogRepository,
    sharer: BudgetSharer,
    clock: BudgetClock,
    settings: BusinessSettings = BusinessSettings.Default,
    moneyFormatter: MoneyFormatter = MoneyFormatter.Default,
): BudgetState {
    val context = LocalContext.current
    val renderer = remember(context) { BudgetDocumentRenderer(context) }
    // Los tests crean fakes inline; estabilizarlos evita reconstruir BudgetState en cada recomposición.
    val stableSharer = remember { sharer }
    val stableClock = remember { clock }
    val stableSettings = remember { settings }
    val stableFormatter = remember { moneyFormatter }
    return rememberBudgetState(
        budgetRepository = budgetRepository,
        clientRepository = clientRepository,
        catalogRepository = catalogRepository,
        sharer = stableSharer,
        renderer = renderer,
        clock = stableClock,
        settings = stableSettings,
        moneyFormatter = stableFormatter,
    )
}
