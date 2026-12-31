package com.kallpa.base.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kallpa.base.domain.BusinessSettings
import com.kallpa.base.domain.CurrencyOption

@Entity(tableName = "business_settings")
data class BusinessSettingsEntity(
    @PrimaryKey val id: Int = BusinessSettings.SINGLE_ID,
    val nombre: String = "",
    @ColumnInfo(name = "identificacion_fiscal") val identificacionFiscal: String = "",
    val direccion: String = "",
    val telefono: String = "",
    val email: String = "",
    @ColumnInfo(name = "moneda_codigo") val monedaCodigo: String = CurrencyOption.USD.codigo,
    @ColumnInfo(name = "moneda_simbolo") val monedaSimbolo: String = CurrencyOption.USD.simbolo,
    @ColumnInfo(
        name = "vigencia_dias",
    ) val vigenciaDias: Int = BusinessSettings.DEFAULT_VIGENCIA_DIAS,
    @ColumnInfo(
        name = "numero_prefijo",
    ) val numeroPrefijo: String = BusinessSettings.DEFAULT_PREFIX,
    @ColumnInfo(name = "siguiente_numero") val siguienteNumero: Int = 1,
    @ColumnInfo(name = "ganancia_bps") val gananciaBps: Int = BusinessSettings.DEFAULT_GANANCIA_BPS,
    @ColumnInfo(
        name = "descuento_bps",
    ) val descuentoBps: Int = BusinessSettings.DEFAULT_DESCUENTO_BPS,
    @ColumnInfo(name = "umbral_descuento") val umbralDescuento: Int =
        BusinessSettings.DEFAULT_UMBRAL_DESCUENTO,
    @ColumnInfo(name = "horas_default") val horasDefaultCents: Long = 0L,
    @ColumnInfo(name = "tarifa_hora_default") val tarifaHoraDefaultCents: Long = 0L,
    @ColumnInfo(name = "insumo_papeleria_default") val insumoPapeleriaDefaultCents: Long = 0L,
)

fun BusinessSettingsEntity.toDomain(): BusinessSettings = BusinessSettings(
    id = id,
    nombre = nombre,
    identificacionFiscal = identificacionFiscal,
    direccion = direccion,
    telefono = telefono,
    email = email,
    moneda = CurrencyOption.fromCode(monedaCodigo),
    vigenciaDias = vigenciaDias,
    numeroPrefijo = numeroPrefijo,
    siguienteNumero = siguienteNumero,
    gananciaBps = gananciaBps,
    descuentoBps = descuentoBps,
    umbralDescuento = umbralDescuento,
    horasDefaultCents = horasDefaultCents,
    tarifaHoraDefaultCents = tarifaHoraDefaultCents,
    insumoPapeleriaDefaultCents = insumoPapeleriaDefaultCents,
)

fun BusinessSettings.toEntity(): BusinessSettingsEntity = BusinessSettingsEntity(
    id = id,
    nombre = nombre,
    identificacionFiscal = identificacionFiscal,
    direccion = direccion,
    telefono = telefono,
    email = email,
    monedaCodigo = moneda.codigo,
    monedaSimbolo = moneda.simbolo,
    vigenciaDias = vigenciaDias,
    numeroPrefijo = numeroPrefijo,
    siguienteNumero = siguienteNumero,
    gananciaBps = gananciaBps,
    descuentoBps = descuentoBps,
    umbralDescuento = umbralDescuento,
    horasDefaultCents = horasDefaultCents,
    tarifaHoraDefaultCents = tarifaHoraDefaultCents,
    insumoPapeleriaDefaultCents = insumoPapeleriaDefaultCents,
)
