package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.engine.SceneVectorArt.clamp
import com.example.engine.SceneVectorArt.createTextPaint
import com.example.engine.SceneVectorArt.drawAirplane
import com.example.engine.SceneVectorArt.drawBanknote
import com.example.engine.SceneVectorArt.drawBuilding
import com.example.engine.SceneVectorArt.drawClock
import com.example.engine.SceneVectorArt.drawDashedRoute
import com.example.engine.SceneVectorArt.drawExplainerCharacter
import com.example.engine.SceneVectorArt.drawFlag
import com.example.engine.SceneVectorArt.drawGear
import com.example.engine.SceneVectorArt.drawIslamicArch
import com.example.engine.SceneVectorArt.drawShield
import com.example.engine.SceneVectorArt.drawShip
import com.example.engine.SceneVectorArt.drawSunburst
import com.example.engine.SceneVectorArt.drawWrappedCenteredText
import com.example.engine.SceneVectorArt.easeInOutCubic
import com.example.engine.SceneVectorArt.easeOutBack
import com.example.engine.SceneVectorArt.easeOutCubic
import com.example.engine.SceneVectorArt.phase
import com.example.model.BackdropStyle
import com.example.model.BrandingConfig
import com.example.model.CameraMotion
import com.example.model.CategoryPalette
import com.example.model.LogoPosition
import com.example.model.OverlayVideoConfig
import com.example.model.SceneVisualRecipe
import com.example.model.SceneVisualType
import com.example.model.TransitionType
import com.example.model.UserMediaItem
import com.example.model.VideoCategory
import com.example.model.VideoScene
import com.example.model.VisualPropId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * Unified 2D/2.5D Broadcast Motion Graphics Renderer.
 * Renders a pure function of (timeSec, scenes, category, branding, logoBitmap) onto any Canvas
 * of any aspect ratio — driving both real-time preview and fast hardware MP4 encoding.
 */
class MotionCanvasRenderer(context: Context) {

    private val headlineFont: Typeface =
        runCatching { ResourcesCompat.getFont(context, R.font.baloo_da_2) }.getOrNull() ?: Typeface.DEFAULT_BOLD
    private val bodyFont: Typeface =
        runCatching { ResourcesCompat.getFont(context, R.font.hind_siliguri) }.getOrNull() ?: Typeface.DEFAULT
    private val monoFont: Typeface =
        runCatching { ResourcesCompat.getFont(context, R.font.space_grotesk) }.getOrNull() ?: Typeface.DEFAULT_BOLD

