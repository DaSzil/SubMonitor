package com.szil.submonitor.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cost_snapshots")
data class CostSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekStartDate: Long,
    val totalMonthlyCost: Double,
    val currency: String,
    val hoursWorkedPerMonth: Double
)