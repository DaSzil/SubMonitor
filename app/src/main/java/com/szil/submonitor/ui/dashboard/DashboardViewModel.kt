package com.szil.submonitor.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.szil.submonitor.data.repository.ExchangeRateRepository
import com.szil.submonitor.data.repository.ExchangeRateState
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository
import com.szil.submonitor.domain.model.SUPPORTED_CURRENCIES
import com.szil.submonitor.domain.model.Subscription
import com.szil.submonitor.domain.model.monthlyCost
import com.szil.submonitor.domain.model.rollForwardIfPastDue
import com.szil.submonitor.domain.model.toHoursWorked
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryGroup(
    val category: String,
    val subscriptions: List<Subscription>,
    val subtotalInWageCurrency: Double
)

data class DashboardUiState(
    val subscriptions: List<Subscription> = emptyList(),
    val groupedByCategory: List<CategoryGroup> = emptyList(),
    val totalMonthlyCost: Double = 0.0,
    val hourlyWage: Double = 0.0,
    val wageCurrency: String = "RON",
    val hoursWorkedPerMonth: Double = 0.0,
    val conversionUnavailable: Boolean = false
)

class DashboardViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val wageRepository: WageRepository,
    private val exchangeRateRepository: ExchangeRateRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            subscriptionRepository.getAllSubscriptions().collect { subs ->
                subs.forEach { sub ->
                    val rolled = sub.rollForwardIfPastDue()
                    if (rolled.nextRenewalDate != sub.nextRenewalDate) {
                        subscriptionRepository.updateSubscription(rolled)
                    }
                }
            }
        }
    }

    init {
        viewModelScope.launch {
            wageRepository.wageCurrency.collect { currency ->
                exchangeRateRepository.refreshRates(base = currency, targets = SUPPORTED_CURRENCIES)
            }
        }
    }

    val uiState = combine(
        subscriptionRepository.getAllSubscriptions(),
        wageRepository.hourlyWage,
        wageRepository.wageCurrency,
        exchangeRateRepository.state
    ) { subscriptions, wage, wageCurrency, rateState ->
        val ratesReady = rateState is ExchangeRateState.Success

        var conversionFailed = false
        val totalInWageCurrency = subscriptions.sumOf { sub ->
            val monthly = sub.monthlyCost()
            if (sub.currency == wageCurrency) {
                monthly
            } else if (ratesReady) {
                val converted = exchangeRateRepository.convert(monthly, sub.currency)
                if (converted == null) { conversionFailed = true; 0.0 } else converted
            } else {
                conversionFailed = true
                0.0
            }
        }

        val grouped = subscriptions
            .groupBy { it.category ?: "Uncategorized" }
            .map { (category, subs) ->
                val subtotal = subs.sumOf { sub ->
                    val monthly = sub.monthlyCost()
                    if (sub.currency == wageCurrency) monthly
                    else exchangeRateRepository.convert(monthly, sub.currency) ?: 0.0
                }
                CategoryGroup(category = category, subscriptions = subs, subtotalInWageCurrency = subtotal)
            }
            .sortedByDescending { it.subtotalInWageCurrency }

        DashboardUiState(
            subscriptions = subscriptions,
            totalMonthlyCost = totalInWageCurrency,
            groupedByCategory = grouped,
            hourlyWage = wage,
            wageCurrency = wageCurrency,
            hoursWorkedPerMonth = if (wage > 0) totalInWageCurrency.toHoursWorked(wage) else 0.0,
            conversionUnavailable = conversionFailed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    fun deleteSelected(subscriptions: List<Subscription>) {
        viewModelScope.launch {
            subscriptionRepository.deleteSubscriptions(subscriptions)
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            subscriptionRepository.deleteAllSubscriptions()
        }
    }
}