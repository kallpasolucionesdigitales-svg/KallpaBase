package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessSettingsValidatorTest {
    @Test
    fun nombreObligatorioYLongitud() {
        val vacio = BusinessSettingsValidator.validate(BusinessSettingsInput(nombre = "  "), 0)
        assertEquals(BusinessSettingsValidator.NOMBRE_ERROR, vacio.nombreError)

        val largo = BusinessSettingsValidator.validate(
            BusinessSettingsInput(nombre = "a".repeat(81)),
            0,
        )
        assertEquals(BusinessSettingsValidator.NOMBRE_LONGITUD_ERROR, largo.nombreError)

        val limite = BusinessSettingsValidator.validate(
            BusinessSettingsInput(nombre = "a".repeat(80)),
            0,
        )
        assertNull(limite.nombreError)
        assertTrue(limite.isValid)
    }

    @Test
    fun emailOpcionalValido() {
        assertNull(BusinessSettingsValidator.validate(input(), 0).emailError)
        assertNull(
            BusinessSettingsValidator.validate(input(email = "ana@example.com"), 0).emailError,
        )
        assertEquals(
            BusinessSettingsValidator.EMAIL_ERROR,
            BusinessSettingsValidator.validate(input(email = "sin-arroba"), 0).emailError,
        )
        assertEquals(
            BusinessSettingsValidator.EMAIL_LONGITUD_ERROR,
            BusinessSettingsValidator.validate(
                input(email = "${"a".repeat(120)}@example.com"),
                0,
            ).emailError,
        )
    }

    @Test
    fun impuestoEnRango() {
        listOf("-1", "100.01", "21.999", "abc").forEach { text ->
            assertEquals(
                "Impuesto inválido: $text",
                BusinessSettingsValidator.IMPUESTO_ERROR,
                BusinessSettingsValidator.validate(input(impuestoText = text), 0).impuestoError,
            )
        }
        assertEquals(0, BusinessSettingsValidator.parsePercentBps("0"))
        assertEquals(2100, BusinessSettingsValidator.parsePercentBps("21"))
        assertEquals(2150, BusinessSettingsValidator.parsePercentBps("21.5"))
        assertEquals(10000, BusinessSettingsValidator.parsePercentBps("100"))
    }

    @Test
    fun vigenciaEnRango() {
        listOf("0", "366", "abc").forEach { text ->
            assertEquals(
                "Vigencia inválida: $text",
                BusinessSettingsValidator.VIGENCIA_ERROR,
                BusinessSettingsValidator.validate(input(vigenciaText = text), 0).vigenciaError,
            )
        }
        listOf("1", "7", "365").forEach { text ->
            assertNull(
                BusinessSettingsValidator.validate(input(vigenciaText = text), 0).vigenciaError,
            )
        }
    }

    @Test
    fun prefijoValido() {
        listOf("", "p-1", "P 1", "123456789").forEach { prefix ->
            assertEquals(
                "Prefijo inválido: $prefix",
                BusinessSettingsValidator.PREFIJO_ERROR,
                BusinessSettingsValidator.validate(input(prefijo = prefix), 0).prefijoError,
            )
        }
        listOf("P", "PRES", "2026").forEach { prefix ->
            assertNull(BusinessSettingsValidator.validate(input(prefijo = prefix), 0).prefijoError)
        }
    }

    @Test
    fun siguienteNumeroMayorAlUltimo() {
        listOf("6", "7").forEach { text ->
            assertEquals(
                BusinessSettingsValidator.SIGUIENTE_NUMERO_ERROR,
                BusinessSettingsValidator.validate(input(siguienteNumeroText = text), 7)
                    .siguienteNumeroError,
            )
        }
        assertNull(
            BusinessSettingsValidator.validate(input(siguienteNumeroText = "8"), 7)
                .siguienteNumeroError,
        )
        assertNull(
            BusinessSettingsValidator.validate(input(siguienteNumeroText = "1"), 0)
                .siguienteNumeroError,
        )
    }

    @Test
    fun convierteEntradaValida() {
        val settings = BusinessSettingsValidator.toSettings(
            input(
                nombre = "  Kallpa Soluciones ",
                identificacionFiscal = " 20-12345678-9 ",
                email = " ana@example.com ",
                moneda = CurrencyOption.PEN,
                impuestoText = "21.5",
                vigenciaText = "15",
                prefijo = "PRES",
                siguienteNumeroText = "9",
            ),
        )

        assertEquals("Kallpa Soluciones", settings.nombre)
        assertEquals("20-12345678-9", settings.identificacionFiscal)
        assertEquals("ana@example.com", settings.email)
        assertEquals(CurrencyOption.PEN, settings.moneda)
        assertEquals(2150, settings.impuestoBps)
        assertEquals(15, settings.vigenciaDias)
        assertEquals("PRES", settings.numeroPrefijo)
        assertEquals(9, settings.siguienteNumero)
    }

    private fun input(
        nombre: String = "Kallpa Soluciones",
        email: String = "",
        impuestoText: String = "0",
        vigenciaText: String = "7",
        prefijo: String = "P",
        siguienteNumeroText: String = "1",
        identificacionFiscal: String = "",
        moneda: CurrencyOption = CurrencyOption.USD,
    ) = BusinessSettingsInput(
        nombre = nombre,
        identificacionFiscal = identificacionFiscal,
        email = email,
        moneda = moneda,
        impuestoText = impuestoText,
        vigenciaText = vigenciaText,
        prefijo = prefijo,
        siguienteNumeroText = siguienteNumeroText,
    )
}
