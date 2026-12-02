package com.kallpa.base.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kallpa.base.domain.Budget
import com.kallpa.base.domain.BudgetState

@Entity(
    tableName = "budget",
    indices = [Index(value = ["numero"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "cliente_id") val clienteId: String,
    @ColumnInfo(name = "numero", defaultValue = "") val numero: String = "",
    val estado: String,
    @ColumnInfo(name = "fecha_emision_millis") val fechaEmisionMillis: Long,
    @ColumnInfo(name = "fecha_envio_millis") val fechaEnvioMillis: Long? = null,
    @ColumnInfo(name = "fecha_vencimiento_millis") val fechaVencimientoMillis: Long? = null,
    @ColumnInfo(name = "vigencia_dias") val vigenciaDias: Int,
    @ColumnInfo(name = "descuento_global_bps") val descuentoGlobalBps: Int,
    @ColumnInfo(name = "impuesto_global_bps") val impuestoGlobalBps: Int,
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    clienteId = clienteId,
    numero = numero,
    estado = estado.name,
    fechaEmisionMillis = fechaEmisionMillis,
    fechaEnvioMillis = fechaEnvioMillis,
    fechaVencimientoMillis = fechaVencimientoMillis,
    vigenciaDias = vigenciaDias,
    descuentoGlobalBps = descuentoGlobalBps,
    impuestoGlobalBps = impuestoGlobalBps,
)

fun BudgetEntity.toDomain(lines: List<com.kallpa.base.domain.BudgetLine>): Budget = Budget(
    id = id,
    clienteId = clienteId,
    numero = numero,
    estado = runCatching { BudgetState.valueOf(estado) }.getOrDefault(BudgetState.BORRADOR),
    fechaEmisionMillis = fechaEmisionMillis,
    fechaEnvioMillis = fechaEnvioMillis,
    fechaVencimientoMillis = fechaVencimientoMillis,
    vigenciaDias = vigenciaDias,
    descuentoGlobalBps = descuentoGlobalBps,
    impuestoGlobalBps = impuestoGlobalBps,
    lines = lines,
)
