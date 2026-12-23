package com.visionoffline

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class PillOverlayService : Service() {
    companion object {
        const val START="vision.START"; const val STOP="vision.STOP"; const val NEW="vision.NEW"
        const val TITLE="title"; const val BODY="body"; private const val CHANNEL="vision_service"
    }
    private var wm:WindowManager?=null; private var root:LinearLayout?=null
    private var title:TextView?=null; private var body:TextView?=null; private var expanded=false
    override fun onCreate() {
        super.onCreate(); wm=getSystemService(WINDOW_SERVICE) as WindowManager
        if(Build.VERSION.SDK_INT>=26) {
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(NotificationChannel(CHANNEL,"Vision pill",NotificationManager.IMPORTANCE_LOW))
        }
        val n=if(Build.VERSION.SDK_INT>=26) Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Vision Offline aktif").setContentText("Floating pill is enabled").build()
            else Notification.Builder(this).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Vision Offline aktif").build()
        if(Build.VERSION.SDK_INT>=34) startForeground(81,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE) else startForeground(81,n)
    }
    override fun onStartCommand(i:Intent?,f:Int,id:Int):Int {
        when(i?.action) {
            STOP -> { remove(); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
            NEW -> { title?.text=i.getStringExtra(TITLE) ?: "Notification"; body?.text=i.getStringExtra(BODY) ?: ""; if(root==null) show() }
            else -> show()
        }; return START_NOT_STICKY
    }
    private fun show() {
        if(root!=null) return
        val box=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(22,13,22,13)
            background=GradientDrawable().apply{setColor(Color.BLACK);cornerRadius=100f;setStroke(2,0xFF383846.toInt())}
        }
        title=TextView(this).apply{text="Vision Offline";textSize=12f;setTextColor(Color.WHITE);typeface=Typeface.DEFAULT_BOLD;maxLines=1}
        body=TextView(this).apply{text="Tap to expand";textSize=10f;setTextColor(0xFFCCCCD5.toInt());maxLines=3;visibility=View.GONE}
        box.addView(title);box.addView(body)
        val type=if(Build.VERSION.SDK_INT>=26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val p=WindowManager.LayoutParams(-2,-2,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.CENTER_HORIZONTAL;y=28}
        var dx=0f;var dy=0f;var sx=0;var sy=0;var moved=false
        box.setOnTouchListener { _,e -> when(e.action) {
            MotionEvent.ACTION_DOWN->{dx=e.rawX;dy=e.rawY;sx=p.x;sy=p.y;moved=false;true}
            MotionEvent.ACTION_MOVE->{val x=(e.rawX-dx).toInt();val y=(e.rawY-dy).toInt();if(abs(x)>8||abs(y)>8)moved=true;p.x=sx+x;p.y=sy+y;runCatching{wm?.updateViewLayout(box,p)};true}
            MotionEvent.ACTION_UP->{if(!moved){expanded=!expanded;body?.visibility=if(expanded)View.VISIBLE else View.GONE;if(body?.text.isNullOrBlank())body?.text="No preview available"};true}
            else->true
        } }
        root=box;runCatching{wm?.addView(box,p)}.onFailure{root=null}
    }
    private fun remove(){root?.let{runCatching{wm?.removeView(it)}};root=null;title=null;body=null}
    override fun onDestroy(){remove();super.onDestroy()}
    override fun onBind(i:Intent?):IBinder?=null
}
