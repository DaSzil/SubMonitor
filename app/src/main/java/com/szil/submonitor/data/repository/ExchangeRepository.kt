package com.szil.submonitor.data.repository

import com.szil.submonitor.data.remote.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class ExchangeRateState {
    object Idle : ExchangeRateState()
    object Loading : ExchangeRateState()
    data class Success(val rates: Map<String, Double>, val base: String) : ExchangeRateState()
    data class Error(val message: String) : ExchangeRateState()
}

class ExchangeRateRepository {
    private val _state = MutableStateFlow<ExchangeRateState>(ExchangeRateState.Idle)
    val state: StateFlow<ExchangeRateState> = _state.asStateFlow()

    private var cachedRates: Map<String, Double> = emptyMap()
    private var cachedBase: String? = null

    suspend fun refreshRates(base: String, targets: List<String>) {
        _state.value = ExchangeRateState.Loading
        try {
            val symbols = targets.filter { it != base }.joinToString(",")
            if (symbols.isEmpty()) {
                cachedRates = mapOf(base to 1.0)
                cachedBase = base
                _state.value = ExchangeRateState.Success(cachedRates, base)
                return
            }
            val response = RetrofitInstance.exchangeRateApi.getLatestRate(from = base, to = symbols)
            cachedRates = response.rates + (base to 1.0)
            cachedBase = base
            _state.value = ExchangeRateState.Success(cachedRates, base)
        } catch (e: Exception) {
            _state.value = ExchangeRateState.Error(e.message ?: "Failed to fetch exchange rates")
        }
    }

    fun convert(amount: Double, from: String): Double? {
        if (from == cachedBase) return amount
        val rate = cachedRates[from] ?: return null
        return amount / rate
    }
}