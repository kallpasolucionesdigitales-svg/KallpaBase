package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetCalculatorTest {
    @Test
    fun item1Gorra() {
        val totals = BudgetCalculator.calculateLine(
            linea(costoBase = 150_000L, cantidad = 5, gananciaBps = 3_000, descuentoBps = 0),
        )
        assertEquals(750_000L, totals.baseLineaCents)
        assertEquals(225_000L, totals.gananciaCents)
        assertEquals(900_000L, totals.manoObraCents)
        assertEquals(350_000L, totals.insumoCents)
        assertEquals(1_250_000L, totals.costoFijoCents)
        assertEquals(0L, totals.descuentoTotalCents)
        assertEquals(2_225_000L, totals.totalLineaCents)
    }

    @Test
    fun item2Remera() {
        val totals = BudgetCalculator.calculateLine(
            linea(costoBase = 850_000L, cantidad = 10, gananciaBps = 2_000, descuentoBps = 1_000),
        )
        assertEquals(8_500_000L, totals.baseLineaCents)
        assertEquals(1_700_000L, totals.gananciaCents)
        assertEquals(1_250_000L, totals.costoFijoCents)
        assertEquals(1_145_000L, totals.descuentoTotalCents)
        assertEquals(10_305_000L, totals.totalLineaCents)
    }

    @Test
    fun splitDescuento() {
        val totals = BudgetCalculator.calculateLine(
            linea(costoBase = 850_000L, cantidad = 10, gananciaBps = 2_000, descuentoBps = 1_000),
        )
        assertEquals(1_020_000L, totals.descuentoSobreProductoCents)
        assertEquals(125_000L, totals.descuentoSobreCostoFijoCents)
        assertEquals(
            totals.descuentoTotalCents,
            totals.descuentoSobreProductoCents + totals.descuentoSobreCostoFijoCents,
        )
    }

    @Test
    fun totalPresupuestoDosLineas() {
        val budget = Budget(
            id = "b1",
            clienteId = "c1",
            fechaEmisionMillis = 0L,
            lines = listOf(
                linea(costoBase = 150_000L, cantidad = 5, gananciaBps = 3_000, descuentoBps = 0),
                linea(
                    id = "l2",
                    costoBase = 850_000L,
                    cantidad = 10,
                    gananciaBps = 2_000,
                    descuentoBps = 1_000,
                ),
            ),
        )
        val totals = BudgetCalculator.calculate(budget)
        assertEquals(12_530_000L, totals.totalPresupuestoCents)
        assertEquals(1_145_000L, totals.descuentoTotalCents)
        assertEquals(2_500_000L, totals.costoFijoTotalCents)
    }

    @Test
    fun componentesEnCero() {
        val totals = BudgetCalculator.calculateLine(
            linea(
                costoBase = 150_000L,
                cantidad = 5,
                gananciaBps = 3_000,
                descuentoBps = 0,
                horasCents = 0L,
                tarifaHoraCents = 0L,
                insumoPapeleriaCents = 0L,
            ),
        )
        assertEquals(0L, totals.costoFijoCents)
        assertEquals(975_000L, totals.totalLineaCents)
    }

    private fun linea(
        id: String = "l1",
        costoBase: Long,
        cantidad: Int,
        gananciaBps: Int,
        descuentoBps: Int,
        horasCents: Long = 50L,
        tarifaHoraCents: Long = 1_800_000L,
        insumoPapeleriaCents: Long = 350_000L,
    ) = BudgetLine(
        id = id,
        catalogItemId = "item-$id",
        descripcion = "Ítem $id",
        cantidad = cantidad,
        costoBaseCents = costoBase,
        gananciaBps = gananciaBps,
        descuentoBps = descuentoBps,
        horasCents = horasCents,
        tarifaHoraCents = tarifaHoraCents,
        insumoPapeleriaCents = insumoPapeleriaCents,
    )
}
