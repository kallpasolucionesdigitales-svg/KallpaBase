package com.kallpa.base.domain

import java.math.BigDecimal

object CatalogPriceFormatter {
    fun parseCents(input: String): Long? = runCatching { BigDecimal(input.trim()) }
        .getOrNull()
        ?.takeIf { it >= BigDecimal.ZERO && it.scale() <= 2 }
        ?.let { value -> runCatching { value.movePointRight(2).longValueExact() }.getOrNull() }

    fun format(cents: Long): String = "$" + formatPlain(cents)

    fun formatPlain(cents: Long): String {
        val sign = if (cents < 0) "-" else ""
        val magnitude = if (cents == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(cents)
        val whole = magnitude / 100
        val fraction = magnitude % 100
        return "$sign$whole.${fraction.toString().padStart(2, '0')}"
    }
}
