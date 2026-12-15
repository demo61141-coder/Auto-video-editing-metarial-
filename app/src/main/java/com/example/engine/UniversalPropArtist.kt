package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.engine.SceneVectorArt.drawAirplane
import com.example.engine.SceneVectorArt.drawBanknote
import com.example.engine.SceneVectorArt.drawBuilding
import com.example.engine.SceneVectorArt.drawClock
import com.example.engine.SceneVectorArt.drawExplainerCharacter
import com.example.engine.SceneVectorArt.drawGear
import com.example.engine.SceneVectorArt.drawIslamicArch
import com.example.engine.SceneVectorArt.drawShield
import com.example.engine.SceneVectorArt.drawShip
import com.example.engine.SceneVectorArt.drawStar
import com.example.engine.SceneVectorArt.drawSunburst
import com.example.model.BackdropStyle
import com.example.model.CategoryPalette
import com.example.model.SceneMood
import com.example.model.VisualPropId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * High-speed, zero-bitmap procedural vector artist rendering:
 * - 89 concrete animated VisualPropIds
 * - 12 dynamic atmospheric BackdropStyles
 * - 16 additional world country flags (30 total flags across the engine)
 * - 8 mood accent color enhancers
 */
object UniversalPropArtist {

    fun moodAccentOverride(mood: SceneMood, baseAccent: Int, baseSecondary: Int): Pair<Int, Int> = when (mood) {
        SceneMood.URGENT_ALERT -> 0xFFEF4444.toInt() to 0xFFF59E0B.toInt()
        SceneMood.POSITIVE_GROWTH -> 0xFF10B981.toInt() to 0xFFFACC15.toInt()
        SceneMood.MYSTERY_DARK -> 0xFFA855F7.toInt() to 0xFFEF4444.toInt()
        SceneMood.TECH_MODERN -> 0xFF38BDF8.toInt() to 0xFF2DD4BF.toInt()
        SceneMood.SPIRITUAL_CALM -> 0xFFEAC15B.toInt() to 0xFF34D399.toInt()
        SceneMood.COMIC_VIBRANT -> 0xFFFB8500.toInt() to 0xFFE63946.toInt()
        SceneMood.DIPLOMATIC_FORMAL -> baseAccent to 0xFF38BDF8.toInt()
        SceneMood.MEMORIAL_SOLEMN -> 0xFFF59E0B.toInt() to 0xFF94A3B8.toInt()
        SceneMood.TACTICAL_NIGHT -> 0xFF22D3EE.toInt() to 0xFFEF4444.toInt()
        SceneMood.NEUTRAL_EDITORIAL -> baseAccent to baseSecondary
    }

    fun drawBackdropPattern(
        canvas: Canvas,
        w: Float,
        h: Float,
        backdropStyle: BackdropStyle,
        palette: CategoryPalette,
        t: Float
    ) {
        val alphaBase = if (palette.isLightPaper) 22 else 18
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (palette.isLightPaper) Color.argb(alphaBase, 0, 0, 0) else Color.argb(alphaBase, 255, 255, 255)
            strokeWidth = 1.6f
            style = Paint.Style.STROKE
        }

