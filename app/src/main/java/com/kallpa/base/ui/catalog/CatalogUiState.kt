package com.kallpa.base.ui.catalog

import com.kallpa.base.domain.CatalogItem

enum class CatalogField {
    DESCRIPCION,
    PRECIO,
}

data class CatalogFormState(
    val descripcion: String = "",
    val precio: String = "",
    val descripcionError: String? = null,
    val precioError: String? = null,
)

data class CatalogUiState(
    val items: List<CatalogItem> = emptyList(),
    val form: CatalogFormState? = null,
    val editingId: String? = null,
    val pendingDeactivateId: String? = null,
    val isLoading: Boolean = true,
)
