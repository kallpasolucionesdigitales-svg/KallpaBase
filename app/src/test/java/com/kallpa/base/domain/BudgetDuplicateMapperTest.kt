package com.kallpa.base.domain

import com.kallpa.base.testing.FakeBudgetClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetDuplicateMapperTest {
    @Test
    fun copiaCompletaIndependiente() {
        val clock = FakeBudgetClock(5_000L)
        val original = Budget(
            id = "budget-1",
            clienteId = "cli-1",
            estado = BudgetState.ENVIADO,
            fechaEmisionMillis = 1_000L,
            fechaEnvioMillis = 2_000L,
            fechaVencimientoMillis = 3_000L,
            vigenciaDias = 7,
            lines = listOf(linea("linea-1"), linea("linea-2")),
        )

        val copia = original.duplicate("budget-2", clock.nowMillis())

        assertEquals("budget-2", copia.id)
        assertEquals("cli-1", copia.clienteId)
        assertEquals(BudgetState.BORRADOR, copia.estado)
        assertEquals(5_000L, copia.fechaEmisionMillis)
        assertNull(copia.fechaEnvioMillis)
        assertNull(copia.fechaVencimientoMillis)
        assertEquals(7, copia.vigenciaDias)
        assertEquals(2, copia.lines.size)
        assertEquals(
            original.lines.map { it.descripcion }.toSet(),
            copia.lines.map { it.descripcion }.toSet(),
        )
        assertEquals(
            original.lines.map { it.gananciaBps }.toSet(),
            copia.lines.map { it.gananciaBps }.toSet(),
        )
        assertEquals(
            original.lines.map { it.costoBaseCents }.toSet(),
            copia.lines.map { it.costoBaseCents }.toSet(),
        )
        assertNotEquals(
            original.lines.map { it.id }.toSet(),
            copia.lines.map { it.id }.toSet(),
        )
    }

    private fun linea(id: String) = BudgetLine(
        id = id,
        catalogItemId = "item-$id",
        descripcion = "Línea $id",
        cantidad = 2,
        costoBaseCents = 150_000L,
        gananciaBps = 3_000,
        descuentoBps = 1_000,
        horasCents = 50L,
        tarifaHoraCents = 1_800_000L,
        insumoPapeleriaCents = 350_000L,
    )
}