        if (ReferenceVectorArt.drawExtendedBackdrop(canvas, w, h, backdropStyle, palette, t)) {
            return
        }
        when (backdropStyle) {
            BackdropStyle.COMIC_SUNBURST -> {
                drawSunburst(canvas, w / 2f, h * 0.44f, maxOf(w, h) * 0.9f, t, palette.secondaryAccent)
            }
            BackdropStyle.TOPO_CONTOURS -> {
                val cx = w * 0.5f
                val cy = h * 0.45f
                for (i in 1..6) {
                    val rx = w * 0.14f * i + sin(t + i) * 10f
                    val ry = h * 0.09f * i
                    canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), linePaint)
                }
            }
            BackdropStyle.TECH_MATRIX -> {
                linePaint.color = Color.argb(28, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
                val cols = 9
                val step = w / cols
                for (i in 1 until cols) {
                    val x = i * step
                    val yHead = ((t * 110f + i * 137f) % (h + 180f)) - 90f
                    canvas.drawLine(x, yHead - 120f, x, yHead, linePaint)
                    linePaint.style = Paint.Style.FILL
                    canvas.drawCircle(x, yHead, 3.5f, linePaint)
                    linePaint.style = Paint.Style.STROKE
                }
            }
            BackdropStyle.ISLAMIC_STARS -> {
                val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(20, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                }
                val step = min(w, h) * 0.24f
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        canvas.save()
                        canvas.translate(x, y)
                        canvas.rotate(t * 6f)
                        canvas.drawRect(-step * 0.25f, -step * 0.25f, step * 0.25f, step * 0.25f, starPaint)
                        canvas.rotate(45f)
                        canvas.drawRect(-step * 0.25f, -step * 0.25f, step * 0.25f, step * 0.25f, starPaint)
                        canvas.restore()
                        x += step
                    }
                    y += step
                }
            }
            BackdropStyle.STADIUM_LIGHTS -> {
                val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(22, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
                }
                val sway = sin(t * 1.4f) * w * 0.08f
                val leftBeam = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.42f + sway, h)
                    lineTo(w * 0.14f + sway, h)
                    close()
                }
                val rightBeam = Path().apply {
                    moveTo(w, 0f)
                    lineTo(w * 0.86f - sway, h)
                    lineTo(w * 0.58f - sway, h)
                    close()
                }
                canvas.drawPath(leftBeam, beamPaint)
                canvas.drawPath(rightBeam, beamPaint)
            }
            BackdropStyle.ALERT_SCANLINES -> {
                linePaint.color = Color.argb(24, 239, 68, 68)
                val step = 18f
                val offset = (t * 28f) % step
                var y = offset
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, linePaint)
                    y += step
                }
            }
            BackdropStyle.PAPER_HALFTONE -> {
                val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (palette.isLightPaper) Color.argb(20, 0, 0, 0) else Color.argb(18, 255, 255, 255)
                }
                val step = (min(w, h) * 0.06f).coerceAtLeast(32f)
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        canvas.drawCircle(x, y, 2.2f, dotP)
                        x += step
                    }
                    y += step
                }
            }
            BackdropStyle.OCEAN_WAVES -> {
                linePaint.color = Color.argb(28, 56, 189, 248)
                linePaint.strokeWidth = 3f
                for (row in 0..4) {
                    val wy = h * (0.25f + row * 0.16f)
                    val path = Path()
                    var x = 0f
                    while (x <= w + 24f) {
                        val y = wy + sin(x * 0.015f + t * 2.2f + row) * 14f
                        if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                        x += 28f
                    }
                    canvas.drawPath(path, linePaint)
                }
            }
            BackdropStyle.NIGHT_STARS -> {
                val starP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                for (i in 0 until 26) {
                    val sx = ((i * 197 + 43) % 1000) / 1000f * w
                    val sy = ((i * 313 + 71) % 1000) / 1000f * h * 0.78f
                    val twinkle = (80 + 140 * abs(sin(t * 2f + i))).toInt()
                    starP.alpha = twinkle
                    canvas.drawCircle(sx, sy, if (i % 4 == 0) 3.2f else 1.8f, starP)
                }
            }
            BackdropStyle.TACTICAL_CROSSHAIR -> {
                linePaint.color = Color.argb(30, Color.red(palette.secondaryAccent), Color.green(palette.secondaryAccent), Color.blue(palette.secondaryAccent))
                val cx = w / 2f
                val cy = h * 0.44f
                val r = min(w, h) * 0.36f
                canvas.drawCircle(cx, cy, r * 0.55f, linePaint)
                canvas.drawCircle(cx, cy, r, linePaint)
                canvas.drawLine(cx - r * 1.15f, cy, cx + r * 1.15f, cy, linePaint)
                canvas.drawLine(cx, cy - r * 1.15f, cx, cy + r * 1.15f, linePaint)
            }
            else -> {
                val step = (min(w, h) * 0.085f).coerceAtLeast(48f)
                val offset = (t * 14f) % step
                var x = offset
                while (x < w) {
                    canvas.drawLine(x, 0f, x, h, linePaint)
                    x += step
                }
                var y = offset
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, linePaint)
                    y += step
                }
            }
        }
    }

    /**
     * Extended world flags (16 more countries -> 30 total flags).
     */
    fun drawMoreWorldFlags(canvas: Canvas, code: String, rect: RectF, w: Float, h: Float, paint: Paint): Boolean {
        when (code) {
            "jp" -> {
                paint.color = Color.WHITE
                canvas.drawRect(rect, paint)
                paint.color = 0xFFBC002D.toInt()
                canvas.drawCircle(0f, 0f, h * 0.3f, paint)
            }
            "kr" -> {
                paint.color = Color.WHITE
                canvas.drawRect(rect, paint)
                paint.color = 0xFFCD2E3A.toInt()
                canvas.drawArc(RectF(-h * 0.26f, -h * 0.26f, h * 0.26f, h * 0.26f), 180f, 180f, true, paint)
                paint.color = 0xFF0047A0.toInt()
                canvas.drawArc(RectF(-h * 0.26f, -h * 0.26f, h * 0.26f, h * 0.26f), 0f, 180f, true, paint)
            }
            "tr" -> {
                paint.color = 0xFFE30A17.toInt()
                canvas.drawRect(rect, paint)
                paint.color = Color.WHITE
                canvas.drawCircle(-w * 0.08f, 0f, h * 0.26f, paint)
                paint.color = 0xFFE30A17.toInt()
                canvas.drawCircle(-w * 0.02f, 0f, h * 0.21f, paint)
                paint.color = Color.WHITE
                drawStar(canvas, w * 0.14f, 0f, h * 0.11f, paint)
            }
            "ae" -> {
                paint.color = 0xFF00732F.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = Color.BLACK
                canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                paint.color = 0xFFFF0000.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, -w * 0.22f, h / 2f, paint)
            }
            "qa" -> {
                paint.color = 0xFF8A1538.toInt()
                canvas.drawRect(rect, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h / 2f, -w * 0.18f, h / 2f, paint)
            }
            "my" -> {
                paint.color = Color.WHITE
                canvas.drawRect(rect, paint)
                paint.color = 0xFFCC0001.toInt()
                val sh = h / 10f
                for (i in 0 until 10 step 2) canvas.drawRect(-w / 2f, -h / 2f + i * sh, w / 2f, -h / 2f + (i + 1) * sh, paint)
                paint.color = 0xFF010066.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, 0f, h * 0.06f, paint)
                paint.color = 0xFFFFCC00.toInt()
                canvas.drawCircle(-w * 0.26f, -h * 0.22f, h * 0.13f, paint)
            }
            "id" -> {
                paint.color = 0xFFFF0000.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, 0f, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, 0f, w / 2f, h / 2f, paint)
            }
            "de" -> {
                paint.color = Color.BLACK
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = 0xFFDD0000.toInt()
                canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = 0xFFFFCE00.toInt()
                canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
            }
            "fr" -> {
                paint.color = 0xFF002395.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, -w / 6f, h / 2f, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 6f, -h / 2f, w / 6f, h / 2f, paint)
                paint.color = 0xFFED2939.toInt()
                canvas.drawRect(w / 6f, -h / 2f, w / 2f, h / 2f, paint)
            }
            "ca" -> {
                paint.color = Color.WHITE
                canvas.drawRect(rect, paint)
                paint.color = 0xFFFF0000.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, -w * 0.24f, h / 2f, paint)
                canvas.drawRect(w * 0.24f, -h / 2f, w / 2f, h / 2f, paint)
                drawStar(canvas, 0f, 0f, h * 0.22f, paint)
            }
            "au" -> {
                paint.color = 0xFF00008B.toInt()
                canvas.drawRect(rect, paint)
                paint.color = Color.WHITE
                drawStar(canvas, w * 0.22f, -h * 0.14f, h * 0.1f, paint)
                drawStar(canvas, w * 0.14f, h * 0.18f, h * 0.12f, paint)
                drawStar(canvas, -w * 0.24f, h * 0.15f, h * 0.14f, paint)
            }
            "br" -> {
                paint.color = 0xFF009C3B.toInt()
                canvas.drawRect(rect, paint)
                paint.color = 0xFFFFDF00.toInt()
                val d = Path().apply {
                    moveTo(0f, -h * 0.36f); lineTo(w * 0.36f, 0f); lineTo(0f, h * 0.36f); lineTo(-w * 0.36f, 0f); close()
                }
                canvas.drawPath(d, paint)
                paint.color = 0xFF002776.toInt()
                canvas.drawCircle(0f, 0f, h * 0.2f, paint)
            }
            "ar" -> {
                paint.color = 0xFF74ACDF.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = Color.WHITE
                canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = 0xFF74ACDF.toInt()
                canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                paint.color = 0xFFF6B40E.toInt()
                canvas.drawCircle(0f, 0f, h * 0.11f, paint)
            }
            "np" -> {
                paint.color = 0xFFDC143C.toInt()
                canvas.drawRect(rect, paint)
                paint.color = Color.WHITE
                drawStar(canvas, -w * 0.15f, h * 0.16f, h * 0.14f, paint)
                canvas.drawCircle(-w * 0.15f, -h * 0.18f, h * 0.12f, paint)
            }
            "lk" -> {
                paint.color = 0xFF8D153A.toInt()
                canvas.drawRect(rect, paint)
                paint.color = 0xFFFFBE29.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, -w * 0.2f, h / 2f, paint)
                drawStar(canvas, w * 0.12f, 0f, h * 0.22f, paint)
            }
            "mm" -> {
                paint.color = 0xFFFECB00.toInt()
                canvas.drawRect(-w / 2f, -h / 2f, w / 2f, -h / 6f, paint)
                paint.color = 0xFF34B233.toInt()
                canvas.drawRect(-w / 2f, -h / 6f, w / 2f, h / 6f, paint)
                paint.color = 0xFFEA2839.toInt()
                canvas.drawRect(-w / 2f, h / 6f, w / 2f, h / 2f, paint)
                paint.color = Color.WHITE
                drawStar(canvas, 0f, 0f, h * 0.24f, paint)
            }
            else -> return ReferenceVectorArt.drawExtraWorldFlags(canvas, code, rect, w, h, paint)
        }
        return true
    }

    /**
     * Draws ANY of the 89 VisualPropIds cleanly centered at (cx, cy) within roughly [-120..120] * scale.
     */
    fun drawProp(
        canvas: Canvas,
        prop: VisualPropId,
        cx: Float,
        cy: Float,
        scale: Float,
        t: Float,
        accent: Int,
        secondary: Int
    ) {
        if (prop == VisualPropId.NONE) return
        val bob = sin(t * 2.8f) * 6f * scale

        canvas.save()
        canvas.translate(cx, cy + bob)
        canvas.scale(scale, scale)

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.STROKE
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        when (prop) {
            // --- Existing rich hero props ---
            VisualPropId.CARGO_SHIP, VisualPropId.PORT_CRANE -> drawShip(canvas, 0f, 10f, 0.85f)
            VisualPropId.AIRPLANE -> drawAirplane(canvas, 0f, 0f, -12f + sin(t * 2f) * 6f, 0.95f)
            VisualPropId.PARLIAMENT_PALACE, VisualPropId.COURT_PILLARS -> drawBuilding(canvas, 0f, 20f, 0.45f, 0xFFE9D8A6.toInt(), accent)
            VisualPropId.BANK_VAULT -> drawBuilding(canvas, 0f, 20f, 0.45f, accent, secondary)
            VisualPropId.POLICE_SIREN -> ExtraVectorProps.drawPoliceBeaconAndBadge(canvas, 0f, -10f, 0.85f, t)
            VisualPropId.HOSPITAL_BUILDING, VisualPropId.AMBULANCE -> ExtraVectorProps.drawHospitalAndAmbulance(canvas, 0f, 0f, 0.82f, t, accent)
            VisualPropId.JUSTICE_SCALES, VisualPropId.JUDGE_GAVEL -> ExtraVectorProps.drawJusticeScalesAndGavel(canvas, 0f, 0f, 0.82f, t, accent)
            VisualPropId.GRADUATION_CAP, VisualPropId.SCHOOL_UNIVERSITY -> ExtraVectorProps.drawGraduationCapAndBooks(canvas, 0f, 0f, 0.84f, t, accent)
            VisualPropId.PROTEST_MEGAPHONE, VisualPropId.CROWD_PUBLIC -> ExtraVectorProps.drawProtestCrowd(canvas, 0f, -10f, 0.78f, t, accent, secondary)
            VisualPropId.STORM_LIGHTNING, VisualPropId.FLOOD_WAVES -> ExtraVectorProps.drawStormAndFlood(canvas, 0f, 0f, 0.85f, t, accent)
            VisualPropId.SMARTPHONE_APP -> ExtraVectorProps.drawSmartphoneAndNodes(canvas, 0f, 0f, 0.8f, t, accent, secondary)
            VisualPropId.MAGNIFIER_CLUE -> ExtraVectorProps.drawMysteryMagnifier(canvas, 0f, 0f, 0.85f, t, accent, secondary)
            VisualPropId.SEALED_ENVELOPE -> ExtraVectorProps.drawDiplomaticEnvelope(canvas, 0f, 0f, 200f, 125f, sin(t * 2f) * 6f, secondary)
            VisualPropId.BANKNOTE_FLOW -> {
                drawBanknote(canvas, -35f, -20f, 130f, 74f, -10f)
                drawBanknote(canvas, 25f, 18f, 130f, 74f, 8f)
            }
            VisualPropId.INDUSTRIAL_GEARS, VisualPropId.FACTORY_INDUSTRY -> {
                drawGear(canvas, -38f, -18f, 54f, t * 50f, accent, 0xFF0F172A.toInt())
                drawGear(canvas, 48f, 38f, 38f, -t * 75f, secondary, 0xFF0F172A.toInt())
            }
            VisualPropId.VERIFIED_SHIELD, VisualPropId.DEFENSE_SHIELD -> drawShield(canvas, 0f, 0f, 92f, accent, 0xFF1E293B.toInt())
            VisualPropId.CLOCK_TIME -> drawClock(canvas, 0f, 0f, 88f, t, accent, 0xFF0F172A.toInt())
            VisualPropId.ISLAMIC_STAR_ARCH -> drawIslamicArch(canvas, 0f, 10f, 190f, 210f, accent, t)
            VisualPropId.SPEAKER_CHARACTER -> drawExplainerCharacter(canvas, 0f, 15f, 0.72f, t, true, secondary, Color.WHITE)

            // --- Brand-new Concrete Vector Props ---
            VisualPropId.FIRE_FLAMES -> {
                val flicker = 1f + sin(t * 14f) * 0.08f
                canvas.scale(flicker, 1f + cos(t * 12f) * 0.08f)
                fill.color = 0xFFEF4444.toInt()
                val outer = Path().apply {
                    moveTo(0f, -110f); quadTo(82f, -18f, 62f, 72f); quadTo(0f, 112f, -62f, 72f); quadTo(-82f, -18f, 0f, -110f); close()
                }
                canvas.drawPath(outer, fill)
                fill.color = 0xFFF97316.toInt()
                val mid = Path().apply {
                    moveTo(0f, -68f); quadTo(52f, 2f, 40f, 66f); quadTo(0f, 92f, -40f, 66f); quadTo(-52f, 2f, 0f, -68f); close()
                }
                canvas.drawPath(mid, fill)
                fill.color = 0xFFFACC15.toInt()
                canvas.drawCircle(0f, 46f, 24f, fill)
            }
            VisualPropId.FIRE_TRUCK -> {
                val xOff = sin(t * 3f) * 14f
                fill.color = 0xFFDC2626.toInt()
                canvas.drawRoundRect(RectF(-105f + xOff, -34f, 65f + xOff, 46f), 14f, 14f, fill)
                canvas.drawRoundRect(RectF(48f + xOff, -12f, 112f + xOff, 46f), 12f, 12f, fill)
                fill.color = 0xFFCBD5E1.toInt()
                canvas.drawRoundRect(RectF(-92f + xOff, -56f, 52f + xOff, -40f), 6f, 6f, fill)
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawRoundRect(RectF(62f + xOff, -4f, 98f + xOff, 18f), 6f, 6f, fill)
                fill.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-62f + xOff, 50f, 20f, fill)
                canvas.drawCircle(72f + xOff, 50f, 20f, fill)
            }
            VisualPropId.PASSENGER_BUS, VisualPropId.POLICE_CAR -> {
                val isPol = prop == VisualPropId.POLICE_CAR
                fill.color = if (isPol) 0xFF1E3A8A.toInt() else accent
                canvas.drawRoundRect(RectF(-108f, -44f, 108f, 42f), 18f, 18f, fill)
                fill.color = 0xFFE2E8F0.toInt()
                for (i in -2..2) canvas.drawRoundRect(RectF(i * 38f - 14f, -26f, i * 38f + 14f, 6f), 5f, 5f, fill)
                if (isPol) {
                    fill.color = 0xFFEF4444.toInt()
                    canvas.drawRoundRect(RectF(-26f, -62f, 0f, -44f), 6f, 6f, fill)
                    fill.color = 0xFF38BDF8.toInt()
                    canvas.drawRoundRect(RectF(0f, -62f, 26f, -44f), 6f, 6f, fill)
                }
                fill.color = 0xFF0F172A.toInt()
                canvas.drawCircle(-62f, 48f, 20f, fill)
                canvas.drawCircle(62f, 48f, 20f, fill)
            }
            VisualPropId.TRAIN_METRO -> {
                fill.color = 0xFF0EA5E9.toInt()
                canvas.drawRoundRect(RectF(-115f, -46f, 115f, 38f), 26f, 26f, fill)
                fill.color = 0xFFF8FAFC.toInt()
                canvas.drawRect(-115f, 10f, 115f, 22f, fill)
                fill.color = 0xFF0F172A.toInt()
                for (i in -2..2) canvas.drawRoundRect(RectF(i * 40f - 14f, -28f, i * 40f + 14f, 2f), 6f, 6f, fill)
                stroke.color = accent
                canvas.drawLine(-130f, 52f, 130f, 52f, stroke)
            }
            VisualPropId.MOTORCYCLE -> {
                stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = 10f
                canvas.drawCircle(-68f, 36f, 30f, stroke)
                canvas.drawCircle(68f, 36f, 30f, stroke)
                stroke.color = secondary; stroke.strokeWidth = 11f
                canvas.drawLine(-68f, 36f, -6f, -14f, stroke)
                canvas.drawLine(-6f, -14f, 42f, -32f, stroke)
                canvas.drawLine(42f, -32f, 68f, 36f, stroke)
                canvas.drawLine(-44f, -18f, 16f, -18f, stroke)
            }
            VisualPropId.BOAT_LAUNCH -> {
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawRect(-125f, 36f, 125f, 66f, fill)
                fill.color = accent
                val hull = Path().apply { moveTo(-95f, 12f); lineTo(105f, 12f); lineTo(75f, 42f); lineTo(-72f, 42f); close() }
                canvas.drawPath(hull, fill)
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-56f, -36f, 48f, 12f), 10f, 10f, fill)
                fill.color = 0xFF0F172A.toInt()
                for (i in -1..1) canvas.drawRect(i * 28f - 10f, -22f, i * 28f + 10f, -4f, fill)
            }
            VisualPropId.BRIDGE_HIGHWAY -> {
                stroke.color = accent; stroke.strokeWidth = 10f
                canvas.drawLine(-125f, 22f, 125f, 22f, stroke)
                canvas.drawLine(-64f, -64f, -64f, 68f, stroke)
                canvas.drawLine(64f, -64f, 64f, 68f, stroke)
                stroke.strokeWidth = 5f
                val cable = Path().apply {
                    moveTo(-125f, 22f); quadTo(-64f, -64f, 0f, 16f); quadTo(64f, -64f, 125f, 22f)
                }
                canvas.drawPath(cable, stroke)
            }
            VisualPropId.HANDCUFFS -> {
                stroke.color = 0xFFCBD5E1.toInt(); stroke.strokeWidth = 14f
                canvas.drawCircle(-56f, 12f, 44f, stroke)
                canvas.drawCircle(56f, 12f, 44f, stroke)
                stroke.strokeWidth = 8f
                canvas.drawLine(-14f, -20f, 14f, -20f, stroke)
                canvas.drawLine(-10f, -8f, 10f, -8f, stroke)
            }
            VisualPropId.CCTV_CAMERA -> {
                val pan = sin(t * 2.4f) * 20f
                canvas.save(); canvas.rotate(pan)
                fill.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(RectF(-76f, -36f, 58f, 26f), 12f, 12f, fill)
                fill.color = 0xFF0F172A.toInt()
                canvas.drawRect(52f, -24f, 82f, 14f, fill)
                // Red blinking REC LED
                fill.color = if (((t * 3f) % 1f) > 0.4f) 0xFFEF4444.toInt() else 0xFF7F1D1D.toInt()
                canvas.drawCircle(-48f, -14f, 9f, fill)
                // View cone
                fill.color = Color.argb(42, Color.red(accent), Color.green(accent), Color.blue(accent))
                val cone = Path().apply { moveTo(82f, -5f); lineTo(150f, -62f); lineTo(150f, 54f); close() }
                canvas.drawPath(cone, fill)
                canvas.restore()
            }
            VisualPropId.PRISON_BARS -> {
                stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = 12f
                canvas.drawRoundRect(RectF(-92f, -86f, 92f, 86f), 10f, 10f, stroke)
                for (i in -2..2) canvas.drawLine(i * 34f, -86f, i * 34f, 86f, stroke)
            }
            VisualPropId.BROKEN_LOCK, VisualPropId.CYBER_LOCK -> {
                val broken = prop == VisualPropId.BROKEN_LOCK
                stroke.color = if (broken) 0xFFEF4444.toInt() else 0xFF38BDF8.toInt()
                stroke.strokeWidth = 14f
                canvas.drawArc(RectF(-44f, -96f, 44f, -10f), if (broken) 190f else 180f, if (broken) 130f else 180f, false, stroke)
                fill.color = if (broken) 0xFF7F1D1D.toInt() else 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-70f, -20f, 70f, 84f), 18f, 18f, fill)
                canvas.drawRoundRect(RectF(-70f, -20f, 70f, 84f), 18f, 18f, stroke)
                fill.color = accent
                canvas.drawCircle(0f, 24f, 14f, fill)
                canvas.drawRect(-6f, 34f, 6f, 58f, fill)
            }
            VisualPropId.CAUTION_TAPE, VisualPropId.ALERT_BELL -> {
                fill.color = 0xFFFACC15.toInt()
                val tri = Path().apply { moveTo(0f, -92f); lineTo(98f, 76f); lineTo(-98f, 76f); close() }
                canvas.drawPath(tri, fill)
                fill.color = 0xFF111827.toInt()
                canvas.drawRoundRect(RectF(-10f, -36f, 10f, 24f), 6f, 6f, fill)
                canvas.drawCircle(0f, 48f, 12f, fill)
            }
            VisualPropId.MILITARY_DRONE -> {
                stroke.color = 0xFFCBD5E1.toInt(); stroke.strokeWidth = 9f
                canvas.drawLine(-95f, -40f, 95f, 40f, stroke)
                canvas.drawLine(95f, -40f, -95f, 40f, stroke)
                fill.color = 0xFF334155.toInt()
                canvas.drawRoundRect(RectF(-34f, -22f, 34f, 22f), 12f, 12f, fill)
                fill.color = secondary
                canvas.drawCircle(0f, 0f, 10f, fill)
                stroke.color = accent; stroke.strokeWidth = 5f
                val spin = abs(sin(t * 25f)) * 26f + 12f
                listOf(-95f to -40f, 95f to -40f, -95f to 40f, 95f to 40f).forEach { (rx, ry) ->
                    canvas.drawOval(RectF(rx - spin, ry - 10f, rx + spin, ry + 10f), stroke)
                }
            }
            VisualPropId.MISSILE_ARC, VisualPropId.TACTICAL_RADAR -> {
                stroke.color = secondary; stroke.strokeWidth = 6f
                canvas.drawCircle(0f, 0f, 92f, stroke)
                canvas.drawCircle(0f, 0f, 54f, stroke)
                val a = (t * 110f) * PI / 180.0
                stroke.color = accent; stroke.strokeWidth = 7f
                canvas.drawLine(0f, 0f, (cos(a) * 90f).toFloat(), (sin(a) * 90f).toFloat(), stroke)
                fill.color = secondary
                canvas.drawCircle(38f, -34f, 12f + sin(t * 8f) * 3f, fill)
            }
            VisualPropId.WORLD_GLOBE, VisualPropId.MAP_LOCATION_PIN -> {
                stroke.color = accent; stroke.strokeWidth = 7f
                canvas.drawCircle(0f, 0f, 88f, stroke)
                canvas.drawOval(RectF(-44f, -88f, 44f, 88f), stroke)
                canvas.drawLine(-88f, 0f, 88f, 0f, stroke)
                canvas.drawLine(-74f, -44f, 74f, -44f, stroke)
                canvas.drawLine(-74f, 44f, 74f, 44f, stroke)
                fill.color = secondary
                canvas.drawCircle(24f, -18f, 15f, fill)
            }
            VisualPropId.DIPLOMACY_HANDSHAKE -> {
                fill.color = accent
                canvas.drawRoundRect(RectF(-106f, -26f, 16f, 34f), 22f, 22f, fill)
                fill.color = secondary
                canvas.drawRoundRect(RectF(-16f, -26f, 106f, 34f), 22f, 22f, fill)
                fill.color = Color.WHITE
                drawStar(canvas, 0f, -62f, 24f, fill)
            }
            VisualPropId.BALLOT_VOTE -> {
                // Ballot box + animated paper sliding in
                val slide = ((t * 0.7f) % 1f) * 38f
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-34f, -106f + slide, 34f, -26f + slide), 6f, 6f, fill)
                fill.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(-86f, -34f, 86f, 82f), 16f, 16f, fill)
                canvas.drawRoundRect(RectF(-86f, -34f, 86f, 82f), 16f, 16f, stroke)
                fill.color = accent
                canvas.drawRect(-46f, -22f, 46f, -10f, fill)
            }
            VisualPropId.GOLD_COINS -> {
                for (i in 0..3) {
                    val y = 52f - i * 28f
                    fill.color = 0xFFF59E0B.toInt()
                    canvas.drawOval(RectF(-78f, y - 22f, 78f, y + 22f), fill)
                    fill.color = 0xFFFDE047.toInt()
                    canvas.drawOval(RectF(-66f, y - 16f, 66f, y + 12f), fill)
                }
            }
            VisualPropId.CHART_RISING, VisualPropId.CHART_FALLING -> {
                val falling = prop == VisualPropId.CHART_FALLING
                stroke.color = if (falling) 0xFFEF4444.toInt() else 0xFF10B981.toInt()
                stroke.strokeWidth = 11f
                val p = Path().apply {
                    if (falling) {
                        moveTo(-94f, -64f); lineTo(-30f, -26f); lineTo(24f, -44f); lineTo(92f, 58f)
                    } else {
                        moveTo(-94f, 58f); lineTo(-30f, 14f); lineTo(24f, 30f); lineTo(92f, -64f)
                    }
                }
                canvas.drawPath(p, stroke)
                fill.color = stroke.color
                canvas.drawCircle(92f, if (falling) 58f else -64f, 14f, fill)
            }
            VisualPropId.PRICE_TAG, VisualPropId.MARKET_BASKET -> {
                fill.color = secondary
                val tag = Path().apply {
                    moveTo(-84f, -44f); lineTo(22f, -44f); lineTo(96f, 12f); lineTo(22f, 68f); lineTo(-84f, 68f); close()
                }
                canvas.drawPath(tag, fill)
                fill.color = Color.WHITE
                canvas.drawCircle(-52f, 12f, 14f, fill)
                fill.color = accent
                canvas.drawRoundRect(RectF(-20f, -12f, 44f, 4f), 6f, 6f, fill)
                canvas.drawRoundRect(RectF(-20f, 18f, 28f, 34f), 6f, 6f, fill)
            }
            VisualPropId.PADDY_CROP, VisualPropId.TREE_NATURE -> {
                val sway = sin(t * 2.5f) * 8f
                stroke.color = if (prop == VisualPropId.PADDY_CROP) 0xFFFACC15.toInt() else 0xFF22C55E.toInt()
                stroke.strokeWidth = 9f
                for (i in -2..2) {
                    val bx = i * 32f
                    canvas.drawLine(bx, 82f, bx + sway, -56f + abs(i) * 14f, stroke)
                    fill.color = stroke.color
                    canvas.drawCircle(bx + sway, -64f + abs(i) * 14f, 16f, fill)
                }
            }
            VisualPropId.FUEL_BARREL -> {
                fill.color = 0xFF334155.toInt()
                canvas.drawRoundRect(RectF(-66f, -84f, 66f, 84f), 16f, 16f, fill)
                fill.color = secondary
                canvas.drawRect(-66f, -24f, 66f, 24f, fill)
                fill.color = 0xFFFACC15.toInt()
                val drop = Path().apply { moveTo(0f, -18f); quadTo(22f, 8f, 0f, 18f); quadTo(-22f, 8f, 0f, -18f); close() }
                canvas.drawPath(drop, fill)
            }
            VisualPropId.ELECTRICITY_TOWER -> {
                fill.color = 0xFFFACC15.toInt()
                val bolt = Path().apply {
                    moveTo(22f, -104f); lineTo(-58f, 8f); lineTo(-4f, 8f); lineTo(-28f, 104f); lineTo(58f, -14f); lineTo(4f, -14f); close()
                }
                canvas.drawPath(bolt, fill)
            }
            VisualPropId.LAPTOP_CODE -> {
                fill.color = 0xFF1E293B.toInt()
                canvas.drawRoundRect(RectF(-92f, -68f, 92f, 44f), 14f, 14f, fill)
                canvas.drawRoundRect(RectF(-92f, -68f, 92f, 44f), 14f, 14f, stroke)
                fill.color = 0xFF94A3B8.toInt()
                canvas.drawRoundRect(RectF(-114f, 44f, 114f, 62f), 8f, 8f, fill)
                fill.color = accent
                canvas.drawRect(-66f, -38f, 26f, -26f, fill)
                canvas.drawRect(-66f, -12f, 54f, 0f, fill)
                canvas.drawRect(-66f, 14f, 10f, 26f, fill)
            }
            VisualPropId.AI_NEURAL_BRAIN, VisualPropId.SCIENCE_ATOM -> {
                stroke.color = accent; stroke.strokeWidth = 6f
                canvas.save(); canvas.rotate(t * 25f)
                canvas.drawOval(RectF(-95f, -36f, 95f, 36f), stroke)
                canvas.rotate(60f)
                canvas.drawOval(RectF(-95f, -36f, 95f, 36f), stroke)
                canvas.rotate(60f)
                canvas.drawOval(RectF(-95f, -36f, 95f, 36f), stroke)
                canvas.restore()
                fill.color = secondary
                canvas.drawCircle(0f, 0f, 24f + sin(t * 6f) * 4f, fill)
            }
            VisualPropId.SATELLITE_ORBIT -> {
                canvas.save(); canvas.rotate(-22f + sin(t * 2f) * 8f)
                fill.color = 0xFF38BDF8.toInt()
                canvas.drawRect(-118f, -24f, -36f, 24f, fill)
                canvas.drawRect(36f, -24f, 118f, 24f, fill)
                fill.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(RectF(-34f, -34f, 34f, 34f), 10f, 10f, fill)
                fill.color = accent
                canvas.drawCircle(0f, 54f, 12f, fill)
                canvas.restore()
            }
            VisualPropId.WIFI_NETWORK, VisualPropId.BROADCAST_TOWER -> {
                stroke.color = accent; stroke.strokeWidth = 10f
                for (r in 1..3) {
                    val rad = r * 30f
                    stroke.alpha = (110 + 140 * abs(sin(t * 4f - r))).toInt()
                    canvas.drawArc(RectF(-rad, -rad + 30f, rad, rad + 30f), 220f, 100f, false, stroke)
                }
                fill.color = secondary
                canvas.drawCircle(0f, 44f, 16f, fill)
            }
            VisualPropId.SOCIAL_VIRAL_PLAY -> {
                fill.color = 0xFFEF4444.toInt()
                canvas.drawRoundRect(RectF(-102f, -68f, 102f, 68f), 28f, 28f, fill)
                fill.color = Color.WHITE
                val play = Path().apply { moveTo(-24f, -34f); lineTo(44f, 0f); lineTo(-24f, 34f); close() }
                canvas.drawPath(play, fill)
            }
            VisualPropId.ECG_HEARTBEAT -> {
                stroke.color = 0xFF34D399.toInt(); stroke.strokeWidth = 10f
                val ecg = Path().apply {
                    moveTo(-110f, 10f); lineTo(-55f, 10f); lineTo(-30f, -68f); lineTo(-5f, 66f); lineTo(24f, -32f); lineTo(48f, 10f); lineTo(110f, 10f)
                }
                canvas.drawPath(ecg, stroke)
            }
            VisualPropId.MEDICINE_SYRINGE -> {
                canvas.save(); canvas.rotate(-35f)
                fill.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(RectF(-68f, -24f, 46f, 24f), 8f, 8f, fill)
                fill.color = 0xFF10B981.toInt()
                canvas.drawRect(-52f, -18f, 16f, 18f, fill)
                stroke.color = 0xFF94A3B8.toInt(); stroke.strokeWidth = 7f
                canvas.drawLine(46f, 0f, 102f, 0f, stroke)
                canvas.drawLine(-96f, 0f, -68f, 0f, stroke)
                canvas.drawLine(-96f, -22f, -96f, 22f, stroke)
                canvas.restore()
            }
            VisualPropId.VIRUS_MICROSCOPE -> {
                canvas.save(); canvas.rotate(t * 20f)
                fill.color = 0xFFEF4444.toInt()
                canvas.drawCircle(0f, 0f, 54f, fill)
                stroke.color = 0xFFFCA5A5.toInt(); stroke.strokeWidth = 8f
                for (i in 0 until 8) {
                    val a = i * PI / 4.0
                    val x1 = (cos(a) * 52f).toFloat(); val y1 = (sin(a) * 52f).toFloat()
                    val x2 = (cos(a) * 86f).toFloat(); val y2 = (sin(a) * 86f).toFloat()
                    canvas.drawLine(x1, y1, x2, y2, stroke)
                    canvas.drawCircle(x2, y2, 11f, fill)
                }
                canvas.restore()
            }
            VisualPropId.EARTHQUAKE_SEISMIC -> {
                stroke.color = 0xFFF97316.toInt(); stroke.strokeWidth = 9f
                val shake = sin(t * 24f) * 8f
                val p = Path().apply {
                    moveTo(-110f, 0f); lineTo(-66f, -44f + shake); lineTo(-34f, 62f - shake); lineTo(0f, -84f + shake)
                    lineTo(36f, 70f - shake); lineTo(68f, -38f + shake); lineTo(110f, 0f)
                }
                canvas.drawPath(p, stroke)
            }
            VisualPropId.SUN_HEATWAVE -> {
                fill.color = 0xFFF59E0B.toInt()
                canvas.drawCircle(0f, 0f, 52f, fill)
                stroke.color = 0xFFFACC15.toInt(); stroke.strokeWidth = 9f
                canvas.save(); canvas.rotate(t * 18f)
                for (i in 0 until 10) {
                    val a = i * PI / 5.0
                    canvas.drawLine((cos(a) * 66f).toFloat(), (sin(a) * 66f).toFloat(), (cos(a) * 96f).toFloat(), (sin(a) * 96f).toFloat(), stroke)
                }
                canvas.restore()
            }
            VisualPropId.WATER_DROP -> {
                fill.color = 0xFF38BDF8.toInt()
                val drop = Path().apply {
                    moveTo(0f, -92f); quadTo(74f, 18f, 56f, 56f); quadTo(0f, 102f, -56f, 56f); quadTo(-74f, 18f, 0f, -92f); close()
                }
                canvas.drawPath(drop, fill)
            }
            VisualPropId.CRICKET_BAT_BALL -> {
                canvas.save(); canvas.rotate(-28f)
                fill.color = 0xFFFDE68A.toInt()
                canvas.drawRoundRect(RectF(-22f, -20f, 22f, 92f), 10f, 10f, fill)
                fill.color = 0xFF92400E.toInt()
                canvas.drawRoundRect(RectF(-8f, -88f, 8f, -18f), 6f, 6f, fill)
                canvas.restore()
                fill.color = 0xFFDC2626.toInt()
                canvas.drawCircle(64f, -34f + sin(t * 6f) * 14f, 28f, fill)
            }
            VisualPropId.FOOTBALL_SOCCER -> {
                fill.color = Color.WHITE
                canvas.drawCircle(0f, 0f, 76f, fill)
                fill.color = 0xFF111827.toInt()
                canvas.drawCircle(0f, 0f, 24f, fill)
                for (i in 0 until 5) {
                    val a = i * (2.0 * PI / 5.0) + t * 0.8
                    canvas.drawCircle((cos(a) * 56f).toFloat(), (sin(a) * 56f).toFloat(), 16f, fill)
                }
            }
            VisualPropId.TROPHY_MEDAL, VisualPropId.STADIUM_ARENA, VisualPropId.AWARD_RIBBON -> {
                fill.color = 0xFFF5B942.toInt()
                canvas.drawArc(RectF(-68f, -88f, 68f, 24f), 0f, 180f, true, fill)
                canvas.drawRect(-14f, 20f, 14f, 64f, fill)
                canvas.drawRoundRect(RectF(-56f, 58f, 56f, 82f), 10f, 10f, fill)
                drawStar(canvas, 0f, -34f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            }
            VisualPropId.MOSQUE_DOME -> {
                fill.color = accent
                canvas.drawArc(RectF(-64f, -94f, 64f, 18f), 180f, 180f, true, fill)
                canvas.drawRect(-88f, -36f, 88f, 72f, fill)
                canvas.drawRect(-106f, -88f, -84f, 72f, fill)
                canvas.drawRect(84f, -88f, 106f, 72f, fill)
                fill.color = 0xFF06342A.toInt()
                canvas.drawArc(RectF(-28f, 0f, 28f, 72f), 180f, 180f, true, fill)
            }
            VisualPropId.CRESCENT_LANTERN -> {
                fill.color = accent
                canvas.drawCircle(-10f, -10f, 68f, fill)
                fill.color = 0xFF06342A.toInt()
                canvas.drawCircle(18f, -24f, 58f, fill)
                fill.color = accent
                drawStar(canvas, 48f, -44f, 22f, fill)
            }
            VisualPropId.OPEN_QURAN_BOOK, VisualPropId.BOOKS_STUDY -> {
                fill.color = 0xFFFAF6EB.toInt()
                canvas.drawRoundRect(RectF(-98f, -48f, -4f, 58f), 12f, 12f, fill)
                canvas.drawRoundRect(RectF(4f, -48f, 98f, 58f), 12f, 12f, fill)
                stroke.color = accent; stroke.strokeWidth = 7f
                canvas.drawLine(0f, -52f, 0f, 62f, stroke)
            }
            VisualPropId.VILLAGE_HOUSE -> {
                fill.color = 0xFFE9D8A6.toInt()
                canvas.drawRoundRect(RectF(-76f, -10f, 76f, 78f), 8f, 8f, fill)
                fill.color = secondary
                val roof = Path().apply { moveTo(-96f, -8f); lineTo(0f, -86f); lineTo(96f, -8f); close() }
                canvas.drawPath(roof, fill)
                fill.color = 0xFF78350F.toInt()
                canvas.drawRoundRect(RectF(-20f, 22f, 20f, 78f), 6f, 6f, fill)
            }
            VisualPropId.COMIC_LAUGH, VisualPropId.SHOCKED_MYSTERY -> {
                fill.color = 0xFFFACC15.toInt()
                canvas.drawCircle(0f, 0f, 82f, fill)
                fill.color = 0xFF111827.toInt()
                canvas.drawCircle(-28f, -22f, 11f, fill)
                canvas.drawCircle(28f, -22f, 11f, fill)
                if (prop == VisualPropId.COMIC_LAUGH) {
                    canvas.drawArc(RectF(-44f, -4f, 44f, 54f), 0f, 180f, true, fill)
                } else {
                    canvas.drawOval(RectF(-22f, 8f, 22f, 52f), fill)
                }
            }
            VisualPropId.NEWSPAPER, VisualPropId.NEWS_DESK -> {
                fill.color = 0xFFF7F1E3.toInt()
                canvas.drawRoundRect(RectF(-86f, -72f, 86f, 72f), 12f, 12f, fill)
                fill.color = 0xFF1F2937.toInt()
                canvas.drawRect(-68f, -52f, 68f, -32f, fill)
                fill.color = secondary
                canvas.drawRect(-68f, -18f, -6f, 46f, fill)
                fill.color = 0xFF64748B.toInt()
                for (i in 0..3) canvas.drawRect(8f, -16f + i * 18f, 68f, -8f + i * 18f, fill)
            }
            VisualPropId.MICROPHONE -> {
                fill.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(RectF(-34f, -86f, 34f, 16f), 34f, 34f, fill)
                stroke.color = accent; stroke.strokeWidth = 9f
                canvas.drawArc(RectF(-56f, -30f, 56f, 44f), 0f, 180f, false, stroke)
                canvas.drawLine(0f, 44f, 0f, 84f, stroke)
                canvas.drawLine(-44f, 84f, 44f, 84f, stroke)
            }
            VisualPropId.CALENDAR_DATE -> {
                fill.color = Color.WHITE
                canvas.drawRoundRect(RectF(-82f, -68f, 82f, 76f), 16f, 16f, fill)
                fill.color = secondary
                canvas.drawRoundRect(RectF(-82f, -68f, 82f, -24f), 16f, 16f, fill)
                fill.color = 0xFF1E293B.toInt()
                for (r in 0..2) for (c in -1..1) {
                    canvas.drawCircle(c * 38f, 2f + r * 26f, 8f, fill)
                }
            }
            VisualPropId.NONE -> Unit
            else -> ReferenceVectorArt.drawExtendedProp(canvas, prop, t, accent, secondary, fill, stroke)
        }
        canvas.restore()
    }
}
