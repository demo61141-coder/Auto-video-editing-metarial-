package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Reusable 2D/2.5D procedural vector art primitives for AutoCut Studio scenes.
 * Pure Android Canvas drawing — runs identically at 30fps in live preview and MediaCodec MP4 export.
 */
object SceneVectorArt {

    fun clamp(v: Float, lo: Float = 0f, hi: Float = 1f): Float = v.coerceIn(lo, hi)

    fun easeOutCubic(v: Float): Float {
        val t = clamp(v)
        return 1f - (1f - t).pow(3)
    }

    fun easeInOutCubic(v: Float): Float {
        val t = clamp(v)
        return if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
    }

    fun easeOutBack(v: Float): Float {
        val t = clamp(v)
        val c1 = 1.70158f
        val c3 = c1 + 1f
        return 1f + c3 * (t - 1f).pow(3) + c1 * (t - 1f).pow(2)
    }

    fun phase(t: Float, start: Float, dur: Float = 0.5f): Float = (t - start) / dur.coerceAtLeast(0.05f)

    fun drawStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val path = Path()
        for (i in 0 until 10) {
            val angle = -PI / 2.0 + i * PI / 5.0
            val r = if (i % 2 == 1) radius * 0.42f else radius
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    fun drawFlag(
        canvas: Canvas,
        code: String,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        t: Float
    ) {
        val bobY = sin(t * 2.8f + cx * 0.01f) * (h * 0.03f)
        val tilt = sin(t * 2.1f + cx * 0.01f) * 1.8f
        val rect = RectF(-w / 2f, -h / 2f, w / 2f, h / 2f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val clipPath = Path().apply { addRoundRect(rect, h * 0.1f, h * 0.1f, Path.Direction.CW) }

        canvas.save()
        canvas.translate(cx, cy + bobY)
        canvas.rotate(tilt)
        canvas.save()
        canvas.clipPath(clipPath)

        when (code) {
            "bd" -> {
                paint.color = 0xFF006A4E.toInt()
                canvas.drawRect(rect, paint)
                paint.color = 0xFFF42A41.toInt()
                canvas.drawCircle(-w * 0.05f, 0f, h * 0.31f, paint)
            }
            "pk" -> {
                paint.color = 0xFF01411C.toInt()
                canvas.drawRect(rect, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h / 2f, -w / 2f + w * 0.25f, h / 2f, paint)
                canvas.drawCircle(w * 0.07f, 0f, h * 0.28f, paint)
                paint.color = 0xFF01411C.toInt()
                canvas.drawCircle(w * 0.13f, -h * 0.04f, h * 0.23f, paint)
                paint.color = Color.WHITE
                drawStar(canvas, w * 0.17f, -h * 0.11f, h * 0.1f, paint)
            }
            "cn" -> {
                paint.color = 0xFFDE2910.toInt()
                canvas.drawRect(rect, paint)
                paint.color = 0xFFFFDE00.toInt()
                drawStar(canvas, -w * 0.28f, -h * 0.16f, h * 0.21f, paint)
                drawStar(canvas, -w * 0.08f, -h * 0.28f, h * 0.07f, paint)
                drawStar(canvas, -w * 0.03f, -h * 0.14f, h * 0.07f, paint)
                drawStar(canvas, -w * 0.06f, h * 0.01f, h * 0.07f, paint)
            }
            "in" -> {
                paint.color = 0xFFFF9933.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = 0xFF138808.toInt()
                canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                paint.color = 0xFF000080.toInt()
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = h * 0.03f
                canvas.drawCircle(0f, 0f, h * 0.12f, paint)
            }
            "ps" -> {
                paint.color = Color.BLACK
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = 0xFF007A3D.toInt()
                canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                paint.color = 0xFFCE1126.toInt()
                val tri = Path().apply {
                    moveTo(-w / 2f, -h / 2f)
                    lineTo(-w * 0.05f, 0f)
                    lineTo(-w / 2f, h / 2f)
                    close()
                }
                canvas.drawPath(tri, paint)
            }
            else -> {
                ExtraVectorProps.drawExtendedFlag(canvas, code, rect, w, h, paint)
            }
        }
        canvas.restore()

        // Crisp white broadcast border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = (h * 0.045f).coerceAtLeast(3f)
        }
        canvas.drawRoundRect(rect, h * 0.1f, h * 0.1f, borderPaint)
        canvas.restore()
    }

    fun drawBuilding(canvas: Canvas, cx: Float, cy: Float, scale: Float, primaryColor: Int, accentColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // Dome
        paint.color = primaryColor
        canvas.drawArc(RectF(-95f, -225f, 95f, -35f), 180f, 180f, true, paint)
        paint.color = accentColor
        canvas.drawRect(-7f, -260f, 7f, -220f, paint)
        canvas.drawCircle(0f, -265f, 10f, paint)

        // Roof lintels
        paint.color = primaryColor
        canvas.drawRoundRect(RectF(-240f, -135f, 240f, -100f), 8f, 8f, paint)
        canvas.drawRoundRect(RectF(-270f, -100f, 270f, -75f), 6f, 6f, paint)

        // Columns
        paint.color = Color.argb(235, 245, 248, 255)
        for (i in -3..3) {
            val colX = i * 64f
            canvas.drawRoundRect(RectF(colX - 13f, -75f, colX + 13f, 75f), 5f, 5f, paint)
        }

        // Glowing windows behind columns
        paint.color = Color.argb(95, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
        canvas.drawRect(-215f, -65f, 215f, 68f, paint)

        // Base steps
        paint.color = primaryColor
        canvas.drawRoundRect(RectF(-290f, 75f, 290f, 108f), 8f, 8f, paint)
        canvas.drawRoundRect(RectF(-325f, 108f, 325f, 136f), 8f, 8f, paint)
        canvas.restore()
    }

    fun drawShip(canvas: Canvas, cx: Float, cy: Float, scale: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)
        // Hull
        paint.color = 0xFFF4A259.toInt()
        val hull = Path().apply {
            moveTo(-140f, 0f)
            lineTo(155f, 0f)
            lineTo(112f, 58f)
            lineTo(-100f, 58f)
            close()
        }
        canvas.drawPath(hull, paint)
        // Containers
        val colors = intArrayOf(0xFFE76F51.toInt(), 0xFF2A9D8F.toInt(), 0xFFE9C46A.toInt())
        colors.forEachIndexed { idx, col ->
            paint.color = col
            canvas.drawRoundRect(RectF(-115f + idx * 68f, -48f, -53f + idx * 68f, 0f), 6f, 6f, paint)
        }
        // Bridge
        paint.color = Color.WHITE
        canvas.drawRoundRect(RectF(78f, -66f, 132f, 0f), 6f, 6f, paint)
        paint.color = 0xFF1D3557.toInt()
        canvas.drawRect(88f, -52f, 122f, -34f, paint)
        canvas.restore()
    }

    fun drawAirplane(canvas: Canvas, cx: Float, cy: Float, rotDeg: Float, scale: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotDeg)
        canvas.scale(scale, scale)
        canvas.drawOval(RectF(-95f, -17f, 95f, 17f), paint)
        val wings = Path().apply {
            moveTo(-8f, 0f)
            lineTo(-48f, -72f)
            lineTo(-22f, -72f)
            lineTo(32f, 0f)
            lineTo(-22f, 72f)
            lineTo(-48f, 72f)
            close()
        }
        canvas.drawPath(wings, paint)
        val tail = Path().apply {
            moveTo(-85f, 0f)
            lineTo(-108f, -36f)
            lineTo(-88f, -36f)
            lineTo(-62f, 0f)
            close()
        }
        canvas.drawPath(tail, paint)
        canvas.restore()
    }

