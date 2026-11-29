package com.kallpa.base.domain

import com.kallpa.base.testing.FakeCatalogRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateCatalogItemUseCaseTest {
    @Test
    fun mantieneId() = runBlocking {
        val repository = FakeCatalogRepository()
        val original = CatalogItem(id = "item-1", descripcion = "Fletes", precioBaseCents = 1250L)
        repository.save(original)

        UpdateCatalogItemUseCase(repository)(
            original.copy(descripcion = "Fletes urgentes", precioBaseCents = 1500L),
        )

        val updated = repository.get("item-1")
        assertEquals("item-1", updated?.id)
        assertEquals("Fletes urgentes", updated?.descripcion)
        assertEquals(1500L, updated?.precioBaseCents)
        assertEquals(1, repository.list().size)
    }
}
