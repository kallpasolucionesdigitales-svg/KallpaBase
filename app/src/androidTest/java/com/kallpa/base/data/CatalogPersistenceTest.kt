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

class CatalogPersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "kallpa-catalog-persistence-test.db"
    private lateinit var database: KallpaDatabase

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) {
            database.close()
        }
        context.deleteDatabase(databaseName)
    }

    private fun reopen(): CatalogRepository {
        if (::database.isInitialized) {
            database.close()
        }
        database = Room.databaseBuilder(context, KallpaDatabase::class.java, databaseName).build()
        return RoomCatalogRepository(database.catalogDao())
    }

    @Test
    fun altaYDesactivacionSobrevivenReinicio() = runBlocking {
        val item = CatalogItem(id = "item-1", descripcion = "Fletes", precioBaseCents = 1250L)
        reopen().save(item)
        reopen().setActive(item.id, false)

        val restored = reopen().get(item.id)

        assertEquals(item.copy(activo = false), restored)
        assertEquals(1, reopen().list().size)
        assertFalse(restored!!.activo)
    }
}
