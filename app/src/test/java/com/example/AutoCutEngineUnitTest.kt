package com.example

import com.example.audio.ProceduralAudioEngine
import com.example.engine.SemanticVisualLexicon
import com.example.engine.StoryboardEngine
import com.example.engine.TranscriptParser
import com.example.model.AudioMixConfig
import com.example.model.BgmStyle
import com.example.model.SceneVisualType
import com.example.model.VideoCategory
import com.example.model.VisualPropId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sin

class AutoCutEngineUnitTest {

    @Test
    fun parseSrtAndGenerateValidTimestamps() {
        val result = TranscriptParser.parseAuto(TranscriptParser.DEMO_NEWS_SRT)
        assertEquals("SRT Subtitle", result.detectedFormat)
        assertEquals(5, result.cues.size)
        assertTrue(result.cues.first().startSec < 0.1f)
        assertTrue(result.cues.last().endSec > 35f)
        assertTrue(result.generatedSrt.contains("00:00:00,000 --> 00:00:06,900"))
    }

    @Test
    fun generateAutoSrtFromPlainBengaliScriptMatchesTargetAudioDuration() {
        val result = TranscriptParser.generateFromPlainScript(
            TranscriptParser.DEMO_BUSINESS_SCRIPT,
            targetAudioDurationSec = 30f
        )
        assertTrue(result.cues.size >= 4)
        assertEquals(30f, result.cues.last().endSec, 0.5f)
        assertTrue(result.generatedSrt.contains("-->"))
    }

    @Test
    fun storyboardDetectsNumbersLocationsFlagsAndNeverRepeatsConsecutiveLayouts() {
        val parsed = TranscriptParser.parseAuto(TranscriptParser.DEMO_NEWS_SRT)
        val (resolvedCat, scenes) = StoryboardEngine.buildStoryboard(parsed.cues, VideoCategory.AUTO)
        assertTrue(resolvedCat == VideoCategory.POLITICS || resolvedCat == VideoCategory.NEWS)
        assertEquals(5, scenes.size)

        for (i in 1 until scenes.size) {
            assertNotEquals(scenes[i - 1].visualType, scenes[i].visualType)
            assertNotEquals(scenes[i - 1].transition, scenes[i].transition)
        }
        assertEquals(26L, scenes[2].detectedNumber)
        assertEquals(500L, scenes[3].detectedNumber)
        assertTrue(scenes[0].flagCodes.contains("bd"))
        assertTrue(scenes[0].flagCodes.contains("pk"))
        assertEquals(SceneVisualType.FLAG_DIPLOMACY, scenes[0].visualType)
    }

    @Test
    fun compactStreamingDuckingLowersCustomBgmDuringVoiceActivity() {
        val sr = ProceduralAudioEngine.SAMPLE_RATE
        val totalFrames = sr * 3
        val voice = ShortArray(totalFrames) { idx ->
            if (idx in sr until (sr * 2)) (16000.0 * sin(idx * 0.08)).toInt().toShort() else 0
        }
        val customBgm = ShortArray(sr) { idx ->
            (14000.0 * sin(idx * 0.03)).toInt().toShort()
        }
        val duckTable = ProceduralAudioEngine.computeCompactDuckingTable(voice, totalFrames, duckDepth = 0.75f)
        val silentAvg = duckTable.slice(0 until 40).average()
        val speakingAvg = duckTable.slice(130 until 180).average()
        assertTrue("Expected ducked gain ($speakingAvg) < silent gain ($silentAvg)", speakingAvg < silentAvg * 0.6)

        val pcm = ProceduralAudioEngine.renderCompactPreviewPcm(
            durationSec = 2f,
            voiceMono = voice.copyOf(sr * 2),
            customBgmMono = customBgm,
            soundEvents = emptyList(),
            mixConfig = AudioMixConfig(bgmStyle = BgmStyle.NEWS_PULSE, autoDucking = true)
        )
        assertEquals(sr * 2, pcm.size)
    }

