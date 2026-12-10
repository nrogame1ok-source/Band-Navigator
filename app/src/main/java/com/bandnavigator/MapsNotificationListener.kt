package com.bandnavigator

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MapsNotificationListener : NotificationListenerService() {
    private val channelId = "band_navigation_silent"
    private val forwardedNotificationId = 1101
    private var activeMapsNotificationKey: String? = null

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                channelId,
                "Điều hướng (im lặng)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Một thẻ điều hướng duy nhất, cập nhật nội dung và không rung."
                setShowBadge(false)
                enableVibration(false)
                vibrationPattern = null
                setSound(null, null)
                enableLights(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != GOOGLE_MAPS_PACKAGE) return

        val source = sbn.notification
        val extras = source.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()

        // Maps may put the maneuver/road in the title and distance/ETA in the text.
        // Keep only the compact navigation fields; never forward the full map image.
        val primary = when {
            bigText.isNotBlank() -> bigText
            text.isNotBlank() -> text
            else -> title
        }
        val details = listOf(title, primary, subText)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString("  ·  ")
            .take(180)

        if (details.isBlank()) return

        activeMapsNotificationKey = sbn.key
        val manager = getSystemService(NotificationManager::class.java)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .setContentTitle("ĐIỀU HƯỚNG")
            .setContentText(details)
            .setStyle(Notification.BigTextStyle().bigText(details))
            .setCategory(Notification.CATEGORY_NAVIGATION)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setAutoCancel(false)
            .setSilent(true)
            .build()

        // Reuse one fixed ID: each Maps update replaces this card instead of
        // creating a new notification on the phone/watch.
        manager.notify(forwardedNotificationId, notification)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName != GOOGLE_MAPS_PACKAGE) return
        if (activeMapsNotificationKey == sbn.key) {
            activeMapsNotificationKey = null
            getSystemService(Context.NOTIFICATION_SERVICE, NotificationManager::class.java)
                .cancel(forwardedNotificationId)
        }
    }

    companion object {
        private const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"
    }
}
