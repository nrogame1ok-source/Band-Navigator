package com.bandnavigator

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Bitmap
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MapsNotificationListener : NotificationListenerService() {
    private val channelId = "band_navigation"

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Chỉ đường", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Thông báo điều hướng được chuyển tiếp từ Google Maps"
                    setShowBadge(false)
                }
            )
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.google.android.apps.maps") return
        val extras = sbn.notification.extras ?: return

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()

        val content = listOf(title, text, subText)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString("\n")
            .take(220)

        if (content.isBlank()) return

        // Some Maps notification versions expose a preview image in EXTRA_PICTURE.
        // Forward it when present; custom RemoteViews content is not directly readable
        // by NotificationListenerService, so the turn arrow may not be available here.
        val mapsPicture = try {
            @Suppress("DEPRECATION")
            extras.getParcelable<Bitmap>(Notification.EXTRA_PICTURE)
        } catch (_: Exception) {
            null
        }

        val manager = getSystemService(NotificationManager::class.java)
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }.setSmallIcon(android.R.drawable.ic_dialog_map)
            .setContentTitle("ĐANG DẪN ĐƯỜNG")
            .setContentText(content.replace('\n', ' '))
            .setCategory(Notification.CATEGORY_NAVIGATION)
            .setPriority(Notification.PRIORITY_HIGH)
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)

        if (mapsPicture != null) {
            builder.setStyle(
                Notification.BigPictureStyle()
                    .bigPicture(mapsPicture)
                    .setSummaryText(content)
            )
        } else {
            builder.setStyle(Notification.BigTextStyle().bigText(content))
        }

        manager.notify(1101, builder.build())
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName == "com.google.android.apps.maps") {
            getSystemService(NotificationManager::class.java).cancel(1101)
        }
    }
}
