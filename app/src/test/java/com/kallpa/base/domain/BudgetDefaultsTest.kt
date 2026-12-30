package com.kallpa.base.domain

import com.kallpa.base.ui.budgets.BudgetFormDraft
import com.kallpa.base.ui.budgets.applyTo
import com.kallpa.base.ui.budgets.toDomain
import com.kallpa.base.ui.budgets.toDraft
import com.kallpa.base.ui.budgets.toDraftLine
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetDefaultsTest {
    private val configured = BusinessSettings(
        nombre = "Kallpa Soluciones",
        vigenciaDias = 15,
        numeroPrefijo = "P",
        siguienteNumero = 8,
        gananciaBps = 3_000,
        descuentoBps = 1_000,
        umbralDescuento = 10,
        horasDefaultCents = 50L,
        tarifaHoraDefaultCents = 1_800_000L,
        insumoPapeleriaDefaultCents = 350_000L,
    )

    @Test
    fun prefillDesdeConfiguracion() {
        val draft = BudgetFormDraft.newFrom(configured, "cli-1")

        assertEquals("cli-1", draft.clienteId)
        assertEquals("15", draft.vigenciaText)

        val budget = draft.toDomain("budget-1", 1_000L)
        assertEquals(15, budget.vigenciaDias)
        assertEquals("", budget.numero)
    }

    @Test
    fun lineaPrecargaDefaultsDeConfiguracion() {
        val item = CatalogItem(id = "item-1", descripcion = "Gorra", precioBaseCents = 150_000L)

        val line = item.toDraftLine("line-1", configured)

        assertEquals(150_000L, line.costoBaseCents)
        assertEquals("30", line.gananciaText)
        assertEquals("0", line.descuentoText)
        assertEquals(false, line.descuentoOverride)
        assertEquals("0.5", line.horasText)
        assertEquals("18000.00", line.tarifaHoraText)
        assertEquals("3500.00", line.insumoText)
    }

    @Test
    fun presupuestoExistenteConservaSusValores() {
        val existente = Budget(
            id = "budget-9",
            clienteId = "cli-1",
            numero = "P-0009",
            fechaEmisionMillis = 1_000L,
            vigenciaDias = 3,
        )

        val draft = existente.toDraft()

        assertEquals("3", draft.vigenciaText)
        assertEquals("P-0009", draft.applyTo(existente).numero)
    }

    @Test
    fun porcentajesSeFormateanSinCerosSobrantes() {
        assertEquals("30", BusinessSettings.Default.gananciaPorcentajeText())
        assertEquals("10", BusinessSettings.Default.descuentoPorcentajeText())
        assertEquals("21.5", configured.copy(gananciaBps = 2150).gananciaPorcentajeText())
        assertEquals("100", configured.copy(descuentoBps = 10000).descuentoPorcentajeText())
    }
}
