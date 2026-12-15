package com.example.model

import androidx.annotation.ColorInt

enum class AspectRatio(
    val id: String,
    val label: String,
    val subLabel: String,
    val widthRatio: Int,
    val heightRatio: Int,
    val w360: Int,
    val h360: Int,
    val w480: Int,
    val h480: Int,
    val w720: Int,
    val h720: Int,
    val w1080: Int,
    val h1080: Int
) {
    PORTRAIT_9_16("9:16", "9:16", "Reels/Shorts", 9, 16, 368, 640, 480, 848, 720, 1280, 1088, 1920),
    LANDSCAPE_16_9("16:9", "16:9", "YouTube", 16, 9, 640, 368, 848, 480, 1280, 720, 1920, 1088),
    SQUARE_1_1("1:1", "1:1", "Square", 1, 1, 368, 368, 480, 480, 720, 720, 1088, 1088),
    SOCIAL_4_5("4:5", "4:5", "Facebook", 4, 5, 368, 464, 480, 608, 720, 896, 1088, 1360);

    fun width(quality: RenderQuality): Int = when (quality) {
        RenderQuality.P360_ULTRA -> w360
        RenderQuality.P480_FAST -> w480
        RenderQuality.P720_HD -> w720
        RenderQuality.P1080_FHD -> w1080
    }

    fun height(quality: RenderQuality): Int = when (quality) {
        RenderQuality.P360_ULTRA -> h360
        RenderQuality.P480_FAST -> h480
        RenderQuality.P720_HD -> h720
        RenderQuality.P1080_FHD -> h1080
    }

    val aspectFloat: Float get() = widthRatio.toFloat() / heightRatio.toFloat()
}

enum class RenderQuality(
    val id: String,
    val labelBn: String,
    val shortLabelBn: String,
    val bitrateBps: Int,
    val fps: Int
) {
    P360_ULTRA("360p", "360p আল্ট্রা-ফাস্ট (১GB ফোন)", "360p", 1_100_000, 18),
    P480_FAST("480p", "480p লাইট ফাস্ট", "480p", 1_800_000, 18),
    P720_HD("720p", "720p এইচডি", "720p", 3_500_000, 24),
    P1080_FHD("1080p", "1080p ফুল এইচডি", "1080p", 6_000_000, 24)
}

enum class RenderSpeedMode(
    val id: String,
    val labelBn: String,
    val subLabelBn: String,
    val fps: Int
) {
    TURBO_15("turbo15", "সুপার ফাস্ট", "১৫ FPS · ২.৫× দ্রুত", 15),
    FAST_20("fast20", "টার্বো ফাস্ট", "২০ FPS · দ্রুত ও মসৃণ", 20),
    SMOOTH_24("smooth24", "সিনেমা স্মুথ", "২৪ FPS · স্ট্যান্ডার্ড", 24),
    HIGH_30("high30", "হাই ৩০ FPS", "৩০ FPS · ফুল স্মুথ", 30)
}

enum class BgmStyle(val id: String, val labelBn: String) {
    NONE("none", "বন্ধ"),
    NEWS_PULSE("news", "নিউজ পালস"),
    ISLAMIC_AMBIENT("islamic", "ইসলামিক শান্ত"),
    COMEDY_PLUCK("comedy", "ফানি / রোস্ট"),
    MOTIVATIONAL_RISE("motivational", "মোটিভেশনাল"),
    DARK_TENSION("tension", "টেনশন / ক্রাইম"),
    EXPLAINER_GROOVE("explainer", "এক্সপ্লেনার"),
    SPORTS_ENERGY("sports", "স্পোর্টস")
}

data class CategoryPalette(
    @ColorInt val bgTop: Int,
    @ColorInt val bgBottom: Int,
    @ColorInt val accent: Int,
    @ColorInt val secondaryAccent: Int,
    @ColorInt val cardSurface: Int,
    @ColorInt val textPrimary: Int,
    @ColorInt val textMuted: Int,
    val isLightPaper: Boolean = false
)

