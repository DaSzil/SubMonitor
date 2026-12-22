package com.szil.submonitor

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.szil.submonitor.data.repository.CostSnapshotRepository
import com.szil.submonitor.data.repository.ExchangeRateRepository
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository
import com.szil.submonitor.notification.RenewalReminderWorker
import java.util.concurrent.TimeUnit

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

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        scheduleRenewalReminders()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "renewal_reminders",
                "Renewal Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifies you when a subscription is about to renew"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun scheduleRenewalReminders() {
        val request = PeriodicWorkRequestBuilder<RenewalReminderWorker>(1, TimeUnit.DAYS).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "renewal_reminder_check",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }


    val costSnapshotRepository: CostSnapshotRepository by lazy {
        CostSnapshotRepository(AppDatabase.getInstance(this).costSnapshotDao())
    }
}