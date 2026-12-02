package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetNumberGeneratorTest {
    @Test
    fun secuenciaYFormato() {
        assertEquals("P-0001", BudgetNumberGenerator.format("P", 1))
        assertEquals("P-0002", BudgetNumberGenerator.format("P", 2))
        assertEquals("P-10000", BudgetNumberGenerator.format("P", 10000))
        assertEquals("PRES-0007", BudgetNumberGenerator.format("PRES", 7))
        assertEquals("P-0001", BudgetNumberGenerator.format("P", 0))
    }

    @Test
    fun leeSecuenciaDeUnNumeroExistente() {
        assertEquals(7, BudgetNumberGenerator.sequenceOf("P-0007"))
        assertEquals(10000, BudgetNumberGenerator.sequenceOf("P-10000"))
        assertEquals(1, BudgetNumberGenerator.sequenceOf("2026-0001"))
    }

    @Test
    fun ignoraNumerosAjenos() {
        assertNull(BudgetNumberGenerator.sequenceOf(null))
        assertNull(BudgetNumberGenerator.sequenceOf(""))
        assertNull(BudgetNumberGenerator.sequenceOf("P-"))
        assertNull(BudgetNumberGenerator.sequenceOf("P-abc"))
        assertNull(BudgetNumberGenerator.sequenceOf("P-0000"))
    }
}
