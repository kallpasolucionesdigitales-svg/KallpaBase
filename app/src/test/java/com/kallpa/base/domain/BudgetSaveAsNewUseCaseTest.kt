package com.kallpa.base.domain

import com.kallpa.base.ui.budgets.toDraft
import com.kallpa.base.ui.budgets.toNewBudget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetSaveAsNewUseCaseTest {
    @Test
    fun guardaCopiaSinTocarOriginal() {
        val original = Budget(
            id = "budget-1",
            clienteId = "cli-1",
            fechaEmisionMillis = 1_000L,
            lines = listOf(linea()),
        )
        val borrador = original.toDraft()
        val draft = borrador.copy(
            clienteId = "cli-2",
            lines = listOf(borrador.lines.first().copy(cantidadText = "3")),
        )

        val copia = draft.toNewBudget("budget-2", 9_000L)

        assertNotEquals(original.id, copia.id)
        assertEquals(BudgetState.BORRADOR, copia.estado)
        assertEquals(9_000L, copia.fechaEmisionMillis)
        assertEquals("cli-2", copia.clienteId)
        assertEquals(3, copia.lines.first().cantidad)
        assertEquals("cli-1", original.clienteId)
        assertEquals(1, original.lines.first().cantidad)
        assertEquals(1_000L, original.fechaEmisionMillis)
        assertEquals(BudgetState.BORRADOR, original.estado)
        assertNotEquals(original.lines.first().id, copia.lines.first().id)
        assertNotEquals(borrador.lines.first().id, copia.lines.first().id)
        assertTrue(
            copia.lines.map { it.id }.intersect(original.lines.map { it.id }.toSet()).isEmpty(),
        )
    }

    private fun linea() = BudgetLine(
        id = "linea-1",
        catalogItemId = "item-1",
        descripcion = "Gorra",
        cantidad = 1,
        costoMaterialCents = 220_000L,
        costoInsumosCents = 130_000L,
        horasCents = 50L,
        tarifaHoraCents = 250_000L,
        gastosFijosPorHoraCents = 50_000L,
        margenGananciaBps = 3_000,
    )
}
