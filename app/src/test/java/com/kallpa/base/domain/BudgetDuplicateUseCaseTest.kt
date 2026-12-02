package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetDuplicateUseCaseTest {
    @Test
    fun duplicaSinTocarOriginal() {
        val original = presupuesto(BudgetState.APROBADO, 2_000L, 3_000L)

        val copia = original.duplicate("budget-2", 9_000L)

        assertEquals("budget-1", original.id)
        assertEquals(BudgetState.APROBADO, original.estado)
        assertEquals(2_000L, original.fechaEnvioMillis)
        assertEquals(3_000L, original.fechaVencimientoMillis)
        assertEquals("budget-2", copia.id)
        assertEquals(BudgetState.BORRADOR, copia.estado)
        assertNull(copia.fechaEnvioMillis)
        assertNull(copia.fechaVencimientoMillis)
    }

    @Test
    fun duplicaVencidoComoBorrador() {
        val vencido = presupuesto(BudgetState.VENCIDO, 2_000L, 3_000L)

        val copia = vencido.duplicate("budget-3", 9_000L)

        assertEquals(BudgetState.BORRADOR, copia.estado)
        assertEquals(9_000L, copia.fechaEmisionMillis)
        assertNull(copia.fechaEnvioMillis)
        assertNull(copia.fechaVencimientoMillis)
        assertEquals(BudgetState.VENCIDO, vencido.estado)
    }

    private fun presupuesto(estado: BudgetState, envio: Long?, vencimiento: Long?) = Budget(
        id = "budget-1",
        clienteId = "cli-1",
        estado = estado,
        fechaEmisionMillis = 1_000L,
        fechaEnvioMillis = envio,
        fechaVencimientoMillis = vencimiento,
        lines = listOf(
            BudgetLine(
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
            ),
        ),
    )
}
