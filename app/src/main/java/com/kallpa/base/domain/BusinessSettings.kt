package com.kallpa.base.domain

import java.math.BigDecimal
import java.math.RoundingMode

/** Monedas admitidas en el MVP: código ISO 4217 y símbolo de presentación. */
enum class CurrencyOption(val codigo: String, val simbolo: String) {
    USD("USD", "$"),
    PEN("PEN", "S/"),
    ARS("ARS", "$"),
    EUR("EUR", "€"),
    BOB("BOB", "Bs"),
    BRL("BRL", "R$"),
    ;

    companion object {
        fun fromCode(code: String?): CurrencyOption =
            entries.firstOrNull { it.codigo == code } ?: USD
    }
}

/** Configuración única del negocio (specs 008 y 010). Sin impuesto. */
data class BusinessSettings(
    val id: Int = SINGLE_ID,
    val nombre: String = "",
    val identificacionFiscal: String = "",
    val direccion: String = "",
    val telefono: String = "",
    val email: String = "",
    val moneda: CurrencyOption = CurrencyOption.USD,
    val vigenciaDias: Int = DEFAULT_VIGENCIA_DIAS,
    val numeroPrefijo: String = DEFAULT_PREFIX,
    val siguienteNumero: Int = 1,
    val gananciaBps: Int = DEFAULT_GANANCIA_BPS,
    val descuentoBps: Int = DEFAULT_DESCUENTO_BPS,
    val umbralDescuento: Int = DEFAULT_UMBRAL_DESCUENTO,
    val horasDefaultCents: Long = 0L,
    val tarifaHoraDefaultCents: Long = 0L,
    val insumoPapeleriaDefaultCents: Long = 0L,
) {
    fun moneyFormatter(): MoneyFormatter = MoneyFormatter(moneda.simbolo)

    fun gananciaPorcentajeText(): String = bpsToText(gananciaBps)

    fun descuentoPorcentajeText(): String = bpsToText(descuentoBps)

    private fun bpsToText(bps: Int): String = BigDecimal(bps.toLong())
        .divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()

    companion object {
        const val SINGLE_ID = 1
        const val DEFAULT_VIGENCIA_DIAS = 7
        const val DEFAULT_PREFIX = "P"
        const val DEFAULT_GANANCIA_BPS = 3000
        const val DEFAULT_DESCUENTO_BPS = 1000
        const val DEFAULT_UMBRAL_DESCUENTO = 10
        const val NOMBRE_MAX = 80
        const val IDENTIFICACION_MAX = 30
        const val DIRECCION_MAX = 120
        const val TELEFONO_MAX = 30
        const val EMAIL_MAX = 120

        val Default = BusinessSettings()
    }
}
