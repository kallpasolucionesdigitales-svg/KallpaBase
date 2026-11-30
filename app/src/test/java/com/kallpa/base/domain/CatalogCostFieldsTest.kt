package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogCostFieldsTest {
    @Test
    fun defaultsDeLaPlanilla() {
        val item = CatalogItem(id = "1", descripcion = "Gorra", precioBaseCents = 650_000L)

        assertEquals(0L, item.costoMaterialCents)
        assertEquals(0L, item.costoInsumosCents)
        assertEquals(0L, item.horasCents)
        assertEquals(250_000L, item.tarifaHoraCents)
        assertEquals(50_000L, item.gastosFijosPorHoraCents)
        assertEquals(0, item.margenGananciaBps)
    }

    @Test
    fun camposPersonalizadosSeConservan() {
        val item = CatalogItem(
            id = "2",
            descripcion = "Anotador",
            precioBaseCents = 379_500L,
            costoMaterialCents = 220_000L,
            costoInsumosCents = 110_000L,
            horasCents = 50L,
            tarifaHoraCents = 250_000L,
            gastosFijosPorHoraCents = 50_000L,
            margenGananciaBps = 1_000,
        )

        assertEquals(220_000L, item.costoMaterialCents)
        assertEquals(50L, item.horasCents)
        assertEquals(1_000, item.margenGananciaBps)
    }
}
