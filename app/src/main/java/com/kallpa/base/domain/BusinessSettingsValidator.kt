package com.kallpa.base.domain

import java.io.Serializable
import java.math.BigDecimal
import java.math.RoundingMode

/** Valores crudos del formulario de configuración, tal como los escribe el usuario (spec 010). */
data class BusinessSettingsInput(
    val nombre: String = "",
    val identificacionFiscal: String = "",
    val direccion: String = "",
    val telefono: String = "",
    val email: String = "",
    val moneda: CurrencyOption = CurrencyOption.USD,
    val vigenciaText: String = BusinessSettings.DEFAULT_VIGENCIA_DIAS.toString(),
    val prefijo: String = BusinessSettings.DEFAULT_PREFIX,
    val siguienteNumeroText: String = "1",
    val gananciaText: String = "30",
    val descuentoText: String = "10",
    val umbralText: String = BusinessSettings.DEFAULT_UMBRAL_DESCUENTO.toString(),
    val horasText: String = "0",
    val tarifaHoraText: String = "0",
    val insumoText: String = "0",
) : Serializable {
    private companion object {
        const val serialVersionUID: Long = 1L
    }
}

data class BusinessSettingsValidation(
    val nombreError: String? = null,
    val identificacionError: String? = null,
    val direccionError: String? = null,
    val telefonoError: String? = null,
    val emailError: String? = null,
    val vigenciaError: String? = null,
    val prefijoError: String? = null,
    val siguienteNumeroError: String? = null,
    val gananciaError: String? = null,
    val descuentoError: String? = null,
    val umbralError: String? = null,
    val horasError: String? = null,
    val tarifaError: String? = null,
    val insumoError: String? = null,
) {
    val isValid: Boolean
        get() = nombreError == null &&
            identificacionError == null &&
            direccionError == null &&
            telefonoError == null &&
            emailError == null &&
            vigenciaError == null &&
            prefijoError == null &&
            siguienteNumeroError == null &&
            gananciaError == null &&
            descuentoError == null &&
            umbralError == null &&
            horasError == null &&
            tarifaError == null &&
            insumoError == null
}

/** Reglas de RF-13 de la spec 008 y RF-1 de la spec 010. */
object BusinessSettingsValidator {
    const val NOMBRE_ERROR = "El nombre del negocio es obligatorio"
    const val NOMBRE_LONGITUD_ERROR = "El nombre del negocio no puede superar los 80 caracteres"
    const val IDENTIFICACION_LONGITUD_ERROR =
        "La identificación fiscal no puede superar los 30 caracteres"
    const val DIRECCION_LONGITUD_ERROR = "La dirección no puede superar los 120 caracteres"
    const val TELEFONO_LONGITUD_ERROR = "El teléfono no puede superar los 30 caracteres"
    const val EMAIL_ERROR = "El email no es válido"
    const val EMAIL_LONGITUD_ERROR = "El email no puede superar los 120 caracteres"
    const val VIGENCIA_ERROR = "La vigencia debe estar entre 1 y 365 días"
    const val PREFIJO_ERROR = "El prefijo debe tener entre 1 y 8 letras o números"
    const val SIGUIENTE_NUMERO_ERROR = "El siguiente número debe ser mayor al último asignado"
    const val GANANCIA_ERROR = "La ganancia debe estar entre 0 y 100"
    const val DESCUENTO_ERROR = "El descuento debe estar entre 0 y 100"
    const val UMBRAL_ERROR = "El umbral debe ser mayor a cero"
    const val HORAS_ERROR = "Las horas no pueden ser negativas"
    const val IMPORTE_ERROR = "El importe no es válido"

