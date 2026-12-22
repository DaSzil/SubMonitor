package com.szil.submonitor.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.szil.submonitor.data.repository.CostSnapshotRepository
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val wageRepository: WageRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val costSnapshotRepository: CostSnapshotRepository
) : ViewModel() {

    val hourlyWage = wageRepository.hourlyWage.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0.0
    )
    val wageCurrency = wageRepository.wageCurrency.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = "RON"
    )
    val wageInputMode = wageRepository.wageInputMode.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = "HOURLY"
    )
    val lastSalaryInput = wageRepository.lastSalaryInput.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0.0
    )
    val lastHoursPerWeek = wageRepository.lastHoursPerWeek.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 40.0
    )

    fun setHourlyWage(wage: Double) {
        viewModelScope.launch { wageRepository.setHourlyWage(wage) }
    }
    fun setWageCurrency(currency: String) {
        viewModelScope.launch { wageRepository.setWageCurrency(currency) }
    }
    fun setWageInputDetails(mode: String, salaryInput: Double, hoursPerWeek: Double) {
        viewModelScope.launch { wageRepository.setWageInputDetails(mode, salaryInput, hoursPerWeek) }
    }

    fun resetAllData() {
        viewModelScope.launch {
            wageRepository.resetAll()
            subscriptionRepository.deleteAllSubscriptions()
            costSnapshotRepository.deleteAllSnapshots()
        }
    }
}