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
    }

    @Test
    fun gananciaYDescuentoEnRango() {
        listOf("-1", "100.01", "21.999", "abc").forEach { text ->
            assertEquals(
                BusinessSettingsValidator.GANANCIA_ERROR,
                BusinessSettingsValidator.validate(input(gananciaText = text), 0).gananciaError,
            )
            assertEquals(
                BusinessSettingsValidator.DESCUENTO_ERROR,
                BusinessSettingsValidator.validate(input(descuentoText = text), 0).descuentoError,
            )
        }
        assertEquals(0, BusinessSettingsValidator.parsePercentBps("0"))
        assertEquals(2100, BusinessSettingsValidator.parsePercentBps("21"))
        assertEquals(2150, BusinessSettingsValidator.parsePercentBps("21.5"))
        assertEquals(10000, BusinessSettingsValidator.parsePercentBps("100"))
    }

    @Test
    fun umbralHorasEImportesValidos() {
        assertEquals(
            BusinessSettingsValidator.UMBRAL_ERROR,
            BusinessSettingsValidator.validate(input(umbralText = "0"), 0).umbralError,
        )
        assertNull(BusinessSettingsValidator.validate(input(umbralText = "10"), 0).umbralError)
        assertEquals(
            BusinessSettingsValidator.HORAS_ERROR,
            BusinessSettingsValidator.validate(input(horasText = "-1"), 0).horasError,
        )
        assertEquals(50L, BusinessSettingsValidator.parseHorasCents("0.5"))
        assertEquals(
            BusinessSettingsValidator.IMPORTE_ERROR,
            BusinessSettingsValidator.validate(input(tarifaHoraText = "abc"), 0).tarifaError,
        )
        assertEquals(
            BusinessSettingsValidator.IMPORTE_ERROR,
            BusinessSettingsValidator.validate(input(insumoText = "-1"), 0).insumoError,
        )
    }

    @Test
    fun vigenciaEnRango() {
        listOf("0", "366", "abc").forEach { text ->
            assertEquals(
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
    }

    @Test
    fun convierteEntradaValida() {
        val settings = BusinessSettingsValidator.toSettings(
            input(
                nombre = "  Kallpa Soluciones ",
                identificacionFiscal = " 20-12345678-9 ",
                email = " ana@example.com ",
                moneda = CurrencyOption.PEN,
                vigenciaText = "15",
                prefijo = "PRES",
                siguienteNumeroText = "9",
                gananciaText = "21.5",
                descuentoText = "10",
                umbralText = "10",
                horasText = "0.5",
                tarifaHoraText = "18000",
                insumoText = "3500",
            ),
        )

        assertEquals("Kallpa Soluciones", settings.nombre)
        assertEquals("20-12345678-9", settings.identificacionFiscal)
        assertEquals("ana@example.com", settings.email)
        assertEquals(CurrencyOption.PEN, settings.moneda)
        assertEquals(15, settings.vigenciaDias)
        assertEquals("PRES", settings.numeroPrefijo)
        assertEquals(9, settings.siguienteNumero)
        assertEquals(2150, settings.gananciaBps)
        assertEquals(1000, settings.descuentoBps)
        assertEquals(10, settings.umbralDescuento)
        assertEquals(50L, settings.horasDefaultCents)
        assertEquals(1_800_000L, settings.tarifaHoraDefaultCents)
        assertEquals(350_000L, settings.insumoPapeleriaDefaultCents)
    }

    private fun input(
        nombre: String = "Kallpa Soluciones",
        email: String = "",
        vigenciaText: String = "7",
        prefijo: String = "P",
        siguienteNumeroText: String = "1",
        identificacionFiscal: String = "",
        moneda: CurrencyOption = CurrencyOption.USD,
        gananciaText: String = "30",
        descuentoText: String = "10",
        umbralText: String = "10",
        horasText: String = "0",
        tarifaHoraText: String = "0",
        insumoText: String = "0",
    ) = BusinessSettingsInput(
        nombre = nombre,
        identificacionFiscal = identificacionFiscal,
        email = email,
        moneda = moneda,
        vigenciaText = vigenciaText,
        prefijo = prefijo,
        siguienteNumeroText = siguienteNumeroText,
        gananciaText = gananciaText,
        descuentoText = descuentoText,
        umbralText = umbralText,
        horasText = horasText,
        tarifaHoraText = tarifaHoraText,
        insumoText = insumoText,
    )
}
