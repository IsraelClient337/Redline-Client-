package com.lunaris.visuals

import android.app.*
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.FrameLayout

class CrosshairService : Service() {
    private var windowManager: WindowManager? = null
    private var overlay: View? = null
    private var color = Color.WHITE
    private var size = 24
    private var potato = false

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotification()
    }

    private fun createNotification() {
        val channel = "lunaris_overlay"
        if (Build.VERSION.SDK_INT >= 26) {
            val c = NotificationChannel(channel, "Lunaris overlay", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(c)
        }
        val notification = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, channel).setContentTitle("Lunaris активен").setContentText("Визуальный прицел включён").setSmallIcon(android.R.drawable.ic_menu_view).build()
        else Notification.Builder(this).setContentTitle("Lunaris активен").setSmallIcon(android.R.drawable.ic_menu_view).build()
        startForeground(7, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            color = it.getIntExtra("color", color)
            size = it.getIntExtra("size", size).coerceIn(6, 100)
            potato = it.getBooleanExtra("potato", potato)
        }
        if (overlay == null) showOverlay() else overlay?.invalidate()
        return START_STICKY
    }

    private fun showOverlay() {
        val view = object : View(this) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = if (potato) 2f else 2.5f; style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                paint.color = color
                val cx = width / 2f; val cy = height / 2f; val arm = size.toFloat() / 2f
                val gap = if (potato) 5f else 7f
                canvas.drawLine(cx - arm, cy, cx - gap, cy, paint)
                canvas.drawLine(cx + gap, cy, cx + arm, cy, paint)
                canvas.drawLine(cx, cy - arm, cx, cy - gap, paint)
                canvas.drawLine(cx, cy + gap, cx, cy + arm, paint)
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        windowManager?.addView(view, params)
        overlay = view
    }

    override fun onDestroy() {
        overlay?.let { windowManager?.removeView(it) }; overlay = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