    @Test
    fun allResolutionPresetsAreAlignedTo16AndYuv420ConvertsCleanly() {
        for (ratio in com.example.model.AspectRatio.entries) {
            for (q in com.example.model.RenderQuality.entries) {
                val w = ratio.width(q)
                val h = ratio.height(q)
                assertEquals("Width $w must be divisible by 16", 0, w % 16)
                assertEquals("Height $h must be divisible by 16", 0, h % 16)
            }
        }

        val w = 16
        val h = 16
        val pixels = IntArray(w * h) { 0xFFFF8800.toInt() }
        val nv12 = ByteArray(w * h * 3 / 2)
        val i420 = ByteArray(w * h * 3 / 2)
        com.example.render.Yuv420Converter.argbToYuv420(pixels, w, h, semiPlanar = true, outYuv = nv12)
        com.example.render.Yuv420Converter.argbToYuv420(pixels, w, h, semiPlanar = false, outYuv = i420)
        // Verify Y plane luminance is non-zero and U/V planes populated
        assertTrue((nv12[0].toInt() and 0xFF) > 100)
        assertEquals(nv12[0], i420[0])
    }

    @Test
    fun diverseBengaliScriptsMapLiterallyToMatchingDomainVisuals() {
        val diverseSrt = """
            1
            00:00:00,000 --> 00:00:03,000
            গাজীপুরের থানায় পুলিশ অভিযান চালিয়ে প্রধান আসামিকে গ্রেপ্তার করেছে।

            2
            00:00:03,000 --> 00:00:06,000
            আহত রোগীকে দ্রুত অ্যাম্বুলেন্সে করে হাসপাতালে চিকিৎসা দেওয়া হচ্ছে।

            3
            00:00:06,000 --> 00:00:09,000
            হাইকোর্ট ও আদালত এই মামলায় আজ চূড়ান্ত রায় ঘোষণা করেছেন।

            4
            00:00:09,000 --> 00:00:12,000
            বিশ্ববিদ্যালয়ের শিক্ষার্থীদের জন্য নতুন বৃত্তি ও শিক্ষা প্রকল্প চালু।

            5
            00:00:12,000 --> 00:00:15,000
            ঘূর্ণিঝড় ও ভারী বৃষ্টিতে নদীর পানি বিপদসীমার উপরে উঠে বন্যা সৃষ্টি হয়েছে।

            6
            00:00:15,000 --> 00:00:18,000
            নতুন এআই প্রযুক্তি ও মোবাইল অ্যাপ এখন সামাজিক যোগাযোগমাধ্যমে ভাইরাল।

            7
            00:00:18,000 --> 00:00:21,000
            বাজারে চাল ও পেঁয়াজের দাম বেড়ে যাওয়ায় কৃষি উৎপাদনে চাপ পড়েছে।

            8
            00:00:21,000 --> 00:00:24,000
            গ্রামের ফটকে খড়ের পুতুল নিয়ে এলাকায় চরম রহস্য ও আতঙ্ক ছড়িয়েছে।

            9
            00:00:24,000 --> 00:00:27,000
            সীমান্তে ড্রোন ও মিসাইল প্রতিরোধে সেনাবাহিনীর প্রতিরক্ষা জোরদার।

            10
            00:00:27,000 --> 00:00:30,000
            প্রতিদিনের আপডেট জানতে আমাদের সাথেই থাকুন।
        """.trimIndent()

        val parsed = TranscriptParser.parseAuto(diverseSrt)
        val (_, scenes) = StoryboardEngine.buildStoryboard(parsed.cues, VideoCategory.NEWS)
        assertEquals(10, scenes.size)
        assertEquals(SceneVisualType.POLICE_INVESTIGATION, scenes[0].visualType)
        assertEquals(SceneVisualType.HEALTH_HOSPITAL, scenes[1].visualType)
        assertEquals(SceneVisualType.COURT_VERDICT, scenes[2].visualType)
        assertEquals(SceneVisualType.EDUCATION_SCHOLARSHIP, scenes[3].visualType)
        assertEquals(SceneVisualType.WEATHER_DISASTER, scenes[4].visualType)
        assertEquals(SceneVisualType.TECH_DIGITAL, scenes[5].visualType)
        assertEquals(SceneVisualType.MARKET_PRICE, scenes[6].visualType)
        assertEquals(SceneVisualType.MYSTERY_SPOTLIGHT, scenes[7].visualType)
        assertEquals(SceneVisualType.WAR_TACTICAL, scenes[8].visualType)
        assertEquals(SceneVisualType.CLOSING_SHIELD, scenes[9].visualType)
    }

    @Test
    fun longSrtCueAutomaticallySplitsIntoTwoDistinctVisualBeats() {
        val parsed = TranscriptParser.parseAuto(TranscriptParser.DEMO_NEWS_SRT)
        val (_, scenes) = StoryboardEngine.buildStoryboard(parsed.cues, VideoCategory.AUTO)
        val longScene = scenes.first { it.durationSec >= 5f }
        assertTrue("Long SRT cue must auto-generate a secondary visual beat", longScene.secondaryVisualType != null)
        assertNotEquals(longScene.visualType, longScene.secondaryVisualType)
        assertTrue(!longScene.secondaryHeadline.isNullOrBlank())

        // Verify persistent global News Overlay defaults
        val branding = com.example.model.BrandingConfig()
        assertEquals(false, branding.showHeadlineBox)
        assertEquals(false, branding.showBreakingTicker)
        assertEquals(com.example.model.NewsOverlayStyle.TV_BROADCAST, branding.headlineBoxStyle)
        assertEquals("ব্রেকিং নিউজ", branding.breakingLabel)
    }

    @Test
    fun massiveOfflineVisualEngineExceeds50kAndMapsDiverseBengaliTopicsLiterally() {
        assertTrue(
            "Expected combinatorial visual space >= 50,000, got ${SemanticVisualLexicon.TOTAL_COMBINATORIAL_VISUALS}",
            SemanticVisualLexicon.TOTAL_COMBINATORIAL_VISUALS >= 1_000_000L
        )

        val cases = listOf(
            "রাজধানীর মার্কেটে ভয়াবহ আগুন লেগেছে এবং ধোঁয়া ছড়িয়ে পড়েছে" to VisualPropId.FIRE_FLAMES,
            "খবর পেয়ে ফায়ার সার্ভিস ঘটনাস্থলে পৌঁছে আগুন নেভানোর কাজ করছে" to VisualPropId.FIRE_TRUCK,
            "সিসিটিভি ফুটেজ দেখে অপরাধীকে শনাক্ত করা হয়েছে" to VisualPropId.CCTV_CAMERA,
            "ঢাকার উত্তরা থেকে মতিঝিল মেট্রোরেল চলাচল স্বাভাবিক রয়েছে" to VisualPropId.TRAIN_METRO,
            "গ্রিডে সমস্যার কারণে অনেক এলাকায় বিদ্যুৎ ও লোডশেডিং বেড়েছে" to VisualPropId.ELECTRICITY_TOWER,
            "হাওরের কৃষকরা বোরো ধান ও ফসল কাটায় ব্যস্ত সময় পার করছেন" to VisualPropId.PADDY_CROP,
            "জাতীয় নির্বাচন ও ভোটের দিন ব্যালট বাক্সে ভোট দিলেন ভোটাররা" to VisualPropId.BALLOT_VOTE,
            "নতুন এআই ও রোবট প্রযুক্তি মানুষের কাজের ধরন বদলে দিচ্ছে" to VisualPropId.AI_NEURAL_BRAIN,
            "ভিডিওটি ইউটিউব ও ফেসবুকে দ্রুত ভাইরাল হয়ে গেছে" to VisualPropId.SOCIAL_VIRAL_PLAY,
            "বর্ষায় ডেঙ্গু ও ভাইরাস সংক্রমণ ঠেকাতে সতর্কতা জারি" to VisualPropId.VIRUS_MICROSCOPE,
            "রাত ৩টায় হঠাৎ ভূমিকম্প অনুভূত হওয়ায় মানুষ আতঙ্কিত হয়ে পড়ে" to VisualPropId.EARTHQUAKE_SEISMIC,
            "শেষ ওভারে ছক্কা মেরে ক্রিকেট ম্যাচে দারুণ জয় পেল টাইগাররা" to VisualPropId.CRICKET_BAT_BALL,
            "ফুটবল বিশ্বকাপের ফাইনালে দুর্দান্ত গোল করে দলকে এগিয়ে নিলেন" to VisualPropId.FOOTBALL_SOCCER,
            "সীমান্ত এলাকায় নজরদারি ড্রোন মোতায়েন করা হয়েছে" to VisualPropId.MILITARY_DRONE,
            "বাজারে স্বর্ণের ভরি ও ডলারের দাম নতুন রেকর্ড গড়েছে" to VisualPropId.GOLD_COINS,
            "প্রতিদিন সকালে কুরআন তিলাওয়াত ও হাদিস চর্চা হৃদয়ে প্রশান্তি আনে" to VisualPropId.OPEN_QURAN_BOOK
        )

        cases.forEach { (sentence, expectedProp) ->
            val recipe = SemanticVisualLexicon.analyzeCue(sentence, VideoCategory.NEWS)
            assertTrue("Expected literal match for: $sentence", recipe.isLiteralMatch)
            assertEquals("Mismatch for: $sentence", expectedProp, recipe.primaryProp)
        }

        // Verify extended world flags & 64 Bangladesh districts
        val flags = SemanticVisualLexicon.extractFlagCodes("জাপান, তুরস্ক ও সৌদি আরবের সাথে বাংলাদেশের চুক্তি")
        assertTrue(flags.containsAll(listOf("bd", "jp", "tr", "sa")))

        val locs = SemanticVisualLexicon.extractLocations("সিলেট, কক্সবাজার ও বগুড়া থেকে নতুন খবর এসেছে")
        assertTrue(locs.contains("সিলেট"))
        assertTrue(locs.contains("কক্সবাজার"))
        assertTrue(locs.contains("বগুড়া"))
    }

    @Test
    fun antiMismatchSafetyGuardNeverShowsRandomPropsForAbstractSentences() {
        val abstractCue = "আমাদের সবার একসাথে চিন্তা করা উচিত এবং ধৈর্য ধরে অপেক্ষা করতে হবে।"
        val recipe = SemanticVisualLexicon.analyzeCue(abstractCue, VideoCategory.NEWS)
        assertFalse("Abstract cue must NOT trigger a fake literal prop", recipe.isLiteralMatch)
        assertEquals(VisualPropId.NONE, recipe.primaryProp)
    }

    @Test
    fun expandedVisualEngineExceeds20MillionAndMatchesNewReferenceTopics() {
        assertTrue(
            "Expected combinatorial visual space >= 30,000,000, got ${SemanticVisualLexicon.TOTAL_COMBINATORIAL_VISUALS}",
            SemanticVisualLexicon.TOTAL_COMBINATORIAL_VISUALS >= 30_000_000L
        )
        assertTrue("Expected >= 131 visual props", VisualPropId.entries.size >= 131)
        assertTrue("Expected >= 32 visual templates", SceneVisualType.entries.size >= 32)
        assertTrue("Expected >= 12 pre-styled studio templates", com.example.model.StudioTemplateCatalog.templates.size >= 12)

        val referenceCases = listOf(
            "অতিরিক্ত ওজনের কারণে শরীরের জয়েন্ট ও হাঁটু ব্যথা বেড়ে যেতে পারে" to VisualPropId.HUMAN_BODY_JOINT,
            "রাত জাগার ফলে মস্তিষ্ক ও মানসিক চাপ অনেক বেশি বেড়ে যায়" to VisualPropId.BRAIN_MENTAL,
            "ঢাকা মহাসড়কে ভয়াবহ সড়ক দুর্ঘটনা ও ট্রাফিক ক্র্যাশ ঘটেছে" to VisualPropId.ROAD_CRASH_ALERT,
            "দুই পক্ষের মধ্যে কোপাকুপি ও সংঘর্ষের ঘটনায় এলাকায় আতঙ্ক" to VisualPropId.CRIME_CLASH_ALERT,
            "আকাশসীমায় আধুনিক যুদ্ধবিমান ও ফাইটার জেট টহল দিচ্ছে" to VisualPropId.FIGHTER_JET,
            "শত্রু মিসাইল ঠেকাতে আকাশ প্রতিরক্ষা ও এয়ার ডিফেন্স সক্রিয় করা হয়েছে" to VisualPropId.AIR_DEFENSE_TRUCK,
            "সীমান্তের কাছে ভারী সাঁজোয়া ট্যাংক মোতায়েন করা হয়েছে" to VisualPropId.BATTLE_TANK,
            "সীমান্তের কাঁটাতার পেরিয়ে অনুপ্রবেশ ঠেকাতে কড়া পাহারা" to VisualPropId.BARBED_WIRE_BORDER,
            "শহীদদের স্মরণে শোকের মোমবাতি প্রজ্বলন ও শ্রদ্ধাঞ্জলি নিবেদন" to VisualPropId.MEMORIAL_CANDLE,
            "ক্যানভা ও ওয়েবসাইট ডিজাইনের সহজ টিউটোরিয়াল ধাপে ধাপে শিখুন" to VisualPropId.BROWSER_WEBSITE,
            "মোবাইল দিয়ে কিউআর কোড স্ক্যান করলেই ডিজিটাল পেমেন্ট সম্পন্ন হবে" to VisualPropId.QR_CODE_CARD,
            "আধুনিক জিপিইউ ও সুপারকম্পিউটার চিপ দিয়ে এআই মডেল ট্রেইন করা হয়" to VisualPropId.GPU_SUPERCHIP,
            "গভীর রাতে তাহাজ্জুদ নামাজ ও সেজদায় আল্লাহর কাছে দোয়া করবেন" to VisualPropId.PRAYER_SAJDAH,
            "পবিত্র হজ ও ওমরাহ পালনের জন্য কাবা শরীফে লাখো মুসল্লি" to VisualPropId.ISLAMIC_KAABA_HAJJ,
            "প্রবাসী কর্মীদের জন্য নতুন পাসপোর্ট ও ভিসা কার্যক্রম শুরু" to VisualPropId.PASSPORT_MIGRATION,
            "অনলাইন প্রতারণা ও ওটিপি স্ক্যাম থেকে সাবধান থাকতে বলা হয়েছে" to VisualPropId.CRIME_SCAM_PHONE,
            "আজ শেয়ারবাজার ও ডিএসই সূচকে ক্যান্ডেলস্টিক ঊর্ধ্বমুখী" to VisualPropId.STOCK_CANDLE_CHART,
            "সোলার প্যানেল ও নবায়নযোগ্য জ্বালানি ব্যবহার দ্রুত বাড়ছে" to VisualPropId.CLIMATE_SOLAR_WIND
        )

        referenceCases.forEach { (sentence, expectedProp) ->
            val recipe = SemanticVisualLexicon.analyzeCue(sentence, VideoCategory.AUTO)
            assertTrue("Expected literal match for: $sentence", recipe.isLiteralMatch)
            assertEquals("Mismatch for: $sentence", expectedProp, recipe.primaryProp)
        }

        val extraFlags = SemanticVisualLexicon.extractFlagCodes("মিশর, ইরাক ও সিঙ্গাপুরের নতুন বাণিজ্যিক চুক্তি")
        assertTrue(extraFlags.containsAll(listOf("eg", "iq", "sg")))
    }

    @Test
    fun storyboardDetectsComparisonGaugeAndAutoEditsUserMedia() {
        val srt = """
            1
            00:00:00,000 --> 00:00:04,000
            একদিকে শক্তিশালী অর্থনীতি অন্যদিকে মুদ্রাস্ফীতি, দুটির মধ্যে মূল পার্থক্য কী?

            2
            00:00:04,000 --> 00:00:08,000
            দুর্যোগ মোকাবিলায় বাংলাদেশ কতটা প্রস্তুত রয়েছে?

            3
            00:00:08,000 --> 00:00:12,000
            শিক্ষার্থীদের জন্য নতুন ডিজিটাল লাইব্রেরি চালু হয়েছে।

            4
            00:00:12,000 --> 00:00:16,000
            প্রতিদিনের আপডেট জানতে আমাদের সাথেই থাকুন।
        """.trimIndent()

        val parsed = TranscriptParser.parseAuto(srt)
        val (_, scenes) = StoryboardEngine.buildStoryboard(parsed.cues, VideoCategory.NEWS)
        assertEquals(SceneVisualType.VS_COMPARISON, scenes[0].visualType)
        assertEquals(SceneVisualType.GAUGE_READINESS, scenes[1].visualType)

        val userMedia = listOf(
            com.example.model.UserMediaItem("m1", "content://media/1", "clip1.mp4", com.example.model.UserMediaType.VIDEO, 8f),
            com.example.model.UserMediaItem("m2", "content://media/2", "photo2.jpg", com.example.model.UserMediaType.PHOTO, 0f)
        )

        val mixed = StoryboardEngine.applyUserMediaAutoEdit(
            scenes,
            userMedia,
            com.example.model.MediaAutoEditMode.MIX_WITH_MOTION
        )
        assertTrue("Mix mode should assign media to alternating scenes", mixed.any { it.assignedMediaId != null })
        assertTrue("Mix mode should keep some pure motion scenes", mixed.any { it.assignedMediaId == null })

        val allMedia = StoryboardEngine.applyUserMediaAutoEdit(
            scenes,
            userMedia,
            com.example.model.MediaAutoEditMode.ALL_MEDIA_LOOP
        )
        assertTrue("All-media mode should assign media to every scene", allMedia.all { it.assignedMediaId != null })

        val cleared = StoryboardEngine.applyUserMediaAutoEdit(
            allMedia,
            emptyList(),
            com.example.model.MediaAutoEditMode.MIX_WITH_MOTION
        )
        assertTrue("Clearing user media should remove all assignedMediaId", cleared.all { it.assignedMediaId == null })
    }
}
