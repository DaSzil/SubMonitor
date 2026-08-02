package com.szil.submonitor.domain.model

enum class BillingCycle {
    WEEKLY, MONTHLY, YEARLY
}

data class Subscription(
    val id: Long = 0,
    val name: String,
    val cost: Double,
    val currency: String,
    val billingCycle: BillingCycle,
    val nextRenewalDate: Long,
    val category: String? = null
)