package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {
    @Test
    fun formateaSegunConfiguracion() {
        assertEquals("\$12.50", MoneyFormatter.Default.format(1250L))
        assertEquals("\$0.00", MoneyFormatter.Default.format(0L))
        assertEquals("S/12.50", MoneyFormatter("S/").format(1250L))
        assertEquals("€15.00", MoneyFormatter("€").format(1500L))
        assertEquals("Bs1.00", MoneyFormatter(CurrencyOption.BOB.simbolo).format(100L))
        assertEquals("R$9.99", MoneyFormatter(CurrencyOption.BRL.simbolo).format(999L))
    }

    @Test
    fun formatPlainOmiteSimbolo() {
        assertEquals("12.50", MoneyFormatter("S/").formatPlain(1250L))
        assertEquals("12.50", MoneyFormatter.Default.formatPlain(1250L))
        assertEquals("0.00", MoneyFormatter("€").formatPlain(0L))
    }

    @Test
    fun catalogoDeMonedasConDosDecimales() {
        assertEquals("$", CurrencyOption.USD.simbolo)
        assertEquals("S/", CurrencyOption.PEN.simbolo)
        assertEquals("€", CurrencyOption.EUR.simbolo)
        assertEquals(CurrencyOption.USD, CurrencyOption.fromCode("USD"))
        assertEquals(CurrencyOption.PEN, CurrencyOption.fromCode("PEN"))
        assertEquals(CurrencyOption.USD, CurrencyOption.fromCode("CLP"))
        assertEquals(CurrencyOption.USD, CurrencyOption.fromCode(null))
    }
}
