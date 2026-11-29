package com.kallpa.base.domain

data class CatalogItem(
    val id: String,
    val descripcion: String,
    val precioBaseCents: Long,
    val activo: Boolean = true,
    val costoMaterialCents: Long = 0L,
    val costoInsumosCents: Long = 0L,
    val horasCents: Long = 0L,
    val tarifaHoraCents: Long = DEFAULT_TARIFA_HORA_CENTS,
    val gastosFijosPorHoraCents: Long = DEFAULT_GASTOS_FIJOS_HORA_CENTS,
    val margenGananciaBps: Int = 0,
) {
    companion object {
        const val DEFAULT_TARIFA_HORA_CENTS = 250_000L
        const val DEFAULT_GASTOS_FIJOS_HORA_CENTS = 50_000L
    }
}
