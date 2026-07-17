package com.cycleflow.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "pending_syncs")
data class PendingSync(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val entityId: String,
    val action: String,
    val payload: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0
)

@Dao
interface PendingSyncDao {
    @Query("SELECT * FROM pending_syncs ORDER BY createdAt ASC")
    fun getAllPending(): Flow<List<PendingSync>>

    @Query("SELECT * FROM pending_syncs ORDER BY createdAt ASC")
    suspend fun getAllPendingSync(): List<PendingSync>

    @Query("SELECT COUNT(*) FROM pending_syncs")
    fun getPendingCount(): Flow<Int>

    @Insert
    suspend fun insert(sync: PendingSync)

    @Delete
    suspend fun delete(sync: PendingSync)

    @Query("DELETE FROM pending_syncs")
    suspend fun deleteAll()

    @Query("UPDATE pending_syncs SET retryCount = retryCount + 1 WHERE id = :id")
    suspend fun incrementRetry(id: Long)
}
