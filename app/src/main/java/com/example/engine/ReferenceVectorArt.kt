package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.engine.SceneVectorArt.drawStar
import com.example.model.BackdropStyle
import com.example.model.CategoryPalette
import com.example.model.SceneAccentFx
import com.example.model.VisualPropId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Extended Procedural Vector Artist inspired by modern Bengali explainer, defense, medical,
 * tutorial, Islamic, and documentary motion graphics.
 * Renders 34 additional props, 6 cinematic backdrops, 8 procedural accent FX, and 10 more world flags.
 */
internal object ReferenceVectorArt {

    fun drawExtendedBackdrop(
        canvas: Canvas,
        w: Float,
        h: Float,
        backdropStyle: BackdropStyle,
        palette: CategoryPalette,
        t: Float
    ): Boolean {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (backdropStyle) {
            BackdropStyle.CINEMATIC_BOKEH -> {
                for (i in 0 until 12) {
                    val bx = ((i * 173 + t * (14f + (i % 4) * 5f)) % (w + 160f)) - 80f
                    val by = ((i * 251 + sin(t + i) * 35f) % h + h) % h
                    val r = min(w, h) * (0.04f + (i % 4) * 0.024f)
                    val col = if (i % 2 == 0) palette.accent else palette.secondaryAccent
                    p.color = Color.argb(24, Color.red(col), Color.green(col), Color.blue(col))
                    canvas.drawCircle(bx, by, r, p)
                }
            }
            BackdropStyle.HEX_DEFENSE_GRID -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.8f
                p.color = Color.argb(28, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
                val r = (min(w, h) * 0.075f).coerceAtLeast(36f)
                val dx = r * 1.5f
                val dy = r * 1.732f
                var col = 0
                var x = -r
                while (x < w + r) {
                    var y = if (col % 2 == 0) 0f else dy * 0.5f
                    while (y < h + r) {
                        val hex = Path()
                        for (k in 0..5) {
                            val a = k * PI / 3.0
                            val px = x + (cos(a) * r * 0.85f).toFloat()
                            val py = y + (sin(a) * r * 0.85f).toFloat()
                            if (k == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                        }
                        hex.close()
                        canvas.drawPath(hex, p)
                        y += dy
                    }
                    x += dx
                    col++
                }
            }
            BackdropStyle.DAWN_GOD_RAYS -> {
                val cx = w * 0.5f
                val cy = h * 0.42f
                val rayLen = maxOf(w, h) * 0.95f
                val rays = 14
                p.color = Color.argb(22, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(t * 4.5f)
                for (i in 0 until rays) {
                    val a1 = (i * 2.0 * PI / rays).toFloat()
                    val a2 = a1 + (PI / (rays * 1.45)).toFloat()
                    val tri = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(cos(a1) * rayLen, sin(a1) * rayLen)
                        lineTo(cos(a2) * rayLen, sin(a2) * rayLen)
                        close()
                    }
                    canvas.drawPath(tri, p)
                }
                canvas.restore()
            }
            BackdropStyle.BLUEPRINT_SCHEMATIC -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.4f
                p.color = Color.argb(26, 56, 189, 248)
                val step = (min(w, h) * 0.055f).coerceAtLeast(28f)
                var x = 0f
                while (x < w) { canvas.drawLine(x, 0f, x, h, p); x += step }
                var y = 0f
                while (y < h) { canvas.drawLine(0f, y, w, y, p); y += step }
                p.strokeWidth = 2.6f
                p.color = Color.argb(38, 56, 189, 248)
                canvas.drawRect(w * 0.04f, h * 0.04f, w * 0.96f, h * 0.96f, p)
            }
            BackdropStyle.SPARK_EMBERS -> {
                for (i in 0 until 24) {
                    val seed = i * 97
                    val progress = ((t * (0.28f + (i % 5) * 0.06f) + i * 0.17f) % 1f)
                    val ex = ((seed % 1000) / 1000f) * w + sin(t * 2.4f + i) * 24f
                    val ey = h * (1.05f - progress * 1.1f)
                    val alpha = (sin(progress * PI) * 165).toInt().coerceIn(0, 180)
                    p.color = Color.argb(alpha, 251, 146, 60)
                    canvas.drawCircle(ex, ey, 2.5f + (i % 3) * 1.5f, p)
                }
            }
            BackdropStyle.PAPER_VINTAGE_MAP -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.8f
                p.color = Color.argb(26, 217, 179, 120)
                val cx = w * 0.5f
                val cy = h * 0.48f
                val maxR = min(w, h) * 0.48f
                for (i in 1..4) canvas.drawCircle(cx, cy, maxR * (i / 4f), p)
                for (deg in 0 until 360 step 30) {
                    val a = deg * PI / 180.0
                    canvas.drawLine(cx, cy, cx + (cos(a) * maxR).toFloat(), cy + (sin(a) * maxR).toFloat(), p)
                }
            }
            else -> return false
        }
        return true
    }

    fun drawAccentFx(
        canvas: Canvas,
        w: Float,
        h: Float,
        fx: SceneAccentFx,
        palette: CategoryPalette,
        t: Float
    ) {
        if (fx == SceneAccentFx.NONE) return
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (fx) {
            SceneAccentFx.FLOATING_DUST -> {
                for (i in 0 until 18) {
                    val x = ((i * 157 + t * (12f + i % 7)) % w + w) % w
                    val y = ((i * 239 - t * (10f + i % 5)) % h + h) % h
                    p.color = Color.argb(55, 255, 255, 255)
                    canvas.drawCircle(x, y, 2f + (i % 3) * 1.1f, p)
                }
            }
            SceneAccentFx.RISING_EMBERS -> {
                for (i in 0 until 16) {
                    val prog = ((t * 0.35f + i * 0.13f) % 1f)
                    val x = ((i * 193) % 1000) / 1000f * w + sin(t * 3f + i) * 18f
                    val y = h * (1f - prog)
                    val a = (sin(prog * PI) * 145).toInt().coerceIn(0, 150)
                    p.color = Color.argb(a, 249, 115, 22)
                    canvas.drawCircle(x, y, 2.6f + (i % 3), p)
                }
            }
            SceneAccentFx.RADAR_PULSES -> {
                val prog = ((t * 0.55f) % 1f + 1f) % 1f
                p.style = Paint.Style.STROKE
                p.strokeWidth = 3f
                p.color = Color.argb(((1f - prog) * 70).toInt().coerceIn(0, 255), Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
                canvas.drawCircle(w * 0.5f, h * 0.45f, (maxOf(w, h) * 0.55f * prog).coerceAtLeast(1f), p)
            }
            SceneAccentFx.LIGHT_LEAK_RAYS -> {
                val gx = w * (0.2f + 0.6f * abs(sin(t * 0.4f)))
                p.shader = RadialGradient(
                    gx, 0f, (maxOf(w, h) * 0.6f).coerceAtLeast(1f),
                    Color.argb(38, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent)),
                    Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, p)
            }
            SceneAccentFx.FILM_VIGNETTE -> {
                p.shader = RadialGradient(
                    w * 0.5f, h * 0.5f, (maxOf(w, h) * 0.72f).coerceAtLeast(1f),
                    Color.TRANSPARENT, Color.argb(105, 0, 0, 0), Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, p)
            }
            SceneAccentFx.TECH_SCAN_BEAM -> {
                val y = ((t * 0.35f) % 1f) * h
                p.shader = LinearGradient(
                    0f, y - 40f, 0f, y + 40f,
                    intArrayOf(Color.TRANSPARENT, Color.argb(46, 56, 189, 248), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, y - 40f, w, y + 40f, p)
            }
            SceneAccentFx.GOLD_SPARKLES -> {
                for (i in 0 until 14) {
                    val sx = ((i * 211 + 37) % 1000) / 1000f * w
                    val sy = ((i * 293 + 83) % 1000) / 1000f * h * 0.85f
                    val glow = (45 + 115 * abs(sin(t * 2.5f + i * 0.9f))).toInt()
                    p.color = Color.argb(glow, 250, 204, 21)
                    drawStar(canvas, sx, sy, 5f + (i % 3) * 2.5f, p)
                }
            }
            SceneAccentFx.NONE -> Unit
        }
    }

    fun drawExtraWorldFlags(canvas: Canvas, code: String, rect: RectF, w: Float, h: Float, paint: Paint): Boolean {
        when (code) {
            "eg" -> {
                paint.color = 0xFFCE1126.toInt(); canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = Color.WHITE; canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = Color.BLACK; canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                paint.color = 0xFFC09300.toInt(); canvas.drawCircle(0f, 0f, h * 0.11f, paint)
            }
            "iq" -> {
                paint.color = 0xFFCE1126.toInt(); canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = Color.WHITE; canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = Color.BLACK; canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                paint.color = 0xFF007A3D.toInt(); canvas.drawRect(-w * 0.22f, -h * 0.05f, w * 0.22f, h * 0.05f, paint)
            }
            "sy" -> {
                paint.color = 0xFF007A3D.toInt(); canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = Color.WHITE; canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = Color.BLACK; canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                paint.color = 0xFFCE1126.toInt()
                drawStar(canvas, -w * 0.16f, 0f, h * 0.09f, paint)
                drawStar(canvas, 0f, 0f, h * 0.09f, paint)
                drawStar(canvas, w * 0.16f, 0f, h * 0.09f, paint)
            }
            "lb" -> {
                paint.color = 0xFFEE161F.toInt(); canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h * 0.25f, paint)
                paint.color = Color.WHITE; canvas.drawRect(-w / 2f, -h * 0.25f, w / 2f, h * 0.25f, paint)
                paint.color = 0xFFEE161F.toInt(); canvas.drawRect(-w / 2f, h * 0.25f, w / 2f, h / 2f, paint)
                paint.color = 0xFF00A651.toInt()
                val tree = Path().apply { moveTo(0f, -h * 0.2f); lineTo(w * 0.12f, h * 0.16f); lineTo(-w * 0.12f, h * 0.16f); close() }
                canvas.drawPath(tree, paint)
            }
            "af" -> {
                paint.color = Color.BLACK; canvas.drawRect(-w / 2f, -h / 2f, -w / 6f, h / 2f, paint)
                paint.color = 0xFFBF0000.toInt(); canvas.drawRect(-w / 6f, -h / 2f, w / 6f, h / 2f, paint)
                paint.color = 0xFF009900.toInt(); canvas.drawRect(w / 6f, -h / 2f, w / 2f, h / 2f, paint)
                paint.color = Color.WHITE; canvas.drawCircle(0f, 0f, h * 0.14f, paint)
            }
            "sg" -> {
                paint.color = 0xFFEF3340.toInt(); canvas.drawRect(-w / 2f, -h / 2f, w / 2f, 0f, paint)
                paint.color = Color.WHITE; canvas.drawRect(-w / 2f, 0f, w / 2f, h / 2f, paint)
                canvas.drawCircle(-w * 0.25f, -h * 0.25f, h * 0.14f, paint)
                paint.color = 0xFFEF3340.toInt(); canvas.drawCircle(-w * 0.20f, -h * 0.25f, h * 0.12f, paint)
            }
            "th" -> {
                paint.color = 0xFFA51931.toInt(); canvas.drawRect(rect, paint)
                paint.color = Color.WHITE; canvas.drawRect(-w / 2f, -h * 0.34f, w / 2f, h * 0.34f, paint)
                paint.color = 0xFF2D2A4A.toInt(); canvas.drawRect(-w / 2f, -h * 0.17f, w / 2f, h * 0.17f, paint)
            }
            "it" -> {
                paint.color = 0xFF009246.toInt(); canvas.drawRect(-w / 2f, -h / 2f, -w / 6f, h / 2f, paint)
                paint.color = Color.WHITE; canvas.drawRect(-w / 6f, -h / 2f, w / 6f, h / 2f, paint)
                paint.color = 0xFFCE2B37.toInt(); canvas.drawRect(w / 6f, -h / 2f, w / 2f, h / 2f, paint)
            }
            "es" -> {
                paint.color = 0xFFAA151B.toInt(); canvas.drawRect(rect, paint)
                paint.color = 0xFFF1BF00.toInt(); canvas.drawRect(-w / 2f, -h * 0.25f, w / 2f, h * 0.25f, paint)
            }
            "za" -> {
                paint.color = 0xFFE03C31.toInt(); canvas.drawRect(-w / 2f, -h / 2f, w / 2f, 0f, paint)
                paint.color = 0xFF001489.toInt(); canvas.drawRect(-w / 2f, 0f, w / 2f, h / 2f, paint)
                paint.color = 0xFF007749.toInt(); canvas.drawRect(-w / 2f, -h * 0.14f, w / 2f, h * 0.14f, paint)
            }
            else -> return false
        }
        return true
    }

    /**
     * Draws all 34 brand-new procedural props centered at (0, 0) in local [-120..120] coordinates.
     */
    fun drawExtendedProp(
        canvas: Canvas,
        prop: VisualPropId,
        t: Float,
        accent: Int,
        secondary: Int,
        fill: Paint,
        stroke: Paint
    ): Boolean {
        when (prop) {
            VisualPropId.FIGHTER_JET -> {
                canvas.save()
                canvas.rotate(-14f + sin(t * 3f) * 5f)
                fill.color = 0xFFCBD5E1.toInt()
                val body = Path().apply {
                    moveTo(116f, 0f); lineTo(24f, -18f); lineTo(-46f, -86f); lineTo(-66f, -76f)
                    lineTo(-34f, -16f); lineTo(-96f, -26f); lineTo(-110f, 0f)
                    lineTo(-96f, 26f); lineTo(-34f, 16f); lineTo(-66f, 76f); lineTo(-46f, 86f)
                    lineTo(24f, 18f); close()
                }
                canvas.drawPath(body, fill)
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawOval(RectF(28f, -10f, 78f, 10f), fill)
                // Afterburner glow
                fill.color = 0xFFF97316.toInt()
                val flameLen = 28f + abs(sin(t * 18f)) * 22f
                val flame = Path().apply {
                    moveTo(-104f, -10f); lineTo(-104f - flameLen, 0f); lineTo(-104f, 10f); close()
                }
                canvas.drawPath(flame, fill)
                canvas.restore()
            }
            VisualPropId.AIR_DEFENSE_TRUCK -> {
                // Hexagonal defense dome arc overhead
                stroke.color = 0xFF38BDF8.toInt(); stroke.strokeWidth = 5f
                canvas.drawArc(RectF(-112f, -110f, 112f, 80f), 195f, 150f, false, stroke)
                // Angled missile tubes
                canvas.save(); canvas.translate(-22f, -14f); canvas.rotate(-32f)
                fill.color = 0xFF475569.toInt()
                canvas.drawRoundRect(RectF(-50f, -34f, 68f, -14f), 6f, 6f, fill)
                canvas.drawRoundRect(RectF(-50f, -10f, 68f, 10f), 6f, 6f, fill)
                fill.color = secondary
                canvas.drawCircle(68f, -24f, 8f, fill)
                canvas.restore()
                // Military truck chassis + wheels
                fill.color = 0xFF365314.toInt()
                canvas.drawRoundRect(RectF(-94f, 12f, 84f, 52f), 10f, 10f, fill)
                canvas.drawRoundRect(RectF(42f, -16f, 96f, 52f), 10f, 10f, fill)
                fill.color = 0xFF0F172A.toInt()
                for (wx in listOf(-62f, -12f, 62f)) canvas.drawCircle(wx, 58f, 18f, fill)
            }
            VisualPropId.HELICOPTER_SPOTLIGHT -> {
                // Downward searchlight cone
                fill.color = Color.argb(58, 250, 204, 21)
                val cone = Path().apply { moveTo(18f, 14f); lineTo(-65f, 108f); lineTo(105f, 108f); close() }
                canvas.drawPath(cone, fill)
                // Helicopter hull & tail
                fill.color = 0xFF334155.toInt()
                canvas.drawOval(RectF(-34f, -32f, 76f, 22f), fill)
                canvas.drawRect(-102f, -16f, -24f, -2f, fill)
                canvas.drawRect(-106f, -34f, -92f, 6f, fill)
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawArc(RectF(12f, -26f, 70f, 14f), -90f, 130f, true, fill)
                // Spinning main rotor
                val bladeW = 60f + abs(sin(t * 28f)) * 45f
                stroke.color = accent; stroke.strokeWidth = 7f
                canvas.drawLine(20f - bladeW, -46f, 20f + bladeW, -46f, stroke)
                canvas.drawLine(20f, -46f, 20f, -30f, stroke)
            }
            VisualPropId.BATTLE_TANK -> {
                // Barrel
                stroke.color = 0xFF65A30D.toInt(); stroke.strokeWidth = 12f
                canvas.drawLine(22f, -28f, 114f, -42f, stroke)
                // Turret + hull
                fill.color = 0xFF4D7C0F.toInt()
                canvas.drawRoundRect(RectF(-44f, -54f, 44f, -4f), 14f, 14f, fill)
                fill.color = 0xFF365314.toInt()
                canvas.drawRoundRect(RectF(-94f, -8f, 94f, 36f), 16f, 16f, fill)
                // Treads
                fill.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(-104f, 26f, 104f, 66f), 22f, 22f, fill)
                fill.color = 0xFF94A3B8.toInt()
                for (i in -3..3) canvas.drawCircle(i * 26f, 46f, 10f, fill)
            }
            VisualPropId.ARTILLERY_CANNON -> {
                canvas.save(); canvas.rotate(-26f)
                fill.color = 0xFF475569.toInt()
                canvas.drawRoundRect(RectF(-64f, -24f, 96f, 12f), 12f, 12f, fill)
                canvas.restore()
                stroke.color = accent; stroke.strokeWidth = 10f
                canvas.drawCircle(-22f, 38f, 38f, stroke)
                fill.color = secondary
                val blast = 12f + abs(sin(t * 10f)) * 16f
                canvas.drawCircle(86f, -56f, blast, fill)
            }
            VisualPropId.BARBED_WIRE_BORDER -> {
                stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = 8f
                canvas.drawLine(-92f, -80f, -92f, 84f, stroke)
                canvas.drawLine(92f, -80f, 92f, 84f, stroke)
                stroke.color = secondary; stroke.strokeWidth = 5f
                for (wy in listOf(-46f, 0f, 46f)) {
                    canvas.drawLine(-108f, wy, 108f, wy, stroke)
                    for (bx in listOf(-54f, 0f, 54f)) {
                        canvas.drawLine(bx - 12f, wy - 12f, bx + 12f, wy + 12f, stroke)
                        canvas.drawLine(bx + 12f, wy - 12f, bx - 12f, wy + 12f, stroke)
                    }
                }
            }
            VisualPropId.BROKEN_CHAIN -> {
                val sep = 14f + sin(t * 3f) * 8f
                stroke.color = 0xFFCBD5E1.toInt(); stroke.strokeWidth = 12f
                canvas.save(); canvas.translate(-sep, 0f); canvas.rotate(-18f)
                canvas.drawRoundRect(RectF(-94f, -26f, -12f, 26f), 24f, 24f, stroke)
                canvas.restore()
                canvas.save(); canvas.translate(sep, 0f); canvas.rotate(18f)
                canvas.drawRoundRect(RectF(12f, -26f, 94f, 26f), 24f, 24f, stroke)
                canvas.restore()
                fill.color = accent
                drawStar(canvas, 0f, -44f, 16f, fill)
                drawStar(canvas, 0f, 44f, 14f, fill)
            }
            VisualPropId.PUPPET_STRINGS -> {
                stroke.color = accent; stroke.strokeWidth = 8f
                val tilt = sin(t * 2.5f) * 14f
                canvas.save(); canvas.translate(0f, -74f); canvas.rotate(tilt)
                canvas.drawLine(-74f, 0f, 74f, 0f, stroke)
                canvas.restore()
                stroke.color = Color.argb(170, 226, 232, 240); stroke.strokeWidth = 3f
                canvas.drawLine(-48f, -74f, -34f, 18f, stroke)
                canvas.drawLine(0f, -74f, 0f, -8f, stroke)
                canvas.drawLine(48f, -74f, 34f, 18f, stroke)
                fill.color = secondary
                canvas.drawCircle(0f, -12f, 20f, fill)
                canvas.drawRoundRect(RectF(-24f, 14f, 24f, 76f), 12f, 12f, fill)
            }
            VisualPropId.VICTORY_MONUMENT -> {
                // Iconic 7-tier triangular National Martyrs' Monument (জাতীয় স্মৃতিসৌধ) silhouette
                for (i in 6 downTo 0) {
                    val halfW = 24f + i * 13f
                    val topY = -98f + i * 16f
                    fill.color = if (i % 2 == 0) 0xFFE2E8F0.toInt() else 0xFF94A3B8.toInt()
                    val tri = Path().apply {
                        moveTo(0f, topY); lineTo(halfW, 74f); lineTo(-halfW, 74f); close()
                    }
                    canvas.drawPath(tri, fill)
                }
                fill.color = 0xFF16A34A.toInt()
                canvas.drawRoundRect(RectF(-112f, 72f, 112f, 88f), 6f, 6f, fill)
            }
            VisualPropId.WARSHIP_NAVY -> {
                fill.color = 0xFF475569.toInt()
                val hull = Path().apply { moveTo(-114f, 12f); lineTo(118f, 12f); lineTo(88f, 52f); lineTo(-92f, 52f); close() }
                canvas.drawPath(hull, fill)
                fill.color = 0xFF64748B.toInt()
                canvas.drawRect(-46f, -38f, 32f, 12f, fill)
                canvas.drawRect(-14f, -78f, 2f, -38f, fill)
                stroke.color = accent; stroke.strokeWidth = 6f
                canvas.drawLine(32f, -6f, 82f, -26f, stroke)
            }
            VisualPropId.HUMAN_BODY_JOINT -> {
                // Clean anatomical skeleton/joint focus with glowing pain/mobility ring
                stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 18f
                canvas.drawLine(-28f, -88f, 6f, -8f, stroke)
                canvas.drawLine(6f, 14f, -22f, 92f, stroke)
                fill.color = 0xFFF8FAFC.toInt()
                canvas.drawCircle(6f, -6f, 22f, fill)
                canvas.drawCircle(6f, 14f, 20f, fill)
                val pulse = 36f + sin(t * 5f) * 9f
                stroke.color = secondary; stroke.strokeWidth = 6f
                canvas.drawCircle(6f, 4f, pulse, stroke)
                stroke.color = Color.argb(120, Color.red(accent), Color.green(accent), Color.blue(accent))
                canvas.drawCircle(6f, 4f, pulse + 18f, stroke)
            }
            VisualPropId.BRAIN_MENTAL -> {
                fill.color = 0xFFF472B6.toInt()
                canvas.drawCircle(-32f, -18f, 44f, fill)
                canvas.drawCircle(32f, -18f, 44f, fill)
                canvas.drawCircle(-22f, 24f, 38f, fill)
                canvas.drawCircle(22f, 24f, 38f, fill)
                stroke.color = Color.WHITE; stroke.strokeWidth = 5f
                canvas.drawLine(0f, -60f, 0f, 58f, stroke)
                canvas.drawArc(RectF(-56f, -38f, -8f, 8f), 140f, 140f, false, stroke)
                canvas.drawArc(RectF(8f, -38f, 56f, 8f), -100f, 140f, false, stroke)
            }
            VisualPropId.LUNGS_BREATHING -> {
                val breath = 1f + sin(t * 2.4f) * 0.07f
                canvas.scale(breath, breath)
                stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 12f
                canvas.drawLine(0f, -88f, 0f, -26f, stroke)
                canvas.drawLine(0f, -34f, -38f, -6f, stroke)
                canvas.drawLine(0f, -34f, 38f, -6f, stroke)
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawOval(RectF(-92f, -44f, -12f, 76f), fill)
                canvas.drawOval(RectF(12f, -44f, 92f, 76f), fill)
            }
            VisualPropId.DNA_GENETICS -> {
                stroke.color = accent; stroke.strokeWidth = 7f
                for (i in -3..3) {
                    val y = i * 26f
                    val dx = sin(t * 3f + i * 0.85f) * 56f
                    canvas.drawLine(-dx, y, dx, y, stroke)
                    fill.color = accent; canvas.drawCircle(-dx, y, 10f, fill)
                    fill.color = secondary; canvas.drawCircle(dx, y, 10f, fill)
                }
            }
            VisualPropId.NUTRITION_HEART -> {
                val beat = 1f + abs(sin(t * 4f)) * 0.08f
                canvas.scale(beat, beat)
                fill.color = 0xFF10B981.toInt()
                val heart = Path().apply {
                    moveTo(0f, 74f)
                    cubicTo(-104f, 8f, -86f, -86f, 0f, -32f)
                    cubicTo(86f, -86f, 104f, 8f, 0f, 74f)
                    close()
                }
                canvas.drawPath(heart, fill)
                fill.color = Color.WHITE
                canvas.drawRect(-10f, -18f, 10f, 34f, fill)
                canvas.drawRect(-26f, -2f, 26f, 18f, fill)
            }
            VisualPropId.ROAD_CRASH_ALERT -> {
                // Symbolic, non-graphic road collision alert: two cars meeting a bright warning star!
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawRoundRect(RectF(-106f, -8f, -18f, 44f), 12f, 12f, fill)
                fill.color = secondary
                canvas.drawRoundRect(RectF(18f, -8f, 106f, 44f), 12f, 12f, fill)
                fill.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-82f, 48f, 14f, fill); canvas.drawCircle(-40f, 48f, 14f, fill)
                canvas.drawCircle(40f, 48f, 14f, fill); canvas.drawCircle(82f, 48f, 14f, fill)
                fill.color = 0xFFFACC15.toInt()
                drawStar(canvas, 0f, -36f, 34f + sin(t * 10f) * 5f, fill)
            }
            VisualPropId.CRIME_CLASH_ALERT -> {
                // Strictly symbolic, non-graphic broadcast alert shield with warning exclamation & pulse rings
                val pulse = 1f + sin(t * 8f) * 0.06f
                stroke.color = Color.argb(130, 239, 68, 68); stroke.strokeWidth = 7f
                canvas.drawCircle(0f, 0f, 94f * pulse, stroke)
                fill.color = 0xFFDC2626.toInt()
                val oct = Path().apply {
                    moveTo(-36f, -82f); lineTo(36f, -82f); lineTo(82f, -36f); lineTo(82f, 36f)
                    lineTo(36f, 82f); lineTo(-36f, 82f); lineTo(-82f, 36f); lineTo(-82f, -36f); close()
                }
                canvas.drawPath(oct, fill)
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-12f, -48f, 12f, 14f), 8f, 8f, fill)
                canvas.drawCircle(0f, 42f, 14f, fill)
            }
            VisualPropId.EVIDENCE_FOLDER -> {
                fill.color = 0xFFF59E0B.toInt()
                canvas.drawRoundRect(RectF(-92f, -68f, -18f, -38f), 10f, 10f, fill)
                canvas.drawRoundRect(RectF(-92f, -48f, 92f, 72f), 14f, 14f, fill)
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-68f, -24f, 68f, 52f), 8f, 8f, fill)
                fill.color = secondary
                canvas.drawRect(-48f, -6f, 48f, 8f, fill)
                canvas.drawRect(-48f, 20f, 24f, 34f, fill)
            }
            VisualPropId.MEMORIAL_CANDLE -> {
                // Warm radial glow
                fill.shader = RadialGradient(0f, -54f, 96f, Color.argb(140, 251, 191, 36), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                canvas.drawCircle(0f, -54f, 96f, fill)
                fill.shader = null
                // Wax body
                fill.color = 0xFFFEF3C7.toInt()
                canvas.drawRoundRect(RectF(-28f, -14f, 28f, 86f), 10f, 10f, fill)
                // Flickering flame
                val sway = sin(t * 7f) * 5f
                fill.color = 0xFFF59E0B.toInt()
                val flame = Path().apply {
                    moveTo(sway, -92f); quadTo(28f, -46f, 0f, -18f); quadTo(-28f, -46f, sway, -92f); close()
                }
                canvas.drawPath(flame, fill)
                fill.color = 0xFFFEF08A.toInt()
                canvas.drawCircle(sway * 0.4f, -38f, 10f, fill)
            }
            VisualPropId.HOURGLASS_TIME -> {
                stroke.color = accent; stroke.strokeWidth = 10f
                canvas.drawLine(-68f, -84f, 68f, -84f, stroke)
                canvas.drawLine(-68f, 84f, 68f, 84f, stroke)
                val glass = Path().apply {
                    moveTo(-54f, -80f); lineTo(54f, -80f); lineTo(10f, 0f); lineTo(54f, 80f)
                    lineTo(-54f, 80f); lineTo(-10f, 0f); close()
                }
                stroke.strokeWidth = 6f
                canvas.drawPath(glass, stroke)
                val sand = ((t * 0.35f) % 1f)
                fill.color = secondary
                canvas.drawRect(-34f * (1f - sand * 0.6f), -68f + sand * 40f, 34f * (1f - sand * 0.6f), -12f, fill)
                canvas.drawRect(-42f * sand.coerceAtLeast(0.25f), 74f - sand * 44f, 42f * sand.coerceAtLeast(0.25f), 74f, fill)
            }
            VisualPropId.BROWSER_WEBSITE -> {
                fill.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-106f, -76f, 106f, 76f), 16f, 16f, fill)
                canvas.drawRoundRect(RectF(-106f, -76f, 106f, 76f), 16f, 16f, stroke)
                fill.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(-106f, -76f, 106f, -36f), 16f, 16f, fill)
                fill.color = 0xFFEF4444.toInt(); canvas.drawCircle(-82f, -56f, 8f, fill)
                fill.color = 0xFFFACC15.toInt(); canvas.drawCircle(-58f, -56f, 8f, fill)
                fill.color = 0xFF22C55E.toInt(); canvas.drawCircle(-34f, -56f, 8f, fill)
                fill.color = accent
                canvas.drawRoundRect(RectF(-78f, -14f, 20f, 46f), 10f, 10f, fill)
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawRoundRect(RectF(32f, -14f, 82f, 12f), 6f, 6f, fill)
                canvas.drawRoundRect(RectF(32f, 22f, 82f, 46f), 6f, 6f, fill)
            }
            VisualPropId.QR_CODE_CARD -> {
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-84f, -84f, 84f, 84f), 18f, 18f, fill)
                fill.color = 0xFF0F172A.toInt()
                // 3 Finder corners
                canvas.drawRect(-64f, -64f, -18f, -18f, fill)
                canvas.drawRect(18f, -64f, 64f, -18f, fill)
                canvas.drawRect(-64f, 18f, -18f, 64f, fill)
                fill.color = Color.WHITE
                canvas.drawRect(-52f, -52f, -30f, -30f, fill)
                canvas.drawRect(30f, -52f, 52f, -30f, fill)
                canvas.drawRect(-52f, 30f, -30f, 52f, fill)
                fill.color = 0xFF0F172A.toInt()
                for (r in 0..2) for (c in 0..2) {
                    if ((r + c) % 2 == 0) canvas.drawRect(14f + c * 18f, 14f + r * 18f, 28f + c * 18f, 28f + r * 18f, fill)
                }
                // Animated scan laser line
                val ly = -72f + (((t * 0.9f) % 1f) * 144f)
                stroke.color = secondary; stroke.strokeWidth = 6f
                canvas.drawLine(-76f, ly, 76f, ly, stroke)
            }
            VisualPropId.GPU_SUPERCHIP -> {
                fill.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-74f, -74f, 74f, 74f), 16f, 16f, fill)
                stroke.color = 0xFF22C55E.toInt(); stroke.strokeWidth = 6f
                canvas.drawRoundRect(RectF(-74f, -74f, 74f, 74f), 16f, 16f, stroke)
                // Chip pins
                for (i in -2..2) {
                    val pOff = i * 24f
                    canvas.drawLine(pOff, -96f, pOff, -74f, stroke)
                    canvas.drawLine(pOff, 74f, pOff, 96f, stroke)
                    canvas.drawLine(-96f, pOff, -74f, pOff, stroke)
                    canvas.drawLine(74f, pOff, 96f, pOff, stroke)
                }
                // Inner glowing GPU core grid
                for (r in -1..1) for (c in -1..1) {
                    val pulse = 135 + (110 * abs(sin(t * 4f + r + c))).toInt()
                    fill.color = Color.argb(pulse, 56, 189, 248)
                    canvas.drawRoundRect(RectF(c * 36f - 12f, r * 36f - 12f, c * 36f + 12f, r * 36f + 12f), 4f, 4f, fill)
                }
            }
            VisualPropId.SERVER_DATA_CENTER -> {
                for (col in listOf(-56f, 56f)) {
                    fill.color = 0xFF1E293B.toInt()
                    canvas.drawRoundRect(RectF(col - 42f, -84f, col + 42f, 84f), 12f, 12f, fill)
                    stroke.color = accent; stroke.strokeWidth = 4f
                    canvas.drawRoundRect(RectF(col - 42f, -84f, col + 42f, 84f), 12f, 12f, stroke)
                    for (slot in -2..2) {
                        val y = slot * 28f
                        fill.color = 0xFF0F172A.toInt()
                        canvas.drawRect(col - 30f, y - 8f, col + 30f, y + 8f, fill)
                        val blink = ((t * 4f + slot + col) % 2f) > 0.8f
                        fill.color = if (blink) 0xFF22C55E.toInt() else 0xFF38BDF8.toInt()
                        canvas.drawCircle(col - 18f, y, 4.5f, fill)
                    }
                }
            }
            VisualPropId.ROCKET_LAUNCH -> {
                val lift = sin(t * 5f) * 6f
                canvas.save(); canvas.translate(0f, lift)
                fill.color = 0xFFF8FAFC.toInt()
                val hull = Path().apply {
                    moveTo(0f, -104f); quadTo(42f, -38f, 34f, 46f); lineTo(-34f, 46f); quadTo(-42f, -38f, 0f, -104f); close()
                }
                canvas.drawPath(hull, fill)
                fill.color = secondary
                val leftFin = Path().apply { moveTo(-34f, 12f); lineTo(-66f, 64f); lineTo(-32f, 46f); close() }
                val rightFin = Path().apply { moveTo(34f, 12f); lineTo(66f, 64f); lineTo(32f, 46f); close() }
                canvas.drawPath(leftFin, fill); canvas.drawPath(rightFin, fill)
                fill.color = 0xFF38BDF8.toInt(); canvas.drawCircle(0f, -24f, 18f, fill)
                fill.color = 0xFFFACC15.toInt()
                val fire = Path().apply { moveTo(-18f, 46f); lineTo(0f, 96f + abs(sin(t * 20f)) * 18f); lineTo(18f, 46f); close() }
                canvas.drawPath(fire, fill)
                canvas.restore()
            }
            VisualPropId.CAMERA_LENS -> {
                fill.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(-94f, -54f, 94f, 68f), 20f, 20f, fill)
                canvas.drawRoundRect(RectF(-38f, -78f, 38f, -48f), 10f, 10f, fill)
                stroke.color = accent; stroke.strokeWidth = 8f
                canvas.drawCircle(0f, 8f, 44f, stroke)
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawCircle(0f, 8f, 24f, fill)
            }
            VisualPropId.PRAYER_SAJDAH -> {
                // Moonlight arched window + prayer mat + devotional silhouette
                fill.color = Color.argb(65, 56, 189, 248)
                val win = Path().apply {
                    addArc(RectF(-36f, -104f, 36f, -36f), 180f, 180f)
                    lineTo(36f, 18f); lineTo(-36f, 18f); close()
                }
                canvas.drawPath(win, fill)
                fill.color = 0xFFF8FAFC.toInt()
                canvas.drawCircle(0f, -66f, 14f, fill)
                // Prayer mat glow
                fill.color = accent
                canvas.drawRoundRect(RectF(-98f, 62f, 98f, 78f), 8f, 8f, fill)
                // Silhouette in peaceful sajdah/dua
                fill.color = 0xFF0F172A.toInt()
                canvas.drawCircle(24f, 46f, 15f, fill)
                val body = Path().apply {
                    moveTo(-54f, 62f); quadTo(-22f, -4f, 24f, 44f); lineTo(16f, 62f); close()
                }
                canvas.drawPath(body, fill)
            }
            VisualPropId.TASBIH_BEADS -> {
                stroke.color = accent; stroke.strokeWidth = 4f
                canvas.drawCircle(0f, 0f, 66f, stroke)
                fill.color = accent
                for (i in 0 until 12) {
                    val a = i * (2.0 * PI / 12.0) + t * 0.4
                    canvas.drawCircle((cos(a) * 66f).toFloat(), (sin(a) * 66f).toFloat(), 12f, fill)
                }
                fill.color = secondary
                canvas.drawRoundRect(RectF(-10f, 72f, 10f, 104f), 6f, 6f, fill)
            }
            VisualPropId.COMMENT_CTA_BOX -> {
                fill.color = accent
                canvas.drawRoundRect(RectF(-96f, -64f, 96f, 44f), 26f, 26f, fill)
                val tail = Path().apply { moveTo(-34f, 42f); lineTo(-62f, 82f); lineTo(8f, 42f); close() }
                canvas.drawPath(tail, fill)
                fill.color = 0xFF0F172A.toInt()
                for (i in -1..1) canvas.drawCircle(i * 34f, -10f, 11f, fill)
            }
            VisualPropId.CRYPTO_BLOCKCHAIN -> {
                stroke.color = accent; stroke.strokeWidth = 7f
                val coords = listOf(-64f to -46f, 64f to -46f, 0f to 62f)
                canvas.drawLine(-64f, -46f, 64f, -46f, stroke)
                canvas.drawLine(-64f, -46f, 0f, 62f, stroke)
                canvas.drawLine(64f, -46f, 0f, 62f, stroke)
                coords.forEach { (x, y) ->
                    fill.color = 0xFFF59E0B.toInt()
                    canvas.drawRoundRect(RectF(x - 28f, y - 28f, x + 28f, y + 28f), 10f, 10f, fill)
                }
            }
            VisualPropId.EXPORT_CONTAINER -> {
                fill.color = 0xFF0284C7.toInt()
                canvas.drawRoundRect(RectF(-104f, -44f, 104f, 58f), 10f, 10f, fill)
                stroke.color = 0xFF7DD3FC.toInt(); stroke.strokeWidth = 6f
                for (i in -3..3) canvas.drawLine(i * 26f, -34f, i * 26f, 48f, stroke)
            }
            VisualPropId.REAL_ESTATE_TOWER -> {
                fill.color = 0xFF334155.toInt()
                canvas.drawRoundRect(RectF(-56f, -92f, 56f, 82f), 10f, 10f, fill)
                fill.color = accent
                for (r in 0..4) for (c in -1..1) {
                    canvas.drawRect(c * 28f - 8f, -74f + r * 28f, c * 28f + 8f, -58f + r * 28f, fill)
                }
            }
            VisualPropId.LIGHTBULB_IDEA -> {
                fill.color = 0xFFFACC15.toInt()
                canvas.drawCircle(0f, -24f, 54f, fill)
                canvas.drawRect(-26f, 22f, 26f, 54f, fill)
                fill.color = 0xFF64748B.toInt()
                canvas.drawRoundRect(RectF(-28f, 54f, 28f, 84f), 8f, 8f, fill)
            }
            VisualPropId.TARGET_GOAL -> {
                fill.color = secondary; canvas.drawCircle(0f, 0f, 84f, fill)
                fill.color = Color.WHITE; canvas.drawCircle(0f, 0f, 56f, fill)
                fill.color = secondary; canvas.drawCircle(0f, 0f, 28f, fill)
                stroke.color = accent; stroke.strokeWidth = 8f
                canvas.drawLine(76f, -76f, 6f, -6f, stroke)
            }
            VisualPropId.ISLAMIC_KAABA_HAJJ -> {
                fill.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-66f, -62f, 66f, 76f), 8f, 8f, fill)
                fill.color = 0xFFEAB308.toInt()
                canvas.drawRect(-66f, -34f, 66f, -18f, fill)
                canvas.drawRoundRect(RectF(14f, 12f, 44f, 56f), 4f, 4f, fill)
                stroke.color = Color.argb(140, 250, 204, 21); stroke.strokeWidth = 4f
                canvas.drawOval(RectF(-102f, 54f, 102f, 98f), stroke)
            }
            VisualPropId.FIRE_EXPLOSION_FACTORY -> {
                fill.color = 0xFF334155.toInt()
                canvas.drawRect(-88f, 10f, 88f, 76f, fill)
                canvas.drawRect(-68f, -44f, -38f, 14f, fill)
                fill.color = 0xFFEF4444.toInt()
                val pulse = 1f + sin(t * 7f) * 0.1f
                canvas.drawCircle(12f, -18f, 54f * pulse, fill)
                fill.color = 0xFFF59E0B.toInt()
                canvas.drawCircle(12f, -14f, 34f * pulse, fill)
                fill.color = 0xFFFEF08A.toInt()
                canvas.drawCircle(12f, -10f, 16f, fill)
            }
            VisualPropId.TRAFFIC_JAM_CITY -> {
                fill.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(-94f, -76f, -42f, 70f), 14f, 14f, fill)
                fill.color = 0xFFEF4444.toInt(); canvas.drawCircle(-68f, -44f, 15f, fill)
                fill.color = 0xFFF59E0B.toInt(); canvas.drawCircle(-68f, -4f, 15f, fill)
                fill.color = 0xFF10B981.toInt(); canvas.drawCircle(-68f, 36f, 15f, fill)
                // Queued cars
                fill.color = accent
                canvas.drawRoundRect(RectF(-20f, 8f, 88f, 52f), 14f, 14f, fill)
                fill.color = secondary
                canvas.drawRoundRect(RectF(2f, -44f, 94f, -6f), 12f, 12f, fill)
            }
            VisualPropId.RIVER_EROSION_BOAT -> {
                fill.color = 0xFF92400E.toInt()
                val cliff = Path().apply {
                    moveTo(-104f, -40f); lineTo(-12f, -40f); lineTo(-28f, 20f); lineTo(-104f, 20f); close()
                }
                canvas.drawPath(cliff, fill)
                fill.color = 0xFF0284C7.toInt()
                val waveY = 26f + sin(t * 3.5f) * 6f
                canvas.drawRoundRect(RectF(-106f, waveY, 106f, 86f), 16f, 16f, fill)
                fill.color = accent
                val boat = Path().apply { moveTo(14f, waveY - 2f); lineTo(92f, waveY - 2f); lineTo(76f, waveY + 20f); lineTo(28f, waveY + 20f); close() }
                canvas.drawPath(boat, fill)
            }
            VisualPropId.PASSPORT_MIGRATION -> {
                fill.color = 0xFF065F46.toInt()
                canvas.drawRoundRect(RectF(-66f, -84f, 66f, 84f), 14f, 14f, fill)
                stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 4.5f
                canvas.drawCircle(0f, -10f, 34f, stroke)
                canvas.drawLine(-34f, -10f, 34f, -10f, stroke)
                canvas.drawLine(0f, -44f, 0f, 24f, stroke)
                fill.color = 0xFFFACC15.toInt()
                canvas.drawRoundRect(RectF(-40f, 44f, 40f, 56f), 5f, 5f, fill)
            }
            VisualPropId.AGRICULTURE_TRACTOR -> {
                fill.color = 0xFF16A34A.toInt()
                canvas.drawRoundRect(RectF(-76f, -26f, 58f, 34f), 14f, 14f, fill)
                canvas.drawRoundRect(RectF(-62f, -72f, 4f, -18f), 10f, 10f, fill)
                fill.color = 0xFF1E293B.toInt()
                canvas.drawCircle(-44f, 46f, 36f, fill)
                canvas.drawCircle(52f, 56f, 24f, fill)
                fill.color = 0xFFFACC15.toInt()
                canvas.drawCircle(-44f, 46f, 16f, fill)
                canvas.drawCircle(52f, 56f, 10f, fill)
            }
            VisualPropId.EDUCATION_EXAM_RESULT -> {
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-68f, -84f, 68f, 84f), 14f, 14f, fill)
                fill.color = 0xFF10B981.toInt()
                canvas.drawCircle(36f, -38f, 26f, fill)
                fill.color = 0xFF334155.toInt()
                for (i in 0..3) {
                    canvas.drawRoundRect(RectF(-48f, -48f + i * 32f, if (i == 0) 2f else 48f, -36f + i * 32f), 5f, 5f, fill)
                }
            }
            VisualPropId.CRIME_SCAM_PHONE -> {
                fill.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(-52f, -86f, 52f, 86f), 18f, 18f, fill)
                fill.color = 0xFFEF4444.toInt()
                val tri = Path().apply { moveTo(0f, -44f); lineTo(38f, 24f); lineTo(-38f, 24f); close() }
                canvas.drawPath(tri, fill)
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-5f, -22f, 5f, 2f), 3f, 3f, fill)
                canvas.drawCircle(0f, 14f, 5.5f, fill)
            }
            VisualPropId.SPORTS_STADIUM_SCORE -> {
                fill.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-98f, -66f, 98f, 66f), 16f, 16f, fill)
                stroke.color = accent; stroke.strokeWidth = 5f
                canvas.drawRoundRect(RectF(-98f, -66f, 98f, 66f), 16f, 16f, stroke)
                fill.color = 0xFF10B981.toInt()
                canvas.drawRoundRect(RectF(-76f, -38f, -14f, 36f), 10f, 10f, fill)
                fill.color = secondary
                canvas.drawRoundRect(RectF(14f, -38f, 76f, 36f), 10f, 10f, fill)
            }
            VisualPropId.CLIMATE_SOLAR_WIND -> {
                stroke.color = Color.WHITE; stroke.strokeWidth = 7f
                canvas.drawLine(-42f, -16f, -42f, 76f, stroke)
                canvas.save()
                canvas.translate(-42f, -16f)
                canvas.rotate(t * 95f)
                for (i in 0..2) {
                    canvas.drawLine(0f, 0f, 0f, -52f, stroke)
                    canvas.rotate(120f)
                }
                canvas.restore()
                // Solar panel right
                fill.color = 0xFF0284C7.toInt()
                canvas.drawRoundRect(RectF(4f, 6f, 92f, 66f), 8f, 8f, fill)
                stroke.color = 0xFF7DD3FC.toInt(); stroke.strokeWidth = 3f
                canvas.drawLine(48f, 6f, 48f, 66f, stroke)
                canvas.drawLine(4f, 36f, 92f, 36f, stroke)
            }
            VisualPropId.STOCK_CANDLE_CHART -> {
                val heights = listOf(-12f to 44f, -42f to 20f, -26f to 52f, -66f to 10f, -78f to -14f)
                heights.forEachIndexed { idx, (top, bot) ->
                    val cx = -76f + idx * 38f
                    val up = idx != 2
                    val col = if (up) 0xFF10B981.toInt() else 0xFFEF4444.toInt()
                    stroke.color = col; stroke.strokeWidth = 4f
                    canvas.drawLine(cx, top - 18f, cx, bot + 18f, stroke)
                    fill.color = col
                    canvas.drawRoundRect(RectF(cx - 11f, top, cx + 11f, bot), 4f, 4f, fill)
                }
            }
            VisualPropId.NEWS_ANCHOR_STUDIO -> {
                fill.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(-98f, 16f, 98f, 76f), 14f, 14f, fill)
                fill.color = secondary
                canvas.drawRect(-98f, 16f, 98f, 30f, fill)
                fill.color = accent
                canvas.drawCircle(0f, -44f, 24f, fill)
                canvas.drawRoundRect(RectF(-34f, -14f, 34f, 18f), 12f, 12f, fill)
            }
            else -> return false
        }
        return true
    }
}