    fun drawGear(canvas: Canvas, cx: Float, cy: Float, radius: Float, rotDeg: Float, color: Int, holeColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotDeg)
        for (i in 0 until 8) {
            canvas.rotate(45f)
            canvas.drawRoundRect(
                RectF(-radius * 0.16f, -radius * 1.24f, radius * 0.16f, -radius * 0.8f),
                radius * 0.08f,
                radius * 0.08f,
                paint
            )
        }
        canvas.drawCircle(0f, 0f, radius, paint)
        paint.color = holeColor
        canvas.drawCircle(0f, 0f, radius * 0.42f, paint)
        canvas.restore()
    }

    fun drawShield(canvas: Canvas, cx: Float, cy: Float, size: Float, accentColor: Int, fillColor: Int) {
        val path = Path().apply {
            moveTo(0f, -size)
            lineTo(size * 0.82f, -size * 0.62f)
            lineTo(size * 0.74f, size * 0.15f)
            quadTo(size * 0.52f, size * 0.72f, 0f, size)
            quadTo(-size * 0.52f, size * 0.72f, -size * 0.74f, size * 0.15f)
            lineTo(-size * 0.82f, -size * 0.62f)
            close()
        }
        canvas.save()
        canvas.translate(cx, cy)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
        canvas.drawPath(path, fillPaint)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = size * 0.11f
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(path, strokePaint)
        // Inner checkmark
        val check = Path().apply {
            moveTo(-size * 0.3f, 0f)
            lineTo(-size * 0.05f, size * 0.28f)
            lineTo(size * 0.36f, -size * 0.26f)
        }
        strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawPath(check, strokePaint)
        canvas.restore()
    }

    fun drawClock(canvas: Canvas, cx: Float, cy: Float, radius: Float, t: Float, accentColor: Int, faceColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = faceColor
        canvas.drawCircle(cx, cy, radius, paint)
        paint.color = accentColor
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = radius * 0.11f
        canvas.drawCircle(cx, cy, radius, paint)

        // Hour ticks
        paint.strokeWidth = radius * 0.06f
        paint.strokeCap = Paint.Cap.ROUND
        for (i in 0 until 12) {
            val a = i * (PI / 6.0)
            val r1 = radius * 0.74f
            val r2 = radius * 0.86f
            canvas.drawLine(
                cx + (cos(a) * r1).toFloat(),
                cy + (sin(a) * r1).toFloat(),
                cx + (cos(a) * r2).toFloat(),
                cy + (sin(a) * r2).toFloat(),
                paint
            )
        }

        // Minute hand spinning smoothly
        val angle = (t * 95f - 90f) * (PI / 180.0)
        paint.color = Color.WHITE
        paint.strokeWidth = radius * 0.09f
        canvas.drawLine(
            cx,
            cy,
            cx + (cos(angle) * radius * 0.62f).toFloat(),
            cy + (sin(angle) * radius * 0.62f).toFloat(),
            paint
        )
        // Hour hand
        val hAngle = (t * 15f - 45f) * (PI / 180.0)
        paint.color = accentColor
        canvas.drawLine(
            cx,
            cy,
            cx + (cos(hAngle) * radius * 0.42f).toFloat(),
            cy + (sin(hAngle) * radius * 0.42f).toFloat(),
            paint
        )
        paint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, radius * 0.1f, paint)
    }

    /**
     * Explainer-comic speaker character with breathing bob, blinking eyes,
     * and lip-synced mouth movement while narration is active.
     */
    fun drawExplainerCharacter(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        scale: Float,
        t: Float,
        isSpeaking: Boolean,
        shirtColor: Int,
        outlineColor: Int
    ) {
        val bob = sin(t * 3.4f) * 6f
        val blink = ((t * 0.7f) % 1f) > 0.94f
        val mouthOpen = if (isSpeaking) (0.3f + 0.7f * kotlin.math.abs(sin(t * 16f))) else 0.12f

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = outlineColor
            style = Paint.Style.STROKE
            strokeWidth = 6f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        canvas.save()
        canvas.translate(cx, cy + bob)
        canvas.scale(scale, scale)

        // Shoulders / torso
        fill.color = shirtColor
        val torso = RectF(-90f, 36f, 90f, 185f)
        canvas.drawRoundRect(torso, 44f, 44f, fill)
        canvas.drawRoundRect(torso, 44f, 44f, stroke)

        // Collar tie / badge
        fill.color = 0xFFF5B942.toInt()
        val tie = Path().apply {
            moveTo(-14f, 42f)
            lineTo(14f, 42f)
            lineTo(20f, 128f)
            lineTo(0f, 148f)
            lineTo(-20f, 128f)
            close()
        }
        canvas.drawPath(tie, fill)

        // Neck
        fill.color = 0xFFE8B48A.toInt()
        canvas.drawRoundRect(RectF(-20f, 10f, 20f, 52f), 10f, 10f, fill)

        // Head
        canvas.drawCircle(0f, -38f, 64f, fill)
        canvas.drawCircle(0f, -38f, 64f, stroke)

        // Hair cap
        fill.color = 0xFF1F2937.toInt()
        canvas.drawArc(RectF(-66f, -106f, 66f, -20f), 185f, 170f, true, fill)

        // Eyes
        fill.color = 0xFF111827.toInt()
        if (blink) {
            canvas.drawLine(-30f, -42f, -14f, -42f, stroke)
            canvas.drawLine(14f, -42f, 30f, -42f, stroke)
        } else {
            canvas.drawCircle(-22f, -42f, 7f, fill)
            canvas.drawCircle(22f, -42f, 7f, fill)
            fill.color = Color.WHITE
            canvas.drawCircle(-20f, -44f, 2.5f, fill)
            canvas.drawCircle(24f, -44f, 2.5f, fill)
        }

        // Animated speaking mouth
        fill.color = 0xFF7F1D1D.toInt()
        val mh = 6f + 18f * mouthOpen
        canvas.drawOval(RectF(-18f, -16f, 18f, -16f + mh), fill)
        canvas.drawOval(RectF(-18f, -16f, 18f, -16f + mh), stroke)

        // Expressive gesturing hand
        val armAngle = sin(t * 5.2f) * (if (isSpeaking) 14f else 3f)
        canvas.save()
        canvas.translate(82f, 90f)
        canvas.rotate(-28f + armAngle)
        fill.color = shirtColor
        canvas.drawRoundRect(RectF(-14f, -14f, 66f, 18f), 14f, 14f, fill)
        canvas.drawRoundRect(RectF(-14f, -14f, 66f, 18f), 14f, 14f, stroke)
        fill.color = 0xFFE8B48A.toInt()
        canvas.drawCircle(72f, 2f, 18f, fill)
        canvas.drawCircle(72f, 2f, 18f, stroke)
        canvas.restore()

        canvas.restore()
    }

    fun drawBanknote(canvas: Canvas, cx: Float, cy: Float, w: Float, h: Float, rotDeg: Float) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = h * 0.08f
            color = 0xFF065F46.toInt()
        }
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotDeg)
        val rect = RectF(-w / 2f, -h / 2f, w / 2f, h / 2f)
        fill.color = 0xFF10B981.toInt()
        canvas.drawRoundRect(rect, h * 0.16f, h * 0.16f, fill)
        canvas.drawRoundRect(rect, h * 0.16f, h * 0.16f, stroke)
        fill.color = 0xFFD1FAE5.toInt()
        canvas.drawCircle(0f, 0f, h * 0.27f, fill)
        canvas.restore()
    }

    fun drawIslamicArch(canvas: Canvas, cx: Float, cy: Float, w: Float, h: Float, accentColor: Int, t: Float) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = min(w, h) * 0.025f
        }
        val path = Path().apply {
            moveTo(cx - w / 2f, cy + h / 2f)
            lineTo(cx - w / 2f, cy - h * 0.08f)
            cubicTo(
                cx - w / 2f, cy - h * 0.36f,
                cx - w * 0.16f, cy - h * 0.42f,
                cx, cy - h / 2f
            )
            cubicTo(
                cx + w * 0.16f, cy - h * 0.42f,
                cx + w / 2f, cy - h * 0.36f,
                cx + w / 2f, cy - h * 0.08f
            )
            lineTo(cx + w / 2f, cy + h / 2f)
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(40, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
        }
        canvas.drawPath(path, fill)
        canvas.drawPath(path, stroke)

        // Crescent moon at top of arch
        val moonR = w * 0.11f
        val my = cy - h * 0.3f + sin(t * 2f) * 6f
        val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawCircle(cx, my, moonR, moonPaint)
        moonPaint.color = 0xFF06342A.toInt()
        canvas.drawCircle(cx + moonR * 0.36f, my - moonR * 0.16f, moonR * 0.85f, moonPaint)
        moonPaint.color = accentColor
        drawStar(canvas, cx + moonR * 0.6f, my - moonR * 0.45f, moonR * 0.25f, moonPaint)
    }

    fun drawSunburst(canvas: Canvas, cx: Float, cy: Float, radius: Float, t: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            alpha = 36
        }
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(t * 14f)
        val rayCount = 16
        val step = 360f / rayCount
        val rect = RectF(-radius, -radius, radius, radius)
        for (i in 0 until rayCount) {
            canvas.drawArc(rect, i * step, step * 0.45f, true, paint)
        }
        canvas.restore()
    }

    fun drawDashedRoute(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, t: Float, color: Int, width: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = width
            strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(width * 2.4f, width * 1.6f), -t * 70f)
        }
        canvas.drawLine(x1, y1, x2, y2, paint)
    }

    fun drawWrappedCenteredText(
        canvas: Canvas,
        text: String,
        cx: Float,
        centerY: Float,
        maxWidth: Float,
        paint: Paint,
        strokePaint: Paint? = null,
        maxLines: Int = 3
    ) {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return
        val lines = mutableListOf<String>()
        var current = StringBuilder()

        for (w in words) {
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (paint.measureText(candidate) <= maxWidth || current.isEmpty()) {
                current = StringBuilder(candidate)
            } else {
                lines.add(current.toString())
                current = StringBuilder(w)
                if (lines.size >= maxLines - 1) break
            }
        }
        if (current.isNotEmpty() && lines.size < maxLines) {
            lines.add(current.toString())
        }

        val lineHeight = paint.textSize * 1.38f
        val startY = centerY - ((lines.size - 1) * lineHeight) / 2f + paint.textSize * 0.34f
        lines.forEachIndexed { i, line ->
            val y = startY + i * lineHeight
            if (strokePaint != null) {
                canvas.drawText(line, cx, y, strokePaint)
            }
            canvas.drawText(line, cx, y, paint)
        }
    }

    fun createTextPaint(
        typeface: Typeface?,
        sizePx: Float,
        color: Int,
        align: Paint.Align = Paint.Align.CENTER
    ): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.typeface = typeface ?: Typeface.DEFAULT_BOLD
            textSize = sizePx
            this.color = color
            textAlign = align
        }
    }
}
