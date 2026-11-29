package com.kallpa.base.domain

import com.kallpa.base.data.CatalogRepository

class ReactivateCatalogItemUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(id: String) {
        repository.setActive(id, true)
    }
}
