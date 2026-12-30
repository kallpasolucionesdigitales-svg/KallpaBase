package com.kallpa.base.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class DiscountSuggestionTest {
    @Test
    fun sugiereDescuentoAlAlcanzarUmbral() {
        assertEquals(1_000, DiscountSuggestion.forCantidad(10, 10, 1_000))
        assertEquals(1_000, DiscountSuggestion.forCantidad(15, 10, 1_000))
    }

    @Test
    fun sinDescuentoBajoUmbral() {
        assertEquals(0, DiscountSuggestion.forCantidad(9, 10, 1_000))
        assertEquals(0, DiscountSuggestion.forCantidad(1, 10, 1_000))
    }

    @Test
    fun respetaUmbralYValorConfigurado() {
        assertEquals(500, DiscountSuggestion.forCantidad(5, 5, 500))
        assertEquals(0, DiscountSuggestion.forCantidad(4, 5, 500))
    }
}
