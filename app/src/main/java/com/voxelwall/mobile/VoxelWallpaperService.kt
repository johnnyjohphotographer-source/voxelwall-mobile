package com.voxelwall.mobile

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
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var visible = false
        private var frame = 0
        private val drawFrame = object : Runnable {
            override fun run() {
                draw()
                if (visible) handler.postDelayed(this, 40L)
            }
        }

        override fun onVisibilityChanged(visibleNow: Boolean) {
            visible = visibleNow
            handler.removeCallbacks(drawFrame)
            if (visible) handler.post(drawFrame)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            draw()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(drawFrame)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawFrame)
            super.onDestroy()
        }

        private fun draw() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) render(canvas)
            } catch (_: Exception) {
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas)
            }
        }

        private fun render(canvas: Canvas) {
            val w = canvas.width.toFloat()
            val h = canvas.height.toFloat()
            val cx = w * 0.5f
            val cy = h * 0.47f
            val base = min(w, h)
            val pulse = 1f + 0.035f * sin(frame * 0.045).toFloat()

            canvas.drawColor(Color.rgb(7, 7, 19))
            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(17, 10, 42)
            canvas.drawCircle(cx, cy, base * 0.43f, paint)

            for (i in 0..5) {
                val radius = base * (0.12f + i * 0.075f) * pulse
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = if (i == 0) 5f else 2f
                paint.color = when (i % 3) {
                    0 -> Color.argb(190, 117, 75, 255)
                    1 -> Color.argb(150, 0, 220, 255)
                    else -> Color.argb(120, 255, 50, 190)
                }
                canvas.drawCircle(cx, cy, radius, paint)
            }

            paint.style = Paint.Style.FILL
            for (i in 0 until 42) {
                val angle = i * 2.399 + frame * 0.008
                val distance = base * (0.12f + ((i * 37) % 100) / 100f * 0.34f)
                val x = cx + cos(angle).toFloat() * distance
                val y = cy + sin(angle).toFloat() * distance
                val radius = 1.5f + (i % 4)
                paint.color = if (i % 2 == 0) Color.argb(210, 0, 220, 255)
                    else Color.argb(210, 190, 100, 255)
                canvas.drawCircle(x, y, radius, paint)
            }

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.5f
            paint.color = Color.argb(55, 255, 255, 255)
            canvas.drawCircle(cx, cy, base * 0.47f, paint)
            frame++
        }
    }
}
