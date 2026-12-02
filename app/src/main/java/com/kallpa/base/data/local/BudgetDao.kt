package com.kallpa.base.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.kallpa.base.domain.BudgetNumberGenerator
import com.kallpa.base.domain.BusinessSettings

@Dao
@Suppress("TooManyFunctions") // Un DAO con una consulta por operación del repositorio.
interface BudgetDao {
    @Query("SELECT * FROM budget ORDER BY fecha_emision_millis DESC, id DESC")
    suspend fun listBudgets(): List<BudgetEntity>

    @Query("SELECT * FROM budget WHERE id = :id")
    suspend fun getBudget(id: String): BudgetEntity?

    @Query(
        "SELECT * FROM budget_item WHERE budget_id = :budgetId ORDER BY descripcion COLLATE NOCASE ASC",
    )
    suspend fun itemsFor(budgetId: String): List<BudgetItemEntity>

    @Query("SELECT numero FROM budget")
    suspend fun numbers(): List<String>

    @Transaction
    suspend fun saveBudget(budget: BudgetEntity, items: List<BudgetItemEntity>) {
        deleteItems(budget.id)
        save(budget)
        saveItems(items)
    }

    /** Alta atómica: asigna el siguiente número y lo consume solo si toda la escritura prospera. */
    @Transaction
    suspend fun saveNewBudget(budget: BudgetEntity, items: List<BudgetItemEntity>) {
        ensureSettings(BusinessSettingsEntity())
        val prefix = numeroPrefijoRaw() ?: BusinessSettings.DEFAULT_PREFIX
        val sequence = siguienteNumeroRaw() ?: 1
        deleteItems(budget.id)
        save(budget.copy(numero = BudgetNumberGenerator.format(prefix, sequence)))
        saveItems(items)
        updateSiguienteNumero(sequence + 1)
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun ensureSettings(settings: BusinessSettingsEntity)

    @Query("SELECT numero_prefijo FROM business_settings WHERE id = 1")
    suspend fun numeroPrefijoRaw(): String?

    @Query("SELECT siguiente_numero FROM business_settings WHERE id = 1")
    suspend fun siguienteNumeroRaw(): Int?

    @Query("UPDATE business_settings SET siguiente_numero = :next WHERE id = 1")
    suspend fun updateSiguienteNumero(next: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(budget: BudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveItems(items: List<BudgetItemEntity>)

    @Query("DELETE FROM budget_item WHERE budget_id = :budgetId")
    suspend fun deleteItems(budgetId: String)

    @Query(
        "UPDATE budget SET estado = :state, fecha_envio_millis = :fechaEnvio, " +
            "fecha_vencimiento_millis = :fechaVencimiento WHERE id = :id",
    )
    suspend fun updateState(id: String, state: String, fechaEnvio: Long?, fechaVencimiento: Long?)
}
