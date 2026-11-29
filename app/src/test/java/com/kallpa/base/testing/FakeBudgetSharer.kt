package com.kallpa.base.testing

import com.kallpa.base.share.BudgetShareRequest
import com.kallpa.base.share.BudgetSharer

class FakeBudgetSharer(private val available: Boolean = true) : BudgetSharer {
    val requests = mutableListOf<BudgetShareRequest>()

    override fun canShare(request: BudgetShareRequest): Boolean = available

    override fun share(request: BudgetShareRequest): Boolean {
        requests.add(request)
        return available
    }
}
