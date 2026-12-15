package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.engine.SceneVectorArt.createTextPaint
import com.example.engine.SceneVectorArt.drawDashedRoute
import com.example.engine.SceneVectorArt.drawGear
import com.example.engine.SceneVectorArt.drawShield
import com.example.engine.SceneVectorArt.drawWrappedCenteredText
import com.example.engine.SceneVectorArt.easeOutBack
import com.example.engine.SceneVectorArt.easeOutCubic
import com.example.engine.SceneVectorArt.phase
import com.example.model.BrandingConfig
import com.example.model.CategoryPalette
import com.example.model.NewsOverlayStyle
import com.example.model.SceneVisualRecipe
import com.example.model.SceneVisualType
import com.example.model.VideoScene
import com.example.model.VisualPropId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * Modular domain-accurate scene renderers (12 specialized scenes) +
 * Persistent Global News Headline Box (TV Broadcast & Newspaper Clipping styles) +
 * Persistent Breaking News Scrolling Marquee Ticker.
 */
internal object ExtraSceneRenderers {

    fun drawExtraScene(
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
        monoFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        when (visualType) {
            SceneVisualType.SOURCE_VERIFICATION -> drawSourceVerification(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, bodyFont, drawTagPill, drawCard
            )
            SceneVisualType.POLICE_INVESTIGATION -> drawPoliceInvestigation(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, bodyFont, drawTagPill, drawCard
            )
            SceneVisualType.HEALTH_HOSPITAL -> drawHealthHospital(
                canvas, box, headline, tagLabel, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            SceneVisualType.COURT_VERDICT -> drawCourtVerdict(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            SceneVisualType.PROTEST_CROWD -> drawProtestCrowdScene(
                canvas, box, headline, tagLabel, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            SceneVisualType.EDUCATION_SCHOLARSHIP -> drawEducationScene(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            SceneVisualType.WEATHER_DISASTER -> drawWeatherDisasterScene(
                canvas, box, headline, tagLabel, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            SceneVisualType.TECH_DIGITAL -> drawTechDigitalScene(
                canvas, box, headline, tagLabel, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            SceneVisualType.MARKET_PRICE -> drawMarketPriceScene(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, bodyFont, drawTagPill, drawCard
            )
            SceneVisualType.MYSTERY_SPOTLIGHT -> drawMysterySpotlightScene(
                canvas, box, headline, tagLabel, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            SceneVisualType.WAR_TACTICAL -> drawWarTacticalScene(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, bodyFont, drawTagPill, drawCard
            )
            SceneVisualType.DIPLOMACY_ENVELOPE -> drawDiplomacyEnvelopeScene(
                canvas, box, headline, tagLabel, scene, recipe, palette, t, headlineFont, drawTagPill, drawCard
            )
            else -> ReferenceSceneRenderers.drawReferenceScene(
                canvas = canvas,
                box = box,
                visualType = visualType,
                headline = headline,
                tagLabel = tagLabel,
                scene = scene,
                recipe = recipe,
                palette = palette,
                t = t,
                headlineFont = headlineFont,
                bodyFont = bodyFont,
                drawTagPill = drawTagPill,
                drawCard = drawCard
            )
        }
    }

    /**
     * Renders the exact literal primary prop in a glowing editorial stage, plus an optional
     * floating secondary prop badge when two concepts appear in the same Bengali cue.
     */
    fun drawPropHeroVisual(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        scale: Float,
        recipe: SceneVisualRecipe,
        t: Float,
        palette: CategoryPalette,
        u: Float
    ) {
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(
                if (palette.isLightPaper) 28 else 42,
                Color.red(palette.accent),
                Color.green(palette.accent),
                Color.blue(palette.accent)
            )
        }
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, Color.red(palette.accent), Color.green(palette.accent), Color.blue(palette.accent))
            style = Paint.Style.STROKE
            strokeWidth = 3f * u
        }
        val haloR = 135f * scale
        val pulse = 1f + 0.04f * sin(t * 3.4f)
        canvas.drawCircle(cx, cy, haloR * pulse, haloPaint)
        canvas.drawCircle(cx, cy, haloR * 1.12f, ringPaint)

        UniversalPropArtist.drawProp(
            canvas = canvas,
            prop = recipe.primaryProp,
            cx = cx,
            cy = cy,
            scale = scale * 1.15f,
            t = t,
            accent = palette.accent,
            secondary = palette.secondaryAccent
        )

        drawSecondaryPropBadge(canvas, cx + 155f * u, cy - 82f * u, recipe, t, palette, u)
    }

    fun drawSecondaryPropBadge(
        canvas: Canvas,
        bx: Float,
        by: Float,
        recipe: SceneVisualRecipe,
        t: Float,
        palette: CategoryPalette,
        u: Float
    ) {
        val sec = recipe.secondaryProp ?: return
        if (sec == VisualPropId.NONE || sec == recipe.primaryProp) return
        val pop = easeOutBack(phase(t, 0.35f, 0.45f))
        if (pop <= 0.05f) return

        canvas.save()
        canvas.translate(bx, by + sin(t * 2.8f) * 6f * u)
        canvas.scale(pop, pop)
        val badgeR = 54f * u
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.cardSurface
            alpha = 235
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryAccent
            style = Paint.Style.STROKE
            strokeWidth = 3.2f * u
        }
        canvas.drawCircle(0f, 0f, badgeR, bg)
        canvas.drawCircle(0f, 0f, badgeR, stroke)
        UniversalPropArtist.drawProp(
            canvas = canvas,
            prop = sec,
            cx = 0f,
            cy = 0f,
            scale = 0.44f * u,
            t = t,
            accent = palette.secondaryAccent,
            secondary = palette.accent
        )
        canvas.restore()
    }

    private fun drawSourceVerification(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val sources = scene.keywords.take(3).ifEmpty { listOf("সংবাদ প্রতিবেদন", "তথ্যসূত্র", "যাচাইকৃত রিপোর্ট") }
        val startY = box.top + 135f * u
        val cardH = 128f * u
        val gap = 22f * u

        sources.forEachIndexed { idx, src ->
            val anim = easeOutCubic(phase(t, 0.16f + idx * 0.22f, 0.48f))
            val slideX = (1f - anim) * (if (idx % 2 == 0) -140f else 140f) * u
            val rect = RectF(box.left + 26f * u + slideX, startY + idx * (cardH + gap), box.right - 26f * u + slideX, startY + idx * (cardH + gap) + cardH)
            drawCard(canvas, rect, 24f * u, palette, idx == 0)

            // Numbered badge on left
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent }
            canvas.drawCircle(rect.left + 58f * u, rect.centerY(), 30f * u, badgePaint)
            val numP = createTextPaint(headlineFont, 34f * u, palette.bgBottom)
            canvas.drawText(StoryboardEngine.toBengaliNumber((idx + 1).toLong()), rect.left + 58f * u, rect.centerY() + 12f * u, numP)

            val txtP = createTextPaint(bodyFont, 40f * u, palette.textPrimary, Paint.Align.LEFT).apply { isFakeBoldText = true }
            canvas.drawText(src, rect.left + 108f * u, rect.centerY() + 14f * u, txtP)
        }

        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE) {
            UniversalPropArtist.drawProp(
                canvas, recipe.primaryProp, box.right - 88f * u, box.top + 88f * u, 0.5f * u, t, palette.accent, palette.secondaryAccent
            )
        }

        val bottomY = box.bottom - 100f * u
        val hp = createTextPaint(headlineFont, 48f * u, palette.accent)
        drawWrappedCenteredText(canvas, headline, box.centerX(), bottomY, box.width() * 0.88f, hp, maxLines = 2)
    }

    private fun drawPoliceInvestigation(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val pop = easeOutBack(phase(t, 0.12f, 0.5f))
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.POLICE_SIREN) {
            drawPropHeroVisual(canvas, box.centerX(), box.centerY() - 95f * u, 1.05f * u * pop, recipe, t, palette, u)
        } else {
            ExtraVectorProps.drawPoliceBeaconAndBadge(canvas, box.centerX(), box.centerY() - 95f * u, 1.35f * u * pop, t)
            drawSecondaryPropBadge(canvas, box.centerX() + 165f * u, box.centerY() - 165f * u, recipe, t, palette, u)
        }

        // Caution police tape bar
        val tapeY = box.centerY() + 110f * u
        val tapeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFACC15.toInt() }
        canvas.drawRect(box.left, tapeY - 22f * u, box.right, tapeY + 22f * u, tapeBg)
        val tapeTxt = createTextPaint(bodyFont, 26f * u, 0xFF111827.toInt()).apply { isFakeBoldText = true }
        val tapeLabel = scene.stampText?.let { "সতর্কতা · $it · তদন্ত চলমান" }
            ?: if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE) "সতর্কতা · ${recipe.primaryProp.labelBn} · ব্রেকিং"
            else "পুলিশি তদন্ত · সতর্কতা · ব্রেকিং"
        canvas.drawText(tapeLabel, box.centerX(), tapeY + 9f * u, tapeTxt)

        val card = RectF(box.left + 20f * u, tapeY + 42f * u, box.right - 20f * u, box.bottom - 14f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 42f * u, hp, maxLines = 2)
    }

    private fun drawHealthHospital(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val pop = easeOutBack(phase(t, 0.12f, 0.5f))
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE &&
            recipe.primaryProp != VisualPropId.HOSPITAL_BUILDING && recipe.primaryProp != VisualPropId.AMBULANCE
        ) {
            drawPropHeroVisual(canvas, box.centerX(), box.centerY() - 75f * u, 1.05f * u * pop, recipe, t, palette, u)
        } else {
            ExtraVectorProps.drawHospitalAndAmbulance(canvas, box.centerX(), box.centerY() - 70f * u, 1.25f * u * pop, t, palette.accent)
            drawSecondaryPropBadge(canvas, box.centerX() + 165f * u, box.centerY() - 150f * u, recipe, t, palette, u)
        }

        // Animated ECG heartbeat wave across middle
        val ecgY = box.centerY() + 100f * u
        val ecgPath = Path()
        val steps = 40
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val x = box.left + 24f * u + (box.width() - 48f * u) * frac
            val phaseShift = ((frac * 3f - t * 1.1f) % 1f + 1f) % 1f
            val spike = when {
                phaseShift in 0.44f..0.48f -> -46f * u
                phaseShift in 0.48f..0.52f -> 30f * u
                phaseShift in 0.52f..0.56f -> -16f * u
                else -> 0f
            }
            if (i == 0) ecgPath.moveTo(x, ecgY + spike) else ecgPath.lineTo(x, ecgY + spike)
        }
        val ecgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF34D399.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 6f * u
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(ecgPath, ecgPaint)

        val card = RectF(box.left + 20f * u, ecgY + 42f * u, box.right - 20f * u, box.bottom - 14f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 42f * u, hp, maxLines = 2)
    }

    private fun drawCourtVerdict(
        canvas: Canvas,
        box: RectF,
        headline: String,
        tagLabel: String,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val pop = easeOutBack(phase(t, 0.14f, 0.5f))
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE &&
            recipe.primaryProp != VisualPropId.JUSTICE_SCALES && recipe.primaryProp != VisualPropId.JUDGE_GAVEL
        ) {
            drawPropHeroVisual(canvas, box.centerX(), box.centerY() - 75f * u, 1.08f * u * pop, recipe, t, palette, u)
        } else {
            ExtraVectorProps.drawJusticeScalesAndGavel(canvas, box.centerX(), box.centerY() - 75f * u, 1.25f * u * pop, t, palette.accent)
            drawSecondaryPropBadge(canvas, box.centerX() + 165f * u, box.centerY() - 155f * u, recipe, t, palette, u)
        }

        val card = RectF(box.left + 22f * u, box.bottom - 200f * u, box.right - 22f * u, box.bottom - 18f * u)
        drawCard(canvas, card, 28f * u, palette, true)
        val hp = createTextPaint(headlineFont, 50f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 48f * u, hp, maxLines = 2)
    }

    private fun drawProtestCrowdScene(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val card = RectF(box.left + 22f * u, box.top + 120f * u, box.right - 22f * u, box.top + 285f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)

        val pop = easeOutCubic(phase(t, 0.18f, 0.55f))
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE &&
            recipe.primaryProp != VisualPropId.CROWD_PUBLIC && recipe.primaryProp != VisualPropId.PROTEST_MEGAPHONE
        ) {
            drawPropHeroVisual(canvas, box.centerX(), box.bottom - 195f * u, 1.05f * u * pop, recipe, t, palette, u)
        } else {
            ExtraVectorProps.drawProtestCrowd(
                canvas, box.centerX(), box.bottom - 180f * u + (1f - pop) * 70f * u,
                1.28f * u, t, palette.accent, palette.secondaryAccent
            )
            drawSecondaryPropBadge(canvas, box.right - 95f * u, box.bottom - 245f * u, recipe, t, palette, u)
        }
    }

    private fun drawEducationScene(
        canvas: Canvas,
        box: RectF,
        headline: String,
        tagLabel: String,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val pop = easeOutBack(phase(t, 0.12f, 0.52f))
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.GRADUATION_CAP) {
            drawPropHeroVisual(canvas, box.centerX(), box.centerY() - 90f * u, 1.05f * u * pop, recipe, t, palette, u)
        } else {
            ExtraVectorProps.drawGraduationCapAndBooks(canvas, box.centerX(), box.centerY() - 90f * u, 1.25f * u * pop, t, palette.accent)
            drawSecondaryPropBadge(canvas, box.centerX() + 165f * u, box.centerY() - 165f * u, recipe, t, palette, u)
        }

        if (scene.detectedNumber != null) {
            val cur = (scene.detectedNumber * easeOutCubic(phase(t, 0.25f, 1.3f))).roundToLong()
            val numP = createTextPaint(headlineFont, 92f * u, palette.accent)
            canvas.drawText(StoryboardEngine.toBengaliNumber(cur), box.centerX(), box.centerY() + 100f * u, numP)
        }

        val card = RectF(box.left + 22f * u, box.bottom - 185f * u, box.right - 22f * u, box.bottom - 16f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    private fun drawWeatherDisasterScene(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val pop = easeOutCubic(phase(t, 0.1f, 0.5f))
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE &&
            recipe.primaryProp != VisualPropId.STORM_LIGHTNING && recipe.primaryProp != VisualPropId.FLOOD_WAVES
        ) {
            // Literal disaster/nature prop: fire flames, fire truck, earthquake, heatwave sun, trees, water!
            drawPropHeroVisual(canvas, box.centerX(), box.centerY() - 75f * u, 1.12f * u * pop, recipe, t, palette, u)
        } else {
            ExtraVectorProps.drawStormAndFlood(canvas, box.centerX(), box.centerY() - 75f * u, 1.35f * u * pop, t, palette.accent)
            drawSecondaryPropBadge(canvas, box.centerX() + 165f * u, box.centerY() - 165f * u, recipe, t, palette, u)
        }

        val card = RectF(box.left + 22f * u, box.bottom - 190f * u, box.right - 22f * u, box.bottom - 16f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    private fun drawTechDigitalScene(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val pop = easeOutBack(phase(t, 0.12f, 0.5f))
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.SMARTPHONE_APP) {
            // Literal tech/media prop: AI brain, viral YouTube play, satellite, Wi-Fi, cyber lock, laptop, broadcast tower!
            drawPropHeroVisual(canvas, box.centerX(), box.centerY() - 70f * u, 1.1f * u * pop, recipe, t, palette, u)
        } else {
            ExtraVectorProps.drawSmartphoneAndNodes(
                canvas, box.centerX(), box.centerY() - 70f * u, 1.2f * u * pop, t, palette.accent, palette.secondaryAccent
            )
            drawSecondaryPropBadge(canvas, box.centerX() + 165f * u, box.centerY() - 155f * u, recipe, t, palette, u)
        }

        val card = RectF(box.left + 22f * u, box.bottom - 190f * u, box.right - 22f * u, box.bottom - 16f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    private fun drawMarketPriceScene(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val chartRect = RectF(box.left + 22f * u, box.top + 125f * u, box.right - 22f * u, box.bottom - 205f * u)
        drawCard(canvas, chartRect, 28f * u, palette, true)

        // Animated rising/fluctuating bar chart
        val bars = listOf(0.38f, 0.54f, 0.46f, 0.72f, 0.64f, 0.88f)
        val barAreaW = chartRect.width() - 100f * u
        val barW = barAreaW / (bars.size * 1.6f)
        val step = barAreaW / bars.size
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        bars.forEachIndexed { idx, ratio ->
            val anim = easeOutCubic(phase(t, 0.15f + idx * 0.14f, 0.65f))
            val bh = (chartRect.height() - 120f * u) * ratio * anim
            val bx = chartRect.left + 50f * u + idx * step + (step - barW) / 2f
            barPaint.color = if (idx == bars.lastIndex) palette.secondaryAccent else palette.accent
            canvas.drawRoundRect(RectF(bx, chartRect.bottom - 38f * u - bh, bx + barW, chartRect.bottom - 38f * u), 10f * u, 10f * u, barPaint)
        }

        // Literal market/agriculture/energy prop prominently overlaid on upper-left of chart card
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE) {
            val pop = easeOutBack(phase(t, 0.18f, 0.45f))
            val badgeCx = chartRect.left + 115f * u
            val badgeCy = chartRect.top + 108f * u
            val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(215, Color.red(palette.bgBottom), Color.green(palette.bgBottom), Color.blue(palette.bgBottom))
            }
            canvas.drawCircle(badgeCx, badgeCy, 76f * u * pop, badgeBg)
            UniversalPropArtist.drawProp(
                canvas, recipe.primaryProp, badgeCx, badgeCy, 0.68f * u * pop, t, palette.accent, palette.secondaryAccent
            )
            drawSecondaryPropBadge(canvas, chartRect.right - 84f * u, chartRect.top + 84f * u, recipe, t, palette, u)
        } else {
            drawGear(canvas, chartRect.right - 72f * u, chartRect.top + 72f * u, 38f * u, t * 55f, palette.accent, palette.cardSurface)
        }

        val card = RectF(box.left + 22f * u, box.bottom - 185f * u, box.right - 22f * u, box.bottom - 16f * u)
        drawCard(canvas, card, 26f * u, palette, false)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    private fun drawMysterySpotlightScene(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val pop = easeOutBack(phase(t, 0.12f, 0.5f))
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.MAGNIFIER_CLUE) {
            drawPropHeroVisual(canvas, box.centerX(), box.centerY() - 75f * u, 1.08f * u * pop, recipe, t, palette, u)
        } else {
            ExtraVectorProps.drawMysteryMagnifier(
                canvas, box.centerX(), box.centerY() - 75f * u, 1.3f * u * pop, t, palette.accent, palette.secondaryAccent
            )
            drawSecondaryPropBadge(canvas, box.centerX() + 165f * u, box.centerY() - 155f * u, recipe, t, palette, u)
        }

        val card = RectF(box.left + 22f * u, box.bottom - 190f * u, box.right - 22f * u, box.bottom - 16f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    private fun drawWarTacticalScene(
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
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        val radarBox = RectF(box.left + 20f * u, box.top + 120f * u, box.right - 20f * u, box.bottom - 205f * u)
        drawCard(canvas, radarBox, 28f * u, palette, true)

        val cx = radarBox.centerX()
        val cy = radarBox.centerY()
        val rMax = min(radarBox.width(), radarBox.height()) * 0.42f
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(80, Color.red(palette.secondaryAccent), Color.green(palette.secondaryAccent), Color.blue(palette.secondaryAccent))
            style = Paint.Style.STROKE
            strokeWidth = 3f * u
        }
        for (i in 1..3) canvas.drawCircle(cx, cy, rMax * (i / 3f), ringP)

        // Sweeping radar hand
        val angle = (t * 110f) * PI / 180.0
        ringP.color = palette.accent
        ringP.strokeWidth = 5f * u
        canvas.drawLine(cx, cy, cx + (cos(angle) * rMax).toFloat(), cy + (sin(angle) * rMax).toFloat(), ringP)

        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.TACTICAL_RADAR) {
            val pop = easeOutBack(phase(t, 0.16f, 0.48f))
            UniversalPropArtist.drawProp(
                canvas, recipe.primaryProp, cx, cy, 0.95f * u * pop, t, palette.accent, palette.secondaryAccent
            )
            drawSecondaryPropBadge(canvas, radarBox.right - 84f * u, radarBox.top + 84f * u, recipe, t, palette, u)
        } else {
            drawDashedRoute(canvas, radarBox.left + 60f * u, cy + 50f * u, radarBox.right - 90f * u, cy - 45f * u, t, palette.secondaryAccent, 6f * u)
            drawShield(canvas, radarBox.right - 95f * u, cy - 38f * u, 52f * u, palette.accent, palette.bgBottom)
        }

        val card = RectF(box.left + 22f * u, box.bottom - 185f * u, box.right - 22f * u, box.bottom - 16f * u)
        drawCard(canvas, card, 26f * u, palette, false)
        val hp = createTextPaint(headlineFont, 48f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    private fun drawDiplomacyEnvelopeScene(
        canvas: Canvas,
        box: RectF,
        headline: String,
        tagLabel: String,
        scene: VideoScene,
        recipe: SceneVisualRecipe,
        palette: CategoryPalette,
        t: Float,
        headlineFont: Typeface,
        drawTagPill: (Canvas, Float, Float, String, CategoryPalette, Float, Float) -> Unit,
        drawCard: (Canvas, RectF, Float, CategoryPalette, Boolean) -> Unit
    ) {
        val u = min(box.width(), box.height()) / 900f
        drawTagPill(canvas, box.centerX(), box.top + 54f * u, tagLabel, palette, u, phase(t, 0.05f, 0.4f))

        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE && recipe.primaryProp != VisualPropId.SEALED_ENVELOPE) {
            val pop = easeOutBack(phase(t, 0.14f, 0.48f))
            drawPropHeroVisual(canvas, box.centerX(), box.centerY() - 75f * u, 1.08f * u * pop, recipe, t, palette, u)
        } else {
            // Flying sealed diplomatic envelopes arcing across screen
            for (i in 0 until 3) {
                val flow = ((t * 0.42f + i * 0.33f) % 1f)
                val ex = box.left + box.width() * (0.14f + 0.72f * flow)
                val ey = box.centerY() - 60f * u - sin(flow * PI).toFloat() * 115f * u
                val rot = (flow - 0.5f) * 24f
                ExtraVectorProps.drawDiplomaticEnvelope(canvas, ex, ey, 155f * u, 98f * u, rot, palette.secondaryAccent)
            }
        }

        val card = RectF(box.left + 22f * u, box.bottom - 200f * u, box.right - 22f * u, box.bottom - 18f * u)
        drawCard(canvas, card, 26f * u, palette, true)
        val hp = createTextPaint(headlineFont, 50f * u, palette.textPrimary)
        drawWrappedCenteredText(canvas, headline, card.centerX(), card.centerY(), card.width() - 44f * u, hp, maxLines = 2)
    }

    /**
     * Persistent Global News Headline Box (TV Broadcast Header OR Newspaper Clipping Masthead).
     * Returns the vertical space occupied at the top so scene layouts avoid overlapping it.
     */
    fun drawNewsHeadlineBox(
        canvas: Canvas,
        w: Float,
        h: Float,
        branding: BrandingConfig,
        activeHeadline: String,
        projectTitle: String,
        palette: CategoryPalette,
        timeSec: Float,
        headlineFont: Typeface,
        bodyFont: Typeface
    ): Float {
        if (!branding.showHeadlineBox) return 0f
        val u = min(w, h) / 1000f
        val text = branding.customHeadlineText.trim()
            .ifBlank { projectTitle.trim() }
            .ifBlank { activeHeadline }

        val topMargin = 24f * u
        val maxBoxH = (h * 0.135f).coerceAtLeast(16f)
        val boxH = (118f * u).coerceIn(min(52f, maxBoxH), maxBoxH)
        val boxRect = RectF(w * 0.04f, topMargin, w * 0.96f, topMargin + boxH)

        when (branding.headlineBoxStyle) {
            NewsOverlayStyle.TV_BROADCAST -> {
                // Sleek Broadcast Headline Box with crimson/amber accent bar & live pulse dot
                val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        boxRect.left, boxRect.top, boxRect.right, boxRect.bottom,
                        0xEC0C172B.toInt(), 0xEC162442.toInt(), Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(boxRect, 18f * u, 18f * u, bg)

                val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.accent
                    style = Paint.Style.STROKE
                    strokeWidth = 3.5f * u
                }
                canvas.drawRoundRect(boxRect, 18f * u, 18f * u, border)

                // Left live broadcast strip
                val stripW = 14f * u
                val strip = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDC2626.toInt() }
                canvas.drawRoundRect(RectF(boxRect.left, boxRect.top, boxRect.left + stripW, boxRect.bottom), 8f * u, 8f * u, strip)

                // Pulsing live dot + tag on top-left inside box
                val dotAlpha = (140 + 115 * sin(timeSec * 6f)).toInt().coerceIn(80, 255)
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(dotAlpha, 239, 68, 68) }
                canvas.drawCircle(boxRect.left + 40f * u, boxRect.centerY(), 11f * u, dotPaint)

                val headPaint = createTextPaint(headlineFont, (38f * u).coerceIn(10f, 44f), Color.WHITE, Paint.Align.CENTER)
                drawWrappedCenteredText(
                    canvas, text, boxRect.centerX() + 18f * u, boxRect.centerY(),
                    (boxRect.width() - 96f * u).coerceAtLeast(40f), headPaint, maxLines = 2
                )
            }

            NewsOverlayStyle.NEWSPAPER_CLIPPING -> {
                // Authentic Newspaper Clipping Masthead Card
                val paperBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF7F1E3.toInt() }
                canvas.drawRoundRect(boxRect, 10f * u, 10f * u, paperBg)

                val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF1F2937.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = 4f * u
                }
                canvas.drawRoundRect(boxRect, 10f * u, 10f * u, rulePaint)
                // Inner double editorial rule line
                rulePaint.strokeWidth = 1.8f * u
                canvas.drawLine(boxRect.left + 16f * u, boxRect.top + 12f * u, boxRect.right - 16f * u, boxRect.top + 12f * u, rulePaint)
                canvas.drawLine(boxRect.left + 16f * u, boxRect.bottom - 12f * u, boxRect.right - 16f * u, boxRect.bottom - 12f * u, rulePaint)

                // Red newspaper edition pill on top-left
                val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFB91C1C.toInt() }
                val tagRect = RectF(boxRect.left + 20f * u, boxRect.top + 18f * u, boxRect.left + 152f * u, boxRect.top + 48f * u)
                canvas.drawRoundRect(tagRect, 6f * u, 6f * u, tagPaint)
                val tagTxt = createTextPaint(bodyFont, (20f * u).coerceIn(8f, 24f), Color.WHITE).apply { isFakeBoldText = true }
                canvas.drawText("প্রধান সংবাদ", tagRect.centerX(), tagRect.centerY() + tagTxt.textSize * 0.34f, tagTxt)

                val inkPaint = createTextPaint(headlineFont, (38f * u).coerceIn(10f, 44f), 0xFF111827.toInt(), Paint.Align.CENTER)
                drawWrappedCenteredText(
                    canvas, text, boxRect.centerX() + 34f * u, boxRect.centerY() + 6f * u,
                    boxRect.width() - 185f * u, inkPaint, maxLines = 2
                )
            }
        }
        return boxRect.bottom
    }

    /**
     * Persistent Global Breaking News Scrolling Marquee Ticker at the very bottom.
     * Deterministically synced to timeSec so live preview and rendered MP4 match 100%.
     * Returns height consumed at the bottom so captions automatically lift above it!
     */
    fun drawBreakingNewsTicker(
        canvas: Canvas,
        w: Float,
        h: Float,
        branding: BrandingConfig,
        scenes: List<VideoScene>,
        timeSec: Float,
        headlineFont: Typeface,
        bodyFont: Typeface
    ): Float {
        if (!branding.showBreakingTicker) return 0f
        val u = min(w, h) / 1000f
        val maxTickerH = (h * 0.082f).coerceAtLeast(12f)
        val tickerH = (76f * u).coerceIn(min(36f, maxTickerH), maxTickerH)
        val top = h - tickerH
        val barRect = RectF(0f, top, w, h)

        // Dark broadcast ticker bar
        val barBg = Paint().apply { color = 0xF2121926.toInt() }
        canvas.drawRect(barRect, barBg)

        // Crisp top red/gold border line
        val topLine = Paint().apply { color = 0xFFDC2626.toInt() }
        canvas.drawRect(0f, top, w, top + (4f * u).coerceAtLeast(2f), topLine)

        // Build scrolling Bengali text (custom or auto from script scenes)
        val rawTicker = branding.breakingTickerText.trim().ifBlank {
            scenes.map { it.headline }.distinct().joinToString("   ◆   ").ifBlank { "সর্বশেষ সংবাদ ও আপডেট দেখুন" }
        }
        val loopSegment = "$rawTicker     ●     "

        val badgeLabel = branding.breakingLabel.trim().ifBlank { "ব্রেকিং নিউজ" }
        val badgeTextPaint = createTextPaint(headlineFont, (28f * u).coerceIn(9f, 34f), Color.WHITE, Paint.Align.CENTER)
        val badgeW = (badgeTextPaint.measureText(badgeLabel) + 46f * u).coerceIn(w * 0.22f, w * 0.42f)

        val scrollPaint = createTextPaint(bodyFont, (30f * u).coerceIn(10f, 36f), 0xFFF8FAFC.toInt(), Paint.Align.LEFT).apply {
            isFakeBoldText = true
        }
        val segmentW = scrollPaint.measureText(loopSegment).coerceAtLeast(200f)
        val speedPxPerSec = (145f * u).coerceAtLeast(70f)
        val scrollOffset = (timeSec * speedPxPerSec) % segmentW

        // Clip scrolling region to the right of the fixed "ব্রেকিং নিউজ" badge
        canvas.save()
        canvas.clipRect(badgeW, top, w, h)
        var drawX = w - scrollOffset
        while (drawX > badgeW - segmentW) {
            drawX -= segmentW
        }
        val textY = top + tickerH / 2f + scrollPaint.textSize * 0.34f
        while (drawX < w + segmentW) {
            canvas.drawText(loopSegment, drawX, textY, scrollPaint)
            drawX += segmentW
        }
        canvas.restore()

        // Fixed crimson Breaking News badge on the left (with angled broadcast edge)
        val badgePath = Path().apply {
            moveTo(0f, top)
            lineTo(badgeW, top)
            lineTo(badgeW - 14f * u, h)
            lineTo(0f, h)
            close()
        }
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, top, badgeW, h, 0xFFDC2626.toInt(), 0xFF991B1B.toInt(), Shader.TileMode.CLAMP)
        }
        canvas.drawPath(badgePath, badgeBg)
        canvas.drawText(badgeLabel, (badgeW - 8f * u) / 2f, top + tickerH / 2f + badgeTextPaint.textSize * 0.34f, badgeTextPaint)

        return tickerH
    }
}
