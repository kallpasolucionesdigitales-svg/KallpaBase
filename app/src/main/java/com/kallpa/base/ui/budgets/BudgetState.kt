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
import com.kallpa.base.domain.BudgetValidationResult
import com.kallpa.base.domain.BudgetValidator
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CatalogItem
import com.kallpa.base.domain.DiscountSuggestion
import com.kallpa.base.domain.MoneyFormatter
import com.kallpa.base.domain.canEditInPlace
import com.kallpa.base.domain.duplicate
import com.kallpa.base.share.BudgetAttachment
import com.kallpa.base.share.BudgetChannel
import com.kallpa.base.share.BudgetDocumentData
import com.kallpa.base.share.BudgetDocumentRenderer
import com.kallpa.base.share.BudgetShareRequest
import com.kallpa.base.share.BudgetSharer
import com.kallpa.base.share.budgetDocumentData
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class BudgetLineField { CANTIDAD, GANANCIA, DESCUENTO, HORAS, TARIFA, INSUMO }

enum class BudgetGlobalField { VIGENCIA }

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
    private val settings: BusinessSettings = BusinessSettings.Default,
    val moneyFormatter: MoneyFormatter = MoneyFormatter.Default,
    initialDraft: BudgetFormDraft = BudgetFormDraft(),
    initialEditingBudgetId: String? = null,
    initialSelectedBudgetId: String? = null,
    private val onDraftChange: (BudgetFormDraft) -> Unit = {},
    private val onEditingBudgetIdChange: (String?) -> Unit = {},
    private val onSelectedBudgetIdChange: (String?) -> Unit = {},
) {
    var uiState by mutableStateOf(
        BudgetUiState(
            draft = initialDraft,
            editingBudgetId = initialEditingBudgetId,
            selectedBudgetId = initialSelectedBudgetId,
        ),
    )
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
        setDraft(BudgetFormDraft.newFrom(settings, clienteId))
        uiState = uiState.copy(editingBudgetId = null, validation = null, message = null)
        onEditingBudgetIdChange(null)
    }

    fun edit(id: String) {
        val budget = uiState.budgets.firstOrNull { it.id == id } ?: return
        if (!budget.canEditInPlace()) return
        setDraft(budget.toDraft(moneyFormatter))
        uiState = uiState.copy(editingBudgetId = id, validation = null, message = null)
        onEditingBudgetIdChange(id)
    }

    fun duplicate(id: String, onDuplicated: () -> Unit = {}) {
        if (uiState.isSaving) return
        val budget = uiState.budgets.firstOrNull { it.id == id } ?: return
        val copy = budget.duplicate(UUID.randomUUID().toString(), clock.nowMillis())
        uiState = uiState.copy(isSaving = true, message = null)
        scope.launch {
            runCatching {
                budgetRepository.save(copy)
                budgetRepository.list()
            }.onSuccess { budgets ->
                setDraft(copy.toDraft(moneyFormatter))
                uiState = uiState.copy(
                    budgets = budgets,
                    editingBudgetId = copy.id,
                    validation = null,
                    message = null,
                    isSaving = false,
                )
                onEditingBudgetIdChange(copy.id)
                onDuplicated()
            }.onFailure {
                uiState = uiState.copy(
                    message = "No se pudo duplicar el presupuesto",
                    isSaving = false,
                )
            }
        }
    }

    fun openDetail(id: String) {
        uiState =
            uiState.copy(selectedBudgetId = id, pendingSendConfirmation = false, message = null)
        onSelectedBudgetIdChange(id)
    }

    fun closeDetail() {
        uiState = uiState.copy(selectedBudgetId = null, pendingSendConfirmation = false)
        onSelectedBudgetIdChange(null)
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
        val sugerido = DiscountSuggestion.forCantidad(
            1,
            settings.umbralDescuento,
            settings.descuentoBps,
        )
        val line = item.toDraftLine(UUID.randomUUID().toString(), settings, moneyFormatter)
            .copy(descuentoText = decimalText(sugerido.toLong(), 100))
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
                    if (line.id != lineId) {
                        line
                    } else {
                        when (field) {
                            BudgetLineField.CANTIDAD -> line.withCantidad(value)
                            BudgetLineField.GANANCIA -> line.copy(gananciaText = value)
                            BudgetLineField.DESCUENTO ->
                                line.copy(descuentoText = value, descuentoOverride = true)
                            BudgetLineField.HORAS -> line.copy(horasText = value)
                            BudgetLineField.TARIFA -> line.copy(tarifaHoraText = value)
                            BudgetLineField.INSUMO -> line.copy(insumoText = value)
                        }
                    }
                },
            ),
        )
        uiState = uiState.copy(validation = null)
    }

    /** Al cambiar la cantidad se recalcula la sugerencia y se descarta el override (RF-5). */
    private fun BudgetLineDraft.withCantidad(value: String): BudgetLineDraft {
        val cantidad = value.trim().toIntOrNull() ?: 0
        val sugerido = DiscountSuggestion.forCantidad(
            cantidad,
            settings.umbralDescuento,
            settings.descuentoBps,
        )
        return copy(
            cantidadText = value,
            descuentoOverride = false,
            descuentoText = decimalText(sugerido.toLong(), 100),
        )
    }

    fun onGlobalChange(field: BudgetGlobalField, value: String) {
        val draft = uiState.draft
        setDraft(
            when (field) {
                BudgetGlobalField.VIGENCIA -> draft.copy(vigenciaText = value)
            },
        )
        uiState = uiState.copy(validation = null)
    }

    fun refreshLineFromCatalog(lineId: String) {
        val draft = uiState.draft
        val line = draft.lines.firstOrNull { it.id == lineId } ?: return
        val item = uiState.catalogItems.firstOrNull {
            it.id == line.catalogItemId && it.activo
        }
        val refreshed = line.updatedFrom(item)
        if (refreshed === line) {
            uiState = uiState.copy(message = "El producto no está disponible en el catálogo activo")
            return
        }
        setDraft(draft.copy(lines = draft.lines.map { if (it.id == lineId) refreshed else it }))
        uiState = uiState.copy(validation = null, message = null)
    }

    fun save(onSaved: () -> Unit) {
        if (uiState.isSaving) return
        val draft = uiState.draft
        val validation = validateDraft(draft)
        if (!validation.isValid) {
            uiState = uiState.copy(validation = validation)
            return
        }
        val editingId = uiState.editingBudgetId
        uiState = uiState.copy(isSaving = true, message = null)
        scope.launch {
            runCatching {
                if (editingId == null) {
                    budgetRepository.save(
                        draft.toDomain(UUID.randomUUID().toString(), clock.nowMillis()),
                    )
                } else {
                    val original = budgetRepository.get(editingId)
                    if (original == null || !original.canEditInPlace()) {
                        throw BudgetNotEditableException()
                    }
                    budgetRepository.save(draft.applyTo(original))
                }
                budgetRepository.list()
            }.onSuccess { budgets ->
                setDraft(BudgetFormDraft())
                uiState = uiState.copy(
                    budgets = budgets,
                    validation = null,
                    editingBudgetId = null,
                    message = null,
                    isSaving = false,
                )
                onEditingBudgetIdChange(null)
                onSaved()
            }.onFailure { error ->
                uiState = uiState.copy(
                    message = if (error is BudgetNotEditableException) {
                        error.message.orEmpty()
                    } else {
                        "No se pudo guardar el presupuesto"
                    },
                    isSaving = false,
                )
            }
        }
    }

    fun saveAsNew() {
        if (uiState.isSaving) return
        val draft = uiState.draft
        val validation = validateDraft(draft)
        if (!validation.isValid) {
            uiState = uiState.copy(validation = validation)
            return
        }
        val copy = draft.toNewBudget(UUID.randomUUID().toString(), clock.nowMillis())
        uiState = uiState.copy(isSaving = true, message = null)
        scope.launch {
            runCatching {
                budgetRepository.save(copy)
                budgetRepository.list()
            }.onSuccess { budgets ->
                setDraft(copy.toDraft(moneyFormatter))
                uiState = uiState.copy(
                    budgets = budgets,
                    validation = null,
                    editingBudgetId = copy.id,
                    message = null,
                    isSaving = false,
                )
                onEditingBudgetIdChange(copy.id)
            }.onFailure {
                uiState = uiState.copy(
                    message = "No se pudo guardar como nuevo",
                    isSaving = false,
                )
            }
        }
    }

    private fun validateDraft(draft: BudgetFormDraft): BudgetValidationResult =
        BudgetValidator.validate(draft.toDomain("", clock.nowMillis()))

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

    fun documentData(budget: Budget): BudgetDocumentData = budgetDocumentData(
        budget = budget,
        clienteNombre = uiState.clientName(budget.clienteId),
        settings = settings,
        moneyFormatter = moneyFormatter,
    )

    fun share(budget: Budget, channel: BudgetChannel, attachment: BudgetAttachment): Boolean {
        val client = uiState.clients.firstOrNull { it.id == budget.clienteId }
        val totals = totals(budget)
        val totalText = moneyFormatter.format(totals.totalPresupuestoCents)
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

private fun decimalText(units: Long, divisor: Int): String = java.math.BigDecimal(units)
    .divide(java.math.BigDecimal(divisor), 2, java.math.RoundingMode.HALF_UP)
    .toString()
    .trimEnd('0')
    .trimEnd('.')
    .ifEmpty { "0" }

private class BudgetNotEditableException : IllegalStateException("El presupuesto ya no es editable")
