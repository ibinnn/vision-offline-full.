package com.visionoffline

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {
    private val lime = Color.rgb(190, 245, 105)
    private val bg = Color.rgb(9, 11, 16)
    private val panel = Color.rgb(22, 26, 34)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
        render()
    }

    private fun render() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(30))
        }
        scroll.addView(page)
        page.addView(TextView(this).apply {
            text = "VISION"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        })
        page.addView(TextView(this).apply {
            text = "OFFLINE  •  SMART PILL"
            textSize = 11f
            letterSpacing = .18f
            setTextColor(lime)
            setPadding(0, 0, 0, dp(22))
        })
        val status = TextView(this).apply {
            text = "Pusat kendali Dynamic Island"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(panel, 18)
        }
        page.addView(status, matchWrap())
        page.addView(section("AKTIVASI"))
        page.addView(action("1  •  Izinkan akses notifikasi", "Agar pill dapat membaca notifikasi aplikasi") {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        })
        page.addView(action("2  •  Izinkan tampil di atas aplikasi", "Diperlukan untuk menampilkan pill di layar") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        })
        page.addView(action("3  •  Jalankan Vision Pill", "Mulai tampilan pill mengambang") {
            if (!Settings.canDrawOverlays(this)) {
                AlertDialog.Builder(this).setMessage("Aktifkan izin tampil di atas aplikasi dahulu.")
                    .setPositiveButton("Buka pengaturan") { _, _ ->
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    }.setNegativeButton("Nanti", null).show()
            } else {
                val i = Intent(this, PillOverlayService::class.java).setAction(PillOverlayService.ACTION_START)
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
                status.text = "Vision Pill aktif. Ketuk pill untuk membuka panel."
            }
        })
        page.addView(action("Hentikan Vision Pill", "Sembunyikan pill mengambang") {
            stopService(Intent(this, PillOverlayService::class.java))
            status.text = "Vision Pill dihentikan."
        })
        page.addView(section("FITUR"))
        page.addView(infoCard("Notifikasi universal", "Notifikasi dari aplikasi yang diizinkan sistem akan tampil di pill. Balas cepat hanya tersedia jika aplikasi asal menyediakan aksi balasan."))
        page.addView(infoCard("Musik & media", "Kontrol media mengikuti sesi media/notifikasi yang disediakan pemutar musik. Dukungan dapat berbeda antar aplikasi."))
        page.addView(infoCard("Timer & stopwatch", "Gunakan aplikasi Jam bawaan untuk alarm/timer. Integrasi otomatis bergantung pada notifikasi Jam yang aktif."))
        page.addView(infoCard("Panggilan & navigasi", "Informasi panggilan dan navigasi dapat muncul dari notifikasinya. Kontrol jawab/tolak penuh dibatasi izin Android."))
        page.addView(section("STATUS IZIN"))
        page.addView(action("Periksa akses notifikasi", "Buka halaman izin khusus Android") {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        })
        page.addView(TextView(this).apply {
            text = "Privasi: pemrosesan notifikasi dilakukan lokal di perangkat. Vision Offline tidak mengirim isi notifikasi ke server."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(dp(4), dp(20), dp(4), 0)
        })
        setContentView(scroll)
    }

    private fun section(s: String) = TextView(this).apply {
        text = s
        textSize = 11f
        letterSpacing = .14f
        setTextColor(lime)
        setPadding(dp(4), dp(24), 0, dp(10))
    }

    private fun action(title: String, sub: String, click: () -> Unit): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(panel, 16)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        box.addView(TextView(this).apply {
            text = title; textSize = 15f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        box.addView(TextView(this).apply {
            text = sub; textSize = 12f; setTextColor(Color.LTGRAY)
            setPadding(0, dp(5), 0, 0)
        })
        val lp = matchWrap()
        lp.bottomMargin = dp(9)
        return box.apply { layoutParams = lp }
    }

    private fun infoCard(title: String, body: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(panel, 16)
        }
        box.addView(TextView(this).apply { text = title; textSize = 15f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD })
        box.addView(TextView(this).apply { text = body; textSize = 12f; setTextColor(Color.LTGRAY); setPadding(0, dp(6), 0, 0) })
        val lp = matchWrap(); lp.bottomMargin = dp(9)
        return box.apply { layoutParams = lp }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
