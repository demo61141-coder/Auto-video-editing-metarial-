package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.engine.SceneVectorArt.clamp
import com.example.engine.SceneVectorArt.createTextPaint
import com.example.engine.SceneVectorArt.drawDashedRoute
import com.example.engine.SceneVectorArt.drawWrappedCenteredText
import com.example.engine.SceneVectorArt.easeInOutCubic
import com.example.engine.SceneVectorArt.easeOutBack
import com.example.engine.SceneVectorArt.easeOutCubic
import com.example.engine.SceneVectorArt.phase
import com.example.model.CategoryPalette
import com.example.model.OverlayBlendMode
import com.example.model.OverlayVideoConfig
import com.example.model.SceneVisualRecipe
import com.example.model.SceneVisualType
import com.example.model.VideoScene
import com.example.model.VisualPropId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * 6 High-Impact Scene Templates inspired by the 16 uploaded Bengali reference videos:
 * 1. BANGLADESH_MAP_TACTICAL — Glowing Bangladesh map silhouette, radar rings, flight/defense arcs
 * 2. GAUGE_READINESS — Semi-circular readiness/risk gauge with animated needle & Bengali metric
 * 3. VS_COMPARISON — Left vs Right split comparison with green check vs red cross cards
 * 4. STEP_TUTORIAL_UI — Browser / App UI frame with 1→2→3 workflow cards & live prop preview
 * 5. MEMORIAL_TRIBUTE — Solemn candle / tribute stage with warm flickering light
 * 6. USER_MEDIA_SHOWCASE — User's uploaded photo / video footage with Ken Burns motion & editorial framing
 * Plus blended Overlay Video compositing (SCREEN / LIGHTEN / NORMAL).
 */
internal object ReferenceSceneRenderers {

