package com.kallpa.base.share

import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetShareIntentFactoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun construyeIntents() {
        val email = BudgetShareIntentFactory.emailIntent(request(BudgetChannel.EMAIL))
        assertEquals(Intent.ACTION_SENDTO, email.action)
        assertTrue(email.dataString.orEmpty().startsWith("mailto:ana@example.com"))
        assertEquals("Presupuesto", email.getStringExtra(Intent.EXTRA_SUBJECT))
        assertTrue(email.getStringExtra(Intent.EXTRA_TEXT).orEmpty().contains("Ana"))

        val whatsapp = BudgetShareIntentFactory.whatsappIntent(request(BudgetChannel.WHATSAPP))
        assertEquals("com.whatsapp", whatsapp.`package`)
        assertTrue(whatsapp.getStringExtra(Intent.EXTRA_TEXT).orEmpty().contains("123456789"))
    }

    @Test
    fun adjuntosUsanFileProvider() {
        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(directory, "presupuesto-test.pdf").apply {
            writeBytes("%PDF-1.4".toByteArray())
        }
        val request = request(BudgetChannel.EMAIL).copy(
            attachment = BudgetAttachment.PDF,
            attachmentPath = file.absolutePath,
        )

        val intent = BudgetShareIntentFactory.build(context, request)

        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("application/pdf", intent.type)
        assertNotNull(IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java))
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)

        val imageRequest = request.copy(
            attachment = BudgetAttachment.IMAGE,
            attachmentPath = file.absolutePath,
        )
        assertEquals("image/png", BudgetShareIntentFactory.build(context, imageRequest).type)
    }

    private fun request(channel: BudgetChannel) = BudgetShareRequest(
        channel = channel,
        destination = if (channel == BudgetChannel.EMAIL) "ana@example.com" else "123456789",
        subject = "Presupuesto",
        body = "Presupuesto para Ana: $6500.00",
    )
}
