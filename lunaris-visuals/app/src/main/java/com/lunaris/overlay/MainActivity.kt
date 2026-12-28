package com.lunaris.overlay

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 24)
            setBackgroundColor(Color.rgb(18, 20, 28))
        }
        val title = TextView(this).apply {
            text = "LUNARIS VISUALS\n\nВизуальный оверлей"
            textSize = 25f; setTextColor(Color.WHITE)
        }
        val info = TextView(this).apply {
            text = "\nПрицел и плавающая кнопка поверх других приложений. Без чтения памяти игры и управления игровыми объектами."
            textSize = 15f; setTextColor(Color.LTGRAY)
        }
        val permission = Button(this).apply {
            text = "Разрешить поверх других приложений"
            setOnClickListener { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) }
        }
        val start = Button(this).apply {
            text = "Запустить визуалы"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, OverlayService::class.java)); finish()
                } else startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        }
        val stop = Button(this).apply {
            text = "Остановить визуалы"
            setOnClickListener { stopService(Intent(this@MainActivity, OverlayService::class.java)) }
        }
        layout.addView(title); layout.addView(info); layout.addView(permission); layout.addView(start); layout.addView(stop)
        setContentView(layout)
    }
}