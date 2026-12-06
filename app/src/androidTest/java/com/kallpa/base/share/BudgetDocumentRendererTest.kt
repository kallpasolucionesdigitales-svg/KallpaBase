package com.kallpa.base.share

import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CurrencyOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetDocumentRendererTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun incluyeNumeroYEmisorConfigurados() {
        val settings = BusinessSettings(
            nombre = "Kallpa Soluciones",
            identificacionFiscal = "20-12345678-9",
            telefono = "999888777",
            email = "ana@example.com",
            moneda = CurrencyOption.PEN,
            impuestoBps = 1800,
        )

        val data = budgetDocumentData(
            budget = budget(numero = "P-0007"),
            clienteNombre = "Ana Pérez",
            settings = settings,
            moneyFormatter = settings.moneyFormatter(),
        )

        assertEquals("P-0007", data.numero)
        assertEquals("Kallpa Soluciones", data.emisorNombre)
        assertEquals("20-12345678-9", data.emisorIdentificacion)
        assertEquals("999888777", data.emisorTelefono)
        assertEquals("ana@example.com", data.emisorEmail)
        assertEquals("Ana Pérez", data.cliente)
        assertEquals("Gorra x 1: S/6500.00", data.lineas.single())
        assertEquals("S/6500.00", data.subtotal)
        assertEquals("S/7670.00", data.montoFinal)
    }

    @Test
    fun omiteDatosOpcionalesVacios() {
        val data = budgetDocumentData(
            budget = budget(numero = "", impuestoBps = 0),
            clienteNombre = "Ana Pérez",
        )

        assertEquals("", data.numero)
        assertEquals("", data.emisorNombre)
        assertEquals("", data.emisorIdentificacion)
        assertEquals("", data.emisorTelefono)
        assertEquals("", data.emisorEmail)
        assertEquals("\$6500.00", data.montoFinal)
    }

    @Test
    fun renderPdfGeneraArchivoValido() {
        val settings = BusinessSettings(nombre = "Kallpa Soluciones", moneda = CurrencyOption.USD)
        val data = budgetDocumentData(budget(numero = "P-0001"), "Ana Pérez", settings)

        val file = BudgetDocumentRenderer(context).renderPdf(data)

        assertTrue(file.exists())
        assertTrue(file.length() > 0L)
        assertEquals("%PDF-", file.readBytes().copyOf(5).toString(Charsets.US_ASCII))
    }

    private fun budget(numero: String, impuestoBps: Int = 1800) = Budget(
        id = "budget-1",
        clienteId = "cliente-1",
        numero = numero,
        fechaEmisionMillis = 1_000L,
        impuestoGlobalBps = impuestoBps,
        lines = listOf(
            BudgetLine(
                id = "line-1",
                catalogItemId = "item-1",
                descripcion = "Gorra",
                cantidad = 1,
                costoMaterialCents = 0L,
                costoInsumosCents = 0L,
                horasCents = 0L,
                tarifaHoraCents = 0L,
                gastosFijosPorHoraCents = 0L,
                margenGananciaBps = 0,
                precioUnitarioManualCents = 650_000L,
            ),
        ),
    )
}
