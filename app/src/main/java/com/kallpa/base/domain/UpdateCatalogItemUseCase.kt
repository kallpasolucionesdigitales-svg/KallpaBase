package com.kallpa.base.domain

import com.kallpa.base.data.CatalogRepository

class UpdateCatalogItemUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(item: CatalogItem) {
        repository.save(item)
    }
}
