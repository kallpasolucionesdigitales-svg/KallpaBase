package com.kallpa.base.domain

import com.kallpa.base.data.CatalogRepository

class DeactivateCatalogItemUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(id: String) {
        repository.setActive(id, false)
    }
}
