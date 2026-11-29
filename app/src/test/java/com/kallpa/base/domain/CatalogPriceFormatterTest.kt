package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatalogPriceFormatterTest {
    @Test
    fun parseaCents() {
        assertEquals(1250L, CatalogPriceFormatter.parseCents("12.50"))
        assertEquals(1500L, CatalogPriceFormatter.parseCents("15"))
        assertEquals(0L, CatalogPriceFormatter.parseCents("0"))
    }

    @Test
    fun rechazaPreciosInvalidos() {
        assertNull(CatalogPriceFormatter.parseCents(""))
        assertNull(CatalogPriceFormatter.parseCents("  "))
        assertNull(CatalogPriceFormatter.parseCents("-1"))
        assertNull(CatalogPriceFormatter.parseCents("12.345"))
        assertNull(CatalogPriceFormatter.parseCents("abc"))
    }

    @Test
    fun formateaConSimboloDolar() {
        assertEquals("\$12.50", CatalogPriceFormatter.format(1250L))
        assertEquals("\$15.00", CatalogPriceFormatter.format(1500L))
        assertEquals("\$0.00", CatalogPriceFormatter.format(0L))
    }
}
