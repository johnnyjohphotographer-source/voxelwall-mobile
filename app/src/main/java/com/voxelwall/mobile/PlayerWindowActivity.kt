package com.voxelwall.mobile

import android.app.Activity
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class PlayerWindowActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p=getSharedPreferences("voxelwall_music",MODE_PRIVATE)
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(28,32,28,32); setBackgroundColor(Color.rgb(7,7,20)) }
        val art=ImageView(this).apply { scaleType=ImageView.ScaleType.CENTER_CROP }
        try { openFileInput("current_cover.jpg").use { art.setImageBitmap(BitmapFactory.decodeStream(it)) } } catch (_:Exception) {}
        root.addView(art,LinearLayout.LayoutParams(260,260))
        fun line(s:String,sz:Float,color:Int,bold:Boolean=false)=TextView(this).apply { text=s; textSize=sz; setTextColor(color); gravity=Gravity.CENTER; typeface=if(bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT; setPadding(8,12,8,12) }
        root.addView(line(p.getString("title","Play music in your player") ?: "",25f,Color.WHITE,true))
        root.addView(line(p.getString("artist","VOXELWALL PLAYER WINDOW") ?: "",16f,Color.LTGRAY))
        root.addView(line(LyricsCache.currentLine(p.getString("lyrics",null),p.getLong("position",0L)),21f,Color.rgb(100,220,255),true))
        root.addView(line("Close",14f,Color.GRAY).apply { setOnClickListener { finish() } })
        setContentView(root)
    }
}
