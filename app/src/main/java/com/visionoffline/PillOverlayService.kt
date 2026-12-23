package com.visionoffline

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*

class PillOverlayService : Service() {

    companion object {
        const val START = "vision.START"
        const val STOP = "vision.STOP"
        const val NEW = "vision.NEW"
        const val TITLE = "title"
        const val BODY = "body"
        private const val CHANNEL = "vision_service"
    }

    private var wm: WindowManager? = null
    private var root: LinearLayout? = null
    private var titleView: TextView? = null
    private var bodyView: TextView? = null
    private var replyInput: EditText? = null
    private var replyButton: Button? = null
    private var replyAction: Notification.Action? = null
    private var params: WindowManager.LayoutParams? = null
    private var expanded = false

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL,
                    "Vision Offline",
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }

        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Vision Offline aktif")
                .setContentText("Dynamic Island berjalan")
                .build()
        } else {
            Notification.Builder(this)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Vision Offline aktif")
                .build()
        }

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                81,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(81, notification)
        }
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            STOP -> {
                removePill()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }

            NEW -> {
                titleView?.text = intent.getStringExtra(TITLE) ?: "Notifikasi"
                bodyView?.text = intent.getStringExtra(BODY) ?: ""

                @Suppress("DEPRECATION")
                replyAction = intent.getParcelableExtra("reply_action")

                if (root == null) showPill()
                updateReplyVisibility()
            }

            else -> showPill()
        }

        return START_NOT_STICKY
    }

    private fun showPill() {
        if (root != null) return

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(22, 14, 22, 14)
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 48f
                setStroke(2, 0xFF303039.toInt())
            }
        }

        titleView = TextView(this).apply {
            text = "VISION OFFLINE"
            textSize = 12f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
        }

        bodyView = TextView(this).apply {
            text = "Menunggu notifikasi..."
            textSize = 12f
            setTextColor(0xFFE0E0E0.toInt())
            maxLines = 5
            visibility = View.GONE
            setPadding(0, 10, 0, 8)
        }

        replyInput = EditText(this).apply {
            hint = "Tulis balasan..."
            textSize = 14f
            setTextColor(Color.WHITE)
            setHintTextColor(0xFFAAAAAA.toInt())
            isSingleLine = true
            visibility = View.GONE
            background = GradientDrawable().apply {
                setColor(0xFF24242C.toInt())
                cornerRadius = 18f
            }
            setPadding(14, 8, 14, 8)
        }

        replyButton = Button(this).apply {
            text = "KIRIM"
            isAllCaps = false
            setTextColor(Color.BLACK)
            textSize = 13f
            visibility = View.GONE
            setOnClickListener { sendReply() }
        }

        container.addView(titleView)
        container.addView(bodyView)
        container.addView(replyInput)
        container.addView(replyButton)

        titleView?.setOnClickListener {
            expanded = !expanded
            updateExpanded()
        }

        val type = if (Build.VERSION.SDK_INT >= 26) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 12
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }

        root = container
        runCatching {
            wm?.addView(container, params)
        }.onFailure {
            root = null
        }
    }

    private fun updateExpanded() {
        bodyView?.visibility = if (expanded) View.VISIBLE else View.GONE
        updateReplyVisibility()

        params?.let { p ->
            if (expanded) {
                p.flags = p.flags and
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
            } else {
                p.flags = p.flags or
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(replyInput?.windowToken, 0)
            }
            runCatching { wm?.updateViewLayout(root, p) }
        }
    }

    private fun updateReplyVisibility() {
        val visible = expanded && replyAction?.remoteInputs?.any {
            it.allowFreeFormInput
        } == true

        replyInput?.visibility = if (visible) View.VISIBLE else View.GONE
        replyButton?.visibility = if (visible) View.VISIBLE else View.GONE
    }

    private fun sendReply() {
        val action = replyAction ?: return
        val message = replyInput?.text?.toString()?.trim().orEmpty()

        if (message.isEmpty()) {
            Toast.makeText(this, "Tulis pesan terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val inputs = action.remoteInputs ?: return
        val input = inputs.firstOrNull { it.allowFreeFormInput }

        if (input == null) {
            Toast.makeText(this, "Balasan teks tidak didukung", Toast.LENGTH_SHORT).show()
            return
        }

        val results = Bundle().apply {
            putCharSequence(input.resultKey, message)
        }

        val fillInIntent = Intent()
        RemoteInput.addResultsToIntent(inputs, fillInIntent, results)

        runCatching {
            action.actionIntent.send(this, 0, fillInIntent)
            replyInput?.text?.clear()
            Toast.makeText(this, "Balasan dikirim", Toast.LENGTH_SHORT).show()
            expanded = false
            updateExpanded()
        }.onFailure {
            Toast.makeText(this, "Gagal mengirim balasan", Toast.LENGTH_LONG).show()
        }
    }

    private fun removePill() {
        root?.let {
            runCatching { wm?.removeView(it) }
        }
        root = null
        titleView = null
        bodyView = null
        replyInput = null
        replyButton = null
        params = null
        replyAction = null
    }

    override fun onDestroy() {
        removePill()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