enum class VideoCategory(
    val id: String,
    val labelBn: String,
    val badgeText: String,
    val defaultBgm: BgmStyle,
    val palette: CategoryPalette
) {
    AUTO(
        id = "auto",
        labelBn = "অটো ডিটেক্ট",
        badgeText = "স্মার্ট স্টোরি",
        defaultBgm = BgmStyle.NEWS_PULSE,
        palette = CategoryPalette(
            bgTop = 0xFF14213D.toInt(),
            bgBottom = 0xFF070B14.toInt(),
            accent = 0xFFF5B942.toInt(),
            secondaryAccent = 0xFFE5484D.toInt(),
            cardSurface = 0xFF1A2742.toInt(),
            textPrimary = 0xFFF8FAFC.toInt(),
            textMuted = 0xFFB8C4DC.toInt()
        )
    ),
    NEWS(
        id = "news",
        labelBn = "নিউজ / সংবাদ",
        badgeText = "ব্রেকিং নিউজ",
        defaultBgm = BgmStyle.NEWS_PULSE,
        palette = CategoryPalette(
            bgTop = 0xFF17233D.toInt(),
            bgBottom = 0xFF06090F.toInt(),
            accent = 0xFFF5B942.toInt(),
            secondaryAccent = 0xFFE5484D.toInt(),
            cardSurface = 0xFF1B2740.toInt(),
            textPrimary = 0xFFF4F6FB.toInt(),
            textMuted = 0xFFC4CEE3.toInt()
        )
    ),
    ISLAMIC(
        id = "islamic",
        labelBn = "ইসলামিক",
        badgeText = "ইসলামিক বার্তা",
        defaultBgm = BgmStyle.ISLAMIC_AMBIENT,
        palette = CategoryPalette(
            bgTop = 0xFF06342A.toInt(),
            bgBottom = 0xFF031914.toInt(),
            accent = 0xFFEAC15B.toInt(),
            secondaryAccent = 0xFF34D399.toInt(),
            cardSurface = 0xFF0D4438.toInt(),
            textPrimary = 0xFFFAF6EB.toInt(),
            textMuted = 0xFFBFDCD2.toInt()
        )
    ),
    ROASTING_FUNNY(
        id = "roasting",
        labelBn = "রোস্টিং / ফানি",
        badgeText = "ফান ও রোস্ট",
        defaultBgm = BgmStyle.COMEDY_PLUCK,
        palette = CategoryPalette(
            bgTop = 0xFFFFF3DC.toInt(),
            bgBottom = 0xFFF6DEBA.toInt(),
            accent = 0xFFE63946.toInt(),
            secondaryAccent = 0xFFFB8500.toInt(),
            cardSurface = 0xFFFFFFFF.toInt(),
            textPrimary = 0xFF1B1918.toInt(),
            textMuted = 0xFF524B44.toInt(),
            isLightPaper = true
        )
    ),
    POLITICS(
        id = "politics",
        labelBn = "রাজনীতি",
        badgeText = "রাজনৈতিক বিশ্লেষণ",
        defaultBgm = BgmStyle.NEWS_PULSE,
        palette = CategoryPalette(
            bgTop = 0xFF101C36.toInt(),
            bgBottom = 0xFF0A1120.toInt(),
            accent = 0xFF38BDF8.toInt(),
            secondaryAccent = 0xFFF43F5E.toInt(),
            cardSurface = 0xFF192848.toInt(),
            textPrimary = 0xFFF5F7FB.toInt(),
            textMuted = 0xFFBCC9E2.toInt()
        )
    ),
    SPORTS(
        id = "sports",
        labelBn = "খেলাধুলা",
        badgeText = "স্পোর্টস আপডেট",
        defaultBgm = BgmStyle.SPORTS_ENERGY,
        palette = CategoryPalette(
            bgTop = 0xFF072F24.toInt(),
            bgBottom = 0xFF06161C.toInt(),
            accent = 0xFFA3E635.toInt(),
            secondaryAccent = 0xFFFACC15.toInt(),
            cardSurface = 0xFF103E33.toInt(),
            textPrimary = 0xFFF7FEE7.toInt(),
            textMuted = 0xFFC3DFC9.toInt()
        )
    ),
    MOTIVATIONAL(
        id = "motivational",
        labelBn = "মোটিভেশনাল",
        badgeText = "অনুপ্রেরণা",
        defaultBgm = BgmStyle.MOTIVATIONAL_RISE,
        palette = CategoryPalette(
            bgTop = 0xFF28183D.toInt(),
            bgBottom = 0xFF0E0B1A.toInt(),
            accent = 0xFFFBBF24.toInt(),
            secondaryAccent = 0xFFF97316.toInt(),
            cardSurface = 0xFF33204F.toInt(),
            textPrimary = 0xFFFFFBEB.toInt(),
            textMuted = 0xFFD9CBE8.toInt()
        )
    ),
    EDUCATIONAL(
        id = "educational",
        labelBn = "শিক্ষামূলক এক্সপ্লেনার",
        badgeText = "সহজ ব্যাখ্যা",
        defaultBgm = BgmStyle.EXPLAINER_GROOVE,
        palette = CategoryPalette(
            bgTop = 0xFF0A3342.toInt(),
            bgBottom = 0xFF061B26.toInt(),
            accent = 0xFF2DD4BF.toInt(),
            secondaryAccent = 0xFFFCD34D.toInt(),
            cardSurface = 0xFF124455.toInt(),
            textPrimary = 0xFFF0FDFA.toInt(),
            textMuted = 0xFFB7DFE3.toInt()
        )
    ),
    BUSINESS(
        id = "business",
        labelBn = "ব্যবসা ও অর্থনীতি",
        badgeText = "বিজনেস ফোকাস",
        defaultBgm = BgmStyle.EXPLAINER_GROOVE,
        palette = CategoryPalette(
            bgTop = 0xFF0E2A38.toInt(),
            bgBottom = 0xFF07131B.toInt(),
            accent = 0xFF10B981.toInt(),
            secondaryAccent = 0xFFF59E0B.toInt(),
            cardSurface = 0xFF15394A.toInt(),
            textPrimary = 0xFFECFDF5.toInt(),
            textMuted = 0xFFB5D4DB.toInt()
        )
    ),
    ACCIDENT_CRIME(
        id = "crime",
        labelBn = "দুর্ঘটনা / অপরাধ",
        badgeText = "তদন্ত রিপোর্ট",
        defaultBgm = BgmStyle.DARK_TENSION,
        palette = CategoryPalette(
            bgTop = 0xFF2B1218.toInt(),
            bgBottom = 0xFF0C0709.toInt(),
            accent = 0xFFEF4444.toInt(),
            secondaryAccent = 0xFFF59E0B.toInt(),
            cardSurface = 0xFF3A1A22.toInt(),
            textPrimary = 0xFFFFF1F2.toInt(),
            textMuted = 0xFFE2BDC4.toInt()
        )
    ),
    WAR_CONFLICT(
        id = "war",
        labelBn = "যুদ্ধ ও ভূরাজনীতি",
        badgeText = "বিশ্ব পরিস্থিতি",
        defaultBgm = BgmStyle.DARK_TENSION,
        palette = CategoryPalette(
            bgTop = 0xFF241C16.toInt(),
            bgBottom = 0xFF0A0908.toInt(),
            accent = 0xFFF97316.toInt(),
            secondaryAccent = 0xFFDC2626.toInt(),
            cardSurface = 0xFF332820.toInt(),
            textPrimary = 0xFFFFF7ED.toInt(),
            textMuted = 0xFFD9C7B8.toInt()
        )
    )
}

