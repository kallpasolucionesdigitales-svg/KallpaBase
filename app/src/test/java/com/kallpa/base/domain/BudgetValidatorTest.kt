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
    fun cantidadInvalida() {
        val budget = Budget(
            id = "budget-1",
            clienteId = "client-1",
            fechaEmisionMillis = 1_000L,
            lines = listOf(line(id = "line-1", cantidad = 0)),
        )

        val errors = BudgetValidator.validate(budget)

        assertFalse(errors.isValid)
        assertEquals(BudgetValidator.CANTIDAD_ERROR, errors.errorFor("line-1"))
    }

    @Test
    fun porcentajeHorasEImportesInvalidos() {
        val ganancia = presupuesto(line(gananciaBps = 10_001))
        assertEquals(
            BudgetValidator.PORCENTAJE_ERROR,
            BudgetValidator.validate(ganancia).errorFor("line-1"),
        )

        val descuento = presupuesto(line(descuentoBps = -1))
        assertEquals(
            BudgetValidator.PORCENTAJE_ERROR,
            BudgetValidator.validate(descuento).errorFor("line-1"),
        )

        val horas = presupuesto(line(horasCents = -1L))
        assertEquals(
            BudgetValidator.HORAS_ERROR,
            BudgetValidator.validate(horas).errorFor("line-1"),
        )

        val importe = presupuesto(line(insumoPapeleriaCents = -1L))
        assertEquals(
            BudgetValidator.IMPORTE_ERROR,
            BudgetValidator.validate(importe).errorFor("line-1"),
        )
    }

    @Test
    fun clienteYLinesObligatorios() {
        val empty = Budget(id = "budget-2", clienteId = "", fechaEmisionMillis = 1_000L)

        val errors = BudgetValidator.validate(empty)

        assertEquals(BudgetValidator.CLIENTE_ERROR, errors.clienteError)
        assertEquals(BudgetValidator.LINES_ERROR, errors.linesError)
    }

    private fun presupuesto(line: BudgetLine) = Budget(
        id = "budget-1",
        clienteId = "client-1",
        fechaEmisionMillis = 1_000L,
        lines = listOf(line),
    )

    private fun line(
        id: String = "line-1",
        cantidad: Int = 1,
        gananciaBps: Int = 3_000,
        descuentoBps: Int = 0,
        horasCents: Long = 50L,
        insumoPapeleriaCents: Long = 350_000L,
    ) = BudgetLine(
        id = id,
        catalogItemId = "item-1",
        descripcion = "Gorra",
        cantidad = cantidad,
        costoBaseCents = 150_000L,
        gananciaBps = gananciaBps,
        descuentoBps = descuentoBps,
        horasCents = horasCents,
        tarifaHoraCents = 1_800_000L,
        insumoPapeleriaCents = insumoPapeleriaCents,
    )
}
