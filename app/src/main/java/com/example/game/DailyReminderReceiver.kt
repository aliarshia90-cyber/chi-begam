package com.example.game

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Fires the scheduled daily reminder. The persisted setting is the source of truth, so a
 * reminder never appears after the player has switched notifications off.
 */
class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val settings = try {
            SaveManager(context).load().settings
        } catch (_: Exception) {
            return
        }
        if (!settings.notificationsEnabled) {
            NotificationsHelper.cancel(context)
            return
        }
        NotificationsHelper.showDailyReminder(context)
    }
}
