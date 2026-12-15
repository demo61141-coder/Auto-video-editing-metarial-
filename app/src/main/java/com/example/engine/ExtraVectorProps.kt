package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.engine.SceneVectorArt.drawStar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Extended procedural 2D vector props for domain-accurate storytelling across
 * crime/police, health/hospital, court/law, protests, education, weather/disaster,
 * tech/AI, market/prices, mystery/investigation, war/tactical radar, and diplomatic letters.
 * Pure Android Canvas drawing — ultra-low RAM, zero external image assets.
 */
object ExtraVectorProps {

    /**
     * Extended country & international flags beyond bd/pk/cn/in/ps:
     * us, ru, ua, ir, il, sa, gb, un, eu.
     */
    fun drawExtendedFlag(canvas: Canvas, code: String, rect: RectF, w: Float, h: Float, paint: Paint) {
        when (code) {
            "us" -> {
                paint.color = Color.WHITE
                canvas.drawRect(rect, paint)
                paint.color = 0xFFB22234.toInt()
                val stripeH = h / 11f
                for (i in 0 until 11 step 2) {
                    canvas.drawRect(-w / 2f, -h / 2f + i * stripeH, w / 2f, -h / 2f + (i + 1) * stripeH, paint)
                }
                paint.color = 0xFF3C3B6E.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, -w * 0.05f, h * 0.05f, paint)
                paint.color = Color.WHITE
                drawStar(canvas, -w * 0.28f, -h * 0.22f, h * 0.11f, paint)
            }
            "ru" -> {
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = 0xFF0039A6.toInt()
                canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = 0xFFD52B1E.toInt()
                canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
            }
            "ua" -> {
                paint.color = 0xFF0057B7.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, 0f, paint)
                paint.color = 0xFFFFDD00.toInt()
                canvas.drawRect(-w / 2f, 0f, w / 2f, h / 2f, paint)
            }
            "ir" -> {
                paint.color = 0xFF239F40.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = 0xFFDA0000.toInt()
                canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                canvas.drawCircle(0f, 0f, h * 0.11f, paint)
            }
            "il" -> {
                paint.color = Color.WHITE
                canvas.drawRect(rect, paint)
                paint.color = 0xFF0038B8.toInt()
                canvas.drawRect(-w / 2f, -h * 0.36f, w / 2f, -h * 0.22f, paint)
                canvas.drawRect(-w / 2f, h * 0.22f, w / 2f, h * 0.36f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = h * 0.04f
                canvas.drawCircle(0f, 0f, h * 0.14f, paint)
                paint.style = Paint.Style.FILL
            }
            "sa" -> {
                paint.color = 0xFF006C35.toInt()
                canvas.drawRect(rect, paint)
                paint.color = Color.WHITE
                canvas.drawRoundRect(RectF(-w * 0.32f, -h * 0.14f, w * 0.32f, -h * 0.02f), 4f, 4f, paint)
                canvas.drawRoundRect(RectF(-w * 0.26f, h * 0.12f, w * 0.26f, h * 0.19f), 4f, 4f, paint)
            }
            "gb" -> {
                paint.color = 0xFF012169.toInt()
                canvas.drawRect(rect, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h * 0.15f, w / 2f, h * 0.15f, paint)
                canvas.drawRect(-w * 0.12f, -h / 2f, w * 0.12f, h / 2f, paint)
                paint.color = 0xFFC8102E.toInt()
                canvas.drawRect(-w / 2f, -h * 0.08f, w / 2f, h * 0.08f, paint)
                canvas.drawRect(-w * 0.07f, -h / 2f, w * 0.07f, h / 2f, paint)
            }
            "un" -> {
                paint.color = 0xFF4B92DB.toInt()
                canvas.drawRect(rect, paint)
                paint.color = Color.WHITE
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = h * 0.045f
                canvas.drawCircle(0f, 0f, h * 0.28f, paint)
                canvas.drawCircle(0f, 0f, h * 0.14f, paint)
                paint.style = Paint.Style.FILL
            }
            "eu" -> {
                paint.color = 0xFF003399.toInt()
                canvas.drawRect(rect, paint)
                paint.color = 0xFFFFCC00.toInt()
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    drawStar(canvas, (cos(a) * h * 0.26f).toFloat(), (sin(a) * h * 0.26f).toFloat(), h * 0.075f, paint)
                }
            }
            else -> {
                if (!UniversalPropArtist.drawMoreWorldFlags(canvas, code, rect, w, h, paint)) {
                    paint.color = 0xFF1E3A8A.toInt()
                    canvas.drawRect(rect, paint)
                    paint.color = 0xFFF5B942.toInt()
                    drawStar(canvas, 0f, 0f, h * 0.25f, paint)
                }
            }
        }
    }

    fun drawPoliceBeaconAndBadge(canvas: Canvas, cx: Float, cy: Float, scale: Float, t: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val redPulse = (0.5f + 0.5f * sin(t * 10f))
        val bluePulse = 1f - redPulse

        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // Alternating red & blue siren glows
        paint.color = Color.argb((120 * redPulse).toInt(), 239, 68, 68)
        canvas.drawCircle(-95f, -45f, 88f, paint)
        paint.color = Color.argb((120 * bluePulse).toInt(), 59, 130, 246)
        canvas.drawCircle(95f, -45f, 88f, paint)

        // Siren light bar
        paint.color = 0xFF1E293B.toInt()
        canvas.drawRoundRect(RectF(-125f, -72f, 125f, -20f), 14f, 14f, paint)
        paint.color = Color.argb((150 + 105 * redPulse).toInt(), 239, 68, 68)
        canvas.drawRoundRect(RectF(-112f, -64f, -12f, -28f), 10f, 10f, paint)
        paint.color = Color.argb((150 + 105 * bluePulse).toInt(), 59, 130, 246)
        canvas.drawRoundRect(RectF(12f, -64f, 112f, -28f), 10f, 10f, paint)

        // Shield badge below siren
        val badge = Path().apply {
            moveTo(0f, -8f)
            lineTo(66f, 16f)
            lineTo(58f, 82f)
            quadTo(40f, 124f, 0f, 144f)
            quadTo(-40f, 124f, -58f, 82f)
            lineTo(-66f, 16f)
            close()
        }
        paint.color = 0xFF0F172A.toInt()
        canvas.drawPath(badge, paint)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF5B942.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 7f
        }
        canvas.drawPath(badge, stroke)
        paint.color = 0xFFF5B942.toInt()
        drawStar(canvas, 0f, 66f, 28f, paint)

        canvas.restore()
    }

    fun drawHospitalAndAmbulance(canvas: Canvas, cx: Float, cy: Float, scale: Float, t: Float, accentColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // Hospital main block
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawRoundRect(RectF(-135f, -120f, 135f, 80f), 18f, 18f, paint)

        // Medical Red Cross sign on top
        paint.color = 0xFFEF4444.toInt()
        canvas.drawCircle(0f, -120f, 44f, paint)
        paint.color = Color.WHITE
        canvas.drawRoundRect(RectF(-10f, -146f, 10f, -94f), 4f, 4f, paint)
        canvas.drawRoundRect(RectF(-26f, -130f, 26f, -110f), 4f, 4f, paint)

        // Windows
        paint.color = 0xFF334155.toInt()
        for (r in 0..1) {
            for (c in -2..2) {
                if (c == 0 && r == 1) continue
                canvas.drawRoundRect(RectF(c * 46f - 14f, -58f + r * 54f, c * 46f + 14f, -24f + r * 54f), 5f, 5f, paint)
            }
        }
        // Entrance door
        paint.color = accentColor
        canvas.drawRoundRect(RectF(-22f, 8f, 22f, 80f), 8f, 8f, paint)

        // Animated Ambulance driving across bottom
        val ambX = -150f + ((t * 80f) % 300f)
        val ambY = 104f
        paint.color = Color.WHITE
        canvas.drawRoundRect(RectF(ambX - 52f, ambY - 36f, ambX + 36f, ambY + 12f), 10f, 10f, paint)
        canvas.drawRoundRect(RectF(ambX + 26f, ambY - 22f, ambX + 64f, ambY + 12f), 8f, 8f, paint)
        paint.color = 0xFFEF4444.toInt()
        canvas.drawRect(ambX - 52f, ambY - 12f, ambX + 64f, ambY - 4f, paint)
        canvas.drawCircle(ambX - 6f, ambY - 40f, 8f, paint)
        paint.color = 0xFF1E293B.toInt()
        canvas.drawCircle(ambX - 28f, ambY + 14f, 13f, paint)
        canvas.drawCircle(ambX + 38f, ambY + 14f, 13f, paint)

        canvas.restore()
    }

    fun drawJusticeScalesAndGavel(canvas: Canvas, cx: Float, cy: Float, scale: Float, t: Float, accentColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 8f
            strokeCap = Paint.Cap.ROUND
        }
        val tilt = sin(t * 2.2f) * 8f

        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // Central pillar
        paint.color = accentColor
        canvas.drawRoundRect(RectF(-10f, -120f, 10f, 95f), 5f, 5f, paint)
        canvas.drawRoundRect(RectF(-75f, 88f, 75f, 114f), 10f, 10f, paint)
        canvas.drawCircle(0f, -126f, 16f, paint)

        // Tilting crossbar & pans
        canvas.save()
        canvas.translate(0f, -96f)
        canvas.rotate(tilt)
        canvas.drawLine(-135f, 0f, 135f, 0f, stroke)

        // Left pan
        canvas.drawLine(-120f, 0f, -148f, 88f, stroke)
        canvas.drawLine(-120f, 0f, -92f, 88f, stroke)
        paint.color = 0xFFF8FAFC.toInt()
        canvas.drawArc(RectF(-162f, 68f, -78f, 122f), 0f, 180f, true, paint)

        // Right pan
        canvas.drawLine(120f, 0f, 92f, 88f, stroke)
        canvas.drawLine(120f, 0f, 148f, 88f, stroke)
        canvas.drawArc(RectF(78f, 68f, 162f, 122f), 0f, 180f, true, paint)
        canvas.restore()

        // Animated gavel striking at bottom-right
        val strike = abs(sin(t * 3.8f))
        canvas.save()
        canvas.translate(120f, 95f)
        canvas.rotate(-35f + strike * 32f)
        paint.color = 0xFFB45309.toInt()
        canvas.drawRoundRect(RectF(-70f, -8f, 20f, 8f), 6f, 6f, paint)
        canvas.drawRoundRect(RectF(-92f, -32f, -52f, 32f), 8f, 8f, paint)
        canvas.restore()

        canvas.restore()
    }

    fun drawGraduationCapAndBooks(canvas: Canvas, cx: Float, cy: Float, scale: Float, t: Float, accentColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val bob = sin(t * 2.6f) * 8f

        canvas.save()
        canvas.translate(cx, cy + bob)
        canvas.scale(scale, scale)

        // Stack of books
        paint.color = 0xFF38BDF8.toInt()
        canvas.drawRoundRect(RectF(-125f, 55f, 125f, 96f), 12f, 12f, paint)
        paint.color = 0xFF10B981.toInt()
        canvas.drawRoundRect(RectF(-105f, 14f, 105f, 55f), 12f, 12f, paint)
        paint.color = Color.WHITE
        canvas.drawRect(-100f, 64f, 100f, 70f, paint)
        canvas.drawRect(-84f, 24f, 84f, 30f, paint)

        // Mortarboard graduation cap
        paint.color = 0xFF1E293B.toInt()
        val diamond = Path().apply {
            moveTo(0f, -125f)
            lineTo(145f, -68f)
            lineTo(0f, -12f)
            lineTo(-145f, -68f)
            close()
        }
        canvas.drawPath(diamond, paint)
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawPath(diamond, border)
        canvas.drawRoundRect(RectF(-68f, -45f, 68f, 4f), 16f, 16f, paint)

        // Swinging gold tassel
        val tasselSwing = sin(t * 4f) * 14f
        border.strokeWidth = 7f
        canvas.drawLine(112f, -60f, 122f + tasselSwing, 12f, border)
        paint.color = accentColor
        canvas.drawCircle(122f + tasselSwing, 18f, 12f, paint)

        canvas.restore()
    }

    fun drawProtestCrowd(canvas: Canvas, cx: Float, cy: Float, scale: Float, t: Float, accentColor: Int, secondaryColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // 5 crowd silhouettes waving placards rhythmically
        for (i in -2..2) {
            val px = i * 74f
            val wave = sin(t * 5.2f + i * 1.1f) * 10f
            paint.color = if (i % 2 == 0) 0xFF334155.toInt() else 0xFF475569.toInt()
            // Head & torso
            canvas.drawCircle(px, 20f + wave * 0.3f, 24f, paint)
            canvas.drawRoundRect(RectF(px - 28f, 48f, px + 28f, 128f), 20f, 20f, paint)

            // Raised placard
            if (i != 0) {
                paint.color = accentColor
                canvas.drawRect(px - 3f, -65f + wave, px + 3f, 24f, paint)
                paint.color = if (i < 0) accentColor else secondaryColor
                canvas.drawRoundRect(RectF(px - 34f, -108f + wave, px + 34f, -58f + wave), 8f, 8f, paint)
                paint.color = Color.WHITE
                canvas.drawRect(px - 22f, -90f + wave, px + 22f, -84f + wave, paint)
                canvas.drawRect(px - 16f, -76f + wave, px + 16f, -70f + wave, paint)
            }
        }

        // Center megaphone with expanding sound arcs
        val mega = Path().apply {
            moveTo(-24f, -52f)
            lineTo(36f, -88f)
            lineTo(36f, -16f)
            close()
        }
        paint.color = secondaryColor
        canvas.drawPath(mega, paint)
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 6f
            strokeCap = Paint.Cap.ROUND
        }
        for (r in 1..3) {
            val pulse = ((t * 2f + r * 0.33f) % 1f)
            arcPaint.alpha = ((1f - pulse) * 230).toInt()
            val rad = 32f + pulse * 65f
            canvas.drawArc(RectF(30f - rad * 0.3f, -52f - rad, 30f + rad, -52f + rad), -45f, 90f, false, arcPaint)
        }

        canvas.restore()
    }

    fun drawStormAndFlood(canvas: Canvas, cx: Float, cy: Float, scale: Float, t: Float, accentColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // Storm cloud
        paint.color = 0xFF475569.toInt()
        canvas.drawCircle(-70f, -68f, 52f, paint)
        canvas.drawCircle(0f, -92f, 66f, paint)
        canvas.drawCircle(76f, -64f, 48f, paint)
        canvas.drawRoundRect(RectF(-115f, -62f, 118f, -14f), 24f, 24f, paint)

        // Flashing lightning bolt
        val flash = if (((t * 2.5f) % 1f) > 0.72f) 255 else 110
        paint.color = Color.argb(flash, 250, 204, 21)
        val bolt = Path().apply {
            moveTo(8f, -18f)
            lineTo(-26f, 42f)
            lineTo(6f, 42f)
            lineTo(-14f, 102f)
            lineTo(34f, 26f)
            lineTo(2f, 26f)
            close()
        }
        canvas.drawPath(bolt, paint)

        // Falling rain streaks
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF38BDF8.toInt()
            strokeWidth = 5f
            strokeCap = Paint.Cap.ROUND
        }
        for (i in -3..3) {
            val rx = i * 38f
            val fall = ((t * 170f + abs(i) * 42f) % 120f)
            canvas.drawLine(rx, -4f + fall, rx - 10f, 18f + fall, rainPaint)
        }

        // Rising flood wave at bottom
        val wave = Path().apply {
            moveTo(-170f, 95f)
            var x = -170f
            while (x <= 170f) {
                lineTo(x, 95f + sin(x * 0.04f + t * 5f) * 12f)
                x += 20f
            }
            lineTo(170f, 140f)
            lineTo(-170f, 140f)
            close()
        }
        paint.color = Color.argb(190, 14, 165, 233)
        canvas.drawPath(wave, paint)

        canvas.restore()
    }

    fun drawSmartphoneAndNodes(canvas: Canvas, cx: Float, cy: Float, scale: Float, t: Float, accentColor: Int, secondaryColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // Orbiting network / AI nodes
        val nodeAngles = listOf(-145.0, -35.0, 25.0, 155.0)
        nodeAngles.forEachIndexed { idx, deg ->
            val a = (deg + sin(t * 2f + idx) * 8f) * PI / 180.0
            val nx = (cos(a) * 165f).toFloat()
            val ny = (sin(a) * 110f).toFloat()
            stroke.alpha = 130
            canvas.drawLine(0f, 0f, nx, ny, stroke)
            paint.color = if (idx % 2 == 0) accentColor else secondaryColor
            canvas.drawCircle(nx, ny, 22f, paint)
            paint.color = Color.WHITE
            canvas.drawCircle(nx, ny, 8f, paint)
        }

        // Smartphone frame
        paint.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(RectF(-76f, -128f, 76f, 128f), 24f, 24f, paint)
        stroke.alpha = 255
        stroke.strokeWidth = 6f
        canvas.drawRoundRect(RectF(-76f, -128f, 76f, 128f), 24f, 24f, stroke)

        // Animated UI bars inside phone
        paint.color = accentColor
        canvas.drawRoundRect(RectF(-52f, -84f, 52f, -26f), 12f, 12f, paint)
        paint.color = 0xFF334155.toInt()
        for (i in 0..2) {
            val grow = 0.65f + 0.35f * sin(t * 3.5f + i)
            canvas.drawRoundRect(RectF(-52f, -4f + i * 32f, -52f + 104f * grow, 16f + i * 32f), 8f, 8f, paint)
        }
        // Pulsing play dot
        paint.color = secondaryColor
        canvas.drawCircle(0f, -55f, 14f + sin(t * 6f) * 3f, paint)

        canvas.restore()
    }

    fun drawMysteryMagnifier(canvas: Canvas, cx: Float, cy: Float, scale: Float, t: Float, accentColor: Int, secondaryColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // Sweeping dramatic flashlight cone
        val sweep = sin(t * 2.1f) * 24f
        canvas.save()
        canvas.rotate(sweep)
        val cone = Path().apply {
            moveTo(0f, -140f)
            lineTo(-145f, 125f)
            lineTo(145f, 125f)
            close()
        }
        paint.color = Color.argb(46, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
        canvas.drawPath(cone, paint)
        canvas.restore()

        // Magnifying glass moving smoothly over clue area
        val mx = sin(t * 2.5f) * 36f
        val my = cos(t * 2.0f) * 18f
        canvas.save()
        canvas.translate(mx, my)

        // Handle
        val handle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            strokeWidth = 22f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(56f, 56f, 118f, 118f, handle)

        // Lens glass
        paint.color = Color.argb(60, 255, 255, 255)
        canvas.drawCircle(0f, 0f, 78f, paint)
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryColor
            style = Paint.Style.STROKE
            strokeWidth = 14f
        }
        canvas.drawCircle(0f, 0f, 78f, rim)

        // Pulsing "?" emblem inside lens
        val qPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 92f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("?", 0f, 32f, qPaint)

        canvas.restore()
        canvas.restore()
    }

    fun drawDiplomaticEnvelope(canvas: Canvas, cx: Float, cy: Float, w: Float, h: Float, rotDeg: Float, accentColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotDeg)

        val rect = RectF(-w / 2f, -h / 2f, w / 2f, h / 2f)
        paint.color = 0xFFFAF6EB.toInt()
        canvas.drawRoundRect(rect, h * 0.12f, h * 0.12f, paint)

        val flap = Path().apply {
            moveTo(-w / 2f, -h / 2f)
            lineTo(0f, h * 0.08f)
            lineTo(w / 2f, -h / 2f)
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF94A3B8.toInt()
            style = Paint.Style.STROKE
            strokeWidth = h * 0.055f
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(flap, stroke)

        // Wax seal
        paint.color = accentColor
        canvas.drawCircle(0f, h * 0.08f, h * 0.18f, paint)
        paint.color = Color.WHITE
        drawStar(canvas, 0f, h * 0.08f, h * 0.09f, paint)

        canvas.restore()
    }
}
