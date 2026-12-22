package com.szil.submonitor.notification

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.szil.submonitor.AppDatabase
import com.szil.submonitor.data.repository.CostSnapshotRepository
import com.szil.submonitor.data.repository.ExchangeRateRepository
import com.szil.submonitor.data.repository.SubscriptionRepository
import com.szil.submonitor.data.repository.WageRepository
import com.szil.submonitor.domain.model.SUPPORTED_CURRENCIES
import com.szil.submonitor.domain.model.monthlyCost
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit
import com.szil.submonitor.domain.model.daysUntil
import com.szil.submonitor.domain.model.rollForwardIfPastDue
import android.app.PendingIntent
import android.content.Intent
import com.szil.submonitor.MainActivity
import com.szil.submonitor.R

class RenewalReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val subscriptionRepository = SubscriptionRepository(AppDatabase.getInstance(applicationContext).subscriptionDao())
        val wageRepository = WageRepository(applicationContext)
        val exchangeRateRepository = ExchangeRateRepository()
        val costSnapshotRepository = CostSnapshotRepository(AppDatabase.getInstance(applicationContext).costSnapshotDao())

        val subscriptions = subscriptionRepository.getAllSubscriptions().first()
            .map { it.rollForwardIfPastDue() }


        val wageCurrency = wageRepository.wageCurrency.first()
        val hourlyWage = wageRepository.hourlyWage.first()

        exchangeRateRepository.refreshRates(base = wageCurrency, targets = SUPPORTED_CURRENCIES)

        val converted = subscriptions.map { sub ->
            val monthly = sub.monthlyCost()
            if (sub.currency == wageCurrency) monthly
            else exchangeRateRepository.convert(monthly, sub.currency)
        }

        // Skip the snapshot if any rate is missing
        if (converted.none { it == null }) {
            val total = converted.filterNotNull().sum()
            val hours = if (hourlyWage > 0) total / hourlyWage else 0.0
            costSnapshotRepository.recordSnapshotIfNeeded(total, wageCurrency, hours)
        }

        subscriptions.forEach { sub ->
            val daysLeft = daysUntil(sub.nextRenewalDate)
            if (daysLeft in 0..3) showNotification(sub.id, sub.name, daysLeft)
        }

        return Result.success()
    }



    private fun showNotification(subscriptionId: Long, name: String, daysLeft: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        val dayText = if (daysLeft == 0L) "today" else "in $daysLeft day${if (daysLeft == 1L) "" else "s"}"

        val openApp = PendingIntent.getActivity(
            applicationContext, 0,
            Intent(applicationContext, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(applicationContext, "renewal_reminders")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(openApp)
            .setContentTitle("$name renews $dayText")
            .setContentText("Tap to check your subscriptions")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.notify(subscriptionId.toInt(), notification)
    }
}