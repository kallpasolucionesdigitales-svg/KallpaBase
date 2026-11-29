package com.kallpa.base.data

import com.kallpa.base.data.local.CatalogDao
import com.kallpa.base.data.local.toDomain
import com.kallpa.base.data.local.toEntity
import com.kallpa.base.domain.CatalogItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomCatalogRepository(private val dao: CatalogDao) : CatalogRepository {
    override suspend fun list(): List<CatalogItem> = withContext(Dispatchers.IO) {
        dao.list().map { it.toDomain() }
    }

    override suspend fun get(id: String): CatalogItem? = withContext(Dispatchers.IO) {
        dao.get(id)?.toDomain()
    }

    override suspend fun save(item: CatalogItem) = withContext(Dispatchers.IO) {
        dao.save(item.toEntity())
    }

    override suspend fun setActive(id: String, active: Boolean) = withContext(Dispatchers.IO) {
        dao.setActive(id, active)
    }
}
