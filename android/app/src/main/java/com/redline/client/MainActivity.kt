package com.redline.client

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private var clickGuiOpen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showDownloading()
    }

    private fun showDownloading() {
        root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(18, 7, 12)) }
        root.addView(View(this).apply { setBackgroundColor(Color.argb(175, 0, 0, 0)) },
            FrameLayout.LayoutParams(-1, -1))
        val label = TextView(this).apply {
            text = "DOWNLOADING"
            setTextColor(Color.WHITE)
            textSize = 25f
            letterSpacing = 0.18f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        root.addView(label, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        // Placeholder only: the Minecraft downloader/runtime is not connected yet.
        label.postDelayed({ showMainMenu() }, 1800)
    }

    private fun showMainMenu() {
        clickGuiOpen = false
        root.removeAllViews()
        root.setBackgroundColor(Color.rgb(20, 7, 12))
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
        }
        content.addView(TextView(this).apply {
            text = "REDLINE CLIENT"; textSize = 29f; letterSpacing = 0.12f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 80))
        listOf("PLAY", "SETTINGS", "ABOUT").forEach { name ->
            val button = Button(this).apply {
                text = name; textSize = 15f; setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(145, 18, 42))
            }
            content.addView(button, LinearLayout.LayoutParams(-1, 58).apply { setMargins(0, 9, 0, 9) })
            if (name == "PLAY") button.setOnClickListener { message("Minecraft Java runtime is not connected yet.") }
        }
        content.addView(Button(this).apply {
            text = "◉"; textSize = 22f; setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(190, 20, 48))
            setOnClickListener { showClickGui() }
        }, LinearLayout.LayoutParams(64, 64).apply { gravity = Gravity.CENTER })
        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun showClickGui() {
        clickGuiOpen = true
        root.removeAllViews()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(28, 8, 15))
        }
        panel.addView(TextView(this).apply {
            text = "REDLINE / CLICKGUI"; textSize = 21f
            setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        })
        listOf("HUD", "FPS DISPLAY", "CROSSHAIR", "VISUALS").forEach {
            panel.addView(TextView(this).apply {
                text = "○   $it"; textSize = 17f; setTextColor(Color.LTGRAY)
                setPadding(8, 20, 8, 20)
            })
        }
        panel.addView(Button(this).apply { text = "CLOSE"; setOnClickListener { showMainMenu() } })
        root.addView(panel, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun message(value: String) {
        android.app.AlertDialog.Builder(this).setMessage(value).setPositiveButton("OK", null).show()
    }
}
