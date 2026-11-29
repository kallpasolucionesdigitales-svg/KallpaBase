package com.kallpa.base.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budget ORDER BY fecha_emision_millis DESC, id DESC")
    suspend fun listBudgets(): List<BudgetEntity>

    @Query("SELECT * FROM budget WHERE id = :id")
    suspend fun getBudget(id: String): BudgetEntity?

    @Query(
        "SELECT * FROM budget_item WHERE budget_id = :budgetId ORDER BY descripcion COLLATE NOCASE ASC",
    )
    suspend fun itemsFor(budgetId: String): List<BudgetItemEntity>

    @Transaction
    suspend fun saveBudget(budget: BudgetEntity, items: List<BudgetItemEntity>) {
        deleteItems(budget.id)
        save(budget)
        saveItems(items)
    }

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
