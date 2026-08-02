package com.szil.submonitor.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val cost: Double,
    val currency: String,
    val billingCycle: String,      // "MONTHLY", "YEARLY", "WEEKLY"
    val nextRenewalDate: Long,     // epoch millis
    val category: String? = null
)