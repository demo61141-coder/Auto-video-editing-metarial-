package com.example.engine

import com.example.model.CameraMotion
import com.example.model.MediaAutoEditMode
import com.example.model.SceneVisualRecipe
import com.example.model.SceneVisualType
import com.example.model.SfxCueType
import com.example.model.SoundEvent
import com.example.model.TranscriptCue
import com.example.model.TransitionType
import com.example.model.UserMediaItem
import com.example.model.VideoCategory
import com.example.model.VideoScene
import com.example.model.VisualPropId

/**
 * Offline Semantic Keyword-to-Visual Storyboard Engine (26 Visual Templates + Multi-Beat Auto-Cut).
 * Analyzes Bengali and English scripts from any online source and maps each cue literally
 * to matching vector scenes, props, country flags, maps, counters, and synchronized SFX.
 * Automatically splits long SRT blocks (>4.2s) into 2 dynamic visual beats so no shot feels static.
 */
object StoryboardEngine {

    private val bnDigits = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )

    private val locationDict = listOf(
        "ঢাকা", "গাজীপুর", "শ্রীপুর", "চট্টগ্রাম", "সিলেট", "খুলনা", "রাজশাহী", "বরিশাল", "রংপুর",
        "ময়মনসিংহ", "কুমিল্লা", "নোয়াখালী", "নারায়ণগঞ্জ", "সাভার", "কক্সবাজার", "যশোর", "বগুড়া", "টাঙ্গাইল",
        "ফেনী", "কিশোরগঞ্জ", "পাবনা", "দিনাজপুর", "কুষ্টিয়া", "চাঁদপুর", "মানিকগঞ্জ", "মাদারীপুর",
        "বাংলাদেশ", "পাকিস্তান", "ইসলামাবাদ", "দিল্লি", "ভারত", "চীন", "বেইজিং", "আমেরিকা", "যুক্তরাষ্ট্র",
        "ওয়াশিংটন", "রাশিয়া", "মস্কো", "ইউক্রেন", "কিয়েভ", "ফিলিস্তিন", "গাজা", "ইরান", "তেহরান",
        "ইসরায়েল", "সৌদি", "রিয়াদ", "মক্কা", "মদিনা", "লন্ডন", "যুক্তরাজ্য", "ইউরোপ", "জাতিসংঘ", "রোহিঙ্গা",
        "সীমান্ত", "গ্রাম", "জেলা", "শহর", "উপজেলা", "থানা", "ইউনিয়ন", "এলাকা", "সড়ক", "হাইওয়ে",
        "dhaka", "bangladesh", "pakistan", "india", "china", "gaza", "islamabad", "delhi", "russia", "ukraine", "usa"
    )

    private val stampKeywords = mapOf(
        "নিষিদ্ধ" to "নিষিদ্ধ",
        "বন্ধ" to "বন্ধ",
        "চূড়ান্ত" to "চূড়ান্ত",
        "গ্রেপ্তার" to "গ্রেপ্তার",
        "আটক" to "আটক",
        "আতংক" to "আতংক!",
        "আতঙ্ক" to "আতঙ্ক!",
        "ভীতিকর" to "ভীতিকর",
        "সতর্ক" to "সতর্কতা",
        "বাতিল" to "বাতিল",
        "প্রতারণা" to "সতর্ক!",
        "ভাইরাল" to "ভাইরাল!",
        "অচল" to "অচল",
        "বিজয়" to "বিজয়!",
        "হামলা" to "হামলা!",
        "অবৈধ" to "অবৈধ",
        "প্রমাণিত" to "প্রমাণিত",
        "গুজব" to "গুজব!",
        "সত্য" to "যাচাইকৃত",
        "জরুরি" to "জরুরি",
        "banned" to "BANNED",
        "breaking" to "BREAKING",
        "final" to "FINAL",
        "verified" to "VERIFIED"
    )

    // Domain semantic keyword sets for literal "Show, Don't Tell" matching
    private val policeKeywords = listOf(
        "পুলিশ", "থানা", "গ্রেপ্তার", "আটক", "অভিযান", "র‍্যাব", "ডিবি", "মামলা", "আসামি",
        "অপরাধ", "হত্যাকাণ্ড", "খুন", "চুরি", "ডাকাতি", "ছিনতাই", "মাদক", "অগ্নিসংযোগ", "ভাঙচুর",
        "ককটেল", "বিস্ফোরণ", "সংঘর্ষ", "নাশকতা", "পুলিশি", "ওসি", "এসপি", "police", "arrest", "crime"
    )

    private val healthKeywords = listOf(
        "হাসপাতাল", "ডাক্তার", "চিকিৎসক", "চিকিৎসা", "রোগী", "অ্যাম্বুলেন্স", "স্বাস্থ্য", "ওষুধ",
        "ডেঙ্গু", "জ্বর", "ভাইরাস", "করোনা", "ভ্যাকসিন", "টিকা", "মৃত্যু", "আহত", "নিহত", "জরুরি বিভাগ",
        "আইসিইউ", "রক্ত", "ক্লিনিক", "hospital", "doctor", "health", "ambulance", "medical"
    )

    private val courtKeywords = listOf(
        "আদালত", "বিচার", "বিচারক", "হাইকোর্ট", "সুপ্রিম কোর্ট", "রায়", "দণ্ড", "জামিন", "কারাগার",
        "জেল", "আইন", "সংবিধান", "উকিল", "আইনজীবী", "ট্রাইব্যুনাল", "রিমান্ড", "অভিযোগপত্র", "সাজা",
        "court", "verdict", "judge", "law", "justice"
    )

    private val protestKeywords = listOf(
        "বিক্ষোভ", "মিছিল", "সমাবেশ", "আন্দোলন", "অবরোধ", "হরতাল", "ধর্মঘট", "ভোট", "নির্বাচন",
        "ব্যালট", "জনসভা", "স্লোগান", "মানববন্ধন", "দাবি", "জনগণ", "ভোটার", "প্রার্থী", "protest", "rally", "election", "vote"
    )

    private val educationKeywords = listOf(
        "শিক্ষা", "বৃত্তি", "স্কুল", "কলেজ", "বিশ্ববিদ্যালয়", "ছাত্র", "শিক্ষার্থী", "পরীক্ষা",
        "ফলাফল", "জিপিএ", "শিক্ষক", "ক্যাম্পাস", "ডিগ্রি", "গবেষণা", "বই", "পাঠ্যবই", "বিজ্ঞান",
        "scholarship", "student", "university", "school", "education", "exam"
    )

    private val weatherKeywords = listOf(
        "বন্যা", "ঘূর্ণিঝড়", "বৃষ্টি", "বজ্রপাত", "ভূমিকম্প", "তাপপ্রবাহ", "গরম", "শীত", "কুয়াশা",
        "নদী", "ভাঙন", "জলোচ্ছ্বাস", "আবহাওয়া", "সতর্কসংকেত", "বিপদসীমা", "পানি", "ঝড়", "দুর্যোগ",
        "আগুন", "অগ্নিকাণ্ড", "দমকল", "ফায়ার সার্ভিস", "flood", "cyclone", "storm", "rain", "earthquake", "fire"
    )

    private val techKeywords = listOf(
        "মোবাইল", "ফোন", "ইন্টারনেট", "এআই", "কৃত্রিম বুদ্ধিমত্তা", "কম্পিউটার", "ল্যাপটপ", "অ্যাপ",
        "ফেসবুক", "ইউটিউব", "টিকটক", "অনলাইন", "সাইবার", "হ্যাক", "ডিজিটাল", "সফটওয়্যার", "রোবট",
        "স্যাটেলাইট", "নেটওয়ার্ক", "প্রযুক্তি", "ভিডিও", "ভাইরাল", "সোশ্যাল মিডিয়া", "ai", "tech", "mobile", "internet", "cyber"
    )

    private val marketKeywords = listOf(
        "বাজার", "দাম", "মূল্যবৃদ্ধি", "চাল", "পেঁয়াজ", "আলু", "তেল", "ডিম", "মাছ", "মাংস", "সবজি",
        "কৃষি", "কৃষক", "ধান", "ফসল", "কারখানা", "চিনিকল", "গার্মেন্টস", "পোশাক", "বিদ্যুৎ", "গ্যাস",
        "জ্বালানি", "রপ্তানি", "আমদানি", "শিল্প", "উৎপাদন", "market", "price", "factory", "agriculture"
    )

    private val mysteryKeywords = listOf(
        "রহস্য", "আতংক", "আতঙ্ক", "ভীতিকর", "ভয়", "পুতুল", "খড়ের", "তাবিজ", "কথিত", "গুঞ্জন",
        "অদ্ভুত", "চাঞ্চল্য", "ফটক", "সিসিটিভি", "নিখোঁজ", "খোঁজ", "অজানা", "সন্দেহ", "তদন্ত",
        "mystery", "horror", "clue", "investigation", "strange"
    )

    private val warKeywords = listOf(
        "যুদ্ধ", "মিসাইল", "ক্ষেপণাস্ত্র", "ড্রোন", "সেনাবাহিনী", "প্রতিরক্ষা", "বিমান হামলা", "বোমা",
        "সামরিক", "অস্ত্র", "নৌবাহিনী", "যুদ্ধবিমান", "হামলা", "পাল্টা", "যুদ্ধবিরতি", "পারমাণবিক",
        "war", "missile", "drone", "military", "defense", "attack"
    )

    private val sourceKeywords = listOf(
        "সূত্র", "প্রতিবেদন", "গণমাধ্যম", "বাংলাফ্যাক্ট", "ফ্যাক্টচেক", "জরিপ", "রিপোর্ট", "তথ্যসূত্র",
        "সংবাদমাধ্যম", "পত্রিকা", "সদর দফতর", "বিবৃতি", "প্রেস বিজ্ঞপ্তি", "গবেষণা প্রতিষ্ঠান",
        "source", "report", "media", "factcheck", "survey"
    )

    private val diplomacyEnvelopeKeywords = listOf(
        "চিঠি", "বার্তা", "শুভেচ্ছা", "আমন্ত্রণ", "সমঝোতা", "চুক্তি", "স্বাক্ষর", "স্পিকার",
        "দূতাবাস", "রাষ্ট্রদূত", "প্রতিনিধি", "সফর", "আলাপ", "কূটনৈতিক", "হস্তান্তর",
        "letter", "envelope", "mou", "treaty", "diplomatic", "invitation"
    )

    private val transportKeywords = listOf(
        "জাহাজ", "বিমান", "ফ্লাইট", "সমুদ্র", "বন্দর", "বাস", "ট্রাক", "গাড়ি", "ট্রেন", "রেল",
        "মেট্রোরেল", "লঞ্চ", "নৌকা", "সেতু", "পদ্মা সেতু", "সড়ক", "মহাসড়ক", "যোগাযোগ", "যানজট",
        "দুর্ঘটনা", "মুখোমুখি", "ship", "plane", "flight", "train", "bus", "bridge", "road"
    )

    private val buildingKeywords = listOf(
        "ভবন", "বাড়ি", "প্রাসাদ", "প্রেসিডেন্ট", "প্রধানমন্ত্রী", "সচিবালয়", "সংসদ", "মন্ত্রণালয়",
        "কার্যালয়", "অফিস", "বৈঠক", "সম্মেলন", "হোটেল", "ভবনে", "building", "palace", "parliament", "office", "meeting"
    )

    private val financeKeywords = listOf(
        "ব্যাংক", "টাকা", "কোটি", "লাখ", "ব্যবসা", "অর্থনীতি", "বিনিয়োগ", "মুনাফা", "লাভ", "ক্ষতি",
        "আয়", "বাজেট", "ডলার", "রেমিট্যান্স", "ঋণ", "সুদ", "শেয়ার", "উদ্যোক্তা", "কর", "ভ্যাট",
        "bank", "money", "profit", "business", "dollar", "economy", "budget"
    )

    private val islamicKeywords = listOf(
        "আল্লাহ", "কুরআন", "হাদিস", "নামাজ", "ইসলাম", "মসজিদ", "দোয়া", "রমজান", "রোজা", "হজ",
        "যাকাত", "ইবাদত", "নবী", "রসূল", "সুন্নাহ", "আখিরাত", "জান্নাত", "সুবহানাল্লাহ", "মাশাআল্লাহ",
        "quran", "islam", "mosque", "dua", "ramadan"
    )

    private val sportsKeywords = listOf(
        "ক্রিকেট", "ফুটবল", "গোল", "উইকেট", "রান", "ছক্কা", "চার", "বিশ্বকাপ", "স্টেডিয়াম", "খেলা",
        "ম্যাচ", "টস", "বোলিং", "ব্যাটিং", "অধিনায়ক", "টুর্নামেন্ট", "শিরোপা", "ফাইনাল", "দল",
        "cricket", "football", "goal", "wicket", "world cup", "stadium", "match"
    )

    private fun containsAny(text: String, keywords: List<String>): Boolean =
        keywords.any { text.contains(it) }

    fun detectCategory(cues: List<TranscriptCue>): VideoCategory {
        val full = cues.joinToString(" ") { it.text }.lowercase()
        val scores = mutableMapOf<VideoCategory, Int>()

        fun score(cat: VideoCategory, words: List<String>, weight: Int = 2) {
            var s = 0
            for (w in words) {
                if (full.contains(w)) s += weight
            }
            scores[cat] = (scores[cat] ?: 0) + s
        }

        score(VideoCategory.ISLAMIC, islamicKeywords)
        score(VideoCategory.SPORTS, sportsKeywords)
        score(VideoCategory.BUSINESS, financeKeywords + marketKeywords, weight = 1)
        score(VideoCategory.WAR_CONFLICT, warKeywords)
        score(VideoCategory.ACCIDENT_CRIME, policeKeywords + mysteryKeywords, weight = 2)
        score(VideoCategory.POLITICS, protestKeywords + diplomacyEnvelopeKeywords + listOf("সংসদ", "প্রেসিডেন্ট", "প্রধানমন্ত্রী", "বিএনপি", "আওয়ামী", "মন্ত্রী", "এমপি", "রাজনীতি"))
        score(VideoCategory.ROASTING_FUNNY, listOf("হাসি", "মজা", "রোস্ট", "ফানি", "কমেডি", "পাগল", "টকশো", "নাটক", "funny", "roast", "comedy"), weight = 3)
        score(VideoCategory.MOTIVATIONAL, listOf("স্বপ্ন", "সফলতা", "ধৈর্য", "অনুপ্রেরণা", "লক্ষ্য", "পরিশ্রম", "আত্মবিশ্বাস", "এগিয়ে", "success", "motivation"), weight = 2)
        score(VideoCategory.EDUCATIONAL, educationKeywords + techKeywords + listOf("কীভাবে", "কারণ", "ব্যাখ্যা", "ইতিহাস", "how", "why"), weight = 2)
        score(VideoCategory.NEWS, sourceKeywords + healthKeywords + weatherKeywords + listOf("জানিয়েছেন", "সংবাদ", "ঘোষণা", "নিউজ", "news"))

        val best = scores.maxByOrNull { it.value }
        return if (best != null && best.value >= 2) best.key else VideoCategory.NEWS
    }

    fun buildStoryboard(
        cues: List<TranscriptCue>,
        requestedCategory: VideoCategory
    ): Pair<VideoCategory, List<VideoScene>> {
        if (cues.isEmpty()) return requestedCategory to emptyList()
        val resolvedCategory = if (requestedCategory == VideoCategory.AUTO) {
            detectCategory(cues)
        } else {
            requestedCategory
        }

        val scenes = mutableListOf<VideoScene>()
        var lastVisual: SceneVisualType? = null
        var lastPrimaryVisual: SceneVisualType? = null
        var lastProp: VisualPropId? = null
        var lastTransition: TransitionType? = null
        val allTransitions = TransitionType.entries
        val allCameras = CameraMotion.entries

        cues.forEachIndexed { idx, cue ->
            val text = cue.text
            val lower = text.lowercase()
            val durationSec = (cue.endSec - cue.startSec).coerceAtLeast(0.8f)

            // If this SRT cue is long (>4.2s), split semantically into Beat 1 + Beat 2 so no shot sits static!
            val (firstPartText, secondPartText) = if (durationSec >= 4.2f) {
                splitTextIntoTwoBeats(text)
            } else {
                text to null
            }

            val firstLower = firstPartText.lowercase()
            val numbers = extractNumbers(text)
            val locations = SemanticVisualLexicon.extractLocations(text)
            val flags = SemanticVisualLexicon.extractFlagCodes(lower)
            val stamp = extractStamp(lower)

            // Weighted semantic prop analysis for Beat 1 (strictly literal, anti-mismatch!)
            val beat1Recipe = SemanticVisualLexicon.analyzeCue(
                text = if (secondPartText != null) firstPartText else text,
                category = resolvedCategory,
                avoidPrimary = lastProp
            ).let { r ->
                if (r.isLiteralMatch) r
                else SemanticVisualLexicon.analyzeCue(text, resolvedCategory, avoidPrimary = lastProp)
            }

            val visualType = chooseVisualType(
                index = idx,
                total = cues.size,
                lowerText = if (secondPartText != null) firstLower else lower,
                fullLowerText = lower,
                category = resolvedCategory,
                numbers = extractNumbers(firstPartText).ifEmpty { numbers },
                locations = SemanticVisualLexicon.extractLocations(firstPartText).ifEmpty { locations },
                flags = if (flags.size >= 2) flags else SemanticVisualLexicon.extractFlagCodes(firstLower).ifEmpty { flags },
                stamp = extractStamp(firstLower) ?: stamp,
                recipe = beat1Recipe,
                avoidVisuals = setOfNotNull(lastVisual, lastPrimaryVisual),
                isSecondaryBeat = false
            )

            // Build automatic second beat for long SRT cues (>4.2s)
            var secondaryVisual: SceneVisualType? = null
            var secondaryHeadline: String? = null
            var beat2Recipe: SceneVisualRecipe? = null
            if (secondPartText != null && secondPartText.length >= 6) {
                val secLower = secondPartText.lowercase()
                val secNumbers = extractNumbers(secondPartText)
                val secLocations = SemanticVisualLexicon.extractLocations(secondPartText)
                val secFlags = SemanticVisualLexicon.extractFlagCodes(secLower)
                val secStamp = extractStamp(secLower)
                val secKeywords = extractKeyWords(secondPartText)

                beat2Recipe = SemanticVisualLexicon.analyzeCue(
                    text = secondPartText,
                    category = resolvedCategory,
                    avoidPrimary = beat1Recipe.primaryProp
                )

                secondaryVisual = chooseVisualType(
                    index = idx,
                    total = cues.size,
                    lowerText = secLower,
                    fullLowerText = lower,
                    category = resolvedCategory,
                    numbers = secNumbers,
                    locations = secLocations,
                    flags = secFlags,
                    stamp = secStamp,
                    recipe = beat2Recipe,
                    avoidVisuals = setOf(visualType),
                    isSecondaryBeat = true
                )
                secondaryHeadline = buildPunchyHeadline(secondPartText, secKeywords)
            }

            // Track primary, ending visuals & last prop so consecutive scenes always feel distinct
            lastPrimaryVisual = visualType
            lastVisual = secondaryVisual ?: visualType
            lastProp = (beat2Recipe?.primaryProp ?: beat1Recipe.primaryProp).takeIf { it != VisualPropId.NONE }

            val transition = allTransitions
                .filter { it != lastTransition }
                .let { candidates -> candidates[idx % candidates.size] }
            lastTransition = transition

            val camera = when {
                stamp != null || visualType == SceneVisualType.STAMP_VERDICT || visualType == SceneVisualType.POLICE_INVESTIGATION ->
                    CameraMotion.IMPACT_SHAKE
                else -> allCameras[idx % (allCameras.size - 1)]
            }

            val keywords = extractKeyWords(text)
            val primaryKeywords = extractKeyWords(firstPartText).ifEmpty { keywords }
            val headline = buildPunchyHeadline(firstPartText, primaryKeywords)
            val tagLabel = buildTagLabel(visualType, resolvedCategory, idx, beat1Recipe)

            val secondaryPairs = if (numbers.size >= 2) {
                numbers.take(4).mapIndexed { nIdx, num ->
                    num to (keywords.getOrNull(nIdx) ?: "তথ্য ${toBengaliNumber(nIdx + 1L)}")
                }
            } else {
                emptyList()
            }

            val sfx = buildSoundEvents(
                startSec = cue.startSec,
                durationSec = durationSec,
                visualType = visualType,
                secondaryVisualType = secondaryVisual,
                hasNumber = numbers.isNotEmpty(),
                hasStamp = stamp != null,
                category = resolvedCategory
            )

            scenes.add(
                VideoScene(
                    id = idx,
                    startSec = cue.startSec,
                    endSec = cue.endSec,
                    fullText = text,
                    headline = headline,
                    tagLabel = tagLabel,
                    keywords = keywords,
                    detectedNumber = numbers.firstOrNull(),
                    secondaryNumbers = secondaryPairs,
                    locationLabels = locations,
                    flagCodes = flags,
                    stampText = stamp,
                    visualType = visualType,
                    secondaryVisualType = secondaryVisual,
                    secondaryHeadline = secondaryHeadline,
                    secondarySplitRatio = 0.50f,
                    recipe = beat1Recipe,
                    secondaryRecipe = beat2Recipe,
                    transition = transition,
                    cameraMotion = camera,
                    words = cue.words,
                    soundEvents = sfx
                )
            )
        }

        return resolvedCategory to scenes
    }

    /**
     * Splits a long SRT cue cleanly at punctuation (comma/dari/conjunction) or word midpoint
     * without breaking any Bengali words or conjuncts.
     */
    private fun splitTextIntoTwoBeats(text: String): Pair<String, String?> {
        val clean = text.trim()
        val words = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.size < 6) return clean to null

        // Prefer natural clause boundaries near the middle
        val mid = words.size / 2
        val clauseBreakIdx = words.indices.firstOrNull { i ->
            i in (mid - 2).coerceAtLeast(2)..(mid + 2).coerceAtMost(words.size - 3) &&
                (words[i].endsWith(",") || words[i].endsWith("।") || words[i].endsWith(";") ||
                    words[i] == "এবং" || words[i] == "আর" || words[i] == "তবে" || words[i] == "কিন্তু" || words[i] == "ফলে")
        }
        val splitAt = if (clauseBreakIdx != null) (clauseBreakIdx + 1).coerceIn(2, (words.size - 2).coerceAtLeast(2)) else mid
        val first = words.subList(0, splitAt).joinToString(" ").trimEnd(',', ';')
        val second = words.subList(splitAt, words.size).joinToString(" ").trimStart(',', ';')
        return if (second.length >= 6) first to second else clean to null
    }

    private fun chooseVisualType(
        index: Int,
        total: Int,
        lowerText: String,
        fullLowerText: String,
        category: VideoCategory,
        numbers: List<Long>,
        locations: List<String>,
        flags: List<String>,
        stamp: String?,
        recipe: SceneVisualRecipe,
        avoidVisuals: Set<SceneVisualType>,
        isSecondaryBeat: Boolean
    ): SceneVisualType {
        // Scored priority matching: literal object/domain beats generic templates!
        val propPreferred = if (recipe.isLiteralMatch) {
            SemanticVisualLexicon.preferredVisualTypeForProp(recipe.primaryProp)
        } else null

        val isComparisonCue = lowerText.contains("বনাম") || lowerText.contains("পার্থক্য") ||
            (lowerText.contains("একদিকে") && lowerText.contains("অন্যদিকে")) ||
            lowerText.contains(" vs ") || lowerText.contains("তুলনা")
        val isGaugeCue = lowerText.contains("কতটা প্রস্তুত") || lowerText.contains("প্রস্তুতি") ||
            lowerText.contains("ঝুঁকির মাত্রা") || lowerText.contains("শতাংশ") || lowerText.contains("রেটিং") ||
            lowerText.contains("readiness")

        val candidate = when {
            !isSecondaryBeat && index == total - 1 && total >= 3 -> SceneVisualType.CLOSING_SHIELD

            // Explicit Comparison / VS Split (Reference Videos 3 & 4)
            isComparisonCue && SceneVisualType.VS_COMPARISON !in avoidVisuals -> SceneVisualType.VS_COMPARISON

            // Explicit Readiness / Risk Gauge Meter (Reference Video 1)
            isGaugeCue && SceneVisualType.GAUGE_READINESS !in avoidVisuals -> SceneVisualType.GAUGE_READINESS

            // International / Multi-country diplomacy
            flags.size >= 2 && SceneVisualType.FLAG_DIPLOMACY !in avoidVisuals -> SceneVisualType.FLAG_DIPLOMACY

            // Highest-precision literal prop match from the 1,350+ term SemanticVisualLexicon!
            propPreferred != null && propPreferred !in avoidVisuals -> propPreferred

            // Specific high-impact literal domain matches
            containsAny(lowerText, warKeywords) -> SceneVisualType.WAR_TACTICAL
            containsAny(lowerText, courtKeywords) -> SceneVisualType.COURT_VERDICT
            containsAny(lowerText, healthKeywords) -> SceneVisualType.HEALTH_HOSPITAL
            containsAny(lowerText, policeKeywords) -> SceneVisualType.POLICE_INVESTIGATION
            containsAny(lowerText, mysteryKeywords) -> SceneVisualType.MYSTERY_SPOTLIGHT
            containsAny(lowerText, weatherKeywords) -> SceneVisualType.WEATHER_DISASTER
            containsAny(lowerText, protestKeywords) -> SceneVisualType.PROTEST_CROWD
            containsAny(lowerText, educationKeywords) -> SceneVisualType.EDUCATION_SCHOLARSHIP
            containsAny(lowerText, techKeywords) -> SceneVisualType.TECH_DIGITAL
            containsAny(lowerText, marketKeywords) -> SceneVisualType.MARKET_PRICE
            containsAny(lowerText, sourceKeywords) -> SceneVisualType.SOURCE_VERIFICATION
            containsAny(lowerText, diplomacyEnvelopeKeywords) -> SceneVisualType.DIPLOMACY_ENVELOPE
            containsAny(lowerText, islamicKeywords) || (category == VideoCategory.ISLAMIC && index == 0 && !isSecondaryBeat) ->
                SceneVisualType.ISLAMIC_ARCH
            containsAny(lowerText, sportsKeywords) || (category == VideoCategory.SPORTS && index == 0 && !isSecondaryBeat) ->
                SceneVisualType.SPORTS_ARENA

            // Stamp verdicts & urgent declarations
            stamp != null && (lowerText.contains("নিষিদ্ধ") || lowerText.contains("চূড়ান্ত") || lowerText.contains("বন্ধ") || lowerText.contains("বাতিল") || lowerText.contains("গুজব") || lowerText.contains("অবৈধ")) ->
                SceneVisualType.STAMP_VERDICT

            // Numbers & financial metrics
            numbers.size >= 3 -> SceneVisualType.STAT_CARDS
            numbers.isNotEmpty() && containsAny(lowerText, financeKeywords) -> SceneVisualType.FINANCIAL_FLOW
            numbers.isNotEmpty() -> SceneVisualType.BIG_COUNTER

            // Vehicles, buildings & finance
            containsAny(lowerText, transportKeywords) -> SceneVisualType.TRANSPORT_ACTION
            containsAny(lowerText, buildingKeywords) -> SceneVisualType.BUILDING_EVENT
            containsAny(lowerText, financeKeywords) -> SceneVisualType.FINANCIAL_FLOW

            // Geographic locations -> Map Radar
            locations.isNotEmpty() -> SceneVisualType.MAP_RADAR

            // Quotes, witnesses & roasting comedy
            category == VideoCategory.ROASTING_FUNNY || lowerText.contains("জানিয়েছেন") || lowerText.contains("বলেছেন") || lowerText.contains("বলেন") || lowerText.contains("দাবি") ->
                SceneVisualType.COMIC_SPEAKER

            !isSecondaryBeat && index == 0 -> SceneVisualType.HERO_HEADLINE
            lowerText.contains("এরপর") || lowerText.contains("ফলে") || lowerText.contains("ঘোষণা") || lowerText.contains("কারণ") || lowerText.contains("পদ্ধতি") ->
                SceneVisualType.TIMELINE_FLOW

            // Category-aware safe editorial fallback (never random unrelated objects!)
            else -> categoryAwareFallback(category, index + if (isSecondaryBeat) 3 else 0, fullLowerText)
        }

        if (candidate !in avoidVisuals) return candidate

        // Variety guarantee: pick a category-appropriate alternative that differs from avoidVisuals
        val safeFallbacks = categoryFallbackPool(category)
        return safeFallbacks.firstOrNull { it !in avoidVisuals } ?: SceneVisualType.TIMELINE_FLOW
    }

    private fun categoryAwareFallback(category: VideoCategory, seed: Int, fullLower: String): SceneVisualType {
        val pool = categoryFallbackPool(category)
        if (containsAny(fullLower, sourceKeywords) && seed % 4 == 1) return SceneVisualType.SOURCE_VERIFICATION
        return pool[seed % pool.size]
    }

    private fun categoryFallbackPool(category: VideoCategory): List<SceneVisualType> = when (category) {
        VideoCategory.ACCIDENT_CRIME -> listOf(
            SceneVisualType.POLICE_INVESTIGATION,
            SceneVisualType.MYSTERY_SPOTLIGHT,
            SceneVisualType.MAP_RADAR,
            SceneVisualType.TIMELINE_FLOW,
            SceneVisualType.SOURCE_VERIFICATION,
            SceneVisualType.STAMP_VERDICT
        )
        VideoCategory.WAR_CONFLICT -> listOf(
            SceneVisualType.WAR_TACTICAL,
            SceneVisualType.MAP_RADAR,
            SceneVisualType.FLAG_DIPLOMACY,
            SceneVisualType.TIMELINE_FLOW,
            SceneVisualType.STAT_CARDS
        )
        VideoCategory.POLITICS -> listOf(
            SceneVisualType.BUILDING_EVENT,
            SceneVisualType.DIPLOMACY_ENVELOPE,
            SceneVisualType.PROTEST_CROWD,
            SceneVisualType.SOURCE_VERIFICATION,
            SceneVisualType.TIMELINE_FLOW,
            SceneVisualType.STAT_CARDS
        )
        VideoCategory.BUSINESS -> listOf(
            SceneVisualType.FINANCIAL_FLOW,
            SceneVisualType.MARKET_PRICE,
            SceneVisualType.STAT_CARDS,
            SceneVisualType.TIMELINE_FLOW,
            SceneVisualType.BUILDING_EVENT
        )
        VideoCategory.EDUCATIONAL -> listOf(
            SceneVisualType.EDUCATION_SCHOLARSHIP,
            SceneVisualType.TECH_DIGITAL,
            SceneVisualType.TIMELINE_FLOW,
            SceneVisualType.STAT_CARDS,
            SceneVisualType.COMIC_SPEAKER
        )
        VideoCategory.ISLAMIC -> listOf(
            SceneVisualType.ISLAMIC_ARCH,
            SceneVisualType.HERO_HEADLINE,
            SceneVisualType.TIMELINE_FLOW,
            SceneVisualType.CLOSING_SHIELD
        )
        VideoCategory.SPORTS -> listOf(
            SceneVisualType.SPORTS_ARENA,
            SceneVisualType.BIG_COUNTER,
            SceneVisualType.STAT_CARDS,
            SceneVisualType.TIMELINE_FLOW
        )
        VideoCategory.ROASTING_FUNNY -> listOf(
            SceneVisualType.COMIC_SPEAKER,
            SceneVisualType.STAMP_VERDICT,
            SceneVisualType.TECH_DIGITAL,
            SceneVisualType.HERO_HEADLINE
        )
        VideoCategory.MOTIVATIONAL -> listOf(
            SceneVisualType.HERO_HEADLINE,
            SceneVisualType.TIMELINE_FLOW,
            SceneVisualType.EDUCATION_SCHOLARSHIP,
            SceneVisualType.STAT_CARDS
        )
        else -> listOf(
            SceneVisualType.HERO_HEADLINE,
            SceneVisualType.SOURCE_VERIFICATION,
            SceneVisualType.TIMELINE_FLOW,
            SceneVisualType.MAP_RADAR,
            SceneVisualType.STAT_CARDS,
            SceneVisualType.COMIC_SPEAKER
        )
    }

    private fun buildSoundEvents(
        startSec: Float,
        durationSec: Float,
        visualType: SceneVisualType,
        secondaryVisualType: SceneVisualType?,
        hasNumber: Boolean,
        hasStamp: Boolean,
        category: VideoCategory
    ): List<SoundEvent> {
        val events = mutableListOf<SoundEvent>()
        // Smooth transition whoosh on every scene cut
        events.add(SoundEvent(startSec, SfxCueType.WHOOSH, 0.78f))

        when (visualType) {
            SceneVisualType.MAP_RADAR, SceneVisualType.WAR_TACTICAL -> {
                events.add(SoundEvent(startSec + 0.45f, SfxCueType.PING, 0.85f))
                if (durationSec > 2.2f) {
                    events.add(SoundEvent(startSec + 1.15f, SfxCueType.PING, 0.7f))
                }
            }
            SceneVisualType.STAMP_VERDICT, SceneVisualType.COURT_VERDICT -> {
                events.add(SoundEvent(startSec + 0.55f, SfxCueType.STAMP_THUD, 1.0f))
            }
            SceneVisualType.POLICE_INVESTIGATION, SceneVisualType.MYSTERY_SPOTLIGHT, SceneVisualType.WEATHER_DISASTER -> {
                events.add(SoundEvent(startSec + 0.4f, SfxCueType.TENSION_PULSE, 0.82f))
            }
            SceneVisualType.BIG_COUNTER, SceneVisualType.STAT_CARDS, SceneVisualType.EDUCATION_SCHOLARSHIP -> {
                val ticks = if (durationSec > 3f) 4 else 2
                for (i in 0 until ticks) {
                    events.add(SoundEvent(startSec + 0.35f + i * 0.25f, SfxCueType.TICK, 0.65f))
                }
                if (hasStamp) {
                    events.add(SoundEvent(startSec + durationSec * 0.55f, SfxCueType.STAMP_THUD, 0.9f))
                }
            }
            SceneVisualType.FINANCIAL_FLOW, SceneVisualType.MARKET_PRICE -> {
                events.add(SoundEvent(startSec + 0.4f, SfxCueType.COIN_SHIMMER, 0.85f))
            }
            SceneVisualType.BUILDING_EVENT, SceneVisualType.FLAG_DIPLOMACY,
            SceneVisualType.SOURCE_VERIFICATION, SceneVisualType.DIPLOMACY_ENVELOPE -> {
                events.add(SoundEvent(startSec + 0.45f, SfxCueType.PAPER_SLIDE, 0.8f))
            }
            SceneVisualType.COMIC_SPEAKER, SceneVisualType.TECH_DIGITAL -> {
                val cue = if (category == VideoCategory.ROASTING_FUNNY) SfxCueType.COMIC_POP else SfxCueType.PAPER_SLIDE
                events.add(SoundEvent(startSec + 0.35f, cue, 0.82f))
            }
            SceneVisualType.CLOSING_SHIELD -> {
                events.add(SoundEvent(startSec + 0.45f, SfxCueType.BROADCAST_CHIME, 0.9f))
            }
            else -> {
                val cue = when {
                    hasNumber -> SfxCueType.TICK
                    category == VideoCategory.ACCIDENT_CRIME || category == VideoCategory.WAR_CONFLICT -> SfxCueType.TENSION_PULSE
                    else -> SfxCueType.BROADCAST_CHIME
                }
                events.add(SoundEvent(startSec + 0.5f, cue, 0.7f))
            }
        }

        // Mid-scene beat transition cue for multi-beat long SRT cues
        if (secondaryVisualType != null && durationSec >= 4.2f) {
            val midSec = startSec + durationSec * 0.50f
            events.add(SoundEvent(midSec, SfxCueType.WHOOSH, 0.65f))
            val beat2Cue = when (secondaryVisualType) {
                SceneVisualType.STAMP_VERDICT, SceneVisualType.COURT_VERDICT -> SfxCueType.STAMP_THUD
                SceneVisualType.MAP_RADAR, SceneVisualType.WAR_TACTICAL -> SfxCueType.PING
                SceneVisualType.FINANCIAL_FLOW, SceneVisualType.MARKET_PRICE -> SfxCueType.COIN_SHIMMER
                else -> SfxCueType.PAPER_SLIDE
            }
            events.add(SoundEvent(midSec + 0.35f, beat2Cue, 0.72f))
        }

        return events
    }

    fun extractNumbers(text: String): List<Long> {
        val ascii = text.map { bnDigits[it] ?: it }.joinToString("")
        val matches = Regex("""\d[\d,]*""").findAll(ascii)
        val nums = matches.mapNotNull { it.value.replace(",", "").toLongOrNull() }.toMutableList()

        if (nums.isEmpty()) {
            val lower = text.lowercase()
            val wordNums = listOf(
                "দশ হাজার" to 10_000L, "পাঁচ হাজার" to 5_000L, "এক হাজার" to 1_000L,
                "পাঁচশো" to 500L, "চারশো" to 400L, "তিনশো" to 300L, "দুইশো" to 200L, "একশো" to 100L,
                "পঞ্চাশ" to 50L, "চব্বিশ" to 24L, "ছাব্বিশ" to 26L, "কুড়ি" to 20L,
                "পনেরো" to 15L, "দশ" to 10L, "ছয়" to 6L, "পাঁচ" to 5L
            )
            for ((w, v) in wordNums) {
                if (lower.contains(w)) nums.add(v)
            }
        }
        return nums
    }

    private fun extractLocations(text: String): List<String> {
        val lower = text.lowercase()
        val found = locationDict.filter { lower.contains(it.lowercase()) }.distinct()
        return found.take(4)
    }

    private fun extractFlagCodes(lower: String): List<String> {
        val flags = mutableListOf<String>()
        if (lower.contains("বাংলাদেশ") || lower.contains("ঢাকা") || lower.contains("bangladesh")) flags.add("bd")
        if (lower.contains("পাকিস্তান") || lower.contains("ইসলামাবাদ") || lower.contains("pakistan")) flags.add("pk")
        if (lower.contains("চীন") || lower.contains("বেইজিং") || lower.contains("china")) flags.add("cn")
        if (lower.contains("ভারত") || lower.contains("দিল্লি") || lower.contains("india")) flags.add("in")
        if (lower.contains("ফিলিস্তিন") || lower.contains("গাজা") || lower.contains("palestine")) flags.add("ps")
        if (lower.contains("আমেরিকা") || lower.contains("যুক্তরাষ্ট্র") || lower.contains("ওয়াশিংটন") || lower.contains("usa")) flags.add("us")
        if (lower.contains("রাশিয়া") || lower.contains("মস্কো") || lower.contains("russia")) flags.add("ru")
        if (lower.contains("ইউক্রেন") || lower.contains("কিয়েভ") || lower.contains("ukraine")) flags.add("ua")
        if (lower.contains("ইরান") || lower.contains("তেহরান") || lower.contains("iran")) flags.add("ir")
        if (lower.contains("ইসরায়েল") || lower.contains("তেল আবিব") || lower.contains("israel")) flags.add("il")
        if (lower.contains("সৌদি") || lower.contains("রিয়াদ") || lower.contains("মক্কা") || lower.contains("saudi")) flags.add("sa")
        if (lower.contains("যুক্তরাজ্য") || lower.contains("লন্ডন") || lower.contains("ব্রিটেন") || lower.contains("uk")) flags.add("gb")
        if (lower.contains("জাতিসংঘ") || lower.contains("un ")) flags.add("un")
        if (lower.contains("ইউরোপ") || lower.contains("eu ")) flags.add("eu")
        return flags.distinct().take(3)
    }

    private fun extractStamp(lower: String): String? {
        for ((k, label) in stampKeywords) {
            if (lower.contains(k)) return label
        }
        return null
    }

    private fun extractKeyWords(text: String): List<String> {
        val stopWords = setOf(
            "এবং", "ও", "এই", "সেই", "করা", "করে", "হয়েছে", "হয়", "থেকে", "পর্যন্ত",
            "জন্য", "সাথে", "সঙ্গে", "নিয়ে", "বলে", "তবে", "কিন্তু", "যে", "তা", "এর",
            "একটি", "কোনো", "মধ্যে", "দিয়ে", "হবে", "ছিল", "আছে", "থেকে", "করার", "হয়ে",
            "the", "and", "of", "in", "to", "is", "for", "with", "that", "this"
        )
        return text.replace(Regex("[।,.?!:;\"'()\\[\\]]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.length >= 3 && !stopWords.contains(it.lowercase()) }
            .distinct()
            .take(5)
    }

    private fun buildPunchyHeadline(text: String, keywords: List<String>): String {
        val words = text.replace(Regex("[।?!]"), "").trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            words.size <= 5 -> words.joinToString(" ")
            keywords.size >= 3 -> keywords.take(3).joinToString(" · ")
            else -> words.take(4).joinToString(" ")
        }
    }

    private fun buildTagLabel(
        type: SceneVisualType,
        category: VideoCategory,
        index: Int,
        recipe: SceneVisualRecipe
    ): String {
        if (index == 0) return category.badgeText
        if (recipe.isLiteralMatch && recipe.primaryProp != VisualPropId.NONE) {
            return recipe.primaryProp.labelBn
        }
        return type.labelBn
    }

    fun toBengaliNumber(value: Long): String {
        val digits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val formatted = String.format(java.util.Locale.US, "%,d", value)
        return formatted.map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }

    /**
     * Auto-edits uploaded user photos & video footage across storyboard scenes:
     * - ALL_MEDIA_LOOP: assigns user media to every scene (cycling smoothly if more scenes than clips).
     * - MIX_WITH_MOTION: weaves user photos/clips into alternating/non-closing scenes while keeping
     *   motion graphics on key headline/data/closing beats!
     */
    fun applyUserMediaAutoEdit(
        scenes: List<VideoScene>,
        mediaItems: List<UserMediaItem>,
        mode: MediaAutoEditMode
    ): List<VideoScene> {
        if (scenes.isEmpty()) return scenes
        if (mediaItems.isEmpty()) {
            return scenes.map { it.copy(assignedMediaId = null) }
        }
        var cursor = 0
        return scenes.mapIndexed { idx, scene ->
            val shouldAssign = when (mode) {
                MediaAutoEditMode.ALL_MEDIA_LOOP -> true
                MediaAutoEditMode.MIX_WITH_MOTION -> {
                    val isClosing = idx == scenes.lastIndex && scenes.size >= 3
                    !isClosing && (idx % 2 == 0 || scenes.size <= 2)
                }
            }
            if (shouldAssign) {
                val media = mediaItems[cursor % mediaItems.size]
                cursor++
                scene.copy(assignedMediaId = media.id)
            } else {
                scene.copy(assignedMediaId = null)
            }
        }
    }
}