    private val emailRegex = Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""")
    private val prefijoRegex = Regex("^[A-Z0-9]{1,8}$")

    fun validate(
        input: BusinessSettingsInput,
        maxAssignedSequence: Int,
    ): BusinessSettingsValidation {
        val nombre = input.nombre.trim()
        val identificacion = input.identificacionFiscal.trim()
        val direccion = input.direccion.trim()
        val telefono = input.telefono.trim()
        val email = input.email.trim()
        val prefijo = input.prefijo.trim()
        val vigencia = input.vigenciaText.trim().toIntOrNull()
        val siguiente = input.siguienteNumeroText.trim().toIntOrNull()
        val ganancia = parsePercentBps(input.gananciaText)
        val descuento = parsePercentBps(input.descuentoText)
        val umbral = input.umbralText.trim().toIntOrNull()
        val horas = parseHorasCents(input.horasText)
        val tarifa = CatalogPriceFormatter.parseCents(input.tarifaHoraText)
        val insumo = CatalogPriceFormatter.parseCents(input.insumoText)

        return BusinessSettingsValidation(
            nombreError = validateNombre(nombre),
            identificacionError = validateMax(
                identificacion,
                BusinessSettings.IDENTIFICACION_MAX,
                IDENTIFICACION_LONGITUD_ERROR,
            ),
            direccionError = validateMax(
                direccion,
                BusinessSettings.DIRECCION_MAX,
                DIRECCION_LONGITUD_ERROR,
            ),
            telefonoError = validateMax(
                telefono,
                BusinessSettings.TELEFONO_MAX,
                TELEFONO_LONGITUD_ERROR,
            ),
            emailError = validateEmail(email),
            vigenciaError = validateVigencia(vigencia),
            prefijoError = if (prefijoRegex.matches(prefijo)) null else PREFIJO_ERROR,
            siguienteNumeroError = validateSiguiente(siguiente, maxAssignedSequence),
            gananciaError = validatePercent(ganancia, GANANCIA_ERROR),
            descuentoError = validatePercent(descuento, DESCUENTO_ERROR),
            umbralError = if (umbral != null && umbral >= 1) null else UMBRAL_ERROR,
            horasError = if (horas != null && horas >= 0) null else HORAS_ERROR,
            tarifaError = if (tarifa != null && tarifa >= 0) null else IMPORTE_ERROR,
            insumoError = if (insumo != null && insumo >= 0) null else IMPORTE_ERROR,
        )
    }

    private fun validateNombre(nombre: String): String? = when {
        nombre.isEmpty() -> NOMBRE_ERROR
        nombre.length > BusinessSettings.NOMBRE_MAX -> NOMBRE_LONGITUD_ERROR
        else -> null
    }

    private fun validateEmail(email: String): String? = when {
        email.length > BusinessSettings.EMAIL_MAX -> EMAIL_LONGITUD_ERROR
        email.isNotEmpty() && !emailRegex.matches(email) -> EMAIL_ERROR
        else -> null
    }

    private fun validatePercent(bps: Int?, error: String): String? =
        if (bps != null && bps in 0..10000) null else error

    private fun validateVigencia(vigenciaDias: Int?): String? =
        if (vigenciaDias != null && vigenciaDias in 1..365) null else VIGENCIA_ERROR

    private fun validateSiguiente(siguiente: Int?, maxAssignedSequence: Int): String? =
        if (siguiente != null && siguiente >= 1 && siguiente > maxAssignedSequence) {
            null
        } else {
            SIGUIENTE_NUMERO_ERROR
        }

    /** Convierte una entrada ya validada en la configuración persistible. */
    fun toSettings(input: BusinessSettingsInput): BusinessSettings = BusinessSettings(
        id = BusinessSettings.SINGLE_ID,
        nombre = input.nombre.trim(),
        identificacionFiscal = input.identificacionFiscal.trim(),
        direccion = input.direccion.trim(),
        telefono = input.telefono.trim(),
        email = input.email.trim(),
        moneda = input.moneda,
        vigenciaDias =
        input.vigenciaText.trim().toIntOrNull() ?: BusinessSettings.DEFAULT_VIGENCIA_DIAS,
        numeroPrefijo = input.prefijo.trim(),
        siguienteNumero = input.siguienteNumeroText.trim().toIntOrNull() ?: 1,
        gananciaBps = parsePercentBps(input.gananciaText) ?: BusinessSettings.DEFAULT_GANANCIA_BPS,
        descuentoBps =
        parsePercentBps(input.descuentoText) ?: BusinessSettings.DEFAULT_DESCUENTO_BPS,
        umbralDescuento = input.umbralText.trim().toIntOrNull()
            ?: BusinessSettings.DEFAULT_UMBRAL_DESCUENTO,
        horasDefaultCents = parseHorasCents(input.horasText) ?: 0L,
        tarifaHoraDefaultCents = CatalogPriceFormatter.parseCents(input.tarifaHoraText) ?: 0L,
        insumoPapeleriaDefaultCents = CatalogPriceFormatter.parseCents(input.insumoText) ?: 0L,
    )

    fun toInput(settings: BusinessSettings): BusinessSettingsInput = BusinessSettingsInput(
        nombre = settings.nombre,
        identificacionFiscal = settings.identificacionFiscal,
        direccion = settings.direccion,
        telefono = settings.telefono,
        email = settings.email,
        moneda = settings.moneda,
        vigenciaText = settings.vigenciaDias.toString(),
        prefijo = settings.numeroPrefijo,
        siguienteNumeroText = settings.siguienteNumero.toString(),
        gananciaText = settings.gananciaPorcentajeText(),
        descuentoText = settings.descuentoPorcentajeText(),
        umbralText = settings.umbralDescuento.toString(),
        horasText = decimalText(settings.horasDefaultCents, 100),
        tarifaHoraText = CatalogPriceFormatter.formatPlain(settings.tarifaHoraDefaultCents),
        insumoText = CatalogPriceFormatter.formatPlain(settings.insumoPapeleriaDefaultCents),
    )

    /** Porcentaje con hasta dos decimales a puntos base; `null` si el texto no es válido. */
    fun parsePercentBps(input: String): Int? {
        val value = runCatching { BigDecimal(input.trim()) }.getOrNull()
        return value
            ?.takeIf { it.scale() <= 2 }
            ?.let {
                runCatching {
                    it.multiply(BigDecimal(100))
                        .setScale(0, RoundingMode.HALF_UP)
                        .intValueExact()
                }.getOrNull()
            }
    }

    /** Horas con hasta dos decimales a centésimas; `null` si el texto no es válido. */
    fun parseHorasCents(input: String): Long? {
        val value = runCatching { BigDecimal(input.trim()) }.getOrNull()
        return value
            ?.takeIf { it.scale() <= 2 }
            ?.let {
                runCatching {
                    it.multiply(BigDecimal(100))
                        .setScale(0, RoundingMode.HALF_UP)
                        .longValueExact()
                }.getOrNull()
            }
    }
}

private fun validateMax(value: String, max: Int, error: String): String? =
    value.takeIf { it.length > max }?.let { error }

private fun decimalText(units: Long, divisor: Int): String = BigDecimal(units)
    .divide(BigDecimal(divisor), 2, RoundingMode.HALF_UP)
    .toString()
    .trimEnd('0')
    .trimEnd('.')
    .ifEmpty { "0" }
