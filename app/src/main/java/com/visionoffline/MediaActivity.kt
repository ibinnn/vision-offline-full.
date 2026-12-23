package com.visionoffline

import android.app.Activity
import android.os.Bundle
import android.provider.Settings
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MediaActivity:Activity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
        val box=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(24,24,24,24);setBackgroundColor(Color.rgb(8,9,13))}
        box.addView(TextView(this).apply{text="MEDIA INTEGRATION\n\nThis screen explains the next integration step. Media controls require notification access and an active media session from the player app.";textSize=16f;setTextColor(Color.WHITE)})
        box.addView(Button(this).apply{text="Open notification access settings";setOnClickListener{startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))}})
        setContentView(box)
    }
}
