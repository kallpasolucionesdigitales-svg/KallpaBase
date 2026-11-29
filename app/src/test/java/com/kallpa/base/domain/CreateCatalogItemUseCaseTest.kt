package com.kallpa.base.domain

import com.kallpa.base.testing.FakeCatalogRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateCatalogItemUseCaseTest {
    @Test
    fun guardaConId() = runBlocking {
        val repository = FakeCatalogRepository()
        val useCase = CreateCatalogItemUseCase(repository)

        val created = useCase(
            CatalogItem(id = "", descripcion = "Fletes", precioBaseCents = 1250L),
        )

        assertTrue(created.id.isNotBlank())
        assertEquals(created, repository.get(created.id))
    }
}
