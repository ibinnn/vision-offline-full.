package com.visionoffline

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class PillOverlayService : Service() {
    companion object {
        const val ACTION_START = "com.visionoffline.START"
        const val ACTION_NOTIFICATION = "com.visionoffline.NOTIFICATION"
        const val EXTRA_TITLE = "title"
        const val EXTRA_TEXT = "text"
        const val EXTRA_PACKAGE = "source"
        private const val CHANNEL = "vision_running"
        private const val ID = 4102
    }

    private var window: WindowManager? = null
    private var pill: View? = null
    private var expanded = false
    private var lastTitle = "VISION OFFLINE"
    private var lastText = "Siap menerima notifikasi"

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Vision Offline aktif")
                .setContentText("Pill notifikasi berjalan")
                .setContentIntent(open)
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Vision Offline aktif")
                .setContentText("Pill notifikasi berjalan")
                .setContentIntent(open)
                .setOngoing(true)
                .build()
        }
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(ID, notification)
        }
        window = getSystemService(WINDOW_SERVICE) as WindowManager
        showPill()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_NOTIFICATION -> {
                lastTitle = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Notifikasi baru" }
                lastText = intent.getStringExtra(EXTRA_TEXT).orEmpty()
                updatePill()
            }
            ACTION_START -> updatePill()
        }
        return START_STICKY
    }

    @Suppress("DEPRECATION")
    private fun showPill() {
        if (pill != null || window == null) return
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(10), dp(18), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.rgb(0, 0, 0))
                cornerRadius = dp(28).toFloat()
                setStroke(dp(1), Color.rgb(52, 58, 66))
            }
            elevation = dp(12).toFloat()
        }
        val title = TextView(this).apply {
            text = lastTitle
            textSize = 12f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
        }
        val detail = TextView(this).apply {
            text = if (expanded) lastText else "Vision Offline  •  ketuk untuk detail"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            maxLines = if (expanded) 3 else 1
            visibility = if (expanded || lastText.isNotBlank()) View.VISIBLE else View.GONE
        }
        root.addView(title)
        root.addView(detail)
        root.tag = Pair(title, detail)
        root.setOnClickListener {
            expanded = !expanded
            detail.text = if (expanded) lastText else "Vision Offline  •  ketuk untuk detail"
            detail.maxLines = if (expanded) 3 else 1
        }
        root.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                val p = params ?: return false
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = e.rawX; downY = e.rawY; startX = p.x; startY = p.y
                        return false
                    }
                    MotionEvent.ACTION_MOVE -> {
                        p.x = startX + (e.rawX - downX).toInt()
                        p.y = startY + (e.rawY - downY).toInt()
                        try { window?.updateViewLayout(root, p) } catch (_: Exception) {}
                        return true
                    }
                }
                return false
            }
        })
        val lp = WindowManager.LayoutParams(
            dp(210), WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(36)
        }
        params = lp
        pill = root
        try { window?.addView(root, lp) } catch (_: Exception) { pill = null }
    }

    private var params: WindowManager.LayoutParams? = null
        get() = field
        set(value) { field = value }

    private fun updatePill() {
        val v = pill ?: return
        val pair = v.tag as? Pair<*, *> ?: return
        (pair.first as? TextView)?.text = lastTitle
        (pair.second as? TextView)?.apply {
            text = if (expanded) lastText else "Vision Offline  •  ketuk untuk detail"
            visibility = if (lastText.isNotBlank()) View.VISIBLE else View.GONE
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, "Vision Offline", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        try { pill?.let { window?.removeView(it) } } catch (_: Exception) {}
        pill = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