    fun drawReferenceScene(
        canvas: Canvas,
        box: RectF,
        visualType: SceneVisualType,
        headline: String,
        tagLabel: String,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        bodyFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ): Boolean {
        when (visualType) {
            SceneVisualType.BANGLADESH_MAP_TACTICAL -> drawBangladeshMapTactical(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, bodyFont, drawTagPill, drawCard
            )
            SceneVisualType.GAUGE_READINESS -> drawGaugeReadiness(
                canvas, box, headline, tagLabel, scene, palette, t, headlineFont, bodyFont, drawTagPill, drawCard
            )
            SceneVisualType.VS_COMPARISON -> drawVsComparison(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, bodyFont, drawTagPill, drawCard
            )
            SceneVisualType.STEP_TUTORIAL_UI -> drawStepTutorialUi(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, bodyFont, drawTagPill, drawCard
            )
            SceneVisualType.MEMORIAL_TRIBUTE -> drawMemorialTribute(
                canvas, box, headline, tagLabel, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            else -> return false
        }
        return true
    }

    /**
     * Renders user-supplied photo or video clip with smooth Ken Burns zoom/pan, subtle vignette,
     * and crisp editorial framing (matching Reference Video 12 style!).
     */
    fun drawUserMediaShowcase(
        canvas: Canvas,
        w: Float,
        h: Float,
        box: RectF,
        mediaBitmap: Bitmap?,
        scene: VideoScene,
        palette: CategoryPalette,
        localT: Float,
        headlineFont: Typeface,
        bodyFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit
    ) {
        val u = min(w, h) / 1000f
        if (mediaBitmap != null && !mediaBitmap.isRecycled) {
            val prog = easeInOutCubic(clamp(localT / scene.durationSec.coerceAtLeast(0.5f)))
            val bw = mediaBitmap.width.toFloat().coerceAtLeast(1f)
            val bh = mediaBitmap.height.toFloat().coerceAtLeast(1f)
            val bmpRatio = bw / bh
            val stageRatio = w / h

            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

            // 1. Soft darkened full-bleed backdrop fill (eliminates ugly black letterbox bars!)
            val bgScale = max(w / bw, h / bh) * 1.12f
            val bgW = bw * bgScale
            val bgH = bh * bgScale
            val bgRect = RectF((w - bgW) / 2f, (h - bgH) / 2f, (w + bgW) / 2f, (h + bgH) / 2f)
            paint.alpha = 92
            canvas.drawBitmap(mediaBitmap, null, bgRect, paint)
            val dimPaint = Paint().apply { color = Color.argb(165, 6, 10, 18) }
            canvas.drawRect(0f, 0f, w, h, dimPaint)

            // 2. Main sharp subject frame with gentle Ken Burns motion
            paint.alpha = 255
            val isLandscapeOnPortrait = bmpRatio > 1.15f && stageRatio < 0.85f
            if (isLandscapeOnPortrait) {
                // Crisp editorial framed card in center (exact style of Reference Video 12!)
                val cardW = w * 0.92f
                val safeBoxH = box.height().coerceAtLeast(10f)
                val cardH = (cardW / bmpRatio).coerceIn(safeBoxH * 0.42f, safeBoxH * 0.72f)
                val frameRect = RectF(
                    (w - cardW) / 2f,
                    box.centerY() - cardH / 2f,
                    (w + cardW) / 2f,
                    box.centerY() + cardH / 2f
                )
                val radius = 26f * u
                canvas.save()
                val clipPath = Path().apply { addRoundRect(frameRect, radius, radius, Path.Direction.CW) }
                canvas.clipPath(clipPath)
                val zoom = 1.0f + 0.08f * prog
                val panX = (prog - 0.5f) * cardW * 0.04f
                canvas.translate(frameRect.centerX() - panX, frameRect.centerY())
                canvas.scale(zoom, zoom)
                canvas.translate(-frameRect.centerX(), -frameRect.centerY())
                val fgScale = max(frameRect.width() / bw, frameRect.height() / bh)
                val fw = bw * fgScale
                val fh = bh * fgScale
                canvas.drawBitmap(
                    mediaBitmap,
                    null,
                    RectF(frameRect.centerX() - fw / 2f, frameRect.centerY() - fh / 2f, frameRect.centerX() + fw / 2f, frameRect.centerY() + fh / 2f),
                    paint
                )
                canvas.restore()

                val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 4f * u
                    color = palette.accent
                }
                canvas.drawRoundRect(frameRect, radius, radius, border)
            } else {
                // Full-bleed Ken Burns cinematic frame
                val zoom = 1.02f + 0.08f * prog
                val panX = (prog - 0.5f) * w * 0.03f
                canvas.save()
                canvas.translate(w / 2f - panX, h / 2f)
                canvas.scale(zoom, zoom)
                canvas.translate(-w / 2f, -h / 2f)
                val scale = max(w / bw, h / bh)
                val dw = bw * scale
                val dh = bh * scale
                canvas.drawBitmap(
                    mediaBitmap,
                    null,
                    RectF((w - dw) / 2f, (h - dh) / 2f, (w + dw) / 2f, (h + dh) / 2f),
                    paint
                )
                canvas.restore()
            }

            // Bottom gradient scrim so kinetic Bengali captions always pop crisply
            val scrim = Paint().apply {
                shader = LinearGradient(
                    0f, h * 0.56f, 0f, h,
                    Color.TRANSPARENT, Color.argb(205, 5, 8, 16), Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, h * 0.56f, w, h, scrim)

            drawTagPill(canvas, box.centerX(), box.top + 48f * u, scene.tagLabel, palette, u, phase(localT, 0.05f, 0.4f))
        } else {
            // Graceful editorial card if frame is unavailable
            val hp = createTextPaint(headlineFont, 54f * u, palette.textPrimary)
            drawWrappedCenteredText(canvas, scene.headline, box.centerX(), box.centerY(), box.width() * 0.88f, hp, maxLines = 3)
        }
    }

    /**
     * Composites user's uploaded Overlay Video (dust/sparks/light-leaks/smoke) cleanly over the scene
     * using PorterDuff SCREEN / LIGHTEN / NORMAL alpha blending!
     */
    fun drawOverlayVideoLayer(
        canvas: Canvas,
        w: Float,
        h: Float,
        overlayFrame: Bitmap?,
        config: OverlayVideoConfig
    ) {
        if (!config.enabled || overlayFrame == null || overlayFrame.isRecycled) return
        val alphaInt = (config.opacity.coerceIn(0.05f, 1.0f) * 255f).toInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = alphaInt
            xfermode = when (config.blendMode) {
                OverlayBlendMode.SCREEN -> PorterDuffXfermode(PorterDuff.Mode.SCREEN)
                OverlayBlendMode.LIGHTEN -> PorterDuffXfermode(PorterDuff.Mode.LIGHTEN)
                OverlayBlendMode.NORMAL -> null
            }
        }
        val bw = overlayFrame.width.toFloat().coerceAtLeast(1f)
        val bh = overlayFrame.height.toFloat().coerceAtLeast(1f)
        val scale = max(w / bw, h / bh)
        val dw = bw * scale
        val dh = bh * scale
        val dst = RectF((w - dw) / 2f, (h - dh) / 2f, (w + dw) / 2f, (h + dh) / 2f)
        val src = Rect(0, 0, overlayFrame.width, overlayFrame.height)

        val saveCount = canvas.saveLayer(0f, 0f, w, h, null)
        canvas.drawBitmap(overlayFrame, src, dst, paint)
        canvas.restoreToCount(saveCount)
    }

