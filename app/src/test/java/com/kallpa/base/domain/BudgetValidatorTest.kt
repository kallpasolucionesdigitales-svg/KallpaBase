package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetValidatorTest {
    @Test
    fun cantidadValida() {
        val budget = Budget(
            id = "budget-1",
            clienteId = "client-1",
            fechaEmisionMillis = 1_000L,
            lines = listOf(line(cantidad = 1)),
        )

        assertTrue(BudgetValidator.validate(budget).isValid)
    }

    @Test
    fun cantidadYPrecioInvalidos() {
        val budget = Budget(
            id = "budget-1",
            clienteId = "client-1",
            fechaEmisionMillis = 1_000L,
            lines = listOf(line(id = "line-1", cantidad = 0)),
        )

        val errors = BudgetValidator.validate(budget)

        assertFalse(errors.isValid)
        assertEquals(BudgetValidator.CANTIDAD_ERROR, errors.errorFor("line-1"))
        assertEquals(BudgetValidator.PRECIO_ERROR, BudgetValidator.validateManualPrice("abc"))
        assertEquals(BudgetValidator.PRECIO_ERROR, BudgetValidator.validateManualPrice("-1"))
    }

    @Test
    fun clienteYLinesObligatorios() {
        val empty = Budget(id = "budget-2", clienteId = "", fechaEmisionMillis = 1_000L)

        val errors = BudgetValidator.validate(empty)

        assertEquals(BudgetValidator.CLIENTE_ERROR, errors.clienteError)
        assertEquals(BudgetValidator.LINES_ERROR, errors.linesError)
    }

    private fun line(id: String = "line-1", cantidad: Int = 1) = BudgetLine(
        id = id,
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
