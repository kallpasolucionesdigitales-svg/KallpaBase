package com.kallpa.base.share

import android.content.Context
import android.content.Intent

/** Implementación Android de la entrega; no fija el estado `enviado` (decisión confirmada). */
class AndroidBudgetSharer(private val context: Context) : BudgetSharer {
    override fun canShare(request: BudgetShareRequest): Boolean =
        hasActivity(BudgetShareIntentFactory.build(context, request))

    override fun share(request: BudgetShareRequest): Boolean {
        val intent = BudgetShareIntentFactory.build(context, request)
        if (!hasActivity(intent)) return false
        val chooser = Intent.createChooser(intent, "Compartir presupuesto")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.applicationContext.startActivity(chooser)
        return true
    }

    private fun hasActivity(intent: Intent): Boolean =
        context.packageManager.queryIntentActivities(intent, 0).isNotEmpty()
}
