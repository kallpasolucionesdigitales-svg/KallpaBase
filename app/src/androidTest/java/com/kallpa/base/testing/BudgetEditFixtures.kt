package com.kallpa.base.testing

import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetLine
import com.kallpa.base.domain.BudgetState
import com.kallpa.base.domain.CatalogItem

fun editCatalogItem(
    descripcion: String = "Gorra",
    activo: Boolean = true,
    tarifaHoraCents: Long = 250_000L,
    horasCents: Long = 50L,
) = CatalogItem(
    id = "item-1",
    descripcion = descripcion,
    precioBaseCents = 650_000L,
    activo = activo,
    costoMaterialCents = 220_000L,
    costoInsumosCents = 130_000L,
    horasCents = horasCents,
    tarifaHoraCents = tarifaHoraCents,
    gastosFijosPorHoraCents = 50_000L,
    margenGananciaBps = 3_000,
)

fun editLine(
    id: String = "linea-1",
    descripcion: String = "Gorra",
    cantidad: Int = 1,
    precioUnitarioManualCents: Long? = null,
) = BudgetLine(
    id = id,
    catalogItemId = "item-1",
    descripcion = descripcion,
    cantidad = cantidad,
    costoMaterialCents = 220_000L,
    costoInsumosCents = 130_000L,
    horasCents = 50L,
    tarifaHoraCents = 250_000L,
    gastosFijosPorHoraCents = 50_000L,
    margenGananciaBps = 3_000,
    precioUnitarioManualCents = precioUnitarioManualCents,
)

fun editBudget(
    id: String = "budget-1",
    estado: BudgetState = BudgetState.BORRADOR,
    fechaEnvioMillis: Long? = null,
    fechaVencimientoMillis: Long? = null,
    descripcion: String = "Gorra",
) = Budget(
    id = id,
    clienteId = "cli-1",
    estado = estado,
    fechaEmisionMillis = 1_000L,
    fechaEnvioMillis = fechaEnvioMillis,
    fechaVencimientoMillis = fechaVencimientoMillis,
    vigenciaDias = 7,
    descuentoGlobalBps = 1_000,
    impuestoGlobalBps = 1_800,
    lines = listOf(editLine(descripcion = descripcion)),
)
