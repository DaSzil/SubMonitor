package com.szil.submonitor.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CostSnapshotDao {
    @Query("SELECT * FROM cost_snapshots ORDER BY weekStartDate ASC")
    fun getAll(): Flow<List<CostSnapshotEntity>>

    @Query("SELECT * FROM cost_snapshots WHERE weekStartDate = :weekStartDate LIMIT 1")
    suspend fun getForWeek(weekStartDate: Long): CostSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: CostSnapshotEntity)

    @Query("DELETE FROM cost_snapshots")
    suspend fun deleteAll()
}