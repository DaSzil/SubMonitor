package com.szil.submonitor.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository
import com.szil.submonitor.data.repository.CostSnapshotRepository

class SettingsViewModelFactory(
    private val wageRepository: WageRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val costSnapshotRepository: CostSnapshotRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(wageRepository, subscriptionRepository, costSnapshotRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}