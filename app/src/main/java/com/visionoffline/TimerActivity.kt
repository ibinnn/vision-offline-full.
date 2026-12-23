package com.visionoffline

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class TimerActivity:Activity() {
    private var left=300000L; private var timer:CountDownTimer?=null; private lateinit var display:TextView
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
        val box=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(24,24,24,24);setBackgroundColor(Color.rgb(8,9,13))}
        display=TextView(this).apply{textSize=48f;setTextColor(Color.WHITE);text=fmt(left)}
        box.addView(display)
        box.addView(Button(this).apply{text="Start 5-minute timer";setOnClickListener{timer?.cancel();timer=object:CountDownTimer(left,1000){override fun onTick(v:Long){left=v;display.text=fmt(v)};override fun onFinish(){left=0;display.text="00:00"}}.start()}})
        box.addView(Button(this).apply{text="Reset";setOnClickListener{timer?.cancel();left=300000;display.text=fmt(left)}});setContentView(box)
    }
    private fun fmt(v:Long)=String.format("%02d:%02d",v/60000,(v%60000)/1000)
    override fun onDestroy(){timer?.cancel();super.onDestroy()}
}
