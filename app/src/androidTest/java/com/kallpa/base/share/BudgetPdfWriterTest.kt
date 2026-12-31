package com.kallpa.base.share

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry
import com.kallpa.base.domain.BudgetCalculator
import com.kallpa.base.domain.CatalogPriceFormatter
import com.kallpa.base.testing.editBudget
import com.kallpa.base.ui.budgets.applyTo
import com.kallpa.base.ui.budgets.toDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetPdfWriterTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun generaPdfValido() {
        val file = BudgetDocumentRenderer(context).renderPdf(documentData())

        assertTrue(file.exists())
        assertTrue(file.length() > 0L)
        assertEquals("%PDF-", file.readBytes().copyOf(5).toString(Charsets.US_ASCII))

        val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(descriptor)
        renderer.use {
            val page = it.openPage(0)
            val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            assertTrue(bitmap.width > 0)
            page.close()
        }
        descriptor.close()
    }

    @Test
    fun pdfReflejaEdicion() {
        val original = editBudget()
        val borrador = original.toDraft()
        val editado = borrador
            .copy(lines = listOf(borrador.lines.first().copy(cantidadText = "2")))
            .applyTo(original)
        val totales = BudgetCalculator.calculate(editado)
        val datos = budgetDocumentData(editado, "Ana")

        assertEquals("Ana", datos.cliente)
        assertEquals(
            "Gorra x 2: ${CatalogPriceFormatter.format(totales.lines.first().totalLineaCents)}",
            datos.lineas.single(),
        )
        assertEquals(CatalogPriceFormatter.format(totales.baseTotalCents), datos.base)
        assertEquals(CatalogPriceFormatter.format(totales.gananciaTotalCents), datos.ganancia)
        assertEquals(CatalogPriceFormatter.format(totales.costoFijoTotalCents), datos.costosFijos)
        assertEquals(CatalogPriceFormatter.format(totales.descuentoTotalCents), datos.descuento)
        assertEquals(CatalogPriceFormatter.format(totales.totalPresupuestoCents), datos.total)

        val file = BudgetDocumentRenderer(context).renderPdf(datos)
        assertTrue(file.exists())
        assertTrue(file.length() > 0L)
        assertEquals("%PDF-", file.readBytes().copyOf(5).toString(Charsets.US_ASCII))
    }

    private fun documentData() = BudgetDocumentData(
        cliente = "Ana",
        lineas = listOf("Gorra x 1: $6500.00"),
        base = "$6500.00",
        ganancia = "$0.00",
        costosFijos = "$0.00",
        descuento = "$0.00",
        total = "$6500.00",
        estado = "Borrador",
        vigencia = "7 días",
    )
}
