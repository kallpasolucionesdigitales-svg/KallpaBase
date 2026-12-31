package com.kallpa.base.domain

import com.kallpa.base.ui.budgets.BudgetLineDraft
import com.kallpa.base.ui.budgets.updatedFrom
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetSnapshotRefreshTest {
    @Test
    fun actualizaSoloDescripcionYCostoBase() {
        val linea = linea()
        val item = CatalogItem(
            id = "item-1",
            descripcion = "Gorra actualizada",
            precioBaseCents = 800_000L,
        )

        val resultado = linea.updatedFrom(item)

        assertEquals("Gorra actualizada", resultado.descripcion)
        assertEquals(800_000L, resultado.costoBaseCents)
        assertEquals("5", resultado.cantidadText)
        assertEquals("30", resultado.gananciaText)
        assertEquals("10", resultado.descuentoText)
        assertEquals("0.5", resultado.horasText)
        assertEquals("18000.00", resultado.tarifaHoraText)
        assertEquals("3500.00", resultado.insumoText)
    }

    @Test
    fun itemInactivoNoModificaSnapshot() {
        val linea = linea()
        val inactivo = CatalogItem(
            id = "item-1",
            descripcion = "Gorra vieja",
            precioBaseCents = 900_000L,
            activo = false,
        )

        assertEquals(linea, linea.updatedFrom(inactivo))
        assertEquals(linea, linea.updatedFrom(null))
    }

    private fun linea() = BudgetLineDraft(
        id = "linea-1",
        catalogItemId = "item-1",
        descripcion = "Gorra",
        cantidadText = "5",
        costoBaseCents = 150_000L,
        gananciaText = "30",
        descuentoText = "10",
        horasText = "0.5",
        tarifaHoraText = "18000.00",
        insumoText = "3500.00",
    )
}
