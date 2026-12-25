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
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var bubble: TextView? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panel: LinearLayout? = null
    private var content: LinearLayout? = null
    private var timerLabel: TextView? = null
    private var reticle: TextView? = null
    private var expanded = false
    private var selectedTab = "TOOLS"
    private var elapsedBeforeStart = 0L
    private var timerStartedAt = 0L
    private var timerRunning = false

    private val timerTick = object : Runnable {
        override fun run() {
            timerLabel?.text = formatTime(currentElapsed())
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotification()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Build.VERSION.SDK_INT >= 23 && !android.provider.Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        showBubble()
        refreshReticle()
        handler.post(timerTick)
    }

    @Suppress("DEPRECATION")
    private fun createNotification() {
        val channelId = "lunaris_overlay"
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "Lunaris overlay", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, channelId) else Notification.Builder(this)
        startForeground(41, builder.setContentTitle("Lunaris is active")
            .setContentText("Floating companion controls are ready")
            .setSmallIcon(android.R.drawable.ic_menu_view).build())
    }

    @Suppress("DEPRECATION")
    private fun overlayParams(width: Int, height: Int): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            width, height,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 180 }

    private fun showBubble() {
        if (bubble != null) return
        val prefs = getSharedPreferences("lunaris_settings", MODE_PRIVATE)
        val size = prefs.getInt("bubble_size", 58).coerceIn(44, 76)
        val redTheme = prefs.getBoolean("red_theme", true)
        val view = TextView(this).apply {
            text = "L"
            textSize = 22f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setBackgroundColor(if (redTheme) Color.rgb(175, 24, 46) else Color.rgb(42, 82, 170))
            elevation = 12f
        }
        val lp = overlayParams(size, size)
        view.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f
            var downY = 0f
            var startX = 0
            var startY = 0
            var moved = false
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.rawX; downY = event.rawY
                        startX = lp.x; startY = lp.y; moved = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - downX).toInt()
                        val dy = (event.rawY - downY).toInt()
                        if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > 8) moved = true
                        lp.x = startX + dx; lp.y = startY + dy
                        runCatching { windowManager.updateViewLayout(v, lp) }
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
        bubbleParams = lp
        windowManager.addView(view, lp)
    }

    private fun togglePanel() {
        if (expanded) {
            panel?.let { runCatching { windowManager.removeView(it) } }
            panel = null; content = null; timerLabel = null; expanded = false
            return
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(Color.rgb(19, 19, 25))
            elevation = 18f
        }
        root.addView(label("LUNARIS", 19f, Color.WHITE, true))
        root.addView(label("STANDOFF 2 COMPANION", 10f, accent(), true).apply {
            setPadding(0, dp(3), 0, dp(12))
        })
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("TOOLS", "VISUALS", "SETTINGS").forEach { tab ->
            tabs.addView(action(tab, if (selectedTab == tab) accent() else Color.rgb(48, 48, 56)) {
                selectedTab = tab
                renderTab()
            }, LinearLayout.LayoutParams(0, dp(38), 1f).apply { marginEnd = dp(4) })
        }
        root.addView(tabs)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(content)
        if (getSharedPreferences("lunaris_settings", MODE_PRIVATE).getBoolean("show_status", true)) {
            root.addView(label("Companion overlay only • no game modification", 10f, Color.LTGRAY, false).apply {
                setPadding(0, dp(10), 0, dp(10))
            })
        }
        root.addView(action("CLOSE MENU", accent()) { togglePanel() })
        root.addView(action("STOP OVERLAY", Color.rgb(58, 58, 66)) { stopSelf() })
        panel = root
        val compact = getSharedPreferences("lunaris_settings", MODE_PRIVATE).getBoolean("compact_panel", false)
        windowManager.addView(root, overlayParams(dp(if (compact) 252 else 292), WindowManager.LayoutParams.WRAP_CONTENT))
        expanded = true
        renderTab()
    }

    private fun renderTab() {
        val target = content ?: return
        target.removeAllViews()
        when (selectedTab) {
            "TOOLS" -> {
                target.addView(label("SESSION TIMER", 12f, Color.LTGRAY, true).apply { setPadding(0, dp(14), 0, dp(4)) })
                timerLabel = label(formatTime(currentElapsed()), 27f, Color.WHITE, true)
                target.addView(timerLabel)
                val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                controls.addView(action(if (timerRunning) "PAUSE" else "START", accent()) {
                    if (timerRunning) {
                        elapsedBeforeStart = currentElapsed()
                        timerRunning = false
                    } else {
                        timerStartedAt = System.currentTimeMillis()
                        timerRunning = true
                    }
                    renderTab()
                }, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(5) })
                controls.addView(action("RESET", Color.rgb(58, 58, 66)) {
                    elapsedBeforeStart = 0L
                    timerStartedAt = if (timerRunning) System.currentTimeMillis() else 0L
                    renderTab()
                }, LinearLayout.LayoutParams(0, dp(42), 1f))
                target.addView(controls)
                target.addView(label("A local stopwatch; it does not read game data.", 10f, Color.LTGRAY, false).apply {
                    setPadding(0, dp(8), 0, 0)
                })
            }
            "VISUALS" -> {
                target.addView(label("OVERLAY APPEARANCE", 12f, Color.LTGRAY, true).apply { setPadding(0, dp(14), 0, dp(6)) })
                val prefs = getSharedPreferences("lunaris_settings", MODE_PRIVATE)
                target.addView(settingRow("Compact panel", "Uses a smaller menu", "compact_panel"))
                target.addView(settingRow("Show status text", "Display companion status", "show_status"))
                target.addView(settingRow("Screen crosshair", "Static visual marker; no aim assistance", "reticle_enabled"))
                target.addView(action("THEME: " + if (prefs.getBoolean("red_theme", true)) "RED" else "BLUE", Color.rgb(55, 55, 65)) {
                    prefs.edit().putBoolean("red_theme", !prefs.getBoolean("red_theme", true)).apply()
                    refreshBubble()
                    renderTab()
                })
                val sizeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                sizeRow.addView(action("L SMALLER", Color.rgb(55, 55, 65)) {
                    prefs.edit().putInt("bubble_size", (prefs.getInt("bubble_size", 58) - 4).coerceAtLeast(44)).apply()
                    refreshBubble()
                }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginEnd = dp(5) })
                sizeRow.addView(action("L LARGER", Color.rgb(55, 55, 65)) {
                    prefs.edit().putInt("bubble_size", (prefs.getInt("bubble_size", 58) + 4).coerceAtMost(76)).apply()
                    refreshBubble()
                }, LinearLayout.LayoutParams(0, dp(40), 1f))
                target.addView(sizeRow)
            }
            else -> {
                target.addView(label("APP SETTINGS", 12f, Color.LTGRAY, true).apply { setPadding(0, dp(14), 0, dp(8)) })
                target.addView(label("Floating button position can be changed by dragging the L bubble.", 12f, Color.WHITE, false))
                target.addView(label("Your display preferences are saved on this device.", 11f, Color.LTGRAY, false).apply {
                    setPadding(0, dp(8), 0, dp(8))
                })
                target.addView(action("HIDE FLOATING BUTTON", Color.rgb(55, 55, 65)) {
                    bubble?.let { runCatching { windowManager.removeView(it) } }
                    bubble = null; bubbleParams = null
                    togglePanel()
                })
            }
        }
    }

    private fun settingRow(title: String, subtitle: String, key: String): View {
        val prefs = getSharedPreferences("lunaris_settings", MODE_PRIVATE)
        val enabled = prefs.getBoolean(key, key != "compact_panel")
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(7), 0, dp(7))
            addView(label(title + if (enabled) "     ON" else "     OFF", 13f, Color.WHITE, true))
            addView(label(subtitle, 10f, Color.LTGRAY, false))
            setOnClickListener {
                prefs.edit().putBoolean(key, !prefs.getBoolean(key, key != "compact_panel")).apply()
                if (key == "reticle_enabled") refreshReticle()
                renderTab()
            }
        }
    }

    private fun refreshReticle() {
        val enabled = getSharedPreferences("lunaris_settings", MODE_PRIVATE)
            .getBoolean("reticle_enabled", false)
        if (!enabled) {
            reticle?.let { runCatching { windowManager.removeView(it) } }
            reticle = null
            return
        }
        if (reticle != null) return
        val marker = TextView(this).apply {
            text = "+"
            textSize = 27f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setShadowLayer(dp(2).toFloat(), 0f, 0f, Color.BLACK)
            includeFontPadding = false
        }
        @Suppress("DEPRECATION")
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }
        runCatching {
            windowManager.addView(marker, params)
            reticle = marker
        }
    }

    private fun refreshBubble() {
        val old = bubble
        if (old != null) runCatching { windowManager.removeView(old) }
        bubble = null
        showBubble()
    }

    private fun currentElapsed(): Long =
        elapsedBeforeStart + if (timerRunning) (System.currentTimeMillis() - timerStartedAt) else 0L

    private fun formatTime(ms: Long): String {
        val total = (ms / 1000).coerceAtLeast(0)
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", total / 3600, (total % 3600) / 60, total % 60)
    }

    private fun accent() = if (getSharedPreferences("lunaris_settings", MODE_PRIVATE).getBoolean("red_theme", true))
        Color.rgb(165, 24, 45) else Color.rgb(42, 82, 170)

    private fun label(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun action(value: String, color: Int, callback: () -> Unit) = TextView(this).apply {
        text = value; textSize = 11f; gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE); setBackgroundColor(color)
        setPadding(dp(8), dp(9), dp(8), dp(9))
        setOnClickListener { callback() }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacks(timerTick)
        bubble?.let { runCatching { windowManager.removeView(it) } }
        panel?.let { runCatching { windowManager.removeView(it) } }
        reticle?.let { runCatching { windowManager.removeView(it) } }
        bubble = null; panel = null; reticle = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
