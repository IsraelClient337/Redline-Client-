package com.redline.client

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Switch

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 9, 13)
    private val panel = Color.rgb(27, 18, 24)
    private val red = Color.rgb(190, 25, 55)
    private val prefs by lazy { getSharedPreferences("redline_settings", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun shell(title: String): LinearLayout {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(22), dp(18), dp(16))
        }
        outer.addView(TextView(this).apply {
            text = title
            textSize = 26f
            letterSpacing = .12f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(14))
        }, LinearLayout.LayoutParams(-1, dp(62)))
        return outer
    }

    private fun showHome() {
        val page = shell("REDLINE")
        page.addView(TextView(this).apply {
            text = "MINECRAFT JAVA CLIENT"
            textSize = 11f
            letterSpacing = .22f
            setTextColor(Color.LTGRAY)
        })
        page.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.START
        }
        addNavButton(nav, "PLAY") {
            AlertDialog.Builder(this)
                .setTitle("REDLINE")
                .setMessage("Игровой runtime ещё не подключён. Запуск станет доступен после интеграции и проверки движка.")
                .setPositiveButton("OK", null)
                .show()
        }
        addNavButton(nav, "SETTINGS") { showSettings() }
        addNavButton(nav, "ABOUT") { showAbout() }
        addNavButton(nav, "CLICKGUI") { showClickGui() }
        page.addView(nav, LinearLayout.LayoutParams(-1, -2))
        setContentView(page)
    }

    private fun showSettings() {
        val page = shell("SETTINGS")
        addInfo(page, "REDLINE CLIENT", "Android launcher interface")
        addInfo(page, "GAME VERSION", "Minecraft Java 1.21.11 (target)")
        addInfo(page, "RENDERER", "Runtime integration pending")
        addInfo(page, "PROXY", "Not included in this build, as agreed")
        addBack(page)
        setContentView(page)
    }

    private fun showAbout() {
        val page = shell("ABOUT")
        addInfo(page, "REDLINE CLIENT", "Independent launcher project.")
        addInfo(page, "ENGINE", "Pojav-compatible runtime components are planned as the game engine layer only; no Pojav or Amethyst launcher UI is used.")
        addInfo(page, "STATUS", "Development build. Minecraft runtime is not yet integrated.")
        addBack(page)
        setContentView(page)
    }

    private fun showClickGui() {
        val page = shell("CLICKGUI")
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        list.addView(sectionTitle("VISUAL"))
        addToggle(list, "HUD", "hud", true)
        addToggle(list, "FPS DISPLAY", "fps", true)
        addToggle(list, "CROSSHAIR", "crosshair", true)
        addToggle(list, "CUSTOM SKY", "sky", true)
        list.addView(sectionTitle("QUALITY OF LIFE"))
        addToggle(list, "TOGGLE SPRINT", "toggle_sprint", false)
        addToggle(list, "KEYSTROKES", "keystrokes", false)
        list.addView(TextView(this).apply {
            text = "Настройки сохраняются на устройстве. Игровые модули начнут действовать после подключения runtime."
            setTextColor(Color.LTGRAY)
            textSize = 12f
            setPadding(dp(10), dp(14), dp(10), dp(14))
        })
        scroll.addView(list)
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        addBack(page)
        setContentView(page)
    }

    private fun addToggle(parent: LinearLayout, label: String, key: String, default: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(7), dp(12), dp(7))
            background = rounded(panel, 12)
        }
        row.addView(TextView(this).apply {
            text = label
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(Switch(this).apply {
            isChecked = prefs.getBoolean(key, default)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() }
        })
        parent.addView(row, LinearLayout.LayoutParams(-1, dp(56)).apply {
            setMargins(0, dp(5), 0, dp(5))
        })
    }

    private fun addNavButton(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label
            textSize = 13f
            letterSpacing = .08f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = rounded(if (label == "PLAY") red else panel, 10)
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(dp(190), dp(50)).apply {
            setMargins(0, dp(5), 0, dp(5))
        })
    }

    private fun addBack(parent: LinearLayout) {
        parent.addView(Button(this).apply {
            text = "BACK"
            setTextColor(Color.WHITE)
            background = rounded(red, 10)
            setOnClickListener { showHome() }
        }, LinearLayout.LayoutParams(dp(150), dp(48)).apply {
            setMargins(0, dp(12), 0, 0)
        })
    }

    private fun addInfo(parent: LinearLayout, heading: String, value: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(panel, 12)
        }
        card.addView(TextView(this).apply {
            text = heading
            textSize = 11f
            letterSpacing = .12f
            setTextColor(red)
        })
        card.addView(TextView(this).apply {
            text = value
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, dp(5), 0, 0)
        })
        parent.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(0, dp(6), 0, dp(6))
        })
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 11f
        letterSpacing = .16f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(red)
        setPadding(dp(8), dp(16), dp(8), dp(6))
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
