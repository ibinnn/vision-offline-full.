package com.visionoffline

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(8,9,13)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        val page = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,28,24,28); setBackgroundColor(bg) }
        val scroll = ScrollView(this); scroll.addView(page); setContentView(scroll)
        page.addView(label("VISION OFFLINE  •  CONTROL CENTER",12,0xFFAAA3D8.toInt(),true))
        page.addView(label("Your phone.\nOne glance.",32,Color.WHITE,true))
        page.addView(label("A local-first dynamic pill for notifications and quick information.",14,0xFFB7BAC8.toInt(),false))
        val status = label("PILL STATUS  •  ${if (Settings.canDrawOverlays(this)) "OVERLAY READY" else "PERMISSION NEEDED"}",12,Color.WHITE,true)
        status.setPadding(14,18,14,18); status.background=rounded(0xFF151720.toInt()); page.addView(status,lp(22,12))
        page.addView(button("Enable floating pill") {
            if (!Settings.canDrawOverlays(this)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            else { startService(Intent(this,PillOverlayService::class.java).setAction(PillOverlayService.START)); status.text="PILL STATUS  •  START REQUESTED" }
        })
        page.addView(button("Stop floating pill") { startService(Intent(this,PillOverlayService::class.java).setAction(PillOverlayService.STOP)); status.text="PILL STATUS  •  STOPPED" })
        page.addView(label("PERMISSIONS",12,0xFFAAA3D8.toInt(),true).apply { setPadding(0,24,0,8) })
        page.addView(button("Allow notification access") { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) })
        page.addView(button("Open overlay permission") { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName"))) })
        page.addView(label("QUICK TOOLS",12,0xFFAAA3D8.toInt(),true).apply { setPadding(0,24,0,8) })
        page.addView(button("Open timer") { startActivity(Intent(this,TimerActivity::class.java)) })
        page.addView(button("Media access information") { startActivity(Intent(this,MediaActivity::class.java)) })
        page.addView(label("CURRENT BUILD",12,0xFFAAA3D8.toInt(),true).apply { setPadding(0,24,0,8) })
        val note=label("Included: floating pill, tap-to-expand, drag, notification previews, and a basic timer. Media controls and other advanced features are not yet implemented. Android may restrict background services and notification access.",13,0xFFB7BAC8.toInt(),false)
        note.setPadding(14,14,14,14); note.background=rounded(0xFF151720.toInt()); page.addView(note)
    }
    private fun label(s:String,size:Int,color:Int,bold:Boolean)=TextView(this).apply { text=s;textSize=size.toFloat();setTextColor(color);if(bold)typeface=Typeface.DEFAULT_BOLD }
    private fun button(s:String, action:()->Unit)=Button(this).apply { text=s;isAllCaps=false;textSize=14f;setTextColor(Color.WHITE);background=rounded(0xFF272838.toInt());setOnClickListener{action()};layoutParams=lp(0,9) }
    private fun rounded(c:Int)=GradientDrawable().apply{setColor(c);cornerRadius=18f}
    private fun lp(t:Int,b:Int)=LinearLayout.LayoutParams(-1,-2).apply{topMargin=(t*resources.displayMetrics.density).toInt();bottomMargin=(b*resources.displayMetrics.density).toInt()}
}
