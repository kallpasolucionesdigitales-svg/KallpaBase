package com.kallpa.base.domain

data class CatalogValidationErrors(val descripcion: String? = null, val precio: String? = null) {
    val isValid: Boolean
        get() = descripcion == null && precio == null
}

object CatalogValidator {
    fun validate(descripcion: String, precio: String): CatalogValidationErrors {
        val descripcionError = if (descripcion.isBlank()) "La descripción es obligatoria" else null
        val precioError = if (CatalogPriceFormatter.parseCents(precio) == null) {
            "El precio base no es válido"
        } else {
            null
        }
        return CatalogValidationErrors(descripcion = descripcionError, precio = precioError)
    }
}
