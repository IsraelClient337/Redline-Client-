package com.lunaris.visuals

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private var chosenColor = Color.WHITE
    private var size = 24
    private var potato = false
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 12, 18)
        window.navigationBarColor = Color.rgb(12, 12, 18)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 24)
            setBackgroundColor(Color.rgb(12, 12, 18))
        }
        fun label(text: String, sizeSp: Float = 16f): TextView = TextView(this).apply {
            this.text = text; textSize = sizeSp; setTextColor(Color.WHITE)
            setPadding(0, 12, 0, 10)
        }
        root.addView(label("LUNARIS", 28f))
        root.addView(label("VISUAL OVERLAY  •  v1.0", 12f).apply { setTextColor(0xFF9A9AA8.toInt()) })
        root.addView(label("Настройки прицела"))
        val colors = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        listOf(Color.WHITE, Color.RED, Color.GREEN, Color.CYAN, Color.YELLOW, Color.MAGENTA).forEach { c ->
            val b = Button(this).apply {
                text = "●"; textSize = 18f; setTextColor(c); setBackgroundColor(0xFF252532.toInt())
                setOnClickListener { chosenColor = c; updateOverlay() }
            }
            colors.addView(b, LinearLayout.LayoutParams(0, 54, 1f).apply { setMargins(3, 0, 3, 0) })
        }
        root.addView(colors)
        root.addView(label("Размер прицела"))
        val sizeText = label("24 px")
        root.addView(sizeText)
        val slider = SeekBar(this).apply { max = 70; progress = 24 }
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) { size = p.coerceAtLeast(6); sizeText.text = "$size px"; updateOverlay() }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        root.addView(slider)
        val potatoSwitch = Switch(this).apply {
            text = "Режим Potato"; setTextColor(Color.WHITE)
            setOnCheckedChangeListener { _, checked -> potato = checked; updateOverlay() }
        }
        root.addView(potatoSwitch)
        root.addView(label("Упрощает эффекты интерфейса и снижает нагрузку."))
        val start = Button(this).apply { text = "ВКЛЮЧИТЬ ПРИЦЕЛ"; setOnClickListener { enableOverlay() } }
        root.addView(start)
        val stop = Button(this).apply { text = "ВЫКЛЮЧИТЬ"; setOnClickListener { stopService(Intent(this@MainActivity, CrosshairService::class.java)); status.text = "Прицел выключен" } }
        root.addView(stop)
        status = label("Статус: ожидание")
        root.addView(status)
        root.addView(label("Для работы поверх других приложений разреши Lunaris отображаться поверх окон.", 13f).apply { setTextColor(0xFFB8B8C5.toInt()) })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            status.text = "Разреши отображение поверх окон и нажми ВКЛЮЧИТЬ ещё раз."
            return
        }
        updateOverlay()
        val i = Intent(this, CrosshairService::class.java).apply {
            putExtra("color", chosenColor); putExtra("size", size); putExtra("potato", potato)
        }
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        status.text = "Статус: прицел включён"
    }

    private fun updateOverlay() {
        if (!Settings.canDrawOverlays(this)) return
        val i = Intent(this, CrosshairService::class.java).apply {
            putExtra("color", chosenColor); putExtra("size", size); putExtra("potato", potato)
            action = "UPDATE"
        }
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
    }
}
