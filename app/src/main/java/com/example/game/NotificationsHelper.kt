package com.example.game

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

/**
 * Real, offline daily-reminder notifications for the «هوش برنده» daily challenge.
 *
 * The reminder is scheduled with [AlarmManager.setInexactRepeating] (no special alarm
 * permission required), is cancelled as soon as the player disables the setting, and the
 * receiver itself re-checks the persisted preference before posting anything.
 */
object NotificationsHelper {

    const val CHANNEL_ID = "daily_challenge_reminder"
    const val NOTIFICATION_ID = 4101
    private const val REQUEST_CODE = 4102
    private const val REMINDER_HOUR = 19
    private const val REMINDER_MINUTE = 30

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "یادآور چالش روزانه",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "هر روز یادآوری می‌کند چالش روزانهٔ هوش برنده آماده است."
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** Applies the persisted preference: schedules when enabled, cancels otherwise. */
    fun syncWithSettings(context: Context, enabled: Boolean) {
        ensureChannel(context)
        if (enabled && canPost(context)) schedule(context) else cancel(context)
    }

    fun schedule(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pending = reminderIntent(context)
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
            set(Calendar.MINUTE, REMINDER_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        try {
            // Inexact repeating keeps the app within normal Android power rules (no
            // SCHEDULE_EXACT_ALARM permission, no battery drain complaints).
            alarms.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                next.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pending
            )
        } catch (_: SecurityException) {
            // If the platform denies alarms, the in-app daily banner still works.
        }
    }

    fun cancel(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarms.cancel(reminderIntent(context))
    }

    private fun reminderIntent(context: Context): PendingIntent {
        val intent = Intent(context, DailyReminderReceiver::class.java)
        var flags = PendingIntent.FLAG_UPDATE_CURRENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags = flags or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }

    /** Posts the reminder notification; safe to call from a receiver. */
    fun showDailyReminder(context: Context) {
        ensureChannel(context)
        if (!canPost(context)) return
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        var flags = PendingIntent.FLAG_UPDATE_CURRENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags = flags or PendingIntent.FLAG_IMMUTABLE
        val contentPending = PendingIntent.getActivity(context, REQUEST_CODE, contentIntent, flags)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("چالش روزانهٔ هوش برنده آماده است")
            .setContentText("چند دقیقه تمرین ذهن، سکه و امتیاز تجربه بگیرید.")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "چالش روزانهٔ «هوش برنده» و مسابقهٔ رکورد ۶۰ ثانیه امروز در انتظار شماست. " +
                        "با سکه‌های داخل بازی می‌توانید راهنما بگیرید."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked between the check and the post.
        }
    }
}