    private fun drawBangladeshMapTactical(
        canvas: Canvas,
        box: RectF,
        headline: String,
        tagLabel: String,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        bodyFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawTagPill(canvas, box.centerX(), box.top + 52f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val mapCx = box.centerX()
        val mapCy = box.centerY() - 62f * u
        val mapScale = min(box.width(), box.height()) * 0.0029f

        // Expanding radar pulse rings behind Bangladesh silhouette
        val pulse = (t * 0.65f) % 1f
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f * u
            color = palette.accent
            alpha = ((1f - pulse) * 165).toInt()
        }
        canvas.drawCircle(mapCx, mapCy, 240f * u * pulse, ringP)
        ringP.alpha = 55
        canvas.drawCircle(mapCx, mapCy, 150f * u, ringP)
        canvas.drawCircle(mapCx, mapCy, 225f * u, ringP)

        // Stylized Glowing Bangladesh Silhouette Vector Path
        val bdPath = Path().apply {
            // Normalized around (0,0) in [-100..100] x [-120..120]
            moveTo(-48f, -118f) // Panchagarh/Rangpur
            lineTo(-6f, -92f)
            lineTo(36f, -72f)   // Mymensingh
            lineTo(86f, -64f)   // Sylhet
            lineTo(68f, -24f)
            lineTo(44f, 6f)     // Cumilla
            lineTo(74f, 64f)    // Chattogram
            lineTo(94f, 114f)   // Cox's Bazar/Teknaf
            lineTo(64f, 118f)
            lineTo(42f, 64f)
            lineTo(14f, 76f)    // Barishal/Bhola
            lineTo(-28f, 82f)   // Sundarbans/Khulna
            lineTo(-64f, 62f)
            lineTo(-56f, 8f)    // Rajshahi
            lineTo(-78f, -28f)
            lineTo(-56f, -74f)
            close()
        }
        canvas.save()
        canvas.translate(mapCx, mapCy)
        canvas.scale(mapScale * 1.75f, mapScale * 1.75f)
        val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, -120f, 0f, 120f, 0xFF065F46.toInt(), 0xFF047857.toInt(), Shader.TileMode.CLAMP)
        }
        canvas.drawPath(bdPath, fillP)
        val borderP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            color = palette.accent
        }
        canvas.drawPath(bdPath, borderP)

        // Glowing city pins (Dhaka + Chattogram + Sylhet)
        val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEF4444.toInt() }
        canvas.drawCircle(4f, -8f, 9f + sin(t * 7f) * 2.5f, dotP) // Dhaka
        dotP.color = palette.accent
        canvas.drawCircle(64f, 68f, 6f, dotP) // Chattogram
        canvas.drawCircle(66f, -48f, 6f, dotP) // Sylhet
        canvas.restore()

        // Animated tactical arc + prop (Fighter Jet / Air Defense / Radar)
        drawDashedRoute(canvas, box.left + 60f * u, mapCy - 140f * u, mapCx + 10f * u, mapCy - 12f * u, t * 1.5f, palette.secondaryAccent, 5f * u)
        if (recipe.primaryProp != VisualPropId.NONE) {
            UniversalPropArtist.drawProp(
                canvas, recipe.primaryProp, box.right - 130f * u, mapCy - 85f * u, 0.72f * u, t, palette.accent, palette.secondaryAccent
            )
        }

        val card = RectF(box.left + 20f * u, box.bottom - 185f * u, box.right - 20f * u, box.bottom - 14f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    private fun drawGaugeReadiness(
        canvas: Canvas,
        box: RectF,
        headline: String,
        tagLabel: String,
        scene: VideoScene,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        bodyFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawTagPill(canvas, box.centerX(), box.top + 52f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val cx = box.centerX()
        val cy = box.centerY() + 30f * u
        val r = min(box.width(), box.height()) * 0.34f
        val oval = RectF(cx - r, cy - r, cx + r, cy + r)

        val arcP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 42f * u
            strokeCap = Paint.Cap.BUTT
        }
        // Green -> Amber -> Red readiness gauge segments (inspired by "বাংলাদেশ কতটা প্রস্তুত?" reference!)
        arcP.color = 0xFF22C55E.toInt(); canvas.drawArc(oval, 180f, 58f, false, arcP)
        arcP.color = 0xFFFACC15.toInt(); canvas.drawArc(oval, 241f, 58f, false, arcP)
        arcP.color = 0xFFEF4444.toInt(); canvas.drawArc(oval, 302f, 58f, false, arcP)

        // Animated needle swinging smoothly to target ratio
        val targetFrac = scene.detectedNumber?.let { (it.coerceIn(10L, 100L) / 100f) } ?: 0.74f
        val needleAnim = easeOutCubic(phase(t, 0.25f, 1.2f)) * targetFrac + sin(t * 4f) * 0.015f
        val angleDeg = 180f + 180f * clamp(needleAnim)
        val angleRad = angleDeg * PI / 180.0
        val needleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = 10f * u
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx, cy, cx + (cos(angleRad) * r * 0.84f).toFloat(), cy + (sin(angleRad) * r * 0.84f).toFloat(), needleP)
        val hubP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent }
        canvas.drawCircle(cx, cy, 24f * u, hubP)

        val pctVal = (clamp(needleAnim) * 100f).toInt()
        val pctPaint = createTextPaint(headlineFont, 76f * u, palette.accent)
        canvas.drawText("${StoryboardEngine.toBengaliNumber(pctVal.toLong())}%", cx, cy + 88f * u, pctPaint)

        val card = RectF(box.left + 22f * u, box.bottom - 185f * u, box.right - 22f * u, box.bottom - 14f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    private fun drawVsComparison(
        canvas: Canvas,
        box: RectF,
        headline: String,
        tagLabel: String,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        bodyFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawTagPill(canvas, box.centerX(), box.top + 52f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val kws = scene.keywords
        val leftLabel = kws.getOrNull(0) ?: "পক্ষ ১"
        val rightLabel = kws.getOrNull(1) ?: "পক্ষ ২"

        val topY = box.top + 125f * u
        val midBottomY = box.bottom - 200f * u
        val gap = 22f * u
        val halfW = (box.width() - gap - 28f * u) / 2f

        val pLeft = easeOutBack(phase(t, 0.16f, 0.5f))
        val pRight = easeOutBack(phase(t, 0.30f, 0.5f))

        val leftRect = RectF(box.left + 14f * u, topY, box.left + 14f * u + halfW, midBottomY)
        val rightRect = RectF(box.right - 14f * u - halfW, topY, box.right - 14f * u, midBottomY)

        // Left Green Check Card
        canvas.save()
        canvas.translate(leftRect.centerX(), leftRect.centerY())
        canvas.scale(0.85f + 0.15f * pLeft, 0.85f + 0.15f * pLeft)
        canvas.translate(-leftRect.centerX(), -leftRect.centerY())
        drawCard(canvas, leftRect, 24f * u, palette, true)
        val checkBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF16A34A.toInt() }
        canvas.drawCircle(leftRect.centerX(), leftRect.top + 88f * u, 42f * u, checkBg)
        val symP = createTextPaint(headlineFont, 52f * u, Color.WHITE)
        canvas.drawText("✓", leftRect.centerX(), leftRect.top + 106f * u, symP)
        val lblP = createTextPaint(headlineFont, 42f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, leftLabel, leftRect.centerX(), leftRect.centerY() + 45f * u, leftRect.width() - 28f * u, lblP, maxLines = 2)
        canvas.restore()

        // Right Red Cross Card
        canvas.save()
        canvas.translate(rightRect.centerX(), rightRect.centerY())
        canvas.scale(0.85f + 0.15f * pRight, 0.85f + 0.15f * pRight)
        canvas.translate(-rightRect.centerX(), -rightRect.centerY())
        drawCard(canvas, rightRect, 24f * u, palette, false)
        val crossBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDC2626.toInt() }
        canvas.drawCircle(rightRect.centerX(), rightRect.top + 88f * u, 42f * u, crossBg)
        canvas.drawText("✕", rightRect.centerX(), rightRect.top + 106f * u, symP)
        drawWrappedCenteredText(canvas, rightLabel, rightRect.centerX(), rightRect.centerY() + 45f * u, rightRect.width() - 28f * u, lblP, maxLines = 2)
        canvas.restore()

        // Center VS Badge
        val vsP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent }
        canvas.drawCircle(box.centerX(), (topY + midBottomY) / 2f, 40f * u, vsP)
        val vsTxt = createTextPaint(headlineFont, 34f * u, palette.bgBottom)
        canvas.drawText("VS", box.centerX(), (topY + midBottomY) / 2f + 12f * u, vsTxt)

        val card = RectF(box.left + 20f * u, box.bottom - 180f * u, box.right - 20f * u, box.bottom - 14f * u)
        drawCard(canvas, card, 26f * u, palette, false)
        val hp = createTextPaint(headlineFont, 46f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 40f * u, hp, maxLines = 2)
    }

    private fun drawStepTutorialUi(
        canvas: Canvas,
        box: RectF,
        headline: String,
        tagLabel: String,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        bodyFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawTagPill(canvas, box.centerX(), box.top + 52f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        // Clean Browser / App Tutorial Mockup Frame (inspired by Nexivo One Videos 14-16!)
        val winRect = RectF(box.left + 18f * u, box.top + 115f * u, box.right - 18f * u, box.bottom - 195f * u)
        drawCard(canvas, winRect, 24f * u, palette, true)

        // Browser header bar + 3 window dots
        val barH = 52f * u
        val barP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 15, 23, 42) }
        canvas.drawRoundRect(RectF(winRect.left, winRect.top, winRect.right, winRect.top + barH), 24f * u, 24f * u, barP)
        val dotP = Paint(Paint.ANTI_ALIAS_FLAG)
        dotP.color = 0xFFEF4444.toInt(); canvas.drawCircle(winRect.left + 32f * u, winRect.top + barH / 2f, 9f * u, dotP)
        dotP.color = 0xFFFACC15.toInt(); canvas.drawCircle(winRect.left + 60f * u, winRect.top + barH / 2f, 9f * u, dotP)
        dotP.color = 0xFF22C55E.toInt(); canvas.drawCircle(winRect.left + 88f * u, winRect.top + barH / 2f, 9f * u, dotP)

        // URL / Search pill
        val urlP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(60, 255, 255, 255) }
        canvas.drawRoundRect(RectF(winRect.left + 120f * u, winRect.top + 12f * u, winRect.right - 24f * u, winRect.top + barH - 12f * u), 14f * u, 14f * u, urlP)

        // Focal tutorial prop on left/center + animated 1→2→3 checklist steps
        val steps = scene.keywords.take(3).ifEmpty { listOf("ধাপ ১: শুরু করুন", "ধাপ ২: সেটআপ", "ধাপ ৩: ডাউনলোড") }
        val propX = winRect.left + winRect.width() * 0.25f
        val propY = (winRect.top + barH + winRect.bottom) / 2f
        val focalProp = if (recipe.primaryProp != VisualPropId.NONE) recipe.primaryProp else VisualPropId.BROWSER_WEBSITE
        UniversalPropArtist.drawProp(canvas, focalProp, propX, propY, 0.78f * u, t, palette.accent, palette.secondaryAccent)

        val listLeft = winRect.left + winRect.width() * 0.48f
        val itemH = ((winRect.bottom - winRect.top - barH - 56f * u) / steps.size.coerceAtLeast(1)).coerceAtMost(96f * u)
        steps.forEachIndexed { idx, stepLabel ->
            val anim = easeOutCubic(phase(t, 0.18f + idx * 0.22f, 0.45f))
            val iy = winRect.top + barH + 26f * u + idx * itemH
            val rowRect = RectF(listLeft + (1f - anim) * 50f * u, iy, winRect.right - 20f * u, iy + itemH - 14f * u)
            val rowBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(75, 255, 255, 255) }
            canvas.drawRoundRect(rowRect, 14f * u, 14f * u, rowBg)
            val badgeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent }
            canvas.drawCircle(rowRect.left + 32f * u, rowRect.centerY(), 20f * u, badgeP)
            val nP = createTextPaint(headlineFont, 26f * u, palette.bgBottom)
            canvas.drawText(StoryboardEngine.toBengaliNumber((idx + 1).toLong()), rowRect.left + 32f * u, rowRect.centerY() + 9f * u, nP)
            val tP = createTextPaint(bodyFont, 30f * u, palette.textPrimary, Paint.Align.LEFT).apply { isFakeBoldText = true }
            canvas.drawText(stepLabel.take(16), rowRect.left + 64f * u, rowRect.centerY() + 10f * u, tP)
        }

        val card = RectF(box.left + 20f * u, box.bottom - 180f * u, box.right - 20f * u, box.bottom - 14f * u)
        drawCard(canvas, card, 26f * u, palette, false)
        val hp = createTextPaint(headlineFont, 46f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 40f * u, hp, maxLines = 2)
    }

    private fun drawMemorialTribute(
        canvas: Canvas,
        box: RectF,
        headline: String,
        tagLabel: String,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawTagPill(canvas, box.centerX(), box.top + 52f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        // Warm atmospheric candle glow
        val cx = box.centerX()
        val cy = box.centerY() - 68f * u
        val glowRadius = (240f * u).coerceAtLeast(1f)
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, glowRadius, Color.argb(90, 251, 191, 36), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, glowRadius, glow)

        val prop = if (recipe.primaryProp != VisualPropId.NONE) recipe.primaryProp else VisualPropId.MEMORIAL_CANDLE
        UniversalPropArtist.drawProp(canvas, prop, cx, cy, 1.35f * u, t, palette.accent, palette.secondaryAccent)

        val card = RectF(box.left + 24f * u, box.bottom - 190f * u, box.right - 24f * u, box.bottom - 16f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }
}
