package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetEditValidatorTest {
    @Test
    fun camposInvalidosBloqueanGuardado() {
        val cantidadCero = presupuesto().copy(lines = listOf(linea(cantidad = 0)))
        constanciaInvalida(BudgetValidator.validate(cantidadCero), BudgetValidator.CANTIDAD_ERROR)

        val importeNegativo = presupuesto().copy(lines = listOf(linea(tarifaHoraCents = -1L)))
        constanciaInvalida(BudgetValidator.validate(importeNegativo), BudgetValidator.IMPORTE_ERROR)

        assertEquals(BudgetValidator.VIGENCIA_ERROR, BudgetValidator.validateVigencia(0))
        assertNull(BudgetValidator.validateVigencia(7))

        val vigenciaInvalida = BudgetValidator.validate(presupuesto().copy(vigenciaDias = 0))
        assertFalse(vigenciaInvalida.isValid)
        assertEquals(BudgetValidator.VIGENCIA_ERROR, vigenciaInvalida.vigenciaError)
        assertNull(BudgetValidator.validate(presupuesto()).vigenciaError)
    }

    private fun constanciaInvalida(resultado: BudgetValidationResult, error: String) {
        assertFalse(resultado.isValid)
        assertEquals(error, resultado.errorFor("linea-1"))
    }

    private fun presupuesto() = Budget(
        id = "budget-1",
        clienteId = "cli-1",
        fechaEmisionMillis = 1_000L,
        lines = listOf(linea()),
    )

    private fun linea(cantidad: Int = 1, tarifaHoraCents: Long = 1_800_000L) = BudgetLine(
        id = "linea-1",
        catalogItemId = "item-1",
        descripcion = "Gorra",
        cantidad = cantidad,
        costoBaseCents = 150_000L,
        gananciaBps = 3_000,
        horasCents = 50L,
        tarifaHoraCents = tarifaHoraCents,
        insumoPapeleriaCents = 350_000L,
    )
}
