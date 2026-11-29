package com.kallpa.base.ui.budgets

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kallpa.base.data.BudgetRepository
import com.kallpa.base.data.CatalogRepository
import com.kallpa.base.data.ClientRepository
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetCalculator
import com.kallpa.base.domain.BudgetClock
import com.kallpa.base.domain.BudgetState as DomainBudgetState
import com.kallpa.base.domain.BudgetStateMachine
import com.kallpa.base.domain.BudgetValidator
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.CatalogPriceFormatter
import com.kallpa.base.share.BudgetAttachment
import com.kallpa.base.share.BudgetChannel
import com.kallpa.base.share.BudgetDocumentData
import com.kallpa.base.share.BudgetDocumentRenderer
import com.kallpa.base.share.BudgetShareRequest
import com.kallpa.base.share.BudgetSharer
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class BudgetLineField { CANTIDAD, HORAS, TARIFA, PRECIO_MANUAL }

enum class BudgetGlobalField { DESCUENTO, IMPUESTO, VIGENCIA }

@Stable
// Un evento público por acción de la UI, igual que CatalogState (spec 005).
@Suppress("TooManyFunctions")
class BudgetState internal constructor(
    private val budgetRepository: BudgetRepository,
    private val clientRepository: ClientRepository,
    private val catalogRepository: CatalogRepository,
    private val sharer: BudgetSharer,
    private val renderer: BudgetDocumentRenderer,
    private val clock: BudgetClock,
    private val scope: CoroutineScope,
    initialDraft: BudgetFormDraft = BudgetFormDraft(),
    private val onDraftChange: (BudgetFormDraft) -> Unit = {},
) {
    var uiState by mutableStateOf(BudgetUiState(draft = initialDraft))
        private set

    fun load() {
        scope.launch {
            uiState = uiState.copy(
                budgets = budgetRepository.list(),
                clients = clientRepository.list(),
                catalogItems = catalogRepository.list(),
                isLoading = false,
            )
        }
    }

    fun newForm(clienteId: String = "") {
        setDraft(BudgetFormDraft(clienteId = clienteId))
        uiState = uiState.copy(validation = null, message = null)
    }

    fun openDetail(id: String) {
        uiState =
            uiState.copy(selectedBudgetId = id, pendingSendConfirmation = false, message = null)
    }

    fun closeDetail() {
        uiState = uiState.copy(selectedBudgetId = null, pendingSendConfirmation = false)
    }

    fun selectClient(id: String) {
        setDraft(uiState.draft.copy(clienteId = id, dialog = BudgetFormDialog.NONE))
    }

    fun openClientPicker() {
        setDraft(uiState.draft.copy(dialog = BudgetFormDialog.CLIENTES))
    }

    fun closeClientPicker() {
        setDraft(uiState.draft.copy(dialog = BudgetFormDialog.NONE))
    }

    fun addLine(item: CatalogItem) {
        val draft = uiState.draft
        val line = item.toDraftLine(UUID.randomUUID().toString())
        setDraft(draft.copy(lines = draft.lines + line))
    }

    fun removeLine(lineId: String) {
        val draft = uiState.draft
        setDraft(draft.copy(lines = draft.lines.filterNot { it.id == lineId }))
    }

    fun onLineChange(lineId: String, field: BudgetLineField, value: String) {
        val draft = uiState.draft
        setDraft(
            draft.copy(
                lines = draft.lines.map { line ->
                    when {
                        line.id != lineId -> line
                        field == BudgetLineField.CANTIDAD -> line.copy(cantidadText = value)
                        field == BudgetLineField.HORAS -> line.copy(horasText = value)
                        field == BudgetLineField.TARIFA -> line.copy(tarifaHoraText = value)
                        else -> line.copy(precioManualText = value)
                    }
                },
            ),
        )
        uiState = uiState.copy(validation = null)
    }

    fun onGlobalChange(field: BudgetGlobalField, value: String) {
        val draft = uiState.draft
        setDraft(
            when (field) {
                BudgetGlobalField.DESCUENTO -> draft.copy(descuentoText = value)
                BudgetGlobalField.IMPUESTO -> draft.copy(impuestoText = value)
                BudgetGlobalField.VIGENCIA -> draft.copy(
                    vigenciaDias = value.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                )
            },
        )
    }

    fun save(onSaved: () -> Unit) {
        val draft = uiState.draft
        val invalidPrices = draft.lines
            .filter { line ->
                line.precioManualText.isNotBlank() &&
                    BudgetValidator.validateManualPrice(line.precioManualText) != null
            }
            .map { it.id }
            .toSet()
        val budget = draft.toDomain(UUID.randomUUID().toString(), clock.nowMillis())
        val validation = BudgetValidator.validate(budget, invalidPrices)
        if (!validation.isValid) {
            uiState = uiState.copy(validation = validation)
            return
        }
        scope.launch {
            budgetRepository.save(budget)
            setDraft(BudgetFormDraft())
            uiState = uiState.copy(budgets = budgetRepository.list(), validation = null)
            onSaved()
        }
    }

    fun setState(id: String, state: DomainBudgetState) {
        val budget = uiState.budgets.firstOrNull { it.id == id } ?: return
        if (!BudgetStateMachine.canTransition(budget.estado, state)) return
        scope.launch {
            budgetRepository.updateState(
                id,
                state,
                budget.fechaEnvioMillis,
                budget.fechaVencimientoMillis,
            )
            load()
        }
    }

    fun confirmSend() {
        val budget = uiState.selectedBudgetId
            ?.let { id -> uiState.budgets.firstOrNull { it.id == id } }
            ?: return
        if (!BudgetStateMachine.canTransition(budget.estado, DomainBudgetState.ENVIADO)) return
        val fechaEnvio = clock.nowMillis()
        val vencimiento = clock.plusDays(budget.vigenciaDias, fechaEnvio)
        scope.launch {
            budgetRepository.updateState(
                budget.id,
                DomainBudgetState.ENVIADO,
                fechaEnvio,
                vencimiento,
            )
            uiState = uiState.copy(pendingSendConfirmation = false)
            load()
        }
    }

    fun confirmSendAfterShare() {
        uiState = uiState.copy(pendingSendConfirmation = true)
    }

    fun dismissSendConfirmation() {
        uiState = uiState.copy(pendingSendConfirmation = false)
    }

    fun dismissMessage() {
        uiState = uiState.copy(message = null)
    }

    fun previewTotals() = BudgetCalculator.calculate(uiState.draft.toDomain("", clock.nowMillis()))

    fun totals(budget: Budget) = BudgetCalculator.calculate(budget)

    fun documentData(budget: Budget): BudgetDocumentData {
        val totals = totals(budget)
        val client = uiState.clients.firstOrNull { it.id == budget.clienteId }
        return BudgetDocumentData(
            cliente = client?.nombre ?: "Cliente desconocido",
            lineas = budget.lines.mapIndexed { index, line ->
                val lineTotals = totals.lines.getOrNull(index)
                val price = lineTotals?.precioLineaCents
                    ?.let(CatalogPriceFormatter::format)
                    .orEmpty()
                "${line.descripcion} x ${line.cantidad}: $price"
            },
            subtotal = CatalogPriceFormatter.format(totals.subtotalCents),
            descuento = CatalogPriceFormatter.format(totals.descuentoCents),
            impuesto = CatalogPriceFormatter.format(totals.impuestoCents),
            montoFinal = CatalogPriceFormatter.format(totals.montoFinalCents),
            estado = budget.estado.label,
            vigencia = "${budget.vigenciaDias} días",
        )
    }

    fun share(budget: Budget, channel: BudgetChannel, attachment: BudgetAttachment): Boolean {
        val client = uiState.clients.firstOrNull { it.id == budget.clienteId }
        val totals = totals(budget)
        val totalText = CatalogPriceFormatter.format(totals.montoFinalCents)
        val body = "Presupuesto para ${client?.nombre.orEmpty()}: $totalText. " +
            "Estado: ${budget.estado.label}"
        val path = when (attachment) {
            BudgetAttachment.NONE -> null
            BudgetAttachment.PDF -> renderer.renderPdf(documentData(budget)).absolutePath
            BudgetAttachment.IMAGE -> renderer.renderImage(documentData(budget)).absolutePath
        }
        val destination = when (channel) {
            BudgetChannel.EMAIL -> client?.email
            BudgetChannel.WHATSAPP -> client?.telefono
        }
        val request =
            BudgetShareRequest(
                channel,
                attachment,
                destination,
                "Presupuesto KallpaBase",
                body,
                path,
            )
        if (!sharer.canShare(request)) {
            uiState = uiState.copy(message = "No hay aplicación disponible para compartir")
            return false
        }
        sharer.share(request)
        return true
    }

    private fun setDraft(draft: BudgetFormDraft) {
        uiState = uiState.copy(draft = draft)
        onDraftChange(draft)
    }

    fun visibleBudgets(query: String): List<Budget> {
        val term = query.trim()
        if (term.isBlank()) return uiState.budgets
        return uiState.budgets.filter { budget ->
            uiState.clientName(budget.clienteId).contains(term, ignoreCase = true) ||
                budget.id.contains(term, ignoreCase = true)
        }
    }
}
