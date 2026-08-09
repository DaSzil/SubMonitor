package com.szil.submonitor.ui.addsubscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.domain.model.BillingCycle
import com.szil.submonitor.domain.model.Subscription
import kotlinx.coroutines.launch

class AddSubscriptionViewModel(
    private val repository: SubscriptionRepository
) : ViewModel() {

    fun addSubscription(
        name: String,
        cost: Double,
        currency: String,
        billingCycle: BillingCycle,
        category: String?,
        nextRenewalDate: Long
    ) {
        viewModelScope.launch {
            repository.addSubscription(
                Subscription(
                    name = name,
                    cost = cost,
                    currency = currency,
                    billingCycle = billingCycle,
                    nextRenewalDate = System.currentTimeMillis(),
                    category = category
                )
            )
        }
    }

    fun updateSubscription(
        existing: Subscription,
        name: String,
        cost: Double,
        currency: String,
        billingCycle: BillingCycle,
        category: String?,
        nextRenewalDate: Long
    ) {
        viewModelScope.launch {
            repository.updateSubscription(
                existing.copy(
                    name = name,
                    cost = cost,
                    currency = currency,
                    billingCycle = billingCycle,
                    category = category,
                    nextRenewalDate = nextRenewalDate
                )
            )
        }
    }

    fun deleteSubscription(subscription: Subscription) {
        viewModelScope.launch {
            repository.deleteSubscription(subscription)
        }
    }
}