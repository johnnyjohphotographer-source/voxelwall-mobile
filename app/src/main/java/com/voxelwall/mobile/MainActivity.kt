package com.voxelwall.mobile

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
            setBackgroundColor(Color.rgb(9, 8, 22))
        }
        val title = TextView(this).apply {
            text = "VOXELWALL"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            letterSpacing = 0.18f
        }
        val subtitle = TextView(this).apply {
            text = "MOBILE  •  LIVE WALLPAPER"
            textSize = 12f
            setTextColor(Color.rgb(165, 145, 255))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 36)
        }
        val description = TextView(this).apply {
            text = "Bring your screen to life with a moving neon-inspired visual."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(8, 0, 8, 36)
        }
        val apply = Button(this).apply {
            text = "SET LIVE WALLPAPER"
            setOnClickListener { openWallpaperPicker() }
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(description)
        root.addView(apply)
        setContentView(root)
    }

    private fun openWallpaperPicker() {
        val component = ComponentName(this, VoxelWallpaperService::class.java)
        try {
            startActivity(
                Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                    putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
                }
            )
        } catch (_: Exception) {
            startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
        }
    }
}
