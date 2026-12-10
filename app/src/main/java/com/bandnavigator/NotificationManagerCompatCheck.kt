package com.bandnavigator

import android.content.Context
import android.provider.Settings

object NotificationManagerCompatCheck {
    fun isListenerEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
        return enabled.split(':').any { it.contains(context.packageName) }
    }
}
