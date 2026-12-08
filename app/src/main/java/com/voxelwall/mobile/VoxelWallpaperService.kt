package com.voxelwall.mobile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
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
        private val handler=Handler(Looper.getMainLooper()); private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
        private var visible=false; private var frame=0
        private val loop=object:Runnable { override fun run(){ draw(); if(visible) handler.postDelayed(this,70L) } }
        override fun onVisibilityChanged(v:Boolean){ visible=v; handler.removeCallbacks(loop); if(v) handler.post(loop) }
        override fun onSurfaceChanged(h:SurfaceHolder,f:Int,w:Int,he:Int){ super.onSurfaceChanged(h,f,w,he); draw() }
        override fun onSurfaceDestroyed(h:SurfaceHolder){ visible=false; handler.removeCallbacks(loop); super.onSurfaceDestroyed(h) }
        override fun onDestroy(){ visible=false; handler.removeCallbacks(loop); super.onDestroy() }
        private fun draw(){ var c:Canvas?=null; try{ c=surfaceHolder.lockCanvas(); if(c!=null) render(c) }catch(_:Exception){}finally{ if(c!=null) surfaceHolder.unlockCanvasAndPost(c) } }
        private fun render(c:Canvas) {
            val w=c.width.toFloat(); val h=c.height.toFloat(); val base=min(w,h); val p=getSharedPreferences("voxelwall_music",MODE_PRIVATE)
            val theme=p.getInt("theme",0); val offset=p.getInt("offset",50)/100f; val scale=p.getInt("text_scale",100)/100f
            val title=p.getString("title","VOXELWALL MOBILE") ?: "VOXELWALL MOBILE"; val artist=p.getString("artist","PLAY MUSIC TO CONNECT") ?: ""
            val position=p.getLong("position",0L); val lyric=LyricsCache.currentLine(p.getString("lyrics",null),position)
            val palette=when(theme){1->intArrayOf(0xffffd36e.toInt(),0xffff6b9d.toInt(),Color.WHITE);2->intArrayOf(0xffbda7ff.toInt(),0xff70dfff.toInt(),Color.WHITE);3->intArrayOf(0xffd7e3ff.toInt(),0xff9caac8.toInt(),Color.WHITE);4->intArrayOf(Color.CYAN,0xffaa66ff.toInt(),0xffff55cc.toInt());else->intArrayOf(0xffa77bff.toInt(),Color.CYAN,0xffff55c8.toInt())}
            val centerY=h*(.28f+offset*.32f); val pulse=1f+.035f*sin(frame*.06).toFloat()
            c.drawColor(Color.rgb(6,6,17))
            if(theme!=3) {
                for(i in 0..6){ paint.style=Paint.Style.STROKE; paint.strokeWidth=if(i==0)5f else 2f; paint.color=palette[i%3]; c.drawCircle(w/2,centerY,base*(.09f+i*.048f)*pulse,paint) }
                if(p.getBoolean("animate",true)) { paint.style=Paint.Style.FILL; for(i in 0 until 42){ val a=i*2.399+frame*.012; val d=base*(.10f+((i*37)%100)/100f*.32f); paint.color=palette[i%3]; c.drawCircle(w/2+cos(a).toFloat()*d,centerY+sin(a).toFloat()*d,1.5f+(i%3),paint) } }
            }
            var textY=h*(.66f+offset*.12f)
            if(p.getBoolean("show_artwork",true) && theme==2) try {
                openFileInput("current_cover.jpg").use { val bmp=BitmapFactory.decodeStream(it); if(bmp!=null){ val side=base*.34f; val rect=android.graphics.RectF(w/2-side/2,textY-side-18,w/2+side/2,textY-18); paint.style=Paint.Style.FILL; c.drawBitmap(Bitmap.createScaledBitmap(bmp,rect.width().toInt().coerceAtLeast(1),rect.height().toInt().coerceAtLeast(1),true),null,rect,paint); bmp.recycle(); textY+=8f } }
            } catch (_:Exception) {}
            paint.textAlign=Paint.Align.CENTER; paint.setShadowLayer(8f,0f,0f,palette[1])
            if(theme==1) { paint.color=Color.WHITE; paint.textSize=base*.09f*scale; c.drawText(lyric.take(28),w/2,h*(.48f+offset*.25f),paint); paint.textSize=base*.035f*scale; c.drawText(title.take(32),w/2,h*(.72f+offset*.12f),paint) }
            else { paint.color=Color.WHITE; paint.textSize=base*(if(theme==3).042f else .045f)*scale; c.drawText(title.take(36),w/2,textY,paint); paint.clearShadowLayer(); paint.textSize=base*.03f*scale; paint.color=Color.LTGRAY; c.drawText(artist.take(40),w/2,textY+base*.055f,paint); paint.textSize=base*.035f*scale; paint.color=palette[1]; c.drawText(lyric.take(48),w/2,textY+base*.13f,paint) }
            paint.clearShadowLayer(); paint.textSize=base*.021f; paint.color=Color.GRAY; c.drawText("VOXELWALL • MUSIC VISUALIZER",w/2,h*.96f,paint); frame++
        }
    }
}
