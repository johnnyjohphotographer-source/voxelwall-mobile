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
import android.widget.*
import android.view.ViewGroup

class MainActivity : Activity() {
    private lateinit var info: TextView
    private val prefs by lazy { getSharedPreferences("voxelwall_music", MODE_PRIVATE) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,28,24,28); setBackgroundColor(Color.rgb(8,7,20)) }
        fun label(s:String, size:Float=14f)=TextView(this).apply { text=s; textSize=size; setTextColor(Color.WHITE); setPadding(0,10,0,5) }
        root.addView(label("VOXELWALL MOBILE",27f))
        root.addView(label("PERSONAL MUSIC VISUALIZER • WALLPAPER • PLAYER • SCREENSAVER",11f).apply { setTextColor(0xff65ddff.toInt()) })
        info=label("Connect a music player to show track details, artwork and synced lyrics.")
        root.addView(info)
        root.addView(Button(this).apply { text="1. ENABLE MUSIC ACCESS"; setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } })
        root.addView(Button(this).apply { text="2. SCAN LOCAL MUSIC"; setOnClickListener { requestAudioPermission() } })
        root.addView(label("VISUAL STYLE"))
        val themes=arrayOf("Neon Orbit","BIG LYRICS","Album Focus","Minimal Pulse","Spectrum Rings")
        val spinner=Spinner(this)
        spinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,themes)
        spinner.setSelection(prefs.getInt("theme",0).coerceIn(themes.indices))
        spinner.onItemSelectedListener=object:AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent:AdapterView<*>?) {}
            override fun onItemSelected(parent:AdapterView<*>?,view:android.view.View?,position:Int,id:Long) { prefs.edit().putInt("theme",position).apply() }
        }
        root.addView(spinner)
        root.addView(label("VERTICAL POSITION"))
        val offset=SeekBar(this).apply { max=100; progress=prefs.getInt("offset",50); setOnSeekBarChangeListener(change { v->prefs.edit().putInt("offset",v).apply() }) }
        root.addView(offset)
        root.addView(label("TEXT SIZE"))
        val size=SeekBar(this).apply { max=100; progress=(prefs.getInt("text_scale",100)-50).coerceIn(0,100); setOnSeekBarChangeListener(change { v->prefs.edit().putInt("text_scale",v+50).apply() }) }
        root.addView(size)
        val artwork=CheckBox(this).apply { text="Show album artwork"; setTextColor(Color.WHITE); isChecked=prefs.getBoolean("show_artwork",true); setOnCheckedChangeListener { _,v->prefs.edit().putBoolean("show_artwork",v).apply() } }
        root.addView(artwork)
        val animate=CheckBox(this).apply { text="Animated background"; setTextColor(Color.WHITE); isChecked=prefs.getBoolean("animate",true); setOnCheckedChangeListener { _,v->prefs.edit().putBoolean("animate",v).apply() } }
        root.addView(animate)
        root.addView(Button(this).apply { text="3. USE AS LIVE WALLPAPER"; setOnClickListener { val c=ComponentName(this@MainActivity,VoxelWallpaperService::class.java); startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,c)) } })
        root.addView(Button(this).apply { text="OPEN PLAYER WINDOW"; setOnClickListener { startActivity(Intent(this@MainActivity,PlayerWindowActivity::class.java)) } })
        root.addView(Button(this).apply { text="SET UP SCREENSAVER"; setOnClickListener { try { startActivity(Intent(Settings.ACTION_DREAM_SETTINGS)) } catch (_:Exception) { Toast.makeText(this@MainActivity,"Open Android Settings > Display > Screen saver",Toast.LENGTH_LONG).show() } } })
        root.addView(label("Position: drag the slider. Style and artwork changes are saved automatically.",12f).apply { setTextColor(Color.LTGRAY) })
        setContentView(ScrollView(this).apply { addView(root,ViewGroup.LayoutParams(-1,-2)) })
        updateInfo()
    }
    private fun change(save:(Int)->Unit)=object:SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(s:SeekBar?,v:Int,user:Boolean) { if(user) save(v) }
        override fun onStartTrackingTouch(s:SeekBar?) {}
        override fun onStopTrackingTouch(s:SeekBar?) {}
    }
    private fun requestAudioPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.READ_MEDIA_AUDIO)!=PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_AUDIO),22)
        else if (Build.VERSION.SDK_INT < 33 && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)!=PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),22)
        else scan()
    }
    override fun onRequestPermissionsResult(r:Int,p:Array<out String>,g:IntArray) { super.onRequestPermissionsResult(r,p,g); if(r==22 && g.firstOrNull()==PackageManager.PERMISSION_GRANTED) scan() }
    private fun scan() { Thread { val tracks=LocalMusic.scan(this); runOnUiThread { info.text="Local library: ${tracks.size} audio tracks found." } }.start() }
    private fun updateInfo() { val t=prefs.getString("title","") ?: ""; if(t.isNotBlank()) info.text="Last detected: $t • ${prefs.getString("artist","")}" }
}
