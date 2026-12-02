package com.kallpa.base.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetEditPolicyTest {
    @Test
    fun soloBorradorEditable() {
        assertTrue(budget(BudgetState.BORRADOR).canEditInPlace())
        BudgetState.entries.filterNot { it == BudgetState.BORRADOR }.forEach { state ->
            assertFalse("El estado $state no debe ser editable", budget(state).canEditInPlace())
        }
    }

    private fun budget(estado: BudgetState) = Budget(
        id = "budget-1",
        clienteId = "cli-1",
        estado = estado,
        fechaEmisionMillis = 1_000L,
    )
}
