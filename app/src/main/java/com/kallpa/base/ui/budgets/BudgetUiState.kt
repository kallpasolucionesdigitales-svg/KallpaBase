package com.kallpa.base.ui.budgets

import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetValidationResult
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.Client

data class BudgetUiState(
    val budgets: List<Budget> = emptyList(),
    val clients: List<Client> = emptyList(),
    val catalogItems: List<CatalogItem> = emptyList(),
    val isLoading: Boolean = true,
    val draft: BudgetFormDraft = BudgetFormDraft(),
    val editingBudgetId: String? = null,
    val selectedBudgetId: String? = null,
    val validation: BudgetValidationResult? = null,
    val message: String? = null,
    val pendingSendConfirmation: Boolean = false,
    val isSaving: Boolean = false,
) {
    fun clientName(clienteId: String): String =
        clients.firstOrNull { it.id == clienteId }?.nombre ?: "Cliente desconocido"

    fun selectedBudget(): Budget? = budgets.firstOrNull { it.id == selectedBudgetId }
}
