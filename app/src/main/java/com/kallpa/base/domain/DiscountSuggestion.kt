package com.kallpa.base.domain

/** Sugerencia de descuento por volumen (RF-5, spec 010). El umbral es global de Configuración. */
object DiscountSuggestion {
    fun forCantidad(cantidad: Int, umbral: Int, descuentoSugeridoBps: Int): Int =
        if (cantidad >= umbral) descuentoSugeridoBps else 0
}
