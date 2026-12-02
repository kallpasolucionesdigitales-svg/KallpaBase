package com.kallpa.base.ui.catalog

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.CatalogPriceFormatter
import com.kallpa.base.domain.CatalogValidator
import com.kallpa.base.domain.CreateCatalogItemUseCase
import com.kallpa.base.domain.DeactivateCatalogItemUseCase
import com.kallpa.base.domain.ListCatalogItemsUseCase
import com.kallpa.base.domain.MoneyFormatter
import com.kallpa.base.domain.ReactivateCatalogItemUseCase
import com.kallpa.base.domain.SearchCatalogItemsUseCase
import com.kallpa.base.domain.UpdateCatalogItemUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
@Suppress("TooManyFunctions") // State holder: un evento público por acción de la UI (spec 005).
class CatalogState internal constructor(
    private val repository: CatalogRepository,
    private val scope: CoroutineScope,
    private val moneyFormatter: MoneyFormatter = MoneyFormatter.Default,
) {
    var uiState by mutableStateOf(CatalogUiState())
        private set

    private val listItems = ListCatalogItemsUseCase(repository)
    private val createItem = CreateCatalogItemUseCase(repository)
    private val updateItem = UpdateCatalogItemUseCase(repository)
    private val deactivateItem = DeactivateCatalogItemUseCase(repository)
    private val reactivateItem = ReactivateCatalogItemUseCase(repository)
    private val searchItems = SearchCatalogItemsUseCase()

    fun load() {
        scope.launch {
            uiState = uiState.copy(items = listItems(), isLoading = false)
        }
    }

    fun onNewClick() {
        uiState = uiState.copy(form = CatalogFormState(), editingId = null)
    }

    fun onEditClick(id: String) {
        val item = uiState.items.firstOrNull { it.id == id } ?: return
        uiState = uiState.copy(
            form = CatalogFormState(
                descripcion = item.descripcion,
                precio = moneyFormatter.formatPlain(item.precioBaseCents),
            ),
            editingId = item.id,
        )
    }

    fun onFieldChange(field: CatalogField, value: String) {
        val form = uiState.form ?: return
        uiState = uiState.copy(
            form = when (field) {
                CatalogField.DESCRIPCION -> form.copy(descripcion = value, descripcionError = null)
                CatalogField.PRECIO -> form.copy(precio = value, precioError = null)
            },
        )
    }

    fun onSaveClick() {
        val form = uiState.form ?: return
        val errors = CatalogValidator.validate(form.descripcion, form.precio)
        if (!errors.isValid) {
            uiState = uiState.copy(
                form = form.copy(
                    descripcionError = errors.descripcion,
                    precioError = errors.precio,
                ),
            )
            return
        }
        val editingId = uiState.editingId
        val activo = uiState.items.firstOrNull { it.id == editingId }?.activo ?: true
        val item = CatalogItem(
            id = editingId.orEmpty(),
            descripcion = form.descripcion.trim(),
            precioBaseCents = CatalogPriceFormatter.parseCents(form.precio)!!,
            activo = activo,
        )
        scope.launch {
            if (editingId == null) {
                createItem(item)
            } else {
                updateItem(item)
            }
            uiState = uiState.copy(form = null, editingId = null)
            load()
        }
    }

    fun onCancelForm() {
        uiState = uiState.copy(form = null, editingId = null)
    }

    fun onDeactivateClick(id: String) {
        uiState = uiState.copy(pendingDeactivateId = id)
    }

    fun onConfirmDeactivate() {
        val id = uiState.pendingDeactivateId ?: return
        scope.launch {
            deactivateItem(id)
            uiState = uiState.copy(pendingDeactivateId = null)
            load()
        }
    }

    fun onCancelDeactivate() {
        uiState = uiState.copy(pendingDeactivateId = null)
    }

    fun onReactivate(id: String) {
        scope.launch {
            reactivateItem(id)
            load()
        }
    }

    fun visibleItems(query: String, showInactive: Boolean): List<CatalogItem> {
        val byState = if (showInactive) {
            uiState.items
        } else {
            uiState.items.filter { it.activo }
        }
        return searchItems(byState, query)
    }
}
