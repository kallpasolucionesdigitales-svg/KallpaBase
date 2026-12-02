package com.kallpa.base.domain

import java.util.UUID

/** Solo un borrador puede modificarse en el lugar; los demás estados solo se duplican. */
fun Budget.canEditInPlace(): Boolean = estado == BudgetState.BORRADOR

/** Copia independiente del presupuesto, siempre como borrador sin fechas de envío ni número. */
fun Budget.duplicate(newId: String, fechaEmisionMillis: Long): Budget = copy(
    id = newId,
    numero = "",
    estado = BudgetState.BORRADOR,
    fechaEmisionMillis = fechaEmisionMillis,
    fechaEnvioMillis = null,
    fechaVencimientoMillis = null,
    lines = lines.map { it.copy(id = UUID.randomUUID().toString()) },
)
