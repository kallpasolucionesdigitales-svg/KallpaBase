package com.kallpa.base.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_item ORDER BY descripcion COLLATE NOCASE ASC")
    suspend fun list(): List<CatalogItemEntity>

    @Query("SELECT * FROM catalog_item WHERE id = :id")
    suspend fun get(id: String): CatalogItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(item: CatalogItemEntity)

    @Query("UPDATE catalog_item SET activo = :active WHERE id = :id")
    suspend fun setActive(id: String, active: Boolean)
}
