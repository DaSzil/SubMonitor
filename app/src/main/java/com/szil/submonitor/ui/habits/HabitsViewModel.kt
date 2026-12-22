package com.szil.submonitor.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.szil.submonitor.data.repository.CostSnapshotRepository
import com.szil.submonitor.data.repository.ExchangeRateRepository
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository
import com.szil.submonitor.domain.model.monthlyCost
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.szil.submonitor.domain.model.SUPPORTED_CURRENCIES
import kotlinx.coroutines.flow.stateIn
import kotlin.math.abs

data class SnapshotPoint(
    val weekStartDate: Long,
    val totalMonthlyCost: Double,
    val hoursWorkedPerMonth: Double
)

enum class TimeRange(val weeks: Int?, val label: String) {
    FOUR(4, "4W"),
    EIGHT(8, "8W"),
    TWELVE(12, "12W"),
    ALL(null, "All")
}

data class HabitsUiState(
    val points: List<SnapshotPoint> = emptyList(),
    val currency: String = "",
    val percentChangeFromPrevious: Double? = null,
    val selectedRange: TimeRange = TimeRange.ALL
)


class HabitsViewModel(
    snapshotRepository: CostSnapshotRepository,
    subscriptionRepository: SubscriptionRepository,
    wageRepository: WageRepository,
    exchangeRateRepository: ExchangeRateRepository
) : ViewModel() {


    init {
        viewModelScope.launch {
            wageRepository.wageCurrency.collect { currency ->
                exchangeRateRepository.refreshRates(base = currency, targets = SUPPORTED_CURRENCIES)
            }
        }
    }

    private val selectedRange = MutableStateFlow(TimeRange.ALL)

    val uiState: StateFlow<HabitsUiState> = combine(
        snapshotRepository.getAllSnapshots(),
        selectedRange,
        wageRepository.wageCurrency
    ) { snapshots, range, currency ->
        val allPoints = snapshots
            .filter { it.currency == currency }
            .map { SnapshotPoint(it.weekStartDate, it.totalMonthlyCost, it.hoursWorkedPerMonth) }

        val visiblePoints = if (range.weeks != null) allPoints.takeLast(range.weeks) else allPoints

        // percent change always compares the two most recent snapshots,
        // independent of the selected viewing window
        val percentChange = if (allPoints.size >= 2) {
            val previous = allPoints[allPoints.size - 2].totalMonthlyCost
            val latest = allPoints.last().totalMonthlyCost
            if (previous > 0) ((latest - previous) / previous) * 100 else null
        } else null

        HabitsUiState(
            points = visiblePoints,
            currency = currency,
            percentChangeFromPrevious = percentChange,
            selectedRange = range
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitsUiState()
    )

    val categoryBreakdown: StateFlow<List<Pair<String, Double>>> =
        combine(
            subscriptionRepository.getAllSubscriptions(),
            wageRepository.wageCurrency,
            exchangeRateRepository.state
        ) { subs, wageCurrency, _ ->
            subs.groupBy { it.category ?: "Uncategorized" }
                .map { (category, list) ->
                    val total = list.sumOf { sub ->
                        val monthly = sub.monthlyCost()
                        if (sub.currency == wageCurrency) monthly
                        else exchangeRateRepository.convert(monthly, sub.currency) ?: 0.0
                    }
                    category to total
                }
                .sortedByDescending { it.second }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val insights: StateFlow<List<String>> = combine(uiState, categoryBreakdown) { state, breakdown ->
        generateInsights(state.points, breakdown, state.currency)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectRange(range: TimeRange) {
        selectedRange.value = range
    }
}

private fun generateInsights(
    points: List<SnapshotPoint>,
    categoryBreakdown: List<Pair<String, Double>>,
    currency: String
): List<String> {
    if (points.size < 2) return emptyList()

    val insights = mutableListOf<String>()

    val latestDiff = points.last().totalMonthlyCost - points[points.size - 2].totalMonthlyCost
    if (latestDiff != 0.0) {
        var streak = 1
        for (i in points.size - 1 downTo 1) {
            val diff = points[i].totalMonthlyCost - points[i - 1].totalMonthlyCost
            if (diff != 0.0 && (diff > 0) == (latestDiff > 0)) streak++ else break
        }
        if (streak >= 3) {
            val word = if (latestDiff > 0) "risen" else "dropped"
            insights.add("Your costs have $word for $streak weeks in a row.")
        }
    }

    val average = points.map { it.totalMonthlyCost }.average()
    val latest = points.last().totalMonthlyCost
    if (average > 0) {
        val diffPercent = ((latest - average) / average) * 100
        if (abs(diffPercent) >= 10) {
            val comparison = if (diffPercent > 0) "higher" else "lower"
            insights.add(
                "This week is ${String.format("%.0f", abs(diffPercent))}% $comparison " +
                        "than your average of $currency ${String.format("%.0f", average)}."
            )
        }
    }

    val total = categoryBreakdown.sumOf { it.second }
    val top = categoryBreakdown.maxByOrNull { it.second }
    if (top != null && total > 0) {
        val share = (top.second / total) * 100
        if (share >= 40) {
            insights.add("${top.first} makes up ${String.format("%.0f", share)}% of your monthly spending.")
        }
    }

    return insights.take(3)
}