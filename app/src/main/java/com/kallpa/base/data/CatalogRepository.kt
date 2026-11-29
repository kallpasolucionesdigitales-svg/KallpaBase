package com.kallpa.base.data

import com.kallpa.base.domain.CatalogItem

interface CatalogRepository {
    suspend fun list(): List<CatalogItem>
    suspend fun get(id: String): CatalogItem?
    suspend fun save(item: CatalogItem)
    suspend fun setActive(id: String, active: Boolean)
}

/** Valor por defecto para composables que no necesitan el catálogo (tests de clientes sin cambios). */
object EmptyCatalogRepository : CatalogRepository {
    override suspend fun list(): List<CatalogItem> = emptyList()
    override suspend fun get(id: String): CatalogItem? = null
    override suspend fun save(item: CatalogItem) = Unit
    override suspend fun setActive(id: String, active: Boolean) = Unit
}
