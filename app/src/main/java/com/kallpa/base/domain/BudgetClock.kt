package com.kallpa.base.domain

import java.util.Calendar

/** Reloj inyectable para evaluar el vencimiento sin depender de la hora real en los tests. */
interface BudgetClock {
    fun nowMillis(): Long

    /** Devuelve el final del día local tras [days] días desde [millis]. */
    fun plusDays(days: Int, millis: Long): Long
}

object SystemBudgetClock : BudgetClock {
    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun plusDays(days: Int, millis: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = millis
        calendar.add(Calendar.DATE, days)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}
