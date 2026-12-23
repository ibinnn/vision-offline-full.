package com.visionoffline

import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.os.Build

class VisionNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn:StatusBarNotification) {
        val x=sbn.notification.extras
        val title=(x.getCharSequence("android.title")?.toString() ?: sbn.packageName).take(80)
        val body=(x.getCharSequence("android.text")?.toString() ?: x.getCharSequence("android.bigText")?.toString() ?: "").take(220)
        val i=Intent(this,PillOverlayService::class.java).apply{action=PillOverlayService.NEW;putExtra(PillOverlayService.TITLE,title);putExtra(PillOverlayService.BODY,body)}
        runCatching { if(Build.VERSION.SDK_INT>=26) startForegroundService(i) else startService(i) }
    }
}
