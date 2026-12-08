package com.voxelwall.mobile

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.service.dreams.DreamService
import kotlin.math.cos
import kotlin.math.sin

class VoxelDreamService : DreamService() {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive=false
        isFullscreen=true
        setContentView(DreamView(this))
    }
    private inner class DreamView(context: android.content.Context) : android.view.View(context) {
        private var frame=0
        override fun onDraw(c:Canvas) {
            super.onDraw(c); c.drawColor(Color.rgb(5,5,18))
            val cx=width/2f; val cy=height*.42f; val r=width.coerceAtMost(height)*.28f
            for(i in 0..5){ paint.style=Paint.Style.STROKE; paint.strokeWidth=3f; paint.color=when(i%3){0->Color.MAGENTA;1->Color.CYAN;else->0xff896cff.toInt()}; c.drawCircle(cx,cy,r*(.45f+i*.12f),paint) }
            paint.style=Paint.Style.FILL
            for(i in 0..35){ val a=i*2.4+frame*.025; val d=r*(.3f+(i%7)*.1f); paint.color=if(i%2==0) Color.CYAN else Color.MAGENTA; c.drawCircle(cx+cos(a).toFloat()*d,cy+sin(a).toFloat()*d,3f,paint) }
            val p=getSharedPreferences("voxelwall_music",MODE_PRIVATE)
            paint.textAlign=Paint.Align.CENTER; paint.color=Color.WHITE; paint.textSize=r*.17f
            c.drawText(p.getString("title","VOXELWALL") ?: "VOXELWALL",cx,height*.76f,paint)
            paint.textSize=r*.10f; paint.color=0xff9deaff.toInt()
            c.drawText(LyricsCache.currentLine(p.getString("lyrics",null),p.getLong("position",0L)).take(45),cx,height*.84f,paint)
            frame++; postInvalidateDelayed(60)
        }
    }
}
