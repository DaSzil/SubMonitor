package com.szil.submonitor.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository
import com.szil.submonitor.domain.model.Subscription
import com.szil.submonitor.domain.model.totalMonthlyCost
import com.szil.submonitor.domain.model.toHoursWorked
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val subscriptions: List<Subscription> = emptyList(),
    val totalMonthlyCost: Double = 0.0,
    val hourlyWage: Double = 0.0,
    val hoursWorkedPerMonth: Double = 0.0
)

class DashboardViewModel(
    subscriptionRepository: SubscriptionRepository,
    wageRepository: WageRepository
) : ViewModel() {

    val uiState = combine(
        subscriptionRepository.getAllSubscriptions(),
        wageRepository.hourlyWage
    ) { subscriptions, wage ->
        val monthlyCost = subscriptions.totalMonthlyCost()
        DashboardUiState(
            subscriptions = subscriptions,
            totalMonthlyCost = monthlyCost,
            hourlyWage = wage,
            hoursWorkedPerMonth = if (wage > 0) monthlyCost.toHoursWorked(wage) else 0.0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )
}