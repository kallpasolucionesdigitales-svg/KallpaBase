package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetCalculatorTest {
    @Test
    fun calculaFilaGorraConTarifaCanonica() {
        val totals = BudgetCalculator.calculateLine(gorraLine())

        assertEquals(350_000L, totals.materialesCents)
        assertEquals(125_000L, totals.manoObraCents)
        assertEquals(25_000L, totals.gastosFijosCents)
        assertEquals(500_000L, totals.costoLineaCents)
        assertEquals(150_000L, totals.gananciaCents)
        assertEquals(650_000L, totals.precioLineaCents)
        assertEquals(650_000L, totals.precioUnitarioCents)
    }

    @Test
    fun calculaFilaAnotadorConCantidad() {
        val totals = BudgetCalculator.calculateLine(
            BudgetLine(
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
            ),
        )

        assertEquals(3_300_000L, totals.materialesCents)
        assertEquals(3_450_000L, totals.costoLineaCents)
        assertEquals(345_000L, totals.gananciaCents)
        assertEquals(3_795_000L, totals.precioLineaCents)
        assertEquals(379_500L, totals.precioUnitarioCents)
    }

    @Test
    fun montoFinalConDescuentoEImpuesto() {
        val budget = Budget(
            id = "budget-1",
            clienteId = "client-1",
            fechaEmisionMillis = 1_000L,
            descuentoGlobalBps = 1_000,
            impuestoGlobalBps = 1_800,
            lines = listOf(gorraLine(), anotadorLine()),
        )

        val totals = BudgetCalculator.calculate(budget)

        assertEquals(4_445_000L, totals.subtotalCents)
        assertEquals(444_500L, totals.descuentoCents)
        assertEquals(720_090L, totals.impuestoCents)
        assertEquals(4_720_590L, totals.montoFinalCents)
    }

    @Test
    fun redondeoHalfUp_enCadaPaso() {
        val budget = Budget(
            id = "budget-redondeo",
            clienteId = "client-1",
            fechaEmisionMillis = 1_000L,
            descuentoGlobalBps = 1_000,
            impuestoGlobalBps = 1_800,
            lines = listOf(gorraLine()),
        )

        val totals = BudgetCalculator.calculate(budget)

        assertEquals(65_000L, totals.descuentoCents)
        assertEquals(105_300L, totals.impuestoCents)
        assertEquals(690_300L, totals.montoFinalCents)
    }

    private fun gorraLine() = BudgetLine(
        id = "gorra",
        catalogItemId = "gorra",
        descripcion = "Gorra",
        cantidad = 1,
        costoMaterialCents = 220_000L,
        costoInsumosCents = 130_000L,
        horasCents = 50L,
        tarifaHoraCents = 250_000L,
        gastosFijosPorHoraCents = 50_000L,
        margenGananciaBps = 3_000,
    )

    private fun anotadorLine() = BudgetLine(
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
    )
}
