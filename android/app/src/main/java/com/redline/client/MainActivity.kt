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
        root.removeAllViews()
        root.setBackgroundColor(Color.rgb(20, 7, 12))

        val title = TextView(this).apply {
            text = "REDLINE CLIENT"
            textSize = 29f
            letterSpacing = 0.12f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title, FrameLayout.LayoutParams(-1, 100, Gravity.TOP or Gravity.CENTER_HORIZONTAL))

        // Main navigation is anchored to the bottom-left corner.
        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.START
            setPadding(22, 12, 22, 22)
        }

        listOf("PLAY", "SETTINGS", "ABOUT").forEach { name ->
            val button = Button(this).apply {
                text = name
                textSize = 14f
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(145, 18, 42))
                isAllCaps = true
            }
            buttons.addView(button, LinearLayout.LayoutParams(190, 52).apply {
                setMargins(0, 5, 0, 5)
            })
            if (name == "PLAY") {
                button.setOnClickListener {
                    message("Minecraft Java runtime is not connected yet.")
                }
            } else {
                button.setOnClickListener {
                    message(if (name == "SETTINGS") "Settings are not implemented yet." else "REDLINE CLIENT")
                }
            }
        }

        val clickGuiButton = Button(this).apply {
            text = "CLICKGUI"
            textSize = 13f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(190, 20, 48))
            setOnClickListener { showClickGui() }
        }
        buttons.addView(clickGuiButton, LinearLayout.LayoutParams(190, 52).apply {
            setMargins(0, 5, 0, 5)
        })

        root.addView(buttons, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.START
        ))
        setContentView(root)
    }

    private fun showClickGui() {
        root.removeAllViews()
        root.setBackgroundColor(Color.rgb(20, 7, 12))
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(28, 8, 15))
        }
        panel.addView(TextView(this).apply {
            text = "REDLINE / CLICKGUI"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        listOf("HUD", "FPS DISPLAY", "CROSSHAIR", "VISUALS").forEach {
            panel.addView(TextView(this).apply {
                text = "○   $it"
                textSize = 17f
                setTextColor(Color.LTGRAY)
                setPadding(8, 20, 8, 20)
            })
        }
        panel.addView(Button(this).apply {
            text = "BACK"
            setOnClickListener { showMainMenu() }
        })
        root.addView(panel, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun message(value: String) {
        android.app.AlertDialog.Builder(this)
            .setMessage(value)
            .setPositiveButton("OK", null)
            .show()
    }
}
