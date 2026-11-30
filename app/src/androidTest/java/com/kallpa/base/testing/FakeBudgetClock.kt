package com.kallpa.base.testing

import com.kallpa.base.domain.BudgetClock

class FakeBudgetClock(private var current: Long = 1_000L) : BudgetClock {
    override fun nowMillis(): Long = current

    override fun plusDays(days: Int, millis: Long): Long = millis + days.toLong() * MILLIS_PER_DAY

    fun advanceTo(value: Long) {
        current = value
    }

    private companion object {
        const val MILLIS_PER_DAY = 86_400_000L
    }
}
