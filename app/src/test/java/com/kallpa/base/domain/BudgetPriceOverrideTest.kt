package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetPriceOverrideTest {
    @Test
    fun precioMayorConAviso() {
        val line = BudgetLine(
            id = "anotador",
            catalogItemId = "anotador",
            descripcion = "Anotador",
            cantidad = 10,
            costoMaterialCents = 220_000L,
            costoInsumosCents = 110_000L,
            horasCents = 50L,
            tarifaHoraCents = 250_000L,
            gastosFijosPorHoraCents = 50_000L,
            margenGananciaBps = 1_000,
            precioUnitarioManualCents = 300_000L,
        )

        val totals = BudgetCalculator.calculateLine(line)

        assertEquals(3_000_000L, totals.precioLineaCents)
        assertEquals(300_000L, totals.precioUnitarioCents)
        assertTrue(totals.precioBajoCosto)
        assertEquals(345_000L, totals.gananciaCents)
    }
}
