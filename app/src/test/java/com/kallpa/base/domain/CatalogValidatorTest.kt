package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogValidatorTest {
    @Test
    fun descripcionEnBlanco_muestraError() {
        val errors = CatalogValidator.validate("  ", "12.50")

        assertEquals("La descripción es obligatoria", errors.descripcion)
        assertNull(errors.precio)
        assertFalse(errors.isValid)
    }

    @Test
    fun precioNegativo_muestraError() {
        val errors = CatalogValidator.validate("Fletes", "-1")

        assertNull(errors.descripcion)
        assertEquals("El precio base no es válido", errors.precio)
        assertFalse(errors.isValid)
    }

    @Test
    fun precioConTresDecimales_muestraError() {
        val errors = CatalogValidator.validate("Fletes", "12.345")

        assertEquals("El precio base no es válido", errors.precio)
        assertFalse(errors.isValid)
    }

    @Test
    fun camposValidos_noDevuelveErrores() {
        val errors = CatalogValidator.validate("Fletes", "12.50")

        assertTrue(errors.isValid)
        assertNull(errors.descripcion)
        assertNull(errors.precio)
    }
}
