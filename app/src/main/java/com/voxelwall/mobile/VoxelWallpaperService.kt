package com.voxelwall.mobile

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class VoxelWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = VoxelEngine()
    private inner class VoxelEngine : Engine() {
        private val handler=Handler(Looper.getMainLooper())
        private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
        private var visible=false; private var frame=0
        private val loop=object:Runnable { override fun run(){ draw(); if(visible) handler.postDelayed(this,50L) } }
        override fun onVisibilityChanged(v:Boolean){ visible=v; handler.removeCallbacks(loop); if(v) handler.post(loop) }
        override fun onSurfaceChanged(h:SurfaceHolder,f:Int,w:Int,he:Int){ super.onSurfaceChanged(h,f,w,he); draw() }
        override fun onSurfaceDestroyed(h:SurfaceHolder){ visible=false; handler.removeCallbacks(loop); super.onSurfaceDestroyed(h) }
        override fun onDestroy(){ visible=false; handler.removeCallbacks(loop); super.onDestroy() }
        private fun draw(){ var c:Canvas?=null; try{ c=surfaceHolder.lockCanvas(); if(c!=null) render(c) }catch(_:Exception){}finally{ if(c!=null) surfaceHolder.unlockCanvasAndPost(c) } }
        private fun render(c:Canvas){
            val w=c.width.toFloat(); val h=c.height.toFloat(); val cx=w/2; val cy=h*.39f; val base=min(w,h)
            val p=getSharedPreferences("voxelwall_music",MODE_PRIVATE)
            val title=p.getString("title","VOXELWALL MOBILE") ?: "VOXELWALL MOBILE"
            val artist=p.getString("artist","PLAY MUSIC TO CONNECT") ?: ""
            val position=p.getLong("position",0L)
            val lyric=LyricsCache.currentLine(p.getString("lyrics",null),position)
            val pulse=1f+.04f*sin(frame*.06).toFloat()
            c.drawColor(Color.rgb(6,6,17))
            paint.style=Paint.Style.FILL; paint.color=Color.rgb(20,10,48); c.drawCircle(cx,cy,base*.37f,paint)
            for(i in 0..6){ paint.style=Paint.Style.STROKE; paint.strokeWidth=if(i==0)5f else 2f; paint.color=when(i%3){0->Color.argb(200,140,90,255);1->Color.argb(170,0,220,255);else->Color.argb(140,255,55,190)}; c.drawCircle(cx,cy,base*(.10f+i*.055f)*pulse,paint) }
            paint.style=Paint.Style.FILL
            for(i in 0 until 48){ val a=i*2.399+frame*.009; val d=base*(.1f+((i*37)%100)/100f*.32f); paint.color=if(i%2==0) Color.CYAN else Color.MAGENTA; c.drawCircle(cx+cos(a).toFloat()*d,cy+sin(a).toFloat()*d,1.5f+(i%3),paint) }
            paint.textAlign=Paint.Align.CENTER; paint.setShadowLayer(8f,0f,0f,Color.CYAN)
            paint.textSize=base*.045f; paint.color=Color.WHITE; c.drawText(title.take(38),cx,h*.73f,paint)
            paint.clearShadowLayer(); paint.textSize=base*.032f; paint.color=Color.LTGRAY; c.drawText(artist.take(42),cx,h*.78f,paint)
            paint.textSize=base*.038f; paint.color=Color.rgb(125,220,255); c.drawText(lyric.take(52),cx,h*.88f,paint)
            paint.textSize=base*.022f; paint.color=Color.GRAY; c.drawText("VOXELWALL • MUSIC VISUALIZER",cx,h*.94f,paint)
            frame++
        }
    }
}