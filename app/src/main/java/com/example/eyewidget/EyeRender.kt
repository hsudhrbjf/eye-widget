package com.example.eyewidget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.sin

object EyeRender {

    fun render(size: Int, lookX: Float, lookY: Float, blink: Float): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.TRANSPARENT)

        val cx = size / 2f
        val cy = size / 2f
        val r = size * 0.44f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val blinkScale = (1f - blink * 0.95f).coerceIn(0.05f, 1f)

        canvas.save()
        canvas.scale(1f, blinkScale, cx, cy)

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, r, paint)

        paint.style = Paint.Style.STROKE
        paint.color = Color.BLACK
        paint.strokeWidth = size * 0.035f
        canvas.drawCircle(cx, cy, r, paint)

        val clip = Path().apply { addCircle(cx, cy, r - size * 0.02f, Path.Direction.CW) }
        canvas.clipPath(clip)

        val maxOffset = r * 0.42f
        val px = cx + lookX.coerceIn(-1f, 1f) * maxOffset
        val py = cy + lookY.coerceIn(-1f, 1f) * maxOffset

        paint.style = Paint.Style.FILL
        paint.color = Color.BLACK
        canvas.drawCircle(px, py, r * 0.42f, paint)

        paint.color = Color.WHITE
        canvas.drawCircle(px - r * 0.13f, py - r * 0.13f, r * 0.13f, paint)

        canvas.restore()

        if (blink > 0.85f) {
            paint.style = Paint.Style.STROKE
            paint.color = Color.BLACK
            paint.strokeWidth = size * 0.05f
            val half = r * 0.75f
            canvas.drawLine(cx - half, cy, cx + half, cy, paint)
        }

        return bmp
    }

    fun directionFromScreenCenter(tapX: Int, tapY: Int): Pair<Float, Float> {
        if (tapX < 0) return 0f to 0f
        val cx = EyeState.screenW / 2f
        val cy = EyeState.screenH / 2f
        val dx = tapX - cx
        val dy = tapY - cy
        val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        return (dx / len).coerceIn(-1f, 1f) to (dy / len).coerceIn(-1f, 1f)
    }
}
