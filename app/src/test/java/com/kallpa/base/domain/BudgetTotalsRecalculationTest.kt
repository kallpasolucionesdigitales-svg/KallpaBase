package com.kallpa.base.domain

import com.kallpa.base.ui.budgets.BudgetFormDraft
import com.kallpa.base.ui.budgets.BudgetLineDraft
import com.kallpa.base.ui.budgets.applyTo
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetTotalsRecalculationTest {
    @Test
    fun recalculaTrasEditar() {
        val original = Budget(
            id = "budget-1",
            clienteId = "cli-1",
            fechaEmisionMillis = 1_000L,
            descuentoGlobalBps = 1_000,
            impuestoGlobalBps = 1_800,
            lines = listOf(linea(cantidad = 1)),
        )
        val draft = BudgetFormDraft(
            clienteId = "cli-1",
            lines = listOf(
                BudgetLineDraft(
                    id = "linea-1",
                    catalogItemId = "item-1",
                    descripcion = "Gorra",
                    cantidadText = "2",
                    costoMaterialCents = 220_000L,
                    costoInsumosCents = 130_000L,
                    horasText = "0.5",
                    tarifaHoraText = "2500.00",
                    gastosFijosPorHoraCents = 50_000L,
                    margenGananciaBps = 3_000,
                ),
            ),
            descuentoText = "10",
            impuestoText = "18",
            vigenciaText = "7",
        )

        val editado = draft.applyTo(original)
        val totales = BudgetCalculator.calculate(editado)

        assertEquals("budget-1", editado.id)
        assertEquals(BudgetState.BORRADOR, editado.estado)
        assertEquals(1_000L, editado.fechaEmisionMillis)
        assertEquals(2, editado.lines.first().cantidad)
        assertEquals(1_105_000L, totales.subtotalCents)
        assertEquals(110_500L, totales.descuentoCents)
        assertEquals(179_010L, totales.impuestoCents)
        assertEquals(1_173_510L, totales.montoFinalCents)
    }

    private fun linea(cantidad: Int) = BudgetLine(
        id = "linea-1",
        catalogItemId = "item-1",
        descripcion = "Gorra",
        cantidad = cantidad,
        costoMaterialCents = 220_000L,
        costoInsumosCents = 130_000L,
        horasCents = 50L,
        tarifaHoraCents = 250_000L,
        gastosFijosPorHoraCents = 50_000L,
        margenGananciaBps = 3_000,
    )
}
