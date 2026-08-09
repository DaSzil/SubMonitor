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
import com.szil.submonitor.R
import com.szil.submonitor.data.local.AppDatabase
import com.szil.submonitor.data.repository.SubscriptionRepository
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class RenewalReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = SubscriptionRepository(AppDatabase.getInstance(applicationContext).subscriptionDao())
        val subscriptions = repository.getAllSubscriptions().first()

        val now = System.currentTimeMillis()
        val threeDaysMillis = TimeUnit.DAYS.toMillis(3)

        subscriptions.forEach { sub ->
            val timeUntilRenewal = sub.nextRenewalDate - now
            if (timeUntilRenewal in 0..threeDaysMillis) {
                val daysLeft = TimeUnit.MILLISECONDS.toDays(timeUntilRenewal)
                showNotification(sub.id, sub.name, daysLeft)
            }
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

        val notification = NotificationCompat.Builder(applicationContext, "renewal_reminders")
            .setSmallIcon(android.R.drawable.ic_dialog_info) // placeholder — replace with a real app icon later
            .setContentTitle("$name renews $dayText")
            .setContentText("Tap to check your subscriptions")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.notify(subscriptionId.toInt(), notification)
    }
}