package com.visionoffline

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.content.Intent
import android.os.Build
import android.app.Notification
import android.app.PendingIntent

class VisionNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val n = sbn.notification ?: return
        val extras = n.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return
        if (sbn.packageName == packageName) return

        val intent = Intent(this, PillOverlayService::class.java).apply {
            action = PillOverlayService.ACTION_NOTIFICATION
            putExtra(PillOverlayService.EXTRA_TITLE, title.take(100))
            putExtra(PillOverlayService.EXTRA_TEXT, text.take(240))
            putExtra(PillOverlayService.EXTRA_PACKAGE, sbn.packageName)
        }
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        } catch (_: Exception) {
            // The notification remains available in Android's notification shade.
        }
    }
}
