package com.kallpa.base.share

enum class BudgetChannel { EMAIL, WHATSAPP }

enum class BudgetAttachment { NONE, PDF, IMAGE }

data class BudgetShareRequest(
    val channel: BudgetChannel,
    val attachment: BudgetAttachment = BudgetAttachment.NONE,
    val destination: String?,
    val subject: String,
    val body: String,
    val attachmentPath: String? = null,
)

/** Abstracción de la entrega para poder verificar intents con un doble falso. */
interface BudgetSharer {
    fun canShare(request: BudgetShareRequest): Boolean
    fun share(request: BudgetShareRequest): Boolean
}

object EmptyBudgetSharer : BudgetSharer {
    override fun canShare(request: BudgetShareRequest): Boolean = false
    override fun share(request: BudgetShareRequest): Boolean = false
}
