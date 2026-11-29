package com.kallpa.base.domain

import com.kallpa.base.testing.FakeBudgetClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetExpirationTest {
    private val clock = FakeBudgetClock()

    @Test
    fun venceSoloDesdeEnviado() {
        val fechaEnvio = clock.nowMillis()
        val vencimiento = clock.plusDays(7, fechaEnvio)
        val enviado = budget(BudgetState.ENVIADO, fechaEnvio, vencimiento)
        clock.advanceTo(vencimiento + 1)

        assertTrue(BudgetExpiration.isExpired(enviado, clock.nowMillis()))
        assertEquals(BudgetState.VENCIDO, BudgetExpiration.apply(enviado, clock.nowMillis()).estado)
        val aprobado = budget(BudgetState.APROBADO, fechaEnvio, vencimiento)
        val rechazado = budget(BudgetState.RECHAZADO, fechaEnvio, vencimiento)
        assertFalse(BudgetExpiration.isExpired(aprobado, clock.nowMillis()))
        assertFalse(
            BudgetExpiration.isExpired(budget(BudgetState.BORRADOR, null, null), clock.nowMillis()),
        )
        assertFalse(BudgetExpiration.isExpired(rechazado, clock.nowMillis()))
    }

    @Test
    fun antesDelVencimiento_noVence() {
        val fechaEnvio = clock.nowMillis()
        val vencimiento = clock.plusDays(7, fechaEnvio)
        val enviado = budget(BudgetState.ENVIADO, fechaEnvio, vencimiento)

        assertFalse(BudgetExpiration.isExpired(enviado, vencimiento - 1))
        assertEquals(enviado, BudgetExpiration.apply(enviado, vencimiento - 1))
    }

    private fun budget(estado: BudgetState, fechaEnvio: Long?, vencimiento: Long?) = Budget(
        id = "budget-1",
        clienteId = "client-1",
        estado = estado,
        fechaEmisionMillis = 1_000L,
        fechaEnvioMillis = fechaEnvio,
        fechaVencimientoMillis = vencimiento,
    )
}
