package com.visionoffline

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

        val action = notification.actions?.firstOrNull { item ->
            item.remoteInputs?.any { input ->
                input.allowFreeFormInput
            } == true
        }

        val intent = Intent(this, PillOverlayService::class.java).apply {
            this.action = PillOverlayService.NEW
            putExtra(PillOverlayService.TITLE, title)
            putExtra(PillOverlayService.BODY, body)

            if (action != null) {
                putExtra("reply_pending_intent", action.actionIntent)
                putExtra("reply_remote_inputs", action.remoteInputs)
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
