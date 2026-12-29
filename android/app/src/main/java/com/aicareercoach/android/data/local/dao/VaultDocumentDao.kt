package com.aicareercoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aicareercoach.android.data.local.entity.VaultDocumentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDocumentDao {
    @Query("SELECT * FROM vault_documents ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VaultDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(document: VaultDocumentEntity)

    @Query("DELETE FROM vault_documents WHERE id = :id")
    suspend fun deleteById(id: String)
}