enum class SceneVisualType(val labelBn: String) {
    HERO_HEADLINE("ব্রেকিং শিরোনাম"),
    BIG_COUNTER("সংখ্যা কাউন্টার"),
    STAT_CARDS("তথ্য কার্ড গ্রিড"),
    MAP_RADAR("ম্যাপ ও রাডার পিন"),
    FLAG_DIPLOMACY("পতাকা ও কূটনীতি"),
    STAMP_VERDICT("সিল ও ঘোষণা"),
    TRANSPORT_ACTION("যানবাহন ও মুভমেন্ট"),
    BUILDING_EVENT("ভবন ও ঘটনাস্থল"),
    FINANCIAL_FLOW("অর্থ ও প্রবাহ"),
    TIMELINE_FLOW("ধারাবাহিক প্রবাহ"),
    COMIC_SPEAKER("কার্টুন চরিত্র ও বাবল"),
    ISLAMIC_ARCH("ইসলামিক আর্চ ও ক্যালিগ্রাফি"),
    SPORTS_ARENA("স্টেডিয়াম ও স্কোরবোর্ড"),
    CLOSING_SHIELD("উপসংহার ও ট্যাগ"),
    SOURCE_VERIFICATION("সূত্র ও যাচাই কার্ড"),
    POLICE_INVESTIGATION("পুলিশ ও তদন্ত"),
    HEALTH_HOSPITAL("হাসপাতাল ও স্বাস্থ্য"),
    COURT_VERDICT("আদালত ও রায়"),
    PROTEST_CROWD("সমাবেশ ও বিক্ষোভ"),
    EDUCATION_SCHOLARSHIP("শিক্ষা ও বৃত্তি"),
    WEATHER_DISASTER("আবহাওয়া ও দুর্যোগ"),
    TECH_DIGITAL("প্রযুক্তি ও ডিজিটাল"),
    MARKET_PRICE("বাজার দর ও কৃষি"),
    MYSTERY_SPOTLIGHT("রহস্য ও আতঙ্ক"),
    WAR_TACTICAL("প্রতিরক্ষা ও রাডার"),
    DIPLOMACY_ENVELOPE("কূটনৈতিক চিঠি ও বৈঠক"),
    BANGLADESH_MAP_TACTICAL("বাংলাদেশ ম্যাপ ও প্রতিরক্ষা"),
    GAUGE_READINESS("প্রস্তুতি / ঝুঁকি মিটার"),
    VS_COMPARISON("দুই পক্ষের তুলনা (VS)"),
    STEP_TUTORIAL_UI("টিউটোরিয়াল ও ওয়েব স্টেপ"),
    MEMORIAL_TRIBUTE("শোক ও স্মরণ (মোমবাতি)"),
    USER_MEDIA_SHOWCASE("নিজের ফুটেজ / ফটো")
}

