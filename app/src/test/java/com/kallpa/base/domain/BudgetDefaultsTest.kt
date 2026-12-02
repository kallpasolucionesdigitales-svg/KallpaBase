package com.kallpa.base.domain

import com.kallpa.base.ui.budgets.BudgetFormDraft
import com.kallpa.base.ui.budgets.BudgetLineDraft
import com.kallpa.base.ui.budgets.applyTo
import com.kallpa.base.ui.budgets.toDomain
import com.kallpa.base.ui.budgets.toDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetDefaultsTest {
    private val configured = BusinessSettings(
        nombre = "Kallpa Soluciones",
        impuestoBps = 2100,
        vigenciaDias = 15,
        numeroPrefijo = "P",
        siguienteNumero = 8,
    )

    @Test
    fun prefillDesdeConfiguracion() {
        val draft = BudgetFormDraft.newFrom(configured, "cli-1")

        assertEquals("cli-1", draft.clienteId)
        assertEquals("21", draft.impuestoText)
        assertEquals("15", draft.vigenciaText)

        val budget = draft.toDomain("budget-1", 1_000L)
        assertEquals(2100, budget.impuestoGlobalBps)
        assertEquals(15, budget.vigenciaDias)
        assertEquals("", budget.numero)

        val withLine = draft.copy(
            lines = listOf(
                BudgetLineDraft(
                    id = "line-1",
                    catalogItemId = "item-1",
                    descripcion = "Gorra",
                    precioManualText = "100.00",
                ),
            ),
        ).toDomain("budget-2", 1_000L)
        assertEquals(2100L, BudgetCalculator.calculate(withLine).impuestoCents)
    }

    @Test
    fun presupuestoExistenteConservaSusValores() {
        val existente = Budget(
            id = "budget-9",
            clienteId = "cli-1",
            numero = "P-0009",
            fechaEmisionMillis = 1_000L,
            vigenciaDias = 3,
            impuestoGlobalBps = 1800,
        )

        val draft = existente.toDraft()

        assertEquals("18", draft.impuestoText)
        assertEquals("3", draft.vigenciaText)
        assertEquals("P-0009", draft.applyTo(existente).numero)
    }

    @Test
    fun impuestoPorcentajeSeFormateaSinCerosSobrantes() {
        assertEquals("0", BusinessSettings.Default.impuestoPorcentajeText())
        assertEquals("21.5", configured.copy(impuestoBps = 2150).impuestoPorcentajeText())
        assertEquals("100", configured.copy(impuestoBps = 10000).impuestoPorcentajeText())
    }
}
