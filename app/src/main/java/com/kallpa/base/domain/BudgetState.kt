package com.kallpa.base.domain

/** Estados posibles de un presupuesto (RF-7). */
enum class BudgetState(val label: String) {
    BORRADOR("Borrador"),
    ENVIADO("Enviado"),
    APROBADO("Aprobado"),
    RECHAZADO("Rechazado"),
    ENTREGADO("Entregado"),
    FINALIZADO("Finalizado"),
    VENCIDO("Vencido"),
}
