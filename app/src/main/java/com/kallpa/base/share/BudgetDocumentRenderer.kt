package com.kallpa.base.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.util.UUID

data class BudgetDocumentData(
    val cliente: String,
    val lineas: List<String>,
    val subtotal: String,
    val descuento: String,
    val impuesto: String,
    val montoFinal: String,
    val estado: String,
    val vigencia: String,
)

/** Genera el PDF y la imagen del documento sin librerías externas (API 19+). */
class BudgetDocumentRenderer(private val context: Context) {
    fun renderPdf(data: BudgetDocumentData): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        draw(page.canvas, data)
        document.finishPage(page)
        val file = outputFile("pdf")
        file.outputStream().use(document::writeTo)
        document.close()
        return file
    }

    fun renderImage(data: BudgetDocumentData): File {
        val bitmap = Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        draw(canvas, data)
        val file = outputFile("png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }

    private fun outputFile(extension: String): File {
        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
        return File(directory, "presupuesto-${UUID.randomUUID()}.$extension")
    }

    private fun draw(canvas: Canvas, data: BudgetDocumentData) {
        val paint = Paint().apply {
            color = Color.BLACK
            textSize = TEXT_SIZE
            isAntiAlias = true
        }
        val rows = listOf(
            "Presupuesto",
            "Cliente: ${data.cliente}",
        ) + data.lineas + listOf(
            "Subtotal: ${data.subtotal}",
            "Descuento: ${data.descuento}",
            "Impuesto: ${data.impuesto}",
            "Monto final: ${data.montoFinal}",
            "Estado: ${data.estado}",
            "Vigencia: ${data.vigencia}",
        )
        rows.forEachIndexed { index, row ->
            canvas.drawText(row.take(MAX_CHARS), MARGIN, MARGIN + (index + 1) * LINE_HEIGHT, paint)
        }
    }

    private companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN = 40f
        const val LINE_HEIGHT = 28f
        const val TEXT_SIZE = 18f
        const val MAX_CHARS = 70
    }
}
