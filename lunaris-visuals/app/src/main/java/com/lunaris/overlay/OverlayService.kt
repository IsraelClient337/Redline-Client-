package com.lunaris.overlay

import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.max

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var prefs: SharedPreferences
    private var cross: CrosshairView? = null
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var size = 24f
    private var color = Color.GREEN
    private var visible = true

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        prefs = getSharedPreferences("lunaris", MODE_PRIVATE)
        size = prefs.getFloat("size", 24f)
        color = prefs.getInt("color", Color.GREEN)
        cross = CrosshairView()
        wm.addView(cross, params(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT).apply {
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        })
        addBubble()
    }

    private fun params(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private fun addBubble() {
        bubble = TextView(this).apply {
            text = "L"; textSize = 18f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(40, 80, 150))
            setOnClickListener { togglePanel() }
            setOnTouchListener(DragTouch())
        }
        wm.addView(bubble, params(54, 54).apply { x = 30; y = 220 })
    }

    private inner class CrosshairView : View(this) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            if (!visible) return
            paint.color = color
            val cx = width / 2f; val cy = height / 2f; val r = size
            canvas.drawLine(cx-r, cy, cx-7, cy, paint)
            canvas.drawLine(cx+7, cy, cx+r, cy, paint)
            canvas.drawLine(cx, cy-r, cx, cy-7, paint)
            canvas.drawLine(cx, cy+7, cx, cy+r, paint)
            canvas.drawCircle(cx, cy, 2.5f, paint)
        }
    }

    private fun togglePanel() {
        panel?.let { wm.removeView(it); panel = null; return }
        val p = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.argb(235, 25, 28, 38))
        }
        val heading = TextView(this).apply { text = "LUNARIS • VISUALS"; setTextColor(Color.WHITE); textSize = 16f }
        val label = TextView(this).apply { text = "Размер прицела"; setTextColor(Color.WHITE) }
        val slider = SeekBar(this).apply {
            max = 70; progress = size.toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, v: Int, user: Boolean) {
                    size = max(8, v).toFloat(); prefs.edit().putFloat("size", size).apply(); cross?.invalidate()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        val toggle = Button(this).apply {
            text = "Скрыть прицел"
            setOnClickListener { visible = !visible; cross?.invalidate(); text = if (visible) "Скрыть прицел" else "Показать прицел" }
        }
        val colors = Button(this).apply {
            text = "Цвет: переключить"
            setOnClickListener {
                color = when (color) { Color.GREEN -> Color.CYAN; Color.CYAN -> Color.RED; else -> Color.GREEN }
                prefs.edit().putInt("color", color).apply(); cross?.invalidate()
            }
        }
        val close = Button(this).apply { text = "Закрыть меню"; setOnClickListener { togglePanel() } }
        p.addView(heading); p.addView(label); p.addView(slider); p.addView(toggle); p.addView(colors); p.addView(close)
        panel = p
        wm.addView(p, params(270, WindowManager.LayoutParams.WRAP_CONTENT).apply { x = 90; y = 280 })
    }

    private inner class DragTouch : View.OnTouchListener {
        private var sx = 0f; private var sy = 0f; private var ox = 0; private var oy = 0
        override fun onTouch(v: View, e: MotionEvent): Boolean {
            val lp = v.layoutParams as WindowManager.LayoutParams
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx=e.rawX; sy=e.rawY; ox=lp.x; oy=lp.y; return true }
                MotionEvent.ACTION_MOVE -> { lp.x=ox+(e.rawX-sx).toInt(); lp.y=oy+(e.rawY-sy).toInt(); wm.updateViewLayout(v, lp); return true }
                MotionEvent.ACTION_UP -> { if (abs(e.rawX-sx)<8 && abs(e.rawY-sy)<8) v.performClick(); return true }
            }
            return true
        }
    }

    override fun onDestroy() {
        listOfNotNull(panel, bubble, cross).forEach { try { wm.removeView(it) } catch (_: Exception) {} }
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}