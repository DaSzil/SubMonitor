package com.szil.submonitor.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.szil.submonitor.data.repository.CostSnapshotRepository
import com.szil.submonitor.data.repository.ExchangeRateRepository
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository

class HabitsViewModelFactory(
    private val snapshotRepository: CostSnapshotRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val wageRepository: WageRepository,
    private val exchangeRateRepository: ExchangeRateRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HabitsViewModel(
                snapshotRepository,
                subscriptionRepository,
                wageRepository,
                exchangeRateRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}