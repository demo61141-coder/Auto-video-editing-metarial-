package com.example.model

import androidx.compose.ui.graphics.Color

/**
 * Pre-styled broadcast & motion-graphics studio templates featured on the Home Hub.
 * Selecting a template configures category, aspect ratio, BGM, and optional news lower-third overlays.
 */
data class StudioTemplate(
    val id: String,
    val badgeText: String,
    val badgeColor: Color,
    val cardTopTint: Color,
    val titleBn: String,
    val descriptionBn: String,
    val previewTickerText: String,
    val aspectRatio: AspectRatio,
    val category: VideoCategory,
    val bgmStyle: BgmStyle,
    val showHeadlineBox: Boolean = true,
    val showBreakingTicker: Boolean = true,
    val headlineStyle: NewsOverlayStyle = NewsOverlayStyle.TV_BROADCAST,
    val breakingLabel: String = "ব্রেকিং নিউজ",
    val demoPresetIndex: Int? = null
)

object StudioTemplateCatalog {

    val templates: List<StudioTemplate> = listOf(
        StudioTemplate(
            id = "breaking_news_24",
            badgeText = "BREAKING",
            badgeColor = Color(0xFFE11D48),
            cardTopTint = Color(0xFF3A1021),
            titleBn = "ব্রেকিং নিউজ ২৪",
            descriptionBn = "ক্রিমসন লোয়ার-থার্ড, ব্রেকিং টিকার ও দ্রুত নিউজ কাট",
            previewTickerText = "ব্রেকিং: গুরুত্বপূর্ণ সংবাদ আপডেট...",
            aspectRatio = AspectRatio.LANDSCAPE_16_9,
            category = VideoCategory.NEWS,
            bgmStyle = BgmStyle.NEWS_PULSE,
            showHeadlineBox = true,
            showBreakingTicker = true,
            headlineStyle = NewsOverlayStyle.TV_BROADCAST,
            demoPresetIndex = 0
        ),
        StudioTemplate(
            id = "prime_time_desk",
            badgeText = "PRIME TIME",
            badgeColor = Color(0xFF2563EB),
            cardTopTint = Color(0xFF102247),
            titleBn = "প্রাইম টাইম ডেস্ক",
            descriptionBn = "গভীর নেভি স্টুডিও লুক, কূটনীতি ও রাজনৈতিক বিশ্লেষণ",
            previewTickerText = "প্রাইম রিপোর্ট: বিশেষ প্রতিবেদন",
            aspectRatio = AspectRatio.LANDSCAPE_16_9,
            category = VideoCategory.POLITICS,
            bgmStyle = BgmStyle.NEWS_PULSE,
            showHeadlineBox = true,
            showBreakingTicker = true,
            headlineStyle = NewsOverlayStyle.NEWSPAPER_CLIPPING,
            demoPresetIndex = 0
        ),
        StudioTemplate(
            id = "eli5_explainer_2d",
            badgeText = "ELI5 ২ডি",
            badgeColor = Color(0xFFF59E0B),
            cardTopTint = Color(0xFF0E2B22),
            titleBn = "২ডি এক্সপ্লেইনার স্টুডিও",
            descriptionBn = "ফ্ল্যাট ভেক্টর অ্যানিমেশন, তুলনা কার্ড ও সহজ ব্যাখ্যা",
            previewTickerText = "ব্যাখ্যা: সহজ ভাষায় পুরো ঘটনা",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            category = VideoCategory.EDUCATIONAL,
            bgmStyle = BgmStyle.EXPLAINER_GROOVE,
            showHeadlineBox = false,
            showBreakingTicker = false,
            headlineStyle = NewsOverlayStyle.TV_BROADCAST,
            demoPresetIndex = 1
        ),
        StudioTemplate(
            id = "war_defense_room",
            badgeText = "WAR ROOM",
            badgeColor = Color(0xFFDC2626),
            cardTopTint = Color(0xFF2E1216),
            titleBn = "যুদ্ধ ও প্রতিরক্ষা রুম",
            descriptionBn = "ট্যাকটিক্যাল রাডার, যুদ্ধবিমান, মিসাইল ও ম্যাপ অ্যানিমেশন",
            previewTickerText = "ডিফেন্স অ্যালার্ট: সীমান্ত ও আকাশ প্রতিরক্ষা",
            aspectRatio = AspectRatio.LANDSCAPE_16_9,
            category = VideoCategory.WAR_CONFLICT,
            bgmStyle = BgmStyle.DARK_TENSION,
            showHeadlineBox = true,
            showBreakingTicker = true,
            headlineStyle = NewsOverlayStyle.TV_BROADCAST,
            breakingLabel = "ডিফেন্স আপডেট"
        ),
        StudioTemplate(
            id = "islamic_tahajjud",
            badgeText = "ISLAMIC",
            badgeColor = Color(0xFF10B981),
            cardTopTint = Color(0xFF0C2A24),
            titleBn = "ইসলামিক ওয়াজ ও রিল",
            descriptionBn = "সোনালী নূর, মসজিদ, তাহাজ্জুদ ও প্রশান্তিময় ক্যাপশন",
            previewTickerText = "ইসলামিক বার্তা: হৃদয়স্পর্শী আলোচনা",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            category = VideoCategory.ISLAMIC,
            bgmStyle = BgmStyle.ISLAMIC_AMBIENT,
            showHeadlineBox = false,
            showBreakingTicker = false,
            demoPresetIndex = 2
        ),
        StudioTemplate(
            id = "business_market",
            badgeText = "FINANCE",
            badgeColor = Color(0xFF0EA5E9),
            cardTopTint = Color(0xFF0E263D),
            titleBn = "অর্থনীতি ও ব্যবসা",
            descriptionBn = "শেয়ারবাজার চার্ট, ব্যাংক ও বাজারদর ইনফোগ্রাফিক",
            previewTickerText = "মার্কেট আপডেট: অর্থনীতি ও বাণিজ্য",
            aspectRatio = AspectRatio.LANDSCAPE_16_9,
            category = VideoCategory.BUSINESS,
            bgmStyle = BgmStyle.EXPLAINER_GROOVE,
            showHeadlineBox = true,
            showBreakingTicker = false,
            headlineStyle = NewsOverlayStyle.NEWSPAPER_CLIPPING,
            demoPresetIndex = 1
        ),
        StudioTemplate(
            id = "body_health_guide",
            badgeText = "HEALTH",
            badgeColor = Color(0xFF06B6D4),
            cardTopTint = Color(0xFF0B2938),
            titleBn = "শরীর ও স্বাস্থ্য ব্যাখ্যা",
            descriptionBn = "হাড়-জয়েন্ট, মস্তিষ্ক, হার্ট ও মেডিকেল ব্লুপ্রিন্ট",
            previewTickerText = "স্বাস্থ্য টিপস: জেনে নিন সঠিক কারণ",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            category = VideoCategory.EDUCATIONAL,
            bgmStyle = BgmStyle.EXPLAINER_GROOVE,
            showHeadlineBox = false,
            showBreakingTicker = false
        ),
        StudioTemplate(
            id = "accident_crime_alert",
            badgeText = "ALERT",
            badgeColor = Color(0xFFEF4444),
            cardTopTint = Color(0xFF381219),
            titleBn = "দুর্ঘটনা ও অপরাধ সতর্কতা",
            descriptionBn = "সড়ক দুর্ঘটনা, পুলিশ তদন্ত ও সংবেদনশীল সতর্কতা গ্রাফিক্স",
            previewTickerText = "সতর্কতা: সর্বশেষ ঘটনাস্থলের আপডেট",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            category = VideoCategory.ACCIDENT_CRIME,
            bgmStyle = BgmStyle.DARK_TENSION,
            showHeadlineBox = true,
            showBreakingTicker = true,
            breakingLabel = "জরুরি সংবাদ"
        ),
        StudioTemplate(
            id = "comedy_roast_short",
            badgeText = "ROAST",
            badgeColor = Color(0xFFF97316),
            cardTopTint = Color(0xFF381E0E),
            titleBn = "ফানি ও রোস্ট রিলস",
            descriptionBn = "কমিক সানবার্স্ট, পাঞ্চলাইন ও দ্রুত সোশ্যাল কাট",
            previewTickerText = "ফানি রিলস: আজকের সেরা কাণ্ড!",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            category = VideoCategory.ROASTING_FUNNY,
            bgmStyle = BgmStyle.COMEDY_PLUCK,
            showHeadlineBox = false,
            showBreakingTicker = false
        ),
        StudioTemplate(
            id = "sports_match_reel",
            badgeText = "SPORTS",
            badgeColor = Color(0xFF22C55E),
            cardTopTint = Color(0xFF0F2D1D),
            titleBn = "খেলাধুলা ও ম্যাচ আপডেট",
            descriptionBn = "স্টেডিয়াম লাইট, ক্রিকেট-ফুটবল ও স্কোরবোর্ড মোশন",
            previewTickerText = "স্পোর্টস ডেস্ক: আজকের ম্যাচ হাইলাইট",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            category = VideoCategory.SPORTS,
            bgmStyle = BgmStyle.SPORTS_ENERGY,
            showHeadlineBox = true,
            showBreakingTicker = false,
            breakingLabel = "স্পোর্টস নিউজ"
        ),
        StudioTemplate(
            id = "tech_ai_tutorial",
            badgeText = "TUTORIAL",
            badgeColor = Color(0xFF8B5CF6),
            cardTopTint = Color(0xFF20153C),
            titleBn = "টেক ও এআই টিউটোরিয়াল",
            descriptionBn = "ব্রাউজার UI, ধাপে ধাপে গাইড, কিউআর ও জিপিইউ গ্রাফিক্স",
            previewTickerText = "টিউটোরিয়াল: ধাপে ধাপে শিখুন",
            aspectRatio = AspectRatio.LANDSCAPE_16_9,
            category = VideoCategory.EDUCATIONAL,
            bgmStyle = BgmStyle.EXPLAINER_GROOVE,
            showHeadlineBox = false,
            showBreakingTicker = false
        ),
        StudioTemplate(
            id = "motivation_story",
            badgeText = "INSPIRE",
            badgeColor = Color(0xFFEAB308),
            cardTopTint = Color(0xFF2F240D),
            titleBn = "মোটিভেশন ও সফলতার গল্প",
            descriptionBn = "সোনালী আলোর রশ্মি, লক্ষ্য ও অনুপ্রেরণামূলক স্টোরি",
            previewTickerText = "অনুপ্রেরণা: সফলতার মূল মন্ত্র",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            category = VideoCategory.MOTIVATIONAL,
            bgmStyle = BgmStyle.MOTIVATIONAL_RISE,
            showHeadlineBox = false,
            showBreakingTicker = false
        )
    )
}
