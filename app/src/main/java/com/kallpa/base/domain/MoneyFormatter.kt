package com.kallpa.base.domain

/** Formatea importes en céntimos con el símbolo de la moneda configurada (spec 008). */
class MoneyFormatter(val symbol: String = DEFAULT_SYMBOL) {
    fun format(cents: Long): String = symbol + CatalogPriceFormatter.formatPlain(cents)

    fun formatPlain(cents: Long): String = CatalogPriceFormatter.formatPlain(cents)

    companion object {
        const val DEFAULT_SYMBOL = "$"
        val Default = MoneyFormatter()
    }
}
