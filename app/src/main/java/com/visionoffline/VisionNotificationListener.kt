package com.visionoffline

import android.app.RemoteInput
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class VisionNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val notification = sbn.notification
        val extras = notification.extras

        val title = (
            extras.getCharSequence("android.title")?.toString()
                ?: sbn.packageName
        ).take(80)

        val body = (
            extras.getCharSequence("android.bigText")?.toString()
                ?: extras.getCharSequence("android.text")?.toString()
                ?: extras.getCharSequence("android.subText")?.toString()
                ?: ""
        ).take(1000)

        val replyAction = notification.actions
            ?.firstOrNull { action ->
                action.remoteInputs?.any { input ->
                    input.allowFreeFormInput ||
                        !input.choices.isNullOrEmpty()
                } == true
            }

        val intent = Intent(this, PillOverlayService::class.java).apply {
            action = PillOverlayService.NEW
            putExtra(PillOverlayService.TITLE, title)
            putExtra(PillOverlayService.BODY, body)
            putExtra("has_reply", replyAction != null)
            if (replyAction != null) {
                putExtra("reply_action", replyAction)
            }
        }

        runCatching {
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }
    }
}
