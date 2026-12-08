package com.voxelwall.mobile

import android.Manifest
import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var info: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(28,40,28,40); setBackgroundColor(Color.rgb(8,7,20)) }
        fun text(value:String,size:Float,color:Int)=TextView(this).apply { text=value; textSize=size; setTextColor(color); gravity=Gravity.CENTER; setPadding(0,12,0,12) }
        root.addView(text("VOXELWALL",30f,Color.WHITE))
        root.addView(text("MOBILE • MUSIC REACTIVE WALLPAPER",12f,Color.rgb(0,220,255)))
        info=text("Connect a music player to show its track, artwork and synced lyrics.",15f,Color.LTGRAY)
        root.addView(info)
        root.addView(Button(this).apply { text="1. ENABLE MUSIC ACCESS"; setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } })
        root.addView(Button(this).apply { text="2. SCAN LOCAL MUSIC"; setOnClickListener { requestAudioPermission() } })
        root.addView(Button(this).apply { text="3. SET LIVE WALLPAPER"; setOnClickListener { openWallpaperPicker() } })
        setContentView(root)
        updateInfo()
    }
    private fun requestAudioPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.READ_MEDIA_AUDIO)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_AUDIO),22)
        else if (Build.VERSION.SDK_INT < 33 && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),22)
        else scan()
    }
    override fun onRequestPermissionsResult(requestCode:Int,permissions:Array<out String>,grantResults:IntArray) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults)
        if(requestCode==22 && grantResults.firstOrNull()==PackageManager.PERMISSION_GRANTED) scan()
    }
    private fun scan() {
        Thread {
            val tracks=LocalMusic.scan(this)
            runOnUiThread { info.text="Local library: ${tracks.size} audio tracks found. Play a song in Audiomack, VLC, Spotify or Auris, then set the wallpaper." }
        }.start()
    }
    private fun updateInfo() {
        val p=getSharedPreferences("voxelwall_music",MODE_PRIVATE)
        val title=p.getString("title","") ?: ""
        if(title.isNotBlank()) info.text="Last detected: $title • ${p.getString("artist","")}"
    }
    private fun openWallpaperPicker() {
        val component=ComponentName(this,VoxelWallpaperService::class.java)
        startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,component))
    }
}