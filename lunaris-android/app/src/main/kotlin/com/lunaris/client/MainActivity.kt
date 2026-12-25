package com.lunaris.client

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val gamePackage = "com.axlebolt.standoff2"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(12, 12, 16)
        window.navigationBarColor = android.graphics.Color.rgb(12, 12, 16)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(android.graphics.Color.rgb(12, 12, 16))
        }
        root.addView(TextView(this).apply {
            text = "LUNARIS"
            textSize = 30f
            setTextColor(android.graphics.Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "STANDOFF 2 COMPANION"
            textSize = 12f
            setTextColor(android.graphics.Color.rgb(230, 55, 70))
            setPadding(0, 4, 0, 28)
        })
        root.addView(actionButton("Enable floating panel") { enableOverlay() })
        root.addView(actionButton("Launch Standoff 2") { launchGame() })
        root.addView(TextView(this).apply {
            text = "Lunaris is a companion overlay. It does not modify the game or automate gameplay."
            textSize = 13f
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(0, 28, 0, 0)
        })
        setContentView(root)
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(android.graphics.Color.WHITE)
        setBackgroundColor(android.graphics.Color.rgb(150, 25, 42))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, 58).apply { bottomMargin = 14 }
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        startOverlayService()
        Toast.makeText(this, "Lunaris floating button enabled", Toast.LENGTH_SHORT).show()
    }

    private fun launchGame() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            Toast.makeText(this, "Allow overlay permission, then tap Launch Standoff 2 again", Toast.LENGTH_LONG).show()
            return
        }
        val launch = packageManager.getLaunchIntentForPackage(gamePackage)
        if (launch == null) {
            Toast.makeText(this, "Standoff 2 is not installed", Toast.LENGTH_LONG).show()
            return
        }
        startOverlayService()
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launch)
    }

    private fun startOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
    }
}
