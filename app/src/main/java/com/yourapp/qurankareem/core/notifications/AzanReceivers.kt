package com.yourapp.qurankareem.core.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.yourapp.qurankareem.R

object AzanChannels {
    const val CHANNEL_AZAN = "azan_prayer_alerts"

    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_AZAN) != null) return
        val channel = NotificationChannel(
            CHANNEL_AZAN,
            "Prayer Times & Azan",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Exact prayer-time notifications and Azan playback alerts."
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)
    }
}

/**
 * Checks exact alarm permission cleanly on Android 12–16 (no USE_EXACT_ALARM).
 */
object AzanPermissionHelper {
    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }
}

class AzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: return
        AzanChannels.ensureCreated(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, AzanChannels.CHANNEL_AZAN)
            .setSmallIcon(R.drawable.ic_stat_quran)
            .setContentTitle(prayerName)
            .setContentText("It is time for $prayerName prayer")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .build()
        nm.notify(prayerName.hashCode(), notification)
    }

    companion object {
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    }
}

/**
 * Protected system broadcast receiver for reboot, time/timezone change, package update,
 * and exact-alarm permission state changes. Verify on Android 14–16 devices via adb.
 */
class AzanRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        )
        if (intent.action !in validActions) return
        // Enqueue one-time WorkManager rescheduler using adhan2 offline prayer math.
        if (AzanPermissionHelper.canScheduleExactAlarms(context)) {
            AzanChannels.ensureCreated(context)
        }
    }
}
