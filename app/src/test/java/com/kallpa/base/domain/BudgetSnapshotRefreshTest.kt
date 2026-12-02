package com.kallpa.base.domain

import com.kallpa.base.ui.budgets.BudgetLineDraft
import com.kallpa.base.ui.budgets.updatedFrom
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetSnapshotRefreshTest {
    @Test
    fun actualizaDesdeCatalogoActivo() {
        val linea = linea()
        val item = CatalogItem(
            id = "item-1",
            descripcion = "Gorra actualizada",
            precioBaseCents = 800_000L,
            costoMaterialCents = 300_000L,
            costoInsumosCents = 200_000L,
            horasCents = 75L,
            tarifaHoraCents = 300_000L,
            gastosFijosPorHoraCents = 60_000L,
            margenGananciaBps = 4_000,
        )

        val resultado = linea.updatedFrom(item)

        assertEquals("Gorra actualizada", resultado.descripcion)
        assertEquals(300_000L, resultado.costoMaterialCents)
        assertEquals(200_000L, resultado.costoInsumosCents)
        assertEquals("0.75", resultado.horasText)
        assertEquals("3000.00", resultado.tarifaHoraText)
        assertEquals(60_000L, resultado.gastosFijosPorHoraCents)
        assertEquals(4_000, resultado.margenGananciaBps)
        assertEquals("5", resultado.cantidadText)
        assertEquals("7000.00", resultado.precioManualText)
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
        costoMaterialCents = 220_000L,
        costoInsumosCents = 130_000L,
        horasText = "0.5",
        tarifaHoraText = "2500.00",
        gastosFijosPorHoraCents = 50_000L,
        margenGananciaBps = 3_000,
        precioManualText = "7000.00",
    )
}