    fun drawFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        timeSec: Float,
        totalDurationSec: Float,
        scenes: List<VideoScene>,
        category: VideoCategory,
        branding: BrandingConfig,
        logoBitmap: Bitmap?,
        projectTitle: String = "",
        mediaProvider: UserMediaFrameProvider? = null,
        userMediaItems: List<UserMediaItem> = emptyList(),
        overlayConfig: OverlayVideoConfig? = null
    ) {
        if (width < 2 || height < 2) return
        val w = width.toFloat()
        val h = height.toFloat()
        val palette = category.palette

        if (scenes.isEmpty()) {
            drawEmptyBackdrop(canvas, w, h, palette, timeSec)
            return
        }

        val activeIndex = scenes.indexOfLast { timeSec >= it.startSec }.coerceAtLeast(0)
        val scene = scenes[activeIndex]
        val safeSceneDur = scene.durationSec.coerceAtLeast(0.05f)
        val localT = (timeSec - scene.startSec).coerceIn(0f, safeSceneDur)

        // Multi-beat auto-cut for long SRT cues (>4.2s) so no single visual sits static!
        val hasBeat2 = scene.secondaryVisualType != null && scene.durationSec >= 4.2f
        val splitSec = scene.durationSec * scene.secondarySplitRatio
        val inBeat2 = hasBeat2 && localT >= splitSec
        val beatVisualType = if (inBeat2) scene.secondaryVisualType!! else scene.visualType
        val beatHeadline = if (inBeat2 && !scene.secondaryHeadline.isNullOrBlank()) scene.secondaryHeadline else scene.headline
        val activeRecipe = if (inBeat2 && scene.secondaryRecipe != null) scene.secondaryRecipe else scene.recipe
        val beatTag = if (inBeat2) {
            if (activeRecipe.isLiteralMatch && activeRecipe.primaryProp != VisualPropId.NONE) activeRecipe.primaryProp.labelBn
            else beatVisualType.labelBn
        } else scene.tagLabel
        val beatLocalT = if (inBeat2) (localT - splitSec).coerceAtLeast(0f) else localT
        val beatDuration = if (inBeat2) (scene.durationSec - splitSec).coerceAtLeast(0.5f) else if (hasBeat2) splitSec else scene.durationSec
        val activeBeatScene = if (inBeat2) {
            scene.copy(headline = beatHeadline, tagLabel = beatTag, visualType = beatVisualType, recipe = activeRecipe)
        } else {
            scene
        }

        // Apply mood-driven accent enhancement when cue has a concrete semantic match
        val effectivePalette = if (activeRecipe.isLiteralMatch) {
            val (accent, secondary) = UniversalPropArtist.moodAccentOverride(
                activeRecipe.mood, palette.accent, palette.secondaryAccent
            )
            palette.copy(accent = accent, secondaryAccent = secondary)
        } else {
            palette
        }

        // 1. Background atmosphere + 12 modular procedural backdrop patterns
        drawAtmosphere(
            canvas = canvas,
            w = w,
            h = h,
            palette = effectivePalette,
            backdrop = activeRecipe.backdrop,
            t = timeSec,
            sceneIdx = activeIndex + if (inBeat2) 1 else 0
        )

        // Compute dynamic safe bounds respecting optional News Headline Box & Breaking Ticker
        val u = min(w, h) / 1000f
        val headlineMax = (h * 0.165f).coerceAtLeast(16f)
        val headlineTopReserve = if (branding.showHeadlineBox) {
            (154f * u).coerceIn(min(66f, headlineMax), headlineMax)
        } else h * 0.065f
        val tickerMax = (h * 0.085f).coerceAtLeast(12f)
        val tickerReserve = if (branding.showBreakingTicker) {
            (78f * u).coerceIn(min(38f, tickerMax), tickerMax)
        } else 0f
        val safeTop = headlineTopReserve
        val safeBottom = if (branding.showCaptions) {
            (h * 0.77f - tickerReserve).coerceAtLeast(safeTop + h * 0.35f)
        } else {
            (h * 0.92f - tickerReserve).coerceAtLeast(safeTop + h * 0.45f)
        }

        // 2. Camera motion transform for midground & foreground
        val p = easeInOutCubic(beatLocalT / beatDuration)
        val (camZoom, camX, camY) = computeCamera(scene.cameraMotion, beatLocalT, p, w, h)

        canvas.save()
        canvas.translate(w / 2f - camX, h / 2f - camY)
        canvas.scale(camZoom, camZoom)
        canvas.translate(-w / 2f, -h / 2f)

        // 3. Draw scene-specific visual storytelling layer (26 domain templates × 89 props)
        val isLandscape = w > h * 1.12f
        val contentRect = RectF(w * 0.06f, safeTop, w * 0.94f, safeBottom)

        // Check if this scene uses uploaded user photo/video footage!
        val assignedMedia = scene.assignedMediaId?.let { id -> userMediaItems.firstOrNull { it.id == id } }
        if (assignedMedia != null && mediaProvider != null) {
            canvas.restore() // User media handles its own full-bleed / framed Ken Burns transform
            val targetMax = maxOf(width, height).coerceIn(360, 720)
            val bmp = mediaProvider.getSceneMediaBitmap(assignedMedia, localT, targetMax)
            ReferenceSceneRenderers.drawUserMediaShowcase(
                canvas = canvas,
                w = w,
                h = h,
                box = contentRect,
                mediaBitmap = bmp,
                scene = activeBeatScene,
                palette = effectivePalette,
                localT = localT,
                headlineFont = headlineFont,
                bodyFont = bodyFont,
                drawTagPill = ::drawSceneTagPill
            )
        } else {
            when (beatVisualType) {
                SceneVisualType.HERO_HEADLINE -> drawHeroHeadlineScene(canvas, contentRect, activeBeatScene, activeRecipe, effectivePalette, beatLocalT)
                SceneVisualType.BIG_COUNTER -> drawBigCounterScene(canvas, contentRect, activeBeatScene, effectivePalette, beatLocalT, isLandscape)
                SceneVisualType.STAT_CARDS -> drawStatCardsScene(canvas, contentRect, activeBeatScene, effectivePalette, beatLocalT, isLandscape)
                SceneVisualType.MAP_RADAR -> drawMapRadarScene(canvas, contentRect, activeBeatScene, effectivePalette, beatLocalT, isLandscape)
                SceneVisualType.FLAG_DIPLOMACY -> drawFlagDiplomacyScene(canvas, contentRect, activeBeatScene, effectivePalette, beatLocalT, isLandscape)
                SceneVisualType.STAMP_VERDICT -> drawStampVerdictScene(canvas, contentRect, activeBeatScene, effectivePalette, beatLocalT)
                SceneVisualType.TRANSPORT_ACTION -> drawTransportActionScene(canvas, contentRect, activeBeatScene, activeRecipe, effectivePalette, beatLocalT, isLandscape)
                SceneVisualType.BUILDING_EVENT -> drawBuildingEventScene(canvas, contentRect, activeBeatScene, activeRecipe, effectivePalette, beatLocalT, isLandscape)
                SceneVisualType.FINANCIAL_FLOW -> drawFinancialFlowScene(canvas, contentRect, activeBeatScene, activeRecipe, effectivePalette, beatLocalT, isLandscape)
                SceneVisualType.TIMELINE_FLOW -> drawTimelineFlowScene(canvas, contentRect, activeBeatScene, effectivePalette, beatLocalT, isLandscape)
                SceneVisualType.COMIC_SPEAKER -> drawComicSpeakerScene(canvas, contentRect, activeBeatScene, activeRecipe, effectivePalette, beatLocalT, timeSec, isLandscape)
                SceneVisualType.ISLAMIC_ARCH -> drawIslamicArchScene(canvas, contentRect, activeBeatScene, activeRecipe, effectivePalette, beatLocalT)
                SceneVisualType.SPORTS_ARENA -> drawSportsArenaScene(canvas, contentRect, activeBeatScene, activeRecipe, effectivePalette, beatLocalT)
                SceneVisualType.CLOSING_SHIELD -> drawClosingShieldScene(canvas, contentRect, activeBeatScene, effectivePalette, beatLocalT)
                else -> ExtraSceneRenderers.drawExtraScene(
                    canvas = canvas,
                    box = contentRect,
                    visualType = beatVisualType,
                    headline = beatHeadline,
                    tagLabel = beatTag,
                    scene = activeBeatScene,
                    recipe = activeRecipe,
                    palette = effectivePalette,
                    t = beatLocalT,
                    headlineFont = headlineFont,
                    bodyFont = bodyFont,
                    monoFont = monoFont,
                    drawTagPill = ::drawSceneTagPill,
                    drawCard = ::drawGlassCard
                )
            }
            canvas.restore()
        }

        // 3.5 Procedural Atmospheric Accent FX (floating dust, embers, light leak, radar pulse, sparkles)
        ReferenceVectorArt.drawAccentFx(canvas, w, h, activeRecipe.accentFx, effectivePalette, timeSec)

        // 3.6 Optional User-Uploaded Overlay Video Layer (SCREEN / LIGHTEN / NORMAL blend!)
        if (overlayConfig != null && overlayConfig.enabled && overlayConfig.uriString != null && mediaProvider != null) {
            val ovFrame = mediaProvider.getOverlayFrameBitmap(
                config = overlayConfig,
                globalTimeSec = timeSec,
                targetMaxDim = maxOf(width, height).coerceIn(280, 480)
            )
            ReferenceSceneRenderers.drawOverlayVideoLayer(canvas, w, h, ovFrame, overlayConfig)
        }

        // 4. Story-driven transition reveal at scene start (0.40s) AND subtle mid-beat switch (0.28s)
        if (activeIndex > 0 && localT < 0.40f) {
            drawTransitionMask(canvas, w, h, scene.transition, localT / 0.40f, palette)
        } else if (inBeat2 && beatLocalT < 0.28f && assignedMedia == null) {
            drawTransitionMask(canvas, w, h, TransitionType.CROSS_FADE, beatLocalT / 0.28f, palette)
        }

        // 5. Persistent Optional News Headline Box (TV Broadcast or Newspaper style)
        val headlineBottomY = ExtraSceneRenderers.drawNewsHeadlineBox(
            canvas = canvas,
            w = w,
            h = h,
            branding = branding,
            activeHeadline = beatHeadline,
            projectTitle = projectTitle,
            palette = palette,
            timeSec = timeSec,
            headlineFont = headlineFont,
            bodyFont = bodyFont
        )

        // 6. Persistent Optional Breaking News Scrolling Marquee Ticker at bottom
        val tickerH = ExtraSceneRenderers.drawBreakingNewsTicker(
            canvas = canvas,
            w = w,
            h = h,
            branding = branding,
            scenes = scenes,
            timeSec = timeSec,
            headlineFont = headlineFont,
            bodyFont = bodyFont
        )

        // 7. Kinetic Bengali Word-Synced Captions (lifted cleanly above Breaking Ticker if ON)
        if (branding.showCaptions) {
            drawKineticCaption(canvas, w, h, scene, palette, timeSec, tickerH)
        }

        // 8. Persistent Channel Branding Logo / Watermark (avoids Headline Box & Ticker)
        if (branding.enabled && (logoBitmap != null || branding.channelName.isNotBlank())) {
            drawBrandingOverlay(canvas, w, h, branding, logoBitmap, palette, headlineBottomY, tickerH)
        }

        // 9. Broadcast Top Progress Bar
        if (branding.showProgressBar && totalDurationSec > 0.1f) {
            val prog = clamp(timeSec / totalDurationSec)
            val barH = (min(w, h) * 0.0085f).coerceAtLeast(5f)
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w, 0f,
                    palette.accent, palette.secondaryAccent, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w * prog, barH, barPaint)
        }
    }

    private fun computeCamera(
        motion: CameraMotion,
        localT: Float,
        progress: Float,
        w: Float,
        h: Float
    ): Triple<Float, Float, Float> {
        return when (motion) {
            CameraMotion.PUSH_IN -> Triple(1.0f + 0.08f * progress, 0f, -h * 0.01f * progress)
            CameraMotion.PULL_OUT -> Triple(1.08f - 0.08f * progress, 0f, h * 0.01f * (1f - progress))
            CameraMotion.PAN_RIGHT -> Triple(1.04f, (progress - 0.5f) * w * 0.03f, 0f)
            CameraMotion.PAN_LEFT -> Triple(1.04f, (0.5f - progress) * w * 0.03f, 0f)
            CameraMotion.IMPACT_SHAKE -> {
                val shakeWindow = if (localT in 0.52f..0.85f) {
                    val decay = 1f - ((localT - 0.52f) / 0.33f)
                    sin(localT * 95f) * decay * min(w, h) * 0.012f
                } else 0f
                Triple(1.02f + 0.04f * progress, shakeWindow, shakeWindow * 0.6f)
            }
        }
    }

    private fun drawEmptyBackdrop(canvas: Canvas, w: Float, h: Float, palette: CategoryPalette, t: Float) {
        drawAtmosphere(canvas, w, h, palette, BackdropStyle.BROADCAST_GRID, t, 0)
        val u = min(w, h) / 1000f
        val title = createTextPaint(headlineFont, 58f * u, palette.accent)
        val sub = createTextPaint(bodyFont, 34f * u, palette.textMuted)
        canvas.drawText("AutoCut Studio", w / 2f, h * 0.46f, title)
        canvas.drawText("স্ক্রিপ্ট বা SRT যোগ করে প্রিভিউ দেখুন", w / 2f, h * 0.54f, sub)
    }

    private fun drawAtmosphere(
        canvas: Canvas,
        w: Float,
        h: Float,
        palette: CategoryPalette,
        backdrop: BackdropStyle,
        t: Float,
        sceneIdx: Int
    ) {
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                palette.bgTop, palette.bgBottom, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Subtle atmospheric radial spotlight shifted by scene index for variety
        val spotX = w * (0.3f + 0.4f * ((sceneIdx % 3) / 2f))
        val spotY = h * 0.25f
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                spotX, spotY, (maxOf(w, h) * 0.65f).coerceAtLeast(1f),
                Color.argb(if (palette.isLightPaper) 35 else 45, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent)),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, glowPaint)

        // Render one of 12 dynamic modular procedural backdrop patterns
        UniversalPropArtist.drawBackdropPattern(canvas, w, h, backdrop, palette, t)
    }

    private fun drawSceneTagPill(canvas: Canvas, cx: Float, cy: Float, label: String, palette: CategoryPalette, u: Float, anim: Float) {
        val scale = easeOutBack(anim)
        if (scale <= 0.01f) return
        val txtPaint = createTextPaint(bodyFont, 32f * u, if (palette.isLightPaper) Color.WHITE else palette.bgBottom)
        txtPaint.isFakeBoldText = true
        val padX = 34f * u
        val pillW = txtPaint.measureText(label) + padX * 2f
        val pillH = 56f * u
        val rect = RectF(-pillW / 2f, -pillH / 2f, pillW / 2f, pillH / 2f)

        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent }
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, bg)
        canvas.drawText(label, 0f, txtPaint.textSize * 0.34f, txtPaint)
        canvas.restore()
    }

    private fun drawGlassCard(canvas: Canvas, rect: RectF, radius: Float, palette: CategoryPalette, accentBorder: Boolean = false) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.cardSurface
            alpha = if (palette.isLightPaper) 245 else 225
        }
        canvas.drawRoundRect(rect, radius, radius, fill)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (accentBorder) 4f else 2f
            color = if (accentBorder) palette.accent else if (palette.isLightPaper) Color.argb(40, 0, 0, 0) else Color.argb(38, 255, 255, 255)
        }
        canvas.drawRoundRect(rect, radius, radius, stroke)
    }

    private fun drawHeroHeadlineScene(
        canvas: Canvas,
        box: RectF,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float
    ) {
        val u = min(box.width(), box.height()) / 900f
        val cx = box.centerX()

        drawSceneTagPill(canvas, cx, box.top + 60f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.45f))

        // If cue matched a concrete subject, render it cleanly above headline; if abstract, stay pure editorial typography!
        val hasProp = recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE
        if (hasProp) {
            val pop = easeOutBack(phase(t, 0.14f, 0.45f))
            ExtraSceneRenderers.drawPropHeroVisual(
                canvas, cx, box.top + 220f * u, 0.72f * u * pop, recipe, t, palette, u
            )
        } else {
            val lineP = easeOutCubic(phase(t, 0.15f, 0.6f))
            val lineW = box.width() * 0.42f * lineP
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.secondaryAccent
                strokeWidth = 10f * u
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawLine(cx - lineW / 2f, box.top + 125f * u, cx + lineW / 2f, box.top + 125f * u, linePaint)
        }

        // Hero kinetic headline card
        val cardP = easeOutBack(phase(t, 0.2f, 0.55f))
        val cardCenterY = if (hasProp) box.centerY() + 100f * u else box.centerY() - 20f * u
        val cardHalfH = if (hasProp) 128f * u else 160f * u
        val cardRect = RectF(box.left + 20f * u, cardCenterY - cardHalfH, box.right - 20f * u, cardCenterY + cardHalfH)
        canvas.save()
        canvas.translate(cx, cardRect.centerY())
        canvas.scale(0.85f + 0.15f * cardP, 0.85f + 0.15f * cardP)
        canvas.translate(-cx, -cardRect.centerY())
        drawGlassCard(canvas, cardRect, 34f * u, palette, accentBorder = true)

        val headPaint = createTextPaint(headlineFont, if (hasProp) 58f * u else 70f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, cx, cardRect.centerY(), cardRect.width() - 60f * u, headPaint, maxLines = 3)
        canvas.restore()

        // Staggered keyword badges beneath headline
        val chips = scene.keywords.take(3)
        if (chips.isNotEmpty()) {
            val chipY = (cardRect.bottom + 80f * u).coerceAtMost(box.bottom - 44f * u)
            val spacing = box.width() / chips.size.coerceAtLeast(1)
            chips.forEachIndexed { idx, kw ->
                val cp = easeOutBack(phase(t, 0.55f + idx * 0.22f, 0.45f))
                if (cp > 0.02f) {
                    val chipCx = box.left + spacing * (idx + 0.5f)
                    val chipW = (spacing * 0.84f).coerceAtMost(260f * u)
                    val chipH = 74f * u
                    canvas.save()
                    canvas.translate(chipCx, chipY)
                    canvas.scale(cp, cp)
                    drawGlassCard(canvas, RectF(-chipW / 2f, -chipH / 2f, chipW / 2f, chipH / 2f), chipH / 2f, palette)
                    val kp = createTextPaint(bodyFont, 32f * u, palette.accent)
                    kp.isFakeBoldText = true
                    canvas.drawText(kw.take(14), 0f, kp.textSize * 0.34f, kp)
                    canvas.restore()
                }
            }
        }
    }

    private fun drawBigCounterScene(canvas: Canvas, box: RectF, scene: VideoScene, palette: CategoryPalette, t: Float, isLandscape: Boolean) {
        val u = min(box.width(), box.height()) / 900f
        val cx = box.centerX()
        val target = scene.detectedNumber ?: 100L
        val countProg = easeOutCubic(phase(t, 0.2f, (scene.durationSec * 0.55f).coerceIn(1.0f, 3.0f)))
        val currentVal = (target * countProg).roundToLong()

        drawSceneTagPill(canvas, cx, box.top + 56f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val numY = if (isLandscape) box.centerY() - 50f * u else box.top + box.height() * 0.30f
        val numSize = if (target >= 10000) 145f * u else 210f * u
        val pulse = 1f + if (countProg < 0.99f) 0.03f * sin(t * 18f) else 0f

        canvas.save()
        canvas.translate(cx, numY)
        canvas.scale(pulse, pulse)
        val numPaint = createTextPaint(headlineFont, numSize, palette.accent)
        val strokePaint = createTextPaint(headlineFont, numSize, palette.bgBottom).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f * u
        }
        val bnStr = StoryboardEngine.toBengaliNumber(currentVal)
        canvas.drawText(bnStr, 0f, numSize * 0.32f, strokePaint)
        canvas.drawText(bnStr, 0f, numSize * 0.32f, numPaint)
        canvas.restore()

        val labelPaint = createTextPaint(headlineFont, 50f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, cx, numY + 135f * u, box.width() * 0.88f, labelPaint, maxLines = 2)

        // Calendar / milestone hit grid below (inspired by Scene 1 of user's HTML!)
        val cols = 6
        val rows = if (isLandscape) 2 else 3
        val totalCells = cols * rows
        val gridW = min(box.width() * 0.86f, 680f * u)
        val gap = 12f * u
        val cellSize = ((gridW - gap * (cols - 1)) / cols).coerceAtMost(90f * u)
        val startX = cx - (cellSize * cols + gap * (cols - 1)) / 2f
        val startY = (numY + 215f * u).coerceAtMost(box.bottom - rows * (cellSize + gap) - 10f * u)

        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cellNumPaint = createTextPaint(bodyFont, cellSize * 0.44f, palette.textMuted)
        cellNumPaint.isFakeBoldText = true

        for (i in 0 until totalCells) {
            val r = i / cols
            val c = i % cols
            val x = startX + c * (cellSize + gap)
            val y = startY + r * (cellSize + gap)
            val hitDelay = 0.45f + i * 0.12f
            val hitP = easeOutBack(phase(t, hitDelay, 0.35f))
            val isHit = t >= hitDelay

            cellPaint.color = if (isHit) palette.secondaryAccent else palette.cardSurface
            canvas.save()
            canvas.translate(x + cellSize / 2f, y + cellSize / 2f)
            if (isHit) canvas.scale(0.85f + 0.15f * hitP, 0.85f + 0.15f * hitP)
            canvas.drawRoundRect(
                RectF(-cellSize / 2f, -cellSize / 2f, cellSize / 2f, cellSize / 2f),
                cellSize * 0.22f,
                cellSize * 0.22f,
                cellPaint
            )
            cellNumPaint.color = if (isHit) Color.WHITE else palette.textMuted
            canvas.drawText(StoryboardEngine.toBengaliNumber((i + 1).toLong()), 0f, cellNumPaint.textSize * 0.35f, cellNumPaint)
            canvas.restore()
        }
    }

    private fun drawStatCardsScene(canvas: Canvas, box: RectF, scene: VideoScene, palette: CategoryPalette, t: Float, isLandscape: Boolean) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val items: List<Pair<String, String>> = if (scene.secondaryNumbers.size >= 2) {
            scene.secondaryNumbers.take(4).map { (num, lbl) ->
                val cur = (num * easeOutCubic(phase(t, 0.35f, 1.4f))).roundToLong()
                StoryboardEngine.toBengaliNumber(cur) to lbl
            }
        } else {
            val kws = scene.keywords.ifEmpty { listOf(scene.headline) }.take(4)
            kws.mapIndexed { i, kw -> StoryboardEngine.toBengaliNumber((i + 1).toLong()) to kw }
        }

        val cols = if (isLandscape || items.size >= 3) 2 else 1
        val rows = ((items.size + cols - 1) / cols).coerceAtLeast(1)
        val topArea = box.top + 125f * u
        val availH = (box.bottom - topArea).coerceAtLeast(200f * u)
        val gap = 24f * u
        val cardW = (box.width() - gap * (cols - 1)) / cols
        val cardH = ((availH - gap * (rows - 1)) / rows).coerceAtMost(320f * u)

        items.forEachIndexed { idx, (bigVal, label) ->
            val r = idx / cols
            val c = idx % cols
            val left = box.left + c * (cardW + gap)
            val top = topArea + r * (cardH + gap)
            val anim = easeOutBack(phase(t, 0.18f + idx * 0.2f, 0.5f))
            val slideY = (1f - anim) * 70f * u

            val rect = RectF(left, top + slideY, left + cardW, top + cardH + slideY)
            drawGlassCard(canvas, rect, 28f * u, palette)

            // Big metric text
            val valPaint = createTextPaint(headlineFont, (cardH * 0.34f).coerceAtMost(96f * u), palette.accent)
            canvas.drawText(bigVal, rect.centerX(), rect.top + cardH * 0.46f, valPaint)

            // Subtitle text
            val lblPaint = createTextPaint(bodyFont, (cardH * 0.14f).coerceAtMost(36f * u), palette.textPrimary)
            lblPaint.isFakeBoldText = true
            drawWrappedCenteredText(canvas, label, rect.centerX(), rect.top + cardH * 0.72f, cardW - 32f * u, lblPaint, maxLines = 2)

            // Animated bottom bar
            val barProg = easeOutCubic(phase(t, 0.4f + idx * 0.2f, 0.9f))
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(rect.left, 0f, rect.right, 0f, palette.secondaryAccent, palette.accent, Shader.TileMode.CLAMP)
            }
            val barRect = RectF(rect.left + 12f * u, rect.bottom - 14f * u, rect.left + 12f * u + (rect.width() - 24f * u) * barProg, rect.bottom - 4f * u)
            canvas.drawRoundRect(barRect, 6f * u, 6f * u, barPaint)
        }
    }

    private fun drawMapRadarScene(canvas: Canvas, box: RectF, scene: VideoScene, palette: CategoryPalette, t: Float, isLandscape: Boolean) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val headPaint = createTextPaint(headlineFont, 50f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, box.centerX(), box.top + 145f * u, box.width() * 0.92f, headPaint, maxLines = 2)

        val mapRect = RectF(
            box.left + 14f * u,
            box.top + 225f * u,
            box.right - 14f * u,
            box.bottom - 20f * u
        )
        drawGlassCard(canvas, mapRect, 34f * u, palette, accentBorder = true)

        canvas.save()
        val clip = Path().apply { addRoundRect(mapRect, 34f * u, 34f * u, Path.Direction.CW) }
        canvas.clipPath(clip)

        // Stylized topographic map contours & radar circles
        val radarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * u
            color = Color.argb(65, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
        }
        val mapCx = mapRect.centerX()
        val mapCy = mapRect.centerY()
        val maxR = min(mapRect.width(), mapRect.height()) * 0.46f
        for (ring in 1..4) {
            canvas.drawCircle(mapCx, mapCy, maxR * (ring / 4f), radarPaint)
        }
        // Rotating radar sweep line
        val sweepA = (t * 90f) * (PI / 180.0)
        radarPaint.color = Color.argb(140, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
        radarPaint.strokeWidth = 4f * u
        canvas.drawLine(mapCx, mapCy, mapCx + (cos(sweepA) * maxR).toFloat(), mapCy + (sin(sweepA) * maxR).toFloat(), radarPaint)

        // Pulsing expanding ring
        val pulseProg = (t * 0.8f) % 1f
        val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f * u
            color = palette.secondaryAccent
            alpha = ((1f - pulseProg) * 180).toInt()
        }
        canvas.drawCircle(mapCx, mapCy, maxR * pulseProg, pulsePaint)

        // Drop pins for detected locations (or keywords)
        val pins = scene.locationLabels.ifEmpty { scene.keywords.take(3).ifEmpty { listOf("ঘটনাস্থল") } }
        val pinCoords = listOf(
            Pair(0.28f, 0.34f),
            Pair(0.70f, 0.38f),
            Pair(0.36f, 0.70f),
            Pair(0.68f, 0.72f)
        )

        // Dotted animated route connecting pins
        if (pins.size >= 2) {
            for (i in 0 until min(pins.size, pinCoords.size) - 1) {
                val p1 = pinCoords[i]
                val p2 = pinCoords[i + 1]
                drawDashedRoute(
                    canvas,
                    mapRect.left + mapRect.width() * p1.first,
                    mapRect.top + mapRect.height() * p1.second,
                    mapRect.left + mapRect.width() * p2.first,
                    mapRect.top + mapRect.height() * p2.second,
                    t, palette.accent, 5f * u
                )
            }
        }

        pins.take(4).forEachIndexed { idx, label ->
            val (rx, ry) = pinCoords[idx % pinCoords.size]
            val px = mapRect.left + mapRect.width() * rx
            val py = mapRect.top + mapRect.height() * ry
            val dropP = easeOutBack(phase(t, 0.3f + idx * 0.35f, 0.45f))
            if (dropP > 0.01f) {
                val dropOffsetY = (1f - dropP) * -100f * u
                val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                pinPaint.color = Color.argb(65, Color.red(palette.secondaryAccent), Color.green(palette.secondaryAccent), Color.blue(palette.secondaryAccent))
                canvas.drawCircle(px, py + dropOffsetY, 34f * u, pinPaint)
                pinPaint.color = palette.secondaryAccent
                canvas.drawCircle(px, py + dropOffsetY, 18f * u, pinPaint)
                pinPaint.color = Color.WHITE
                canvas.drawCircle(px, py + dropOffsetY, 7f * u, pinPaint)

                // Pin label chip
                val lblPaint = createTextPaint(bodyFont, 30f * u, Color.WHITE)
                lblPaint.isFakeBoldText = true
                val lw = lblPaint.measureText(label) + 28f * u
                val lh = 48f * u
                val chipRect = RectF(px - lw / 2f, py + dropOffsetY + 26f * u, px + lw / 2f, py + dropOffsetY + 26f * u + lh)
                pinPaint.color = Color.argb(215, 8, 12, 22)
                canvas.drawRoundRect(chipRect, 14f * u, 14f * u, pinPaint)
                canvas.drawText(label, chipRect.centerX(), chipRect.centerY() + lblPaint.textSize * 0.34f, lblPaint)
            }
        }

        canvas.restore()
    }

    private fun drawFlagDiplomacyScene(canvas: Canvas, box: RectF, scene: VideoScene, palette: CategoryPalette, t: Float, isLandscape: Boolean) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val headPaint = createTextPaint(headlineFont, 58f * u, palette.accent)
        drawWrappedCenteredText(canvas, scene.headline, box.centerX(), box.top + 165f * u, box.width() * 0.9f, headPaint, maxLines = 2)

        val flags = scene.flagCodes.ifEmpty { listOf("bd", "pk") }
        val slideA = easeOutCubic(phase(t, 0.2f, 0.7f))
        val slideB = easeOutCubic(phase(t, 0.35f, 0.7f))
        val flagW = (box.width() * if (isLandscape) 0.25f else 0.36f).coerceAtMost(320f * u)
        val flagH = flagW * 0.65f
        val flagY = box.centerY() + 10f * u

        val leftX = box.left + box.width() * 0.25f - (1f - slideA) * 280f * u
        val rightX = box.left + box.width() * 0.75f + (1f - slideB) * 280f * u

        // Connecting glowing diplomacy beam
        val beamP = easeOutCubic(phase(t, 0.75f, 0.8f))
        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            strokeWidth = (8f + 10f * beamP) * u
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(leftX + flagW * 0.55f, flagY, leftX + flagW * 0.55f + (rightX - leftX - flagW * 1.1f) * beamP, flagY, beamPaint)

        drawFlag(canvas, flags[0], leftX, flagY, flagW, flagH, t)
        if (flags.size >= 2) {
            drawFlag(canvas, flags[1], rightX, flagY, flagW, flagH, t)
        }
        if (flags.size >= 3) {
            val topFlagP = easeOutBack(phase(t, 0.6f, 0.55f))
            if (topFlagP > 0.01f) {
                drawFlag(canvas, flags[2], box.centerX(), flagY - flagH * 1.15f, flagW * 0.85f * topFlagP, flagH * 0.85f * topFlagP, t)
            }
        }

        // Bottom topic cards
        val topics = scene.keywords.take(2)
        if (topics.isNotEmpty()) {
            val cardY = flagY + flagH * 0.95f
            topics.forEachIndexed { i, kw ->
                val cp = easeOutBack(phase(t, 0.9f + i * 0.25f, 0.45f))
                if (cp > 0.01f) {
                    val cx = box.left + box.width() * (if (topics.size == 1) 0.5f else if (i == 0) 0.27f else 0.73f)
                    val cw = box.width() * 0.42f
                    val ch = 96f * u
                    canvas.save()
                    canvas.translate(cx, cardY)
                    canvas.scale(cp, cp)
                    drawGlassCard(canvas, RectF(-cw / 2f, -ch / 2f, cw / 2f, ch / 2f), 24f * u, palette, accentBorder = true)
                    val tp = createTextPaint(bodyFont, 36f * u, palette.textPrimary)
                    tp.isFakeBoldText = true
                    canvas.drawText(kw, 0f, tp.textSize * 0.34f, tp)
                    canvas.restore()
                }
            }
        }
    }

    private fun drawStampVerdictScene(canvas: Canvas, box: RectF, scene: VideoScene, palette: CategoryPalette, t: Float) {
        val u = min(box.width(), box.height()) / 900f
        val cx = box.centerX()

        drawSceneTagPill(canvas, cx, box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        // Official document / newspaper clipping backdrop
        val docRect = RectF(box.left + 36f * u, box.top + 130f * u, box.right - 36f * u, box.bottom - 50f * u)
        drawGlassCard(canvas, docRect, 30f * u, palette)

        val headPaint = createTextPaint(headlineFont, 58f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, cx, docRect.top + 135f * u, docRect.width() - 60f * u, headPaint, maxLines = 3)

        // Stylized report lines
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(45, Color.red(palette.textMuted), Color.green(palette.textMuted), Color.blue(palette.textMuted))
        }
        for (i in 0 until 4) {
            val ly = docRect.top + 280f * u + i * 38f * u
            val lw = docRect.width() * (if (i == 3) 0.55f else 0.78f)
            canvas.drawRoundRect(RectF(cx - lw / 2f, ly, cx + lw / 2f, ly + 16f * u), 8f * u, 8f * u, linePaint)
        }

        // Slamming rubber stamp!
        val stampText = scene.stampText ?: "চূড়ান্ত"
        val stampP = phase(t, 0.48f, 0.35f)
        if (stampP > 0f) {
            val scale = if (stampP < 1f) 2.3f - 1.3f * easeOutCubic(stampP) else 1f
            val alpha = (clamp(stampP * 1.4f) * 255).toInt()
            val stampPaint = createTextPaint(headlineFont, 88f * u, palette.secondaryAccent).apply { this.alpha = alpha }
            val sw = (stampPaint.measureText(stampText) + 96f * u).coerceAtMost(docRect.width() * 0.88f)
            val sh = 148f * u

            canvas.save()
            canvas.translate(cx, docRect.centerY() + 120f * u)
            canvas.rotate(-12f)
            canvas.scale(scale, scale)

            val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.secondaryAccent
                this.alpha = alpha
                style = Paint.Style.STROKE
                strokeWidth = 12f * u
            }
            val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.secondaryAccent
                this.alpha = (alpha * 0.14f).toInt()
            }
            val sr = RectF(-sw / 2f, -sh / 2f, sw / 2f, sh / 2f)
            canvas.drawRoundRect(sr, 22f * u, 22f * u, bg)
            canvas.drawRoundRect(sr, 22f * u, 22f * u, border)
            canvas.drawText(stampText, 0f, stampPaint.textSize * 0.32f, stampPaint)
            canvas.restore()
        }
    }

    private fun drawTransportActionScene(
        canvas: Canvas,
        box: RectF,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        isLandscape: Boolean
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val headPaint = createTextPaint(headlineFont, 56f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, box.centerX(), box.top + 160f * u, box.width() * 0.9f, headPaint, maxLines = 2)

        val moveP = easeInOutCubic(clamp(t / scene.durationSec))
        val prop = recipe.primaryProp

        val customGroundOrWater = prop in setOf(
            VisualPropId.TRAIN_METRO, VisualPropId.PASSENGER_BUS, VisualPropId.MOTORCYCLE,
            VisualPropId.BRIDGE_HIGHWAY, VisualPropId.BOAT_LAUNCH, VisualPropId.FIRE_TRUCK,
            VisualPropId.POLICE_CAR, VisualPropId.AMBULANCE
        )

        if (customGroundOrWater) {
            // Dedicated road/rail/water highway stage with the exact matched vehicle moving smoothly!
            val roadY = box.centerY() + 145f * u
            val roadBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (prop == VisualPropId.BOAT_LAUNCH) 0xFF0E7490.toInt() else 0xFF334155.toInt()
            }
            canvas.drawRoundRect(RectF(box.left + 12f * u, roadY, box.right - 12f * u, roadY + 70f * u), 18f * u, 18f * u, roadBg)
            drawDashedRoute(canvas, box.left + 32f * u, roadY + 35f * u, box.right - 32f * u, roadY + 35f * u, t * 2f, palette.accent, 6f * u)

            val vx = if (prop == VisualPropId.BRIDGE_HIGHWAY) box.centerX() else box.left + box.width() * (0.22f + 0.56f * moveP)
            val vy = if (prop == VisualPropId.BRIDGE_HIGHWAY) box.centerY() + 65f * u else roadY - 58f * u + sin(t * 7f) * 3f * u
            UniversalPropArtist.drawProp(canvas, prop, vx, vy, 1.25f * u, t, palette.accent, palette.secondaryAccent)
            ExtraSceneRenderers.drawSecondaryPropBadge(canvas, box.right - 95f * u, box.top + 260f * u, recipe, t, palette, u)
            return
        }

        // Sky flight path & airplane (when AIRPLANE or generic dual transport)
        if (prop != VisualPropId.CARGO_SHIP) {
            val planeX = box.left + box.width() * (0.12f + 0.76f * moveP)
            val planeY = box.centerY() - 90f * u - sin(PI * moveP).toFloat() * 110f * u
            drawDashedRoute(canvas, box.left + 40f * u, box.centerY() - 80f * u, box.right - 40f * u, box.centerY() - 80f * u, t, palette.accent, 5f * u)
            drawAirplane(canvas, planeX, planeY, -10f + 20f * moveP, 0.85f * u)
        }

        // Animated sea waves & ship (when CARGO_SHIP or generic dual transport)
        if (prop != VisualPropId.AIRPLANE) {
            val waveY = box.bottom - 140f * u
            val wavePath = Path().apply {
                moveTo(box.left, waveY)
                var x = box.left
                while (x <= box.right + 20f) {
                    lineTo(x, waveY + sin(x * 0.02f + t * 3.5f) * 14f * u)
                    x += 24f * u
                }
                lineTo(box.right, box.bottom)
                lineTo(box.left, box.bottom)
                close()
            }
            val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF1D8FA3.toInt()
                alpha = 180
            }
            canvas.drawPath(wavePath, wavePaint)

            val shipX = box.left + box.width() * (0.18f + 0.64f * moveP)
            drawShip(canvas, shipX, waveY - 38f * u + sin(t * 3.2f) * 7f * u, 0.92f * u)
        }

        // Rotating industrial gears accent in corner
        drawGear(canvas, box.right - 120f * u, box.centerY() + 90f * u, 52f * u, t * 55f, palette.accent, palette.bgBottom)
        drawGear(canvas, box.right - 48f * u, box.centerY() + 148f * u, 34f * u, -t * 85f, palette.secondaryAccent, palette.bgBottom)
    }

    private fun drawBuildingEventScene(
        canvas: Canvas,
        box: RectF,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        isLandscape: Boolean
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val bScale = easeOutBack(phase(t, 0.15f, 0.6f)) * 0.95f * u
        val bCy = if (isLandscape) box.centerY() + 25f * u else box.centerY() - 40f * u
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.PARLIAMENT_PALACE) {
            ExtraSceneRenderers.drawPropHeroVisual(canvas, box.centerX(), bCy, bScale * 1.1f, recipe, t, palette, u)
        } else {
            drawBuilding(canvas, box.centerX(), bCy + 20f * u, bScale, 0xFFE9D8A6.toInt(), palette.accent)
            ExtraSceneRenderers.drawSecondaryPropBadge(canvas, box.right - 95f * u, box.top + 195f * u, recipe, t, palette, u)
        }

        // Info card sliding up in foreground
        val cardP = easeOutCubic(phase(t, 0.45f, 0.55f))
        val cardW = box.width() * 0.9f
        val cardH = 165f * u
        val cardTop = box.bottom - cardH - 16f * u + (1f - cardP) * 100f * u
        val rect = RectF(box.centerX() - cardW / 2f, cardTop, box.centerX() + cardW / 2f, cardTop + cardH)
        drawGlassCard(canvas, rect, 28f * u, palette, accentBorder = true)

        val headPaint = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, rect.centerX(), rect.centerY(), rect.width() - 48f * u, headPaint, maxLines = 2)
    }

    private fun drawFinancialFlowScene(
        canvas: Canvas,
        box: RectF,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        isLandscape: Boolean
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        // Visual Storytelling: Customer -> Flowing Money -> Focal Bank/Commodity Node -> Split Result
        val leftNodeX = box.left + box.width() * 0.22f
        val rightNodeX = box.left + box.width() * 0.78f
        val midY = box.centerY() - 30f * u

        // Left wallet/customer node
        val leftCard = RectF(leftNodeX - 135f * u, midY - 105f * u, leftNodeX + 135f * u, midY + 105f * u)
        drawGlassCard(canvas, leftCard, 28f * u, palette)
        val amountStr = scene.detectedNumber?.let { StoryboardEngine.toBengaliNumber((it * easeOutCubic(phase(t, 0.25f, 1.5f))).roundToLong()) } ?: "৳ ১০০%"
        val amtPaint = createTextPaint(headlineFont, 54f * u, palette.accent)
        canvas.drawText(amountStr, leftCard.centerX(), leftCard.centerY() - 8f * u, amtPaint)
        val subPaint = createTextPaint(bodyFont, 28f * u, palette.textMuted)
        canvas.drawText("প্রবাহ / মূলধন", leftCard.centerX(), leftCard.centerY() + 48f * u, subPaint)

        // Right bank / commodity / growth node
        val rightCard = RectF(rightNodeX - 135f * u, midY - 105f * u, rightNodeX + 135f * u, midY + 105f * u)
        drawGlassCard(canvas, rightCard, 28f * u, palette, accentBorder = true)
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.BANK_VAULT && recipe.primaryProp != VisualPropId.BANKNOTE_FLOW) {
            UniversalPropArtist.drawProp(
                canvas, recipe.primaryProp, rightCard.centerX(), rightCard.centerY(), 0.72f * u, t, palette.accent, palette.secondaryAccent
            )
        } else {
            drawBuilding(canvas, rightCard.centerX(), rightCard.centerY() + 18f * u, 0.34f * u, palette.accent, palette.secondaryAccent)
        }

        // Flowing banknotes traveling across
        for (i in 0 until 4) {
            val flow = ((t * 0.65f + i * 0.25f) % 1f)
            val bx = leftCard.right + (rightCard.left - leftCard.right) * flow
            val by = midY - sin(flow * PI).toFloat() * 65f * u
            drawBanknote(canvas, bx, by, 72f * u, 42f * u, (flow - 0.5f) * 28f)
        }

        // Animated profit split bar at bottom
        val barTop = midY + 170f * u
        val barRect = RectF(box.left + 30f * u, barTop, box.right - 30f * u, barTop + 44f * u)
        val fillP = easeOutCubic(phase(t, 0.6f, 1.2f))
        val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.cardSurface }
        canvas.drawRoundRect(barRect, 22f * u, 22f * u, barBg)
        val barFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent }
        canvas.drawRoundRect(RectF(barRect.left, barRect.top, barRect.left + barRect.width() * 0.72f * fillP, barRect.bottom), 22f * u, 22f * u, barFill)

        val headPaint = createTextPaint(headlineFont, 46f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, box.centerX(), barRect.bottom + 85f * u, box.width() * 0.9f, headPaint, maxLines = 2)
    }

    private fun drawTimelineFlowScene(canvas: Canvas, box: RectF, scene: VideoScene, palette: CategoryPalette, t: Float, isLandscape: Boolean) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val node1 = RectF(box.left + 28f * u, box.top + 125f * u, box.right - 28f * u, box.top + 315f * u)
        val p1 = easeOutCubic(phase(t, 0.15f, 0.55f))
        canvas.save()
        canvas.translate(0f, (1f - p1) * 50f * u)
        drawGlassCard(canvas, node1, 28f * u, palette)
        val headPaint = createTextPaint(headlineFont, 46f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, node1.centerX(), node1.centerY(), node1.width() - 48f * u, headPaint, maxLines = 2)
        canvas.restore()

        // Animated connecting downward arrow
        val arrowP = easeOutCubic(phase(t, 0.55f, 0.6f))
        val arrowTop = node1.bottom + 18f * u
        val arrowBottom = arrowTop + 90f * u * arrowP
        val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            strokeWidth = 8f * u
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(box.centerX(), arrowTop, box.centerX(), arrowBottom, arrowPaint)
        if (arrowP > 0.7f) {
            canvas.drawLine(box.centerX() - 18f * u, arrowBottom - 20f * u, box.centerX(), arrowBottom, arrowPaint)
            canvas.drawLine(box.centerX() + 18f * u, arrowBottom - 20f * u, box.centerX(), arrowBottom, arrowPaint)
        }

        // Result card with rising sparkline chart & ticking clock
        val node2 = RectF(box.left + 28f * u, node1.bottom + 125f * u, box.right - 28f * u, box.bottom - 30f * u)
        drawGlassCard(canvas, node2, 28f * u, palette, accentBorder = true)

        // Rising sparkline inside node2
        val sparkP = easeOutCubic(phase(t, 0.9f, 1.4f))
        val sparkPath = Path()
        val pts = listOf(0.05f to 0.82f, 0.25f to 0.74f, 0.45f to 0.62f, 0.65f to 0.36f, 0.88f to 0.18f)
        pts.forEachIndexed { idx, (rx, ry) ->
            val sx = node2.left + 32f * u + (node2.width() - 210f * u) * rx * sparkP
            val sy = node2.top + 32f * u + (node2.height() - 64f * u) * ry
            if (idx == 0) sparkPath.moveTo(sx, sy) else sparkPath.lineTo(sx, sy)
        }
        val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryAccent
            style = Paint.Style.STROKE
            strokeWidth = 9f * u
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(sparkPath, sparkPaint)

        // Ticking documentary clock on right side of node2
        val clockR = min(node2.height() * 0.33f, 78f * u)
        drawClock(canvas, node2.right - clockR - 36f * u, node2.centerY(), clockR, t, palette.accent, palette.bgBottom)
    }

    private fun drawComicSpeakerScene(
        canvas: Canvas,
        box: RectF,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        localT: Float,
        globalT: Float,
        isLandscape: Boolean
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(localT, 0.05f, 0.4f))

        val isSpeaking = scene.words.any { globalT in it.startSec..it.endSec }

        val charX = if (isLandscape) box.left + box.width() * 0.24f else box.centerX() - 150f * u
        val charY = if (isLandscape) box.centerY() + 60f * u else box.bottom - 190f * u
        val pop = easeOutBack(phase(localT, 0.1f, 0.5f))
        drawExplainerCharacter(
            canvas = canvas,
            cx = charX,
            cy = charY,
            scale = 1.15f * u * pop,
            t = localT,
            isSpeaking = isSpeaking,
            shirtColor = palette.secondaryAccent,
            outlineColor = if (palette.isLightPaper) 0xFF1B1918.toInt() else Color.WHITE
        )

        // Floating topic/reaction prop badge next to the character if literally matched
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.SPEAKER_CHARACTER) {
            val badgeX = if (isLandscape) charX + 125f * u else box.centerX() + 140f * u
            val badgeY = if (isLandscape) charY - 120f * u else charY - 10f * u
            val rPop = easeOutBack(phase(localT, 0.22f, 0.45f))
            UniversalPropArtist.drawProp(canvas, recipe.primaryProp, badgeX, badgeY, 0.85f * u * rPop, localT, palette.accent, palette.secondaryAccent)
        }

        // Comic speech bubble with headline
        val bubbleRect = if (isLandscape) {
            RectF(box.left + box.width() * 0.42f, box.top + 130f * u, box.right - 20f * u, box.bottom - 60f * u)
        } else {
            RectF(box.left + 26f * u, box.top + 125f * u, box.right - 26f * u, charY - 135f * u)
        }
        val bPop = easeOutBack(phase(localT, 0.28f, 0.48f))
        canvas.save()
        canvas.translate(bubbleRect.centerX(), bubbleRect.centerY())
        canvas.scale(bPop, bPop)
        canvas.translate(-bubbleRect.centerX(), -bubbleRect.centerY())
        drawGlassCard(canvas, bubbleRect, 36f * u, palette, accentBorder = true)

        val headPaint = createTextPaint(headlineFont, 54f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, bubbleRect.centerX(), bubbleRect.centerY(), bubbleRect.width() - 56f * u, headPaint, maxLines = 3)
        canvas.restore()
    }

    private fun drawIslamicArchScene(
        canvas: Canvas,
        box: RectF,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val archW = min(box.width() * 0.82f, 640f * u)
        val archH = min(box.height() * 0.72f, 700f * u)
        drawIslamicArch(canvas, box.centerX(), box.centerY() + 40f * u, archW, archH, palette.accent, t)

        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.ISLAMIC_STAR_ARCH) {
            val pop = easeOutBack(phase(t, 0.16f, 0.48f))
            UniversalPropArtist.drawProp(
                canvas, recipe.primaryProp, box.centerX(), box.centerY() - 85f * u, 0.82f * u * pop, t, palette.accent, palette.secondaryAccent
            )
        }

        val p = easeOutCubic(phase(t, 0.25f, 0.65f))
        val headPaint = createTextPaint(headlineFont, 54f * u, palette.textPrimary).apply {
            alpha = (p * 255).toInt()
        }
        drawWrappedCenteredText(canvas, scene.headline, box.centerX(), box.centerY() + 110f * u, archW * 0.82f, headPaint, maxLines = 3)
    }

    private fun drawSportsArenaScene(
        canvas: Canvas,
        box: RectF,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawSceneTagPill(canvas, box.centerX(), box.top + 54f * u, scene.tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        // Stadium pitch arc
        val fieldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            style = Paint.Style.STROKE
            strokeWidth = 5f * u
            alpha = 90
        }
        canvas.drawOval(RectF(box.left + 40f * u, box.centerY() + 20f * u, box.right - 40f * u, box.bottom - 20f * u), fieldPaint)
        canvas.drawCircle(box.centerX(), box.centerY() + 180f * u, 70f * u, fieldPaint)

        // Glowing scoreboard card
        val board = RectF(box.left + 32f * u, box.top + 135f * u, box.right - 32f * u, box.centerY() + 45f * u)
        drawGlassCard(canvas, board, 30f * u, palette, accentBorder = true)

        if (scene.detectedNumber != null) {
            val num = (scene.detectedNumber * easeOutCubic(phase(t, 0.2f, 1.2f))).roundToLong()
            val numP = createTextPaint(headlineFont, 110f * u, palette.accent)
            canvas.drawText(StoryboardEngine.toBengaliNumber(num), board.centerX(), board.centerY() - 25f * u, numP)
            val hp = createTextPaint(bodyFont, 40f * u, palette.textPrimary)
            hp.isFakeBoldText = true
            drawWrappedCenteredText(canvas, scene.headline, board.centerX(), board.centerY() + 72f * u, board.width() - 48f * u, hp, maxLines = 2)
        } else {
            val hp = createTextPaint(headlineFont, 54f * u, palette.textPrimary)
            drawWrappedCenteredText(canvas, scene.headline, board.centerX(), board.centerY(), board.width() - 48f * u, hp, maxLines = 3)
        }

        // Literal sports prop (cricket bat/ball, football, trophy, stadium) animated on the pitch!
        val sportsProp = if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE) {
            recipe.primaryProp
        } else {
            VisualPropId.TROPHY_MEDAL
        }
        val spPop = easeOutBack(phase(t, 0.22f, 0.48f))
        UniversalPropArtist.drawProp(
            canvas, sportsProp, box.centerX(), box.centerY() + 175f * u, 0.95f * u * spPop, t, palette.accent, palette.secondaryAccent
        )
    }

    private fun drawClosingShieldScene(canvas: Canvas, box: RectF, scene: VideoScene, palette: CategoryPalette, t: Float) {
        val u = min(box.width(), box.height()) / 900f
        val cx = box.centerX()

        val shieldPop = easeOutBack(phase(t, 0.1f, 0.55f))
        drawShield(canvas, cx, box.top + 190f * u, 115f * u * shieldPop, palette.accent, palette.cardSurface)

        val headPaint = createTextPaint(headlineFont, 58f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, scene.headline, cx, box.centerY() + 30f * u, box.width() * 0.9f, headPaint, maxLines = 2)

        // Staggered support chips (inspired by Scene 6 of user's HTML!)
        val chips = scene.keywords.take(3).ifEmpty { listOf("সাবস্ক্রাইব", "শেয়ার করুন") }
        val chipY = box.bottom - 115f * u
        val spacing = box.width() / chips.size.coerceAtLeast(1)
        chips.forEachIndexed { idx, chip ->
            val cp = easeOutBack(phase(t, 0.65f + idx * 0.28f, 0.45f))
            if (cp > 0.01f) {
                val chipCx = box.left + spacing * (idx + 0.5f)
                val chipW = (spacing * 0.85f).coerceAtMost(270f * u)
                val chipH = 74f * u
                canvas.save()
                canvas.translate(chipCx, chipY)
                canvas.scale(cp, cp)
                drawGlassCard(canvas, RectF(-chipW / 2f, -chipH / 2f, chipW / 2f, chipH / 2f), chipH / 2f, palette, accentBorder = true)
                val tp = createTextPaint(bodyFont, 32f * u, palette.accent)
                tp.isFakeBoldText = true
                canvas.drawText(chip.take(14), 0f, tp.textSize * 0.34f, tp)
                canvas.restore()
            }
        }
    }

    private fun drawTransitionMask(
        canvas: Canvas,
        w: Float,
        h: Float,
        transition: TransitionType,
        rawProgress: Float,
        palette: CategoryPalette
    ) {
        val p = easeInOutCubic(rawProgress)
        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.bgBottom }
        when (transition) {
            TransitionType.WIPE_LEFT -> {
                canvas.drawRect(w * p, 0f, w, h, maskPaint)
                val edge = Paint().apply { color = palette.accent }
                canvas.drawRect(w * p - 6f, 0f, w * p + 6f, h, edge)
            }
            TransitionType.SLIDE_UP -> {
                canvas.drawRect(0f, 0f, w, h * (1f - p), maskPaint)
            }
            TransitionType.IRIS_REVEAL -> {
                val r = maxOf(w, h) * 0.85f * p
                val path = Path().apply {
                    addRect(0f, 0f, w, h, Path.Direction.CW)
                    addCircle(w / 2f, h / 2f, r, Path.Direction.CCW)
                }
                canvas.drawPath(path, maskPaint)
            }
            TransitionType.ZOOM_THROUGH, TransitionType.CROSS_FADE -> {
                maskPaint.alpha = ((1f - p) * 210).toInt()
                canvas.drawRect(0f, 0f, w, h, maskPaint)
            }
        }
    }

    /**
     * Kinetic Bengali Captions — animates whole words (never splitting Bengali conjuncts/matras)
     * with high-contrast dark stroke and bright active-word highlight pill.
     */
    private fun drawKineticCaption(
        canvas: Canvas,
        w: Float,
        h: Float,
        scene: VideoScene,
        palette: CategoryPalette,
        timeSec: Float,
        bottomTickerReserve: Float = 0f
    ) {
        val u = min(w, h) / 1000f
        val capBottom = if (bottomTickerReserve > 0f) h - bottomTickerReserve - 12f * u else h * 0.945f
        val capMin = min(72f, h * 0.14f).coerceAtLeast(18f)
        val capMax = maxOf(capMin, 195f * u)
        val capH = (h * 0.145f).coerceIn(capMin, capMax)
        val capBox = RectF(w * 0.055f, capBottom - capH, w * 0.945f, capBottom)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(208, 6, 10, 18)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(capBox, 26f * u, 26f * u, bgPaint)
        canvas.drawRoundRect(capBox, 26f * u, 26f * u, borderPaint)

        // Find active word window (~5-7 words centered around the currently spoken word)
        val words = scene.words
        if (words.isEmpty()) {
            val txt = createTextPaint(bodyFont, (38f * u).coerceIn(10f, 48f), Color.WHITE)
            drawWrappedCenteredText(canvas, scene.fullText, capBox.centerX(), capBox.centerY(), capBox.width() - 40f * u, txt, maxLines = 2)
            return
        }

        val activeIdx = words.indexOfFirst { timeSec in it.startSec..it.endSec }
            .takeIf { it >= 0 }
            ?: words.indexOfLast { timeSec >= it.startSec }.coerceAtLeast(0)

        val windowSize = 6
        val pageStart = (activeIdx / windowSize) * windowSize
        val pageWords = words.subList(pageStart, min(pageStart + windowSize, words.size))

        val fontSize = (42f * u).coerceIn(11f, 52f)
        val normalPaint = createTextPaint(bodyFont, fontSize, Color.WHITE, Paint.Align.LEFT).apply { isFakeBoldText = true }
        val activePaint = createTextPaint(bodyFont, fontSize * 1.06f, palette.accent, Paint.Align.LEFT).apply { isFakeBoldText = true }
        val spaceW = normalPaint.measureText(" ")

        // Layout words across 1 or 2 centered lines
        val maxLineW = capBox.width() - 52f * u
        val lines = mutableListOf<MutableList<Int>>()
        var curLine = mutableListOf<Int>()
        var curW = 0f
        pageWords.forEachIndexed { localI, tw ->
            val ww = normalPaint.measureText(tw.text)
            if (curLine.isNotEmpty() && curW + spaceW + ww > maxLineW && lines.isEmpty()) {
                lines.add(curLine)
                curLine = mutableListOf(localI)
                curW = ww
            } else {
                if (curLine.isNotEmpty()) curW += spaceW
                curLine.add(localI)
                curW += ww
            }
        }
        if (curLine.isNotEmpty()) lines.add(curLine)

        val lineH = fontSize * 1.48f
        val baseY = capBox.centerY() - ((lines.size - 1) * lineH) / 2f + fontSize * 0.34f
        val highlightBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
        }

        lines.forEachIndexed { lineIdx, wordIndices ->
            val totalW = wordIndices.sumOf { normalPaint.measureText(pageWords[it].text).toDouble() }.toFloat() +
                spaceW * (wordIndices.size - 1).coerceAtLeast(0)
            var cursorX = capBox.centerX() - totalW / 2f
            val y = baseY + lineIdx * lineH

            wordIndices.forEach { wLocalIdx ->
                val word = pageWords[wLocalIdx]
                val isCurrent = (pageStart + wLocalIdx) == activeIdx
                val paint = if (isCurrent) activePaint else normalPaint
                val ww = normalPaint.measureText(word.text)
                if (isCurrent) {
                    canvas.drawRoundRect(
                        RectF(cursorX - 8f * u, y - fontSize * 0.92f, cursorX + ww + 8f * u, y + fontSize * 0.28f),
                        10f * u, 10f * u, highlightBg
                    )
                }
                canvas.drawText(word.text, cursorX, y, paint)
                cursorX += ww + spaceW
            }
        }
    }

    private fun drawBrandingOverlay(
        canvas: Canvas,
        w: Float,
        h: Float,
        branding: BrandingConfig,
        logoBitmap: Bitmap?,
        palette: CategoryPalette,
        headlineBottomY: Float = 0f,
        bottomTickerReserve: Float = 0f
    ) {
        val u = min(w, h) / 1000f
        val margin = 34f * u
        val logoSize = 94f * u * branding.scale.coerceIn(0.6f, 1.6f)
        val alphaInt = (branding.opacity.coerceIn(0.2f, 1f) * 255).toInt()

        val namePaint = createTextPaint(monoFont, 26f * u * branding.scale.coerceIn(0.75f, 1.3f), Color.WHITE, Paint.Align.LEFT).apply {
            alpha = alphaInt
            isFakeBoldText = true
        }
        val textW = if (branding.channelName.isNotBlank()) namePaint.measureText(branding.channelName) + 20f * u else 0f
        val totalW = (if (logoBitmap != null) logoSize else 0f) + textW + 24f * u
        val totalH = maxOf(logoSize, 52f * u)

        val left = when (branding.position) {
            LogoPosition.TOP_LEFT, LogoPosition.BOTTOM_LEFT -> margin
            LogoPosition.TOP_RIGHT, LogoPosition.BOTTOM_RIGHT -> w - margin - totalW
        }
        val top = when (branding.position) {
            LogoPosition.TOP_LEFT, LogoPosition.TOP_RIGHT -> {
                if (headlineBottomY > 0f) headlineBottomY + 14f * u else margin + 12f * u
            }
            LogoPosition.BOTTOM_LEFT, LogoPosition.BOTTOM_RIGHT -> {
                val baseBottom = if (branding.showCaptions) {
                    (h * 0.77f - bottomTickerReserve)
                } else {
                    (h - bottomTickerReserve - margin)
                }
                baseBottom - totalH - 12f * u
            }
        }

        val pillRect = RectF(left, top, left + totalW, top + totalH)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((alphaInt * 0.48f).toInt(), 8, 12, 22)
        }
        canvas.drawRoundRect(pillRect, totalH * 0.28f, totalH * 0.28f, bg)

        var xCursor = left + 12f * u
        if (logoBitmap != null && !logoBitmap.isRecycled) {
            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = alphaInt }
            val dst = RectF(xCursor, pillRect.centerY() - logoSize * 0.42f, xCursor + logoSize * 0.84f, pillRect.centerY() + logoSize * 0.42f)
            val clipPath = Path().apply { addRoundRect(dst, logoSize * 0.18f, logoSize * 0.18f, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(logoBitmap, null, dst, bmpPaint)
            canvas.restore()
            xCursor += logoSize * 0.94f
        }
        if (branding.channelName.isNotBlank()) {
            canvas.drawText(branding.channelName, xCursor, pillRect.centerY() + namePaint.textSize * 0.34f, namePaint)
        }
    }
}
