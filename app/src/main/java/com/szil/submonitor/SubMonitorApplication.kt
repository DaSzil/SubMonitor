package com.szil.submonitor

import android.app.Application
import com.szil.submonitor.data.local.AppDatabase
import com.szil.submonitor.data.repository.ExchangeRateRepository
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository

class SubMonitorApplication : Application() {

    val subscriptionRepository: SubscriptionRepository by lazy {
        SubscriptionRepository(AppDatabase.getInstance(this).subscriptionDao())
    }

    val wageRepository: WageRepository by lazy {
        WageRepository(this)
    }

    val exchangeRateRepository: ExchangeRateRepository by lazy {
        ExchangeRateRepository()
    }
}