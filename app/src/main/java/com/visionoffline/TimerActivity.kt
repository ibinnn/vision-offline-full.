package com.visionoffline

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class TimerActivity : Activity() {
    private var left: Long = 300000L
    private var timer: CountDownTimer? = null
    private lateinit var display: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.gravity = Gravity.CENTER
        box.setPadding(24, 24, 24, 24)
        box.setBackgroundColor(Color.rgb(8, 9, 13))

        display = TextView(this)
        display.textSize = 48f
        display.setTextColor(Color.WHITE)
        display.text = formatTime(left)
        box.addView(display)

        val startButton = Button(this)
        startButton.text = "Start 5-minute timer"
        startButton.setOnClickListener {
            timer?.cancel()
            timer = object : CountDownTimer(left, 1000L) {
                override fun onTick(millisUntilFinished: Long) {
                    left = millisUntilFinished
                    display.text = formatTime(left)
                }

                override fun onFinish() {
                    left = 0L
                    display.text = "00:00"
                }
            }.start()
        }
        box.addView(startButton)

        val resetButton = Button(this)
        resetButton.text = "Reset"
        resetButton.setOnClickListener {
            timer?.cancel()
            left = 300000L
            display.text = formatTime(left)
        }
        box.addView(resetButton)

        setContentView(box)
    }

    private fun formatTime(value: Long): String {
        val minutes = value / 60000L
        val seconds = (value % 60000L) / 1000L
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
