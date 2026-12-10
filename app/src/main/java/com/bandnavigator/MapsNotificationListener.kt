package com.bandnavigator

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.view.View
import android.widget.FrameLayout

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
        val notification = sbn.notification
        val extras = notification.extras ?: return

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

        // Try to render Maps' own notification layouts. The turn arrow is often
        // drawn inside a RemoteViews rather than supplied as EXTRA_PICTURE.
        val navigationImage = renderMapsNotification(notification, sbn.packageName)
            ?: loadNotificationImage(notification)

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

        if (navigationImage != null) {
            builder.setStyle(
                Notification.BigPictureStyle()
                    .bigPicture(navigationImage)
                    .setSummaryText(content)
            )
        } else {
            builder.setStyle(Notification.BigTextStyle().bigText(content))
        }

        manager.notify(1101, builder.build())
    }

    private fun renderMapsNotification(notification: Notification, packageName: String): Bitmap? {
        val layouts = listOfNotNull(
            notification.bigContentView,
            notification.contentView,
            notification.headsUpContentView
        ).distinct()

        for (remoteViews in layouts) {
            try {
                val mapsContext = createPackageContext(packageName, Context.CONTEXT_RESTRICTED)
                val parent = FrameLayout(mapsContext)
                val view = remoteViews.apply(mapsContext, parent)
                val width = (resources.displayMetrics.widthPixels * 0.9f).toInt().coerceIn(480, 1200)
                view.measure(
                    View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.AT_MOST)
                )
                val height = view.measuredHeight.coerceIn(1, 720)
                view.layout(0, 0, width, height)
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                view.draw(Canvas(bitmap))
                return bitmap
            } catch (_: Exception) {
                // A Maps/Android version may prevent a particular RemoteViews layout from rendering.
            }
        }
        return null
    }

    private fun loadNotificationImage(notification: Notification): Bitmap? {
        val extras = notification.extras
        try {
            @Suppress("DEPRECATION")
            (extras.getParcelable<Bitmap>(Notification.EXTRA_PICTURE))?.let { return it }
        } catch (_: Exception) { }

        if (Build.VERSION.SDK_INT >= 31) {
            try {
                extras.getParcelable<android.graphics.drawable.Icon>(Notification.EXTRA_PICTURE_ICON)
                    ?.loadDrawable(this)?.toBitmapOrNull()?.let { return it }
            } catch (_: Exception) { }
        }

        try {
            notification.getLargeIcon()?.loadDrawable(this)?.toBitmapOrNull()?.let { return it }
        } catch (_: Exception) { }

        return null
    }

    private fun android.graphics.drawable.Drawable.toBitmapOrNull(): Bitmap? {
        if (this is BitmapDrawable) return bitmap
        val width = intrinsicWidth.takeIf { it > 0 } ?: 256
        val height = intrinsicHeight.takeIf { it > 0 } ?: 256
        return try {
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
                setBounds(0, 0, width, height)
                draw(Canvas(bitmap))
            }
        } catch (_: Exception) {
            null
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName == "com.google.android.apps.maps") {
            getSystemService(NotificationManager::class.java).cancel(1101)
        }
    }
}
