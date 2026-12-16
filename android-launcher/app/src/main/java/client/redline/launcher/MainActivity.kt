package client.redline.launcher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var downloadingScreen: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showDownloadingScreen()
    }

    private fun showDownloadingScreen() {
        root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(12, 8, 13)) }
        // Artwork slot: the exact anime-girl/sunset image supplied for REDLINE must be added
        // as a project asset; this screen deliberately does not substitute unrelated artwork.
        val darkOverlay = View(this).apply {
            setBackgroundColor(Color.argb(190, 0, 0, 0))
        }
        root.addView(darkOverlay, FrameLayout.LayoutParams(-1, -1))

        val title = TextView(this).apply {
            text = "DOWNLOADING"
            setTextColor(Color.WHITE)
            textSize = 25f
            letterSpacing = 0.16f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        root.addView(title, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }
}
