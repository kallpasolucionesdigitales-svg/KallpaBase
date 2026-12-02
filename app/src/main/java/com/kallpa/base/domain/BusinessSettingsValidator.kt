package com.kallpa.base.domain

import java.io.Serializable
import java.math.BigDecimal
import java.math.RoundingMode

/** Valores crudos del formulario de configuración, tal como los escribe el usuario. */
data class BusinessSettingsInput(
    val nombre: String = "",
    val identificacionFiscal: String = "",
    val direccion: String = "",
    val telefono: String = "",
    val email: String = "",
    val moneda: CurrencyOption = CurrencyOption.USD,
    val impuestoText: String = "0",
    val vigenciaText: String = BusinessSettings.DEFAULT_VIGENCIA_DIAS.toString(),
    val prefijo: String = BusinessSettings.DEFAULT_PREFIX,
    val siguienteNumeroText: String = "1",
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
    val impuestoError: String? = null,
    val vigenciaError: String? = null,
    val prefijoError: String? = null,
    val siguienteNumeroError: String? = null,
) {
    val isValid: Boolean
        get() = nombreError == null &&
            identificacionError == null &&
            direccionError == null &&
            telefonoError == null &&
            emailError == null &&
            impuestoError == null &&
            vigenciaError == null &&
            prefijoError == null &&
            siguienteNumeroError == null
}

/** Reglas de RF-13 de la spec 008. */
object BusinessSettingsValidator {
    const val NOMBRE_ERROR = "El nombre del negocio es obligatorio"
    const val NOMBRE_LONGITUD_ERROR = "El nombre del negocio no puede superar los 80 caracteres"
    const val IDENTIFICACION_LONGITUD_ERROR =
        "La identificación fiscal no puede superar los 30 caracteres"
    const val DIRECCION_LONGITUD_ERROR = "La dirección no puede superar los 120 caracteres"
    const val TELEFONO_LONGITUD_ERROR = "El teléfono no puede superar los 30 caracteres"
    const val EMAIL_ERROR = "El email no es válido"
    const val EMAIL_LONGITUD_ERROR = "El email no puede superar los 120 caracteres"
    const val IMPUESTO_ERROR = "El impuesto debe estar entre 0 y 100"
    const val VIGENCIA_ERROR = "La vigencia debe estar entre 1 y 365 días"
    const val PREFIJO_ERROR = "El prefijo debe tener entre 1 y 8 letras o números"
    const val SIGUIENTE_NUMERO_ERROR = "El siguiente número debe ser mayor al último asignado"

    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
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
        val impuesto = parsePercentBps(input.impuestoText)
        val vigencia = input.vigenciaText.trim().toIntOrNull()
        val siguiente = input.siguienteNumeroText.trim().toIntOrNull()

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
            impuestoError = validateImpuesto(impuesto),
            vigenciaError = validateVigencia(vigencia),
            prefijoError = if (prefijoRegex.matches(prefijo)) null else PREFIJO_ERROR,
            siguienteNumeroError = validateSiguiente(siguiente, maxAssignedSequence),
        )
    }

    private fun validateNombre(nombre: String): String? = when {
        nombre.isEmpty() -> NOMBRE_ERROR
        nombre.length > BusinessSettings.NOMBRE_MAX -> NOMBRE_LONGITUD_ERROR
        else -> null
    }

    private fun validateMax(value: String, max: Int, error: String): String? =
        value.takeIf { it.length > max }?.let { error }

    private fun validateEmail(email: String): String? = when {
        email.length > BusinessSettings.EMAIL_MAX -> EMAIL_LONGITUD_ERROR
        email.isNotEmpty() && !emailRegex.matches(email) -> EMAIL_ERROR
        else -> null
    }

    private fun validateImpuesto(impuestoBps: Int?): String? =
        if (impuestoBps != null && impuestoBps in 0..10000) null else IMPUESTO_ERROR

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
        impuestoBps = parsePercentBps(input.impuestoText) ?: 0,
        vigenciaDias =
        input.vigenciaText.trim().toIntOrNull() ?: BusinessSettings.DEFAULT_VIGENCIA_DIAS,
        numeroPrefijo = input.prefijo.trim(),
        siguienteNumero = input.siguienteNumeroText.trim().toIntOrNull() ?: 1,
    )

    fun toInput(settings: BusinessSettings): BusinessSettingsInput = BusinessSettingsInput(
        nombre = settings.nombre,
        identificacionFiscal = settings.identificacionFiscal,
        direccion = settings.direccion,
        telefono = settings.telefono,
        email = settings.email,
        moneda = settings.moneda,
        impuestoText = settings.impuestoPorcentajeText(),
        vigenciaText = settings.vigenciaDias.toString(),
        prefijo = settings.numeroPrefijo,
        siguienteNumeroText = settings.siguienteNumero.toString(),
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
}
