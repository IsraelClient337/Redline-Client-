package com.lunaris.client

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var expanded = false

    override fun onCreate() {
        super.onCreate()
        createNotification()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Build.VERSION.SDK_INT >= 23 && !android.provider.Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        showBubble()
    }

    @Suppress("DEPRECATION")
    private fun createNotification() {
        val channelId = "lunaris_overlay"
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "Lunaris overlay", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, channelId)
            else Notification.Builder(this)
        val notification = builder.setContentTitle("Lunaris is active")
            .setContentText("Floating control is ready")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
        startForeground(41, notification)
    }

    @Suppress("DEPRECATION")
    private fun params(width: Int, height: Int) = WindowManager.LayoutParams(
        width, height,
        if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 180 }

    private fun showBubble() {
        if (bubble != null) return
        val view = TextView(this).apply {
            text = "L"
            textSize = 22f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(175, 24, 46))
            elevation = 12f
        }
        val layout = params(58, 58)
        view.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f
            var downY = 0f
            var startX = 0
            var startY = 0
            var moved = false
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.rawX
                        downY = event.rawY
                        startX = layout.x
                        startY = layout.y
                        moved = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - downX).toInt()
                        val dy = (event.rawY - downY).toInt()
                        if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > 8) moved = true
                        layout.x = startX + dx
                        layout.y = startY + dy
                        windowManager.updateViewLayout(v, layout)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved) togglePanel()
                        return true
                    }
                }
                return false
            }
        })
        bubble = view
        windowManager.addView(view, layout)
    }

    private fun togglePanel() {
        if (expanded) {
            panel?.let { runCatching { windowManager.removeView(it) } }
            panel = null
            expanded = false
            return
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 18)
            setBackgroundColor(Color.rgb(20, 20, 26))
            elevation = 16f
        }
        box.addView(TextView(this).apply {
            text = "LUNARIS CLIENT"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 14)
        })
        addToggle(box, "Compact panel", "compact_panel")
        addToggle(box, "Show status", "show_status")
        box.addView(TextView(this).apply {
            text = "Companion overlay • no game modification"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            setPadding(0, 10, 0, 14)
        })
        box.addView(actionRow("CLOSE", Color.rgb(160, 24, 44)) { togglePanel() })
        box.addView(actionRow("STOP OVERLAY", Color.rgb(65, 65, 72)) { stopSelf() })
        panel = box
        windowManager.addView(box, params(280, WindowManager.LayoutParams.WRAP_CONTENT))
        expanded = true
    }

    private fun actionRow(label: String, color: Int, action: () -> Unit) =
        TextView(this).apply {
            text = label
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(color)
            setPadding(18, 14, 18, 14)
            setOnClickListener { action() }
        }

    private fun addToggle(parent: LinearLayout, title: String, key: String) {
        val prefs = getSharedPreferences("lunaris_settings", MODE_PRIVATE)
        val row = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(4, 12, 4, 12)
            tag = prefs.getBoolean(key, true)
            text = if (tag as Boolean) "●   $title     ON" else "○   $title     OFF"
            setOnClickListener {
                val enabled = (tag as? Boolean) != false
                val next = !enabled
                tag = next
                prefs.edit().putBoolean(key, next).apply()
                text = if (next) "●   $title     ON" else "○   $title     OFF"
            }
        }
        parent.addView(row)
    }

    override fun onDestroy() {
        bubble?.let { runCatching { windowManager.removeView(it) } }
        panel?.let { runCatching { windowManager.removeView(it) } }
        bubble = null
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
