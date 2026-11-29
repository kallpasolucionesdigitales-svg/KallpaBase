package com.kallpa.base.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.data.local.KallpaDatabase
import com.kallpa.base.domain.CatalogItem
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

class CatalogRepositoryTest {
    private lateinit var database: KallpaDatabase
    private lateinit var repository: CatalogRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, KallpaDatabase::class.java).build()
        repository = RoomCatalogRepository(database.catalogDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun listaOrdenadaPorDescripcion() = runBlocking {
        repository.save(CatalogItem(id = "1", descripcion = "Cables", precioBaseCents = 2200L))
        repository.save(CatalogItem(id = "2", descripcion = "Fletes", precioBaseCents = 1250L))
        repository.save(CatalogItem(id = "3", descripcion = "Anclajes", precioBaseCents = 500L))

        assertEquals(
            listOf("Anclajes", "Cables", "Fletes"),
            repository.list().map { it.descripcion },
        )
    }

    @Test
    fun desactivacionNoBorraFila() = runBlocking {
        val item = CatalogItem(id = "1", descripcion = "Fletes", precioBaseCents = 1250L)
        repository.save(item)

        repository.setActive(item.id, false)

        assertFalse(repository.get(item.id)!!.activo)
        assertEquals(1, repository.list().size)
    }
}
