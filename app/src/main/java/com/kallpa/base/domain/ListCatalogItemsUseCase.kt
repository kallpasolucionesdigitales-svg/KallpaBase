package com.kallpa.base.domain

import com.kallpa.base.data.CatalogRepository

class ListCatalogItemsUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(): List<CatalogItem> = repository.list()
}
