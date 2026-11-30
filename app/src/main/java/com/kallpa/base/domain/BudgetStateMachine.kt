package com.kallpa.base.domain

/** Transiciones permitidas de RF-7. `vencido` se obtiene por derivación temporal, no por acción. */
object BudgetStateMachine {
    private val transitions = mapOf(
        BudgetState.BORRADOR to setOf(BudgetState.ENVIADO),
        BudgetState.ENVIADO to setOf(BudgetState.APROBADO, BudgetState.RECHAZADO),
        BudgetState.APROBADO to setOf(BudgetState.ENTREGADO),
        BudgetState.ENTREGADO to setOf(BudgetState.FINALIZADO),
        BudgetState.RECHAZADO to emptySet(),
        BudgetState.FINALIZADO to emptySet(),
        BudgetState.VENCIDO to emptySet(),
    )

    fun canTransition(from: BudgetState, to: BudgetState): Boolean =
        to in transitions[from].orEmpty()

    fun nextStates(state: BudgetState): List<BudgetState> = enumValues<BudgetState>()
        .filter { canTransition(state, it) }

    fun transition(from: BudgetState, to: BudgetState): BudgetState {
        require(canTransition(from, to)) { "Transición no permitida: $from -> $to" }
        return to
    }
}
