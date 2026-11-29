package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchCatalogItemsUseCaseTest {
    @Test
    fun filtraPorDescripcionIgnorandoMayusculasYEspacios() {
        val items = listOf(
            CatalogItem(id = "1", descripcion = "Anclajes", precioBaseCents = 1000L),
            CatalogItem(id = "2", descripcion = "Cables", precioBaseCents = 2000L),
            CatalogItem(id = "3", descripcion = "Fletes", precioBaseCents = 3000L),
        )
        val useCase = SearchCatalogItemsUseCase()

        assertEquals(listOf(items[2]), useCase(items, "  flet  "))
        assertEquals(listOf(items[2]), useCase(items, "  FLET  "))
        assertEquals(items, useCase(items, "   "))
    }
}
