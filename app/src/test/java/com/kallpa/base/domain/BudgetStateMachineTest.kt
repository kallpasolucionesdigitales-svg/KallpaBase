package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetStateMachineTest {
    @Test
    fun transicionesValidas() {
        assertTrue(BudgetStateMachine.canTransition(BudgetState.BORRADOR, BudgetState.ENVIADO))
        assertEquals(
            BudgetState.ENVIADO,
            BudgetStateMachine.transition(BudgetState.BORRADOR, BudgetState.ENVIADO),
        )
        assertTrue(BudgetStateMachine.canTransition(BudgetState.ENVIADO, BudgetState.APROBADO))
        assertTrue(BudgetStateMachine.canTransition(BudgetState.ENVIADO, BudgetState.RECHAZADO))
        assertTrue(BudgetStateMachine.canTransition(BudgetState.APROBADO, BudgetState.ENTREGADO))
        assertTrue(BudgetStateMachine.canTransition(BudgetState.ENTREGADO, BudgetState.FINALIZADO))
    }

    @Test
    fun transicionesInvalidas() {
        assertFalse(BudgetStateMachine.canTransition(BudgetState.BORRADOR, BudgetState.APROBADO))
        assertFalse(BudgetStateMachine.canTransition(BudgetState.RECHAZADO, BudgetState.ENVIADO))
        assertFalse(BudgetStateMachine.canTransition(BudgetState.FINALIZADO, BudgetState.ENTREGADO))
        assertTrue(BudgetStateMachine.nextStates(BudgetState.RECHAZADO).isEmpty())
        assertTrue(BudgetStateMachine.nextStates(BudgetState.VENCIDO).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun transicionRechazada_lanzaExcepcion() {
        BudgetStateMachine.transition(BudgetState.BORRADOR, BudgetState.FINALIZADO)
    }
}
