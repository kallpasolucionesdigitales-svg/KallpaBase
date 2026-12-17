package com.kallpa.base.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kallpa.base.data.BudgetRepository
import com.kallpa.base.data.BusinessSettingsRepository
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.data.ClientRepository
import com.kallpa.base.data.EmptyBudgetRepository
import com.kallpa.base.data.EmptyBusinessSettingsRepository
import com.kallpa.base.data.EmptyCatalogRepository
import com.kallpa.base.domain.BudgetClock
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.SystemBudgetClock
import com.kallpa.base.share.BudgetSharer
import com.kallpa.base.share.EmptyBudgetSharer
import com.kallpa.base.ui.budgets.BudgetsScreen
import com.kallpa.base.ui.catalog.CatalogScreen
import com.kallpa.base.ui.clients.ClientsScreen
import com.kallpa.base.ui.settings.SettingsScreen

private const val SEARCH_DESCRIPTION = "Buscar clientes"
private const val SEARCH_UNAVAILABLE_DESCRIPTION = "Buscar, no disponible"
private const val SYNC_DESCRIPTION = "Sincronizar, no disponible"
private const val OVERFLOW_DESCRIPTION = "Más opciones"

private val overflowActions = listOf("Reportes", "Exportar", "Acerca de")

enum class MainDestination(
    val title: String,
    val indicator: String?,
    val enabled: Boolean,
    val contentDescription: String,
) {
    CLIENTS(
        title = "Clientes",
        indicator = null,
        enabled = true,
        contentDescription = "Clientes, disponible",
    ),
    CATALOG(
        title = "Catálogo",
        indicator = null,
        enabled = true,
        contentDescription = "Catálogo, disponible",
    ),
    BUDGETS(
        title = "Presupuestos",
        indicator = null,
        enabled = true,
        contentDescription = "Presupuestos, disponible",
    ),
    SETTINGS(
        title = "Configuración",
        indicator = null,
        enabled = true,
        contentDescription = "Configuración, disponible",
    ),
}

@Composable
fun MainScreen(
    repository: ClientRepository,
    catalogRepository: CatalogRepository = EmptyCatalogRepository,
    budgetRepository: BudgetRepository = EmptyBudgetRepository,
    settingsRepository: BusinessSettingsRepository = EmptyBusinessSettingsRepository,
    clock: BudgetClock = SystemBudgetClock,
    budgetSharer: BudgetSharer = EmptyBudgetSharer,
    onNewBudgetFromClient: (String) -> Unit = {},
    startOnHome: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var selectedDestination by rememberSaveable { mutableStateOf(MainDestination.CLIENTS) }
    var searchRequest by rememberSaveable { mutableStateOf(0) }
    var pendingBudgetClientId by rememberSaveable { mutableStateOf<String?>(null) }
    var showHome by rememberSaveable { mutableStateOf(startOnHome) }
    // RNF-5: se lee una vez por arranque y se mantiene en memoria.
    var settings by remember(settingsRepository) { mutableStateOf(BusinessSettings.Default) }
    LaunchedEffect(settingsRepository) { settings = settingsRepository.get() }
    val moneyFormatter = remember(settings) { settings.moneyFormatter() }

    if (showHome) {
        HomeScreen(onStart = { showHome = false }, modifier = modifier)
    } else {
        Scaffold(
            modifier = modifier,
            topBar = {
                MainTopBar(
                    title = selectedDestination.title,
                    searchEnabled = selectedDestination == MainDestination.CLIENTS,
                    onSearchClick = { searchRequest++ },
                )
            },
            bottomBar = {
                MainNavigationBar(
                    selectedDestination = selectedDestination,
                    onDestinationClick = { selectedDestination = it },
                )
            },
        ) { paddingValues ->
            when (selectedDestination) {
                MainDestination.CLIENTS -> ClientsScreen(
                    repository = repository,
                    modifier = Modifier.padding(paddingValues),
                    searchRequest = searchRequest,
                    onNewBudgetClick = { clientId ->
                        pendingBudgetClientId = clientId
                        onNewBudgetFromClient(clientId)
                        selectedDestination = MainDestination.BUDGETS
                    },
                )
                MainDestination.CATALOG -> CatalogScreen(
                    repository = catalogRepository,
                    modifier = Modifier.padding(paddingValues),
                    moneyFormatter = moneyFormatter,
                )
                MainDestination.BUDGETS -> BudgetsScreen(
                    catalogRepository = catalogRepository,
                    clientRepository = repository,
                    budgetRepository = budgetRepository,
                    budgetSharer = budgetSharer,
                    clock = clock,
                    settings = settings,
                    moneyFormatter = moneyFormatter,
                    initialClientId = pendingBudgetClientId,
                    onInitialClientConsumed = { pendingBudgetClientId = null },
                    modifier = Modifier.padding(paddingValues),
                )
                MainDestination.SETTINGS -> SettingsScreen(
                    repository = settingsRepository,
                    onSaved = { settings = it },
                    modifier = Modifier.padding(paddingValues),
                )
            }
        }
    }
}

@Composable
private fun MainTopBar(title: String, searchEnabled: Boolean, onSearchClick: () -> Unit) {
    var overflowExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = title,
                modifier = Modifier.semantics { contentDescription = "Título, $title" },
            )
        },
        actions = {
            if (searchEnabled) {
                TextButton(
                    onClick = onSearchClick,
                    modifier = Modifier.semantics { contentDescription = SEARCH_DESCRIPTION },
                ) {
                    Text("Buscar")
                }
            } else {
                DisabledAction(label = "Buscar", description = SEARCH_UNAVAILABLE_DESCRIPTION)
            }
            DisabledAction(label = "Sincronizar", description = SYNC_DESCRIPTION)
            TextButton(
                onClick = { overflowExpanded = true },
                modifier = Modifier.semantics { contentDescription = OVERFLOW_DESCRIPTION },
            ) {
                Text("Más opciones")
            }
            DropdownMenu(
                expanded = overflowExpanded,
                onDismissRequest = { overflowExpanded = false },
            ) {
                overflowActions.forEach { label ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.semantics {
                            contentDescription = "$label, no disponible"
                        },
                    )
                }
            }
        },
    )
}

@Composable
private fun DisabledAction(label: String, description: String) {
    TextButton(
        onClick = {},
        enabled = false,
        modifier = Modifier.semantics { contentDescription = description },
    ) {
        Text(label)
    }
}

@Composable
private fun MainNavigationBar(
    selectedDestination: MainDestination,
    onDestinationClick: (MainDestination) -> Unit,
) {
    NavigationBar {
        MainDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = destination == selectedDestination,
                onClick = { if (destination.enabled) onDestinationClick(destination) },
                enabled = destination.enabled,
                icon = {
                    Text(
                        text = destination.title.first().toString(),
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                label = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(destination.title)
                        destination.indicator?.let { indicator ->
                            Text(indicator, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                alwaysShowLabel = true,
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = destination.contentDescription
                },
            )
        }
    }
}
