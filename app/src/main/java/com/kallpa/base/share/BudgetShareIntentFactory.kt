package com.kallpa.base.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object BudgetShareIntentFactory {
    const val AUTHORITY_SUFFIX = ".fileprovider"
    private const val WHATSAPP_PACKAGE = "com.whatsapp"

    fun build(context: Context, request: BudgetShareRequest): Intent {
        val base = when (request.channel) {
            BudgetChannel.EMAIL -> emailIntent(request)
            BudgetChannel.WHATSAPP -> whatsappIntent(request)
        }
        val path = request.attachmentPath
        if (path.isNullOrBlank() || request.attachment == BudgetAttachment.NONE) return base
        val file = File(path)
        val mime = if (request.attachment ==
            BudgetAttachment.PDF
        ) {
            "application/pdf"
        } else {
            "image/png"
        }
        val uri = FileProvider.getUriForFile(context, context.packageName + AUTHORITY_SUFFIX, file)
        return Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_SUBJECT, request.subject)
            putExtra(Intent.EXTRA_TEXT, request.body)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun emailIntent(request: BudgetShareRequest): Intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:${request.destination.orEmpty()}")
        putExtra(Intent.EXTRA_SUBJECT, request.subject)
        putExtra(Intent.EXTRA_TEXT, request.body)
    }

    fun whatsappIntent(request: BudgetShareRequest): Intent = Intent(Intent.ACTION_SEND).apply {
        action = Intent.ACTION_SEND
        type = "text/plain"
        setPackage(WHATSAPP_PACKAGE)
        request.destination?.takeIf { it.isNotBlank() }?.let {
            putExtra(Intent.EXTRA_TEXT, "$it: ${request.body}")
        } ?: putExtra(Intent.EXTRA_TEXT, request.body)
    }
}
