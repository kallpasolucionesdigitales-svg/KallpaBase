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

        val precioNegativo = presupuesto().copy(
            lines = listOf(linea(precioUnitarioManualCents = -1L)),
        )
        constanciaInvalida(BudgetValidator.validate(precioNegativo), BudgetValidator.PRECIO_ERROR)

        assertEquals(BudgetValidator.PRECIO_ERROR, BudgetValidator.validateManualPrice("abc"))
        assertNull(BudgetValidator.validateManualPrice("3000.00"))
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

    private fun linea(cantidad: Int = 1, precioUnitarioManualCents: Long? = null) = BudgetLine(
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
        precioUnitarioManualCents = precioUnitarioManualCents,
    )
}
