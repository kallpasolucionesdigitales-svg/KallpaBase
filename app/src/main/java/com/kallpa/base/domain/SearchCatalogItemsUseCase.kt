package com.kallpa.base.domain

import java.util.Locale

class SearchCatalogItemsUseCase {
    operator fun invoke(items: List<CatalogItem>, query: String): List<CatalogItem> {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        if (normalizedQuery.isEmpty()) return items

        return items.filter { item ->
            item.descripcion.lowercase(Locale.ROOT).contains(normalizedQuery)
        }
    }
}
