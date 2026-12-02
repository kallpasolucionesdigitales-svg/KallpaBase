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

/** Configuración única del negocio (spec 008). */
data class BusinessSettings(
    val id: Int = SINGLE_ID,
    val nombre: String = "",
    val identificacionFiscal: String = "",
    val direccion: String = "",
    val telefono: String = "",
    val email: String = "",
    val moneda: CurrencyOption = CurrencyOption.USD,
    val impuestoBps: Int = 0,
    val vigenciaDias: Int = DEFAULT_VIGENCIA_DIAS,
    val numeroPrefijo: String = DEFAULT_PREFIX,
    val siguienteNumero: Int = 1,
) {
    fun moneyFormatter(): MoneyFormatter = MoneyFormatter(moneda.simbolo)

    /** Impuesto listo para precargar el formulario de presupuesto (21.5 % → "21.5"). */
    fun impuestoPorcentajeText(): String = BigDecimal(impuestoBps.toLong())
        .divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()

    companion object {
        const val SINGLE_ID = 1
        const val DEFAULT_VIGENCIA_DIAS = 7
        const val DEFAULT_PREFIX = "P"
        const val NOMBRE_MAX = 80
        const val IDENTIFICACION_MAX = 30
        const val DIRECCION_MAX = 120
        const val TELEFONO_MAX = 30
        const val EMAIL_MAX = 120

        val Default = BusinessSettings()
    }
}
