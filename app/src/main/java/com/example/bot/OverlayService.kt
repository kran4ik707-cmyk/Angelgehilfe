package com.example.bot

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var root: FrameLayout

    private val CHANNEL_ID = "fishing_bot_channel"
    private val NOTIF_ID = 1

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForegroundNotification()

        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        root = FrameLayout(this)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm.addView(root, params)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.argb(230, 20, 22, 34))
            setPadding(24, 24, 24, 24)
        }
        panel.addView(TextView(this).apply {
            text = "Fishing Bot"
            setTextColor(Color.WHITE)
            textSize = 16f
        })
        panel.addView(Button(this).apply {
            text = "СТОП"
            setOnClickListener { stopSelf() }
        })

        root.addView(panel, FrameLayout.LayoutParams(
            300, LinearLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END).apply {
            topMargin = 200; rightMargin = 20
        })

        addRoi(Color.rgb(0, 229, 255), 100, 300, 400, 80)
        addRoi(Color.rgb(255, 183, 3), 100, 1700, 700, 160)

        addMarker("1", Color.rgb(230, 57, 70), 300, 1200)
        addMarker("2", Color.rgb(42, 157, 143), 700, 1200)
        addMarker("3", Color.rgb(244, 162, 97), 500, 1500)
        addMarker("4", Color.rgb(123, 44, 191), 900, 1500)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Fishing Bot",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun startForegroundNotification() {
        val notif: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Fishing Bot")
            .setContentText("Оверлей активен")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notif)
        }
    }

    private fun addRoi(color: Int, x: Int, y: Int, w: Int, h: Int) {
        val v = View(this).apply {
            setBackgroundColor(Color.argb(25, Color.red(color), Color.green(color), Color.blue(color)))
            setOnTouchListener(makeDraggable())
        }
        root.addView(v, FrameLayout.LayoutParams(w, h).apply {
            leftMargin = x; topMargin = y
        })
    }

    private fun addMarker(label: String, color: Int, x: Int, y: Int) {
        val tv = TextView(this).apply {
            text = label
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(color)
            setOnTouchListener(makeDraggable())
        }
        root.addView(tv, FrameLayout.LayoutParams(120, 120).apply {
            leftMargin = x; topMargin = y
        })
    }

    private fun makeDraggable(): View.OnTouchListener {
        var startX = 0f; var startY = 0f
        var origX = 0f; var origY = 0f
        return View.OnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = e.rawX; startY = e.rawY
                    origX = v.x; origY = v.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    v.x = origX + (e.rawX - startX)
                    v.y = origY + (e.rawY - startY)
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::root.isInitialized) wm.removeView(root)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
