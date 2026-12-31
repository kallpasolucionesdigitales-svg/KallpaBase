package com.kallpa.base.share

import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCaptureTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun generaImagenNoVacia() {
        val file = BudgetDocumentRenderer(context).renderImage(
            BudgetDocumentData(
                cliente = "Ana",
                lineas = listOf("Gorra x 1: $6500.00"),
                base = "$6500.00",
                ganancia = "$0.00",
                costosFijos = "$0.00",
                descuento = "$0.00",
                total = "$6500.00",
                estado = "Borrador",
                vigencia = "7 días",
            ),
        )

        assertTrue(file.exists())
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
        assertTrue(bitmap.width > 0)
        assertTrue(bitmap.height > 0)
        assertTrue(bitmap.hasNonWhitePixel())
        bitmap.recycle()
    }

    private fun android.graphics.Bitmap.hasNonWhitePixel(): Boolean {
        for (y in 0 until height step 4) {
            for (x in 0 until width step 4) {
                if (getPixel(x, y) != Color.WHITE) return true
            }
        }
        return false
    }
}
