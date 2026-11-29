package com.kallpa.base.testing

import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.domain.CatalogItem
import java.util.Locale

class FakeCatalogRepository : CatalogRepository {
    private val items = mutableMapOf<String, CatalogItem>()

    override suspend fun list(): List<CatalogItem> =
        items.values.sortedBy { it.descripcion.lowercase(Locale.ROOT) }

    override suspend fun get(id: String): CatalogItem? = items[id]

    override suspend fun save(item: CatalogItem) {
        items[item.id] = item
    }

    override suspend fun setActive(id: String, active: Boolean) {
        items[id]?.let { items[id] = it.copy(activo = active) }
    }
}
