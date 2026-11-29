package com.kallpa.base.domain

import com.kallpa.base.testing.FakeCatalogRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReactivateCatalogItemUseCaseTest {
    @Test
    fun reactiva() = runBlocking {
        val repository = FakeCatalogRepository()
        val item = CatalogItem(
            id = "item-1",
            descripcion = "Fletes",
            precioBaseCents = 1250L,
            activo = false,
        )
        repository.save(item)

        ReactivateCatalogItemUseCase(repository)(item.id)

        assertTrue(repository.get(item.id)!!.activo)
        assertEquals(1, repository.list().size)
    }
}
