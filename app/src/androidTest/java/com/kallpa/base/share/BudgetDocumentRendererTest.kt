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
        assertEquals("Gorra x 5: S/22250.00", data.lineas.single())
        assertEquals("S/7500.00", data.base)
        assertEquals("S/2250.00", data.ganancia)
        assertEquals("S/12500.00", data.costosFijos)
        assertEquals("S/0.00", data.descuento)
        assertEquals("S/22250.00", data.total)
    }

    @Test
    fun desgloseNuevoConDescuentoPorLinea() {
        val data = budgetDocumentData(
            budget = Budget(
                id = "budget-2",
                clienteId = "cliente-1",
                numero = "P-0002",
                fechaEmisionMillis = 1_000L,
                lines = listOf(
                    BudgetLine(
                        id = "line-2",
                        catalogItemId = "item-2",
                        descripcion = "Remera",
                        cantidad = 10,
                        costoBaseCents = 850_000L,
                        gananciaBps = 2_000,
                        descuentoBps = 1_000,
                        horasCents = 50L,
                        tarifaHoraCents = 1_800_000L,
                        insumoPapeleriaCents = 350_000L,
                    ),
                ),
            ),
            clienteNombre = "Ana Pérez",
        )

        assertEquals("Remera x 10: \$103050.00", data.lineas.single())
        assertEquals("\$85000.00", data.base)
        assertEquals("\$17000.00", data.ganancia)
        assertEquals("\$12500.00", data.costosFijos)
        assertEquals("\$11450.00", data.descuento)
        assertEquals("\$103050.00", data.total)
    }

    @Test
    fun omiteDatosOpcionalesVacios() {
        val data = budgetDocumentData(
            budget = budget(
                numero = "",
                costoBaseCents = 650_000L,
                cantidad = 1,
                gananciaBps = 0,
                horasCents = 0L,
                tarifaHoraCents = 0L,
                insumoPapeleriaCents = 0L,
            ),
            clienteNombre = "Ana Pérez",
        )

        assertEquals("", data.numero)
        assertEquals("", data.emisorNombre)
        assertEquals("", data.emisorIdentificacion)
        assertEquals("", data.emisorTelefono)
        assertEquals("", data.emisorEmail)
        assertEquals("\$6500.00", data.total)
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

    private fun budget(
        numero: String,
        costoBaseCents: Long = 150_000L,
        cantidad: Int = 5,
        gananciaBps: Int = 3_000,
        horasCents: Long = 50L,
        tarifaHoraCents: Long = 1_800_000L,
        insumoPapeleriaCents: Long = 350_000L,
    ) = Budget(
        id = "budget-1",
        clienteId = "cliente-1",
        numero = numero,
        fechaEmisionMillis = 1_000L,
        lines = listOf(
            BudgetLine(
                id = "line-1",
                catalogItemId = "item-1",
                descripcion = "Gorra",
                cantidad = cantidad,
                costoBaseCents = costoBaseCents,
                gananciaBps = gananciaBps,
                horasCents = horasCents,
                tarifaHoraCents = tarifaHoraCents,
                insumoPapeleriaCents = insumoPapeleriaCents,
            ),
        ),
    )
}
