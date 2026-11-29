package com.kallpa.base.domain

import com.kallpa.base.data.CatalogRepository
import java.util.UUID

class CreateCatalogItemUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(item: CatalogItem): CatalogItem {
        val created = item.copy(id = UUID.randomUUID().toString())
        repository.save(created)
        return created
    }
}
