package com.kallpa.base.domain

import com.kallpa.base.testing.FakeCatalogRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DeactivateCatalogItemUseCaseTest {
    @Test
    fun desactivaConservaFila() = runBlocking {
        val repository = FakeCatalogRepository()
        val item = CatalogItem(id = "item-1", descripcion = "Fletes", precioBaseCents = 1250L)
        repository.save(item)

        DeactivateCatalogItemUseCase(repository)(item.id)

        assertFalse(repository.get(item.id)!!.activo)
        assertEquals(1, repository.list().size)
    }
}
