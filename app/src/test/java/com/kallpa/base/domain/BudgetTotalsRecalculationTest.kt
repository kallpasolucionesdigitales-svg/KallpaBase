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
            lines = listOf(linea(cantidad = 1)),
        )
        val draft = BudgetFormDraft(
            clienteId = "cli-1",
            lines = listOf(
                BudgetLineDraft(
                    id = "linea-1",
                    catalogItemId = "item-1",
                    descripcion = "Gorra",
                    cantidadText = "5",
                    costoBaseCents = 150_000L,
                    gananciaText = "30",
                    descuentoText = "0",
                    horasText = "0.5",
                    tarifaHoraText = "18000.00",
                    insumoText = "3500.00",
                ),
            ),
            vigenciaText = "7",
        )

        val editado = draft.applyTo(original)
        val totales = BudgetCalculator.calculate(editado)

        assertEquals("budget-1", editado.id)
        assertEquals(BudgetState.BORRADOR, editado.estado)
        assertEquals(1_000L, editado.fechaEmisionMillis)
        assertEquals(5, editado.lines.first().cantidad)
        assertEquals(1_250_000L, totales.costoFijoTotalCents)
        assertEquals(2_225_000L, totales.totalPresupuestoCents)
    }

    private fun linea(cantidad: Int) = BudgetLine(
        id = "linea-1",
        catalogItemId = "item-1",
        descripcion = "Gorra",
        cantidad = cantidad,
        costoBaseCents = 150_000L,
        gananciaBps = 3_000,
        horasCents = 50L,
        tarifaHoraCents = 1_800_000L,
        insumoPapeleriaCents = 350_000L,
    )
}