enum class NewsOverlayStyle(val id: String, val labelBn: String) {
    TV_BROADCAST("tv", "টিভি নিউজ বক্স"),
    NEWSPAPER_CLIPPING("newspaper", "নিউজপেপার স্টাইল")
}

enum class TransitionType {
    WIPE_LEFT,
    IRIS_REVEAL,
    ZOOM_THROUGH,
    SLIDE_UP,
    CROSS_FADE
}

enum class CameraMotion {
    PUSH_IN,
    PULL_OUT,
    PAN_RIGHT,
    PAN_LEFT,
    IMPACT_SHAKE
}

enum class SfxCueType {
    WHOOSH,
    PING,
    STAMP_THUD,
    TICK,
    PAPER_SLIDE,
    BROADCAST_CHIME,
    TENSION_PULSE,
    COIN_SHIMMER,
    COMIC_POP
}

enum class LogoPosition(val id: String, val labelBn: String) {
    TOP_RIGHT("top_right", "উপরে ডানে"),
    TOP_LEFT("top_left", "উপরে বামে"),
    BOTTOM_RIGHT("bottom_right", "নিচে ডানে"),
    BOTTOM_LEFT("bottom_left", "নিচে বামে")
}

data class TimedWord(
    val text: String,
    val startSec: Float,
    val endSec: Float
)

data class TranscriptCue(
    val index: Int,
    val startSec: Float,
    val endSec: Float,
    val text: String,
    val words: List<TimedWord>
)

data class SoundEvent(
    val timeSec: Float,
    val type: SfxCueType,
    val intensity: Float = 1f
)

data class VideoScene(
    val id: Int,
    val startSec: Float,
    val endSec: Float,
    val fullText: String,
    val headline: String,
    val tagLabel: String,
    val keywords: List<String>,
    val detectedNumber: Long? = null,
    val secondaryNumbers: List<Pair<Long, String>> = emptyList(),
    val locationLabels: List<String> = emptyList(),
    val flagCodes: List<String> = emptyList(),
    val stampText: String? = null,
    val visualType: SceneVisualType,
    val secondaryVisualType: SceneVisualType? = null,
    val secondaryHeadline: String? = null,
    val secondarySplitRatio: Float = 0.52f,
    val recipe: SceneVisualRecipe = SceneVisualRecipe(),
    val secondaryRecipe: SceneVisualRecipe? = null,
    val transition: TransitionType,
    val cameraMotion: CameraMotion,
    val words: List<TimedWord>,
    val soundEvents: List<SoundEvent>,
    val assignedMediaId: String? = null
) {
    val durationSec: Float get() = (endSec - startSec).coerceAtLeast(0.5f)
}

data class BrandingConfig(
    val enabled: Boolean = true,
    val logoPath: String? = null,
    val channelName: String = "",
    val position: LogoPosition = LogoPosition.TOP_RIGHT,
    val opacity: Float = 0.85f,
    val scale: Float = 1.0f,
    val showCaptions: Boolean = true,
    val showProgressBar: Boolean = true,
    val showHeadlineBox: Boolean = false,
    val headlineBoxStyle: NewsOverlayStyle = NewsOverlayStyle.TV_BROADCAST,
    val customHeadlineText: String = "",
    val showBreakingTicker: Boolean = false,
    val breakingLabel: String = "ব্রেকিং নিউজ",
    val breakingTickerText: String = ""
)

data class AudioMixConfig(
    val bgmStyle: BgmStyle = BgmStyle.NEWS_PULSE,
    val bgmVolume: Float = 0.30f,
    val voiceVolume: Float = 1.0f,
    val sfxEnabled: Boolean = true,
    val sfxVolume: Float = 0.50f,
    val autoDucking: Boolean = true,
    val duckingDepth: Float = 0.72f
)

data class ExportedVideoItem(
    val id: String,
    val title: String,
    val filePath: String,
    val contentUri: String?,
    val durationSec: Float,
    val aspectRatioId: String,
    val createdAtMs: Long,
    val fileSizeBytes: Long,
    val qualityLabel: String = "480p"
)

sealed interface RenderProgressState {
    data object Idle : RenderProgressState
    data class Preparing(val message: String) : RenderProgressState
    data class Rendering(
        val progress: Float,
        val currentFrame: Int,
        val totalFrames: Int,
        val stageLabel: String,
        val qualityBadge: String = ""
    ) : RenderProgressState
    data class Completed(val item: ExportedVideoItem) : RenderProgressState
    data class Failed(val reason: String) : RenderProgressState
}
