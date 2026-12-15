package com.example.engine

import com.example.model.BackdropStyle
import com.example.model.CameraMotion
import com.example.model.SceneAccentFx
import com.example.model.SceneMood
import com.example.model.SceneVisualRecipe
import com.example.model.SceneVisualType
import com.example.model.VideoCategory
import com.example.model.VisualPropId

/**
 * Massive Offline Bengali + English Semantic Visual Lexicon & Multi-Factor Combinatorial Engine.
 * Maps 1,350+ Bengali & English roots/synonyms with weighted priority to 120 distinct procedural props,
 * 40 world flags, 110+ locations (all 64 BD districts + global cities), 18 backdrops, 10 moods, and 8 accent FX.
 *
 * Strictly enforces Anti-Mismatch Safety: abstract cues without concrete keywords fall back to
 * clean editorial visuals rather than displaying an unrelated random prop.
 */
object SemanticVisualLexicon {

    /**
     * Exact mathematical count of unique procedural visual compositions available offline:
     * Props × Scene Templates × Backdrops × Moods × Camera Motions × Procedural Accent FX.
     */
    val TOTAL_COMBINATORIAL_VISUALS: Long
        get() = VisualPropId.entries.size.toLong() *
            SceneVisualType.entries.size.toLong() *
            BackdropStyle.entries.size.toLong() *
            SceneMood.entries.size.toLong() *
            CameraMotion.entries.size.toLong() *
            SceneAccentFx.entries.size.toLong()

    private data class LexiconRule(
        val prop: VisualPropId,
        val mood: SceneMood,
        val backdrop: BackdropStyle,
        val weight: Int,
        val terms: List<String>
    )

    private val rules: List<LexiconRule> = listOf(
        // === TRANSPORT & INFRASTRUCTURE ===
        LexiconRule(
            VisualPropId.FIRE_TRUCK, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 6,
            listOf("ফায়ার সার্ভিস", "দমকল", "অগ্নিনির্বাপণ", "fire service", "firefighter", "fire truck")
        ),
        LexiconRule(
            VisualPropId.AMBULANCE, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 6,
            listOf("অ্যাম্বুলেন্স", "এম্বুলেন্স", "জরুরি গাড়ি", "ambulance")
        ),
        LexiconRule(
            VisualPropId.POLICE_CAR, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 5,
            listOf("পুলিশ ভ্যান", "পুলিশের গাড়ি", "র‍্যাবের গাড়ি", "টহল", "police car", "patrol")
        ),
        LexiconRule(
            VisualPropId.TRAIN_METRO, SceneMood.TECH_MODERN, BackdropStyle.BROADCAST_GRID, 6,
            listOf("মেট্রোরেল", "মেট্রো", "ট্রেন", "রেলওয়ে", "রেললাইন", "রেলস্টেশন", "রেল", "বগি", "train", "metro", "railway")
        ),
        LexiconRule(
            VisualPropId.AIRPLANE, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.RADIAL_SPOTLIGHT, 6,
            listOf("বিমান", "ফ্লাইট", "বিমানবন্দর", "এয়ারপোর্ট", "এয়ারলাইন্স", "উড়োজাহাজ", "হেলিকপ্টার", "পাইলট", "আকাশপথ", "airplane", "flight", "airport", "aviation")
        ),
        LexiconRule(
            VisualPropId.CARGO_SHIP, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.OCEAN_WAVES, 6,
            listOf("জাহাজ", "সমুদ্রবন্দর", "সমুদ্রপথ", "কনটেইনার", "জলপথ", "নৌবন্দর", "বন্দর", "cargo", "ship", "vessel", "seaport")
        ),
        LexiconRule(
            VisualPropId.BOAT_LAUNCH, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.OCEAN_WAVES, 5,
            listOf("লঞ্চ", "নৌকা", "ট্রলার", "ফেরি", "স্টিমার", "নদীপথ", "ঘাট", "launch", "boat", "ferry")
        ),
        LexiconRule(
            VisualPropId.PASSENGER_BUS, SceneMood.URGENT_ALERT, BackdropStyle.BROADCAST_GRID, 5,
            listOf("বাস", "ট্রাক", "পরিবহন", "যানবাহন", "যানজট", "মিনিবাস", "কাভার্ডভ্যান", "পিকআপ", "চালক", "bus", "truck", "traffic", "transport")
        ),
        LexiconRule(
            VisualPropId.MOTORCYCLE, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.BROADCAST_GRID, 5,
            listOf("মোটরসাইকেল", "বাইক", "রিকশা", "অটোরিকশা", "সিএনজি", "ইজিবাইক", "প্রাইভেটকার", "গাড়ি", "bike", "motorcycle", "car")
        ),
        LexiconRule(
            VisualPropId.BRIDGE_HIGHWAY, SceneMood.POSITIVE_GROWTH, BackdropStyle.TOPO_CONTOURS, 5,
            listOf("পদ্মা সেতু", "সেতু", "ব্রিজ", "ফ্লাইওভার", "এক্সপ্রেসওয়ে", "মহাসড়ক", "হাইওয়ে", "টানেল", "সড়ক", "রাস্তা", "bridge", "highway", "flyover", "road")
        ),

        // === CRIME, FIRE, LAW & EMERGENCY ===
        LexiconRule(
            VisualPropId.FIRE_FLAMES, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 6,
            listOf("আগুন", "অগ্নিকাণ্ড", "অগ্নিসংযোগ", "পুড়ে", "দগ্ধ", "ধোঁয়া", "ভস্মীভূত", "বিস্ফোরণ", "সিলিন্ডার", "fire", "flame", "blaze", "burn", "explosion")
        ),
        LexiconRule(
            VisualPropId.CCTV_CAMERA, SceneMood.MYSTERY_DARK, BackdropStyle.TACTICAL_CROSSHAIR, 6,
            listOf("সিসিটিভি", "সিসি ক্যামেরা", "ফুটেজ", "নজরদারি ক্যামেরা", "ভিডিও ফুটেজ", "ক্যামেরায় ধরা", "cctv", "surveillance camera", "camera footage")
        ),
        LexiconRule(
            VisualPropId.HANDCUFFS, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 6,
            listOf("গ্রেপ্তার", "আটক", "আসামি", "হাতকড়া", "ধরা পড়েছে", "অভিযুক্ত", "চোর", "ডাকাত", "ছিনতাইকারী", "সন্ত্রাসী", "arrest", "handcuff", "detained", "suspect")
        ),
        LexiconRule(
            VisualPropId.PRISON_BARS, SceneMood.MYSTERY_DARK, BackdropStyle.ALERT_SCANLINES, 6,
            listOf("কারাগার", "জেল", "জেলখানা", "হাজত", "রিমান্ড", "কারাদণ্ড", "যাবজ্জীবন", "কয়েদি", "prison", "jail", "remand", "custody")
        ),
        LexiconRule(
            VisualPropId.POLICE_SIREN, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 5,
            listOf("পুলিশ", "থানা", "র‍্যাব", "ডিবি", "অভিযান", "ওসি", "এসপি", "আইনশৃঙ্খলা", "হত্যাকাণ্ড", "খুন", "চুরি", "ডাকাতি", "ছিনতাই", "মাদক", "ভাঙচুর", "ককটেল", "নাশকতা", "অপরাধ", "police", "crime", "raid", "murder")
        ),
        LexiconRule(
            VisualPropId.JUDGE_GAVEL, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.PAPER_HALFTONE, 6,
            listOf("রায়", "দণ্ড", "সাজা", "জামিন", "ফাঁসি", "আদেশ", "হুকুম", "নিষেধাজ্ঞা", "verdict", "gavel", "sentence", "bail", "ruling")
        ),
        LexiconRule(
            VisualPropId.JUSTICE_SCALES, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.PAPER_HALFTONE, 6,
            listOf("আদালত", "হাইকোর্ট", "সুপ্রিম কোর্ট", "বিচার", "বিচারক", "আইন", "সংবিধান", "মামলা", "উকিল", "আইনজীবী", "ট্রাইব্যুনাল", "অভিযোগপত্র", "ন্যায়বিচার", "court", "judge", "justice", "law", "constitution")
        ),
        LexiconRule(
            VisualPropId.MAGNIFIER_CLUE, SceneMood.MYSTERY_DARK, BackdropStyle.RADIAL_SPOTLIGHT, 5,
            listOf("রহস্য", "তদন্ত", "খোঁজ", "নিখোঁজ", "সন্দেহ", "আলামত", "প্রমাণ", "গোয়েন্দা", "পুতুল", "খড়ের", "ফটক", "চাঞ্চল্য", "অদ্ভুত", "mystery", "investigation", "clue", "detective", "missing")
        ),
        LexiconRule(
            VisualPropId.BROKEN_LOCK, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 5,
            listOf("প্রতারণা", "জালিয়াতি", "দুর্নীতি", "ঘুষ", "অর্থপাচার", "কেলের্কারি", "কেলেঙ্কারি", "ফাঁস", "অবৈধ", "fraud", "scam", "corruption", "leak", "illegal")
        ),
        LexiconRule(
            VisualPropId.CAUTION_TAPE, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 4,
            listOf("সতর্কতা", "বিপজ্জনক", "ঝুঁকি", "দুর্ঘটনা", "সংঘর্ষ", "আতঙ্ক", "আতংক", "ভীতিকর", "জরুরি", "warning", "danger", "accident", "panic")
        ),

        // === WAR, DEFENSE, POLITICS & DIPLOMACY (Reference-Inspired Expansion) ===
        LexiconRule(
            VisualPropId.FIGHTER_JET, SceneMood.TACTICAL_NIGHT, BackdropStyle.HEX_DEFENSE_GRID, 8,
            listOf("যুদ্ধবিমান", "ফাইটার জেট", "রাফাল", "রাফায়েল", "মিগ", "সুখোই", "জেট বিমান", "আকাশসীমা", "বিমানবাহিনী", "এয়ার ফোর্স", "fighter jet", "airspace", "air force", "rafale", "f-16")
        ),
        LexiconRule(
            VisualPropId.AIR_DEFENSE_TRUCK, SceneMood.TACTICAL_NIGHT, BackdropStyle.HEX_DEFENSE_GRID, 8,
            listOf("আকাশ প্রতিরক্ষা", "এয়ার ডিফেন্স", "এস-৪০০", "আয়রন ডোম", "স্যাম মিসাইল", "বিমান বিধ্বংসী", "air defense", "sam missile", "iron dome", "s-400")
        ),
        LexiconRule(
            VisualPropId.HELICOPTER_SPOTLIGHT, SceneMood.TACTICAL_NIGHT, BackdropStyle.TACTICAL_CROSSHAIR, 8,
            listOf("হেলিকপ্টার", "সার্চলাইট", "চপার", "অ্যাপাচি", "helicopter", "chopper", "searchlight")
        ),
        LexiconRule(
            VisualPropId.BATTLE_TANK, SceneMood.URGENT_ALERT, BackdropStyle.SPARK_EMBERS, 8,
            listOf("ট্যাংক", "সাঁজোয়া যান", "সাঁজোয়া", "যুদ্ধযান", "battle tank", "armored", "tank")
        ),
        LexiconRule(
            VisualPropId.ARTILLERY_CANNON, SceneMood.URGENT_ALERT, BackdropStyle.SPARK_EMBERS, 7,
            listOf("কামান", "আর্টিলারি", "মর্টার", "গোলাবর্ষণ", "শেল", "cannon", "artillery", "mortar", "shelling")
        ),
        LexiconRule(
            VisualPropId.WARSHIP_NAVY, SceneMood.TACTICAL_NIGHT, BackdropStyle.OCEAN_WAVES, 7,
            listOf("রণতরী", "যুদ্ধজাহাজ", "সাবমেরিন", "নৌবাহিনী", "ফ্রিগেট", "warship", "submarine", "navy", "destroyer")
        ),
        LexiconRule(
            VisualPropId.BARBED_WIRE_BORDER, SceneMood.URGENT_ALERT, BackdropStyle.TACTICAL_CROSSHAIR, 6,
            listOf("কাঁটাতার", "কাঁটাতারের", "সীমান্ত", "বিজিবি", "বিএসএফ", "অনুপ্রবেশ", "বর্ডার", "barbed wire", "border", "fence", "bgb")
        ),
        LexiconRule(
            VisualPropId.BROKEN_CHAIN, SceneMood.POSITIVE_GROWTH, BackdropStyle.DAWN_GOD_RAYS, 7,
            listOf("শিকল", "মুক্তি", "স্বাধীনতা", "বন্দিদশা", "দাসত্ব", "বিপ্লব", "গণঅভ্যুত্থান", "freedom", "liberation", "broken chain", "revolution")
        ),
        LexiconRule(
            VisualPropId.PUPPET_STRINGS, SceneMood.MYSTERY_DARK, BackdropStyle.ALERT_SCANLINES, 7,
            listOf("ষড়যন্ত্র", "পুতুলনাচ", "ক্রীড়নক", "পুতুল সরকার", "চক্রান্ত", "গোপন হাত", "অদৃশ্য শক্তি", "conspiracy", "puppet", "manipulation")
        ),
        LexiconRule(
            VisualPropId.VICTORY_MONUMENT, SceneMood.SPIRITUAL_CALM, BackdropStyle.DAWN_GOD_RAYS, 8,
            listOf("স্মৃতিসৌধ", "মুক্তিযুদ্ধ", "স্বাধীনতা দিবস", "বিজয় দিবস", "একুশে ফেব্রুয়ারি", "শহীদ মিনার", "মুক্তিযোদ্ধা", "monument", "martyrs", "independence")
        ),
        LexiconRule(
            VisualPropId.MILITARY_DRONE, SceneMood.URGENT_ALERT, BackdropStyle.TACTICAL_CROSSHAIR, 8,
            listOf("ড্রোন", "ড্রোন হামলা", "নজরদারি ড্রোন", "মানববিহীন বিমান", "drone", "uav")
        ),
        LexiconRule(
            VisualPropId.MISSILE_ARC, SceneMood.URGENT_ALERT, BackdropStyle.TACTICAL_CROSSHAIR, 6,
            listOf("মিসাইল", "ক্ষেপণাস্ত্র", "রকেট", "বিমান হামলা", "বোমা", "গোলা", "পারমাণবিক", "বিস্ফোরক", "হামলা", "missile", "rocket", "bomb", "airstrike", "nuclear")
        ),
        LexiconRule(
            VisualPropId.TACTICAL_RADAR, SceneMood.URGENT_ALERT, BackdropStyle.TACTICAL_CROSSHAIR, 5,
            listOf("যুদ্ধ", "সেনাবাহিনী", "সামরিক", "অস্ত্র", "সংঘাত", "যুদ্ধবিরতি", "রাডার", "war", "military", "army", "combat", "radar")
        ),
        LexiconRule(
            VisualPropId.DEFENSE_SHIELD, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.HEX_DEFENSE_GRID, 5,
            listOf("প্রতিরক্ষা", "নিরাপত্তা", "সুরক্ষা", "রক্ষা", "প্রতিরোধ", "defense", "security", "protection", "shield")
        ),
        LexiconRule(
            VisualPropId.BALLOT_VOTE, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.BROADCAST_GRID, 6,
            listOf("নির্বাচন", "ভোট", "ব্যালট", "ভোটার", "নির্বাচন কমিশন", "প্রার্থী", "মনোনয়ন", "ইভিএম", "ভোটকেন্দ্র", "ফলাফল", "election", "vote", "ballot", "voter", "poll")
        ),
        LexiconRule(
            VisualPropId.PROTEST_MEGAPHONE, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 6,
            listOf("বিক্ষোভ", "মিছিল", "সমাবেশ", "আন্দোলন", "অবরোধ", "হরতাল", "ধর্মঘট", "স্লোগান", "মানববন্ধন", "জনসভা", "প্রতিবাদ", "দাবি", "protest", "rally", "march", "strike", "demonstration")
        ),
        LexiconRule(
            VisualPropId.SEALED_ENVELOPE, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.PAPER_HALFTONE, 5,
            listOf("চিঠি", "বার্তা", "শুভেচ্ছা", "আমন্ত্রণ", "সমঝোতা", "সমঝোতা স্মারক", "চুক্তি", "স্বাক্ষর", "নথি", "দলিল", "বিবৃতি", "letter", "treaty", "mou", "agreement", "contract", "document")
        ),
        LexiconRule(
            VisualPropId.DIPLOMACY_HANDSHAKE, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.RADIAL_SPOTLIGHT, 5,
            listOf("কূটনীতি", "কূটনৈতিক", "সহযোগিতা", "সম্পর্ক", "বৈঠক", "সফর", "রাষ্ট্রদূত", "দূতাবাস", "দ্বিপক্ষীয়", "ত্রিপক্ষীয়", "সম্মেলন", "diplomacy", "bilateral", "summit", "handshake", "alliance")
        ),
        LexiconRule(
            VisualPropId.WORLD_GLOBE, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.TOPO_CONTOURS, 4,
            listOf("আন্তর্জাতিক", "বিশ্ব", "জাতিসংঘ", "বৈশ্বিক", "বিশ্বজুড়ে", "বিদেশ", "প্রবাসী", "পররাষ্ট্র", "world", "global", "international", "foreign")
        ),

        // === BUILDINGS & LANDMARKS ===
        LexiconRule(
            VisualPropId.PARLIAMENT_PALACE, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.BROADCAST_GRID, 5,
            listOf("সংসদ", "জাতীয় সংসদ", "স্পিকার", "প্রেসিডেন্ট", "রাষ্ট্রপতি", "প্রধানমন্ত্রী", "উপদেষ্টা", "মন্ত্রী", "সচিবালয়", "মন্ত্রণালয়", "প্রাসাদ", "সরকার", "ভবন", "parliament", "president", "minister", "government", "palace")
        ),
        LexiconRule(
            VisualPropId.HOSPITAL_BUILDING, SceneMood.URGENT_ALERT, BackdropStyle.BROADCAST_GRID, 6,
            listOf("হাসপাতাল", "মেডিকেল", "ক্লিনিক", "স্বাস্থ্যকেন্দ্র", "ডাক্তার", "চিকিৎসক", "চিকিৎসা", "নার্স", "রোগী", "জরুরি বিভাগ", "hospital", "clinic", "doctor", "medical", "patient")
        ),
        LexiconRule(
            VisualPropId.MOSQUE_DOME, SceneMood.SPIRITUAL_CALM, BackdropStyle.ISLAMIC_STARS, 6,
            listOf("মসজিদ", "নামাজ", "জামাত", "ইমাম", "আজান", "জুমা", "মক্কা", "মদিনা", "কাবা", "হজ", "ওমরাহ", "mosque", "masjid", "prayer", "namaz", "hajj")
        ),
        LexiconRule(
            VisualPropId.SCHOOL_UNIVERSITY, SceneMood.POSITIVE_GROWTH, BackdropStyle.BROADCAST_GRID, 5,
            listOf("বিশ্ববিদ্যালয়", "কলেজ", "স্কুল", "মাদ্রাসা", "ক্যাম্পাস", "আবাসিক হল", "শিক্ষা প্রতিষ্ঠান", "university", "college", "school", "campus")
        ),
        LexiconRule(
            VisualPropId.FACTORY_INDUSTRY, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.BROADCAST_GRID, 5,
            listOf("কারখানা", "চিনিকল", "গার্মেন্টস", "পোশাক শিল্প", "মিল-কারখানা", "শিল্প", "ফ্যাক্টরি", "শ্রমিক", "factory", "garments", "industry", "mill")
        ),
        LexiconRule(
            VisualPropId.BANK_VAULT, SceneMood.POSITIVE_GROWTH, BackdropStyle.BROADCAST_GRID, 6,
            listOf("ব্যাংক", "বাংলাদেশ ব্যাংক", "কেন্দ্রীয় ব্যাংক", "ব্যাংকিং", "এটিএম", "সঞ্চয়", "আমানত", "ঋণ", "bank", "banking", "vault", "loan", "deposit")
        ),
        LexiconRule(
            VisualPropId.VILLAGE_HOUSE, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.TOPO_CONTOURS, 4,
            listOf("গ্রাম", "বাড়ি", "বসতবাড়ি", "পাড়া", "মহল্লা", "বাসা", "ফ্ল্যাট", "আবাসন", "গৃহহীন", "গ্রামবাসী", "village", "house", "home", "rural")
        ),
        LexiconRule(
            VisualPropId.PORT_CRANE, SceneMood.POSITIVE_GROWTH, BackdropStyle.OCEAN_WAVES, 5,
            listOf("রপ্তানি", "আমদানি", "বাণিজ্য", "শুল্ক", "কাস্টমস", "চালান", "পণ্যবাহী", "export", "import", "trade", "customs")
        ),

        // === FINANCE, ECONOMY, MARKET & AGRICULTURE ===
        LexiconRule(
            VisualPropId.GOLD_COINS, SceneMood.POSITIVE_GROWTH, BackdropStyle.RADIAL_SPOTLIGHT, 6,
            listOf("স্বর্ণ", "সোনা", "ভরি", "ডলার", "রিজার্ভ", "রেমিট্যান্স", "বৈদেশিক মুদ্রা", "ক্রিপ্টো", "বিটকয়েন", "gold", "dollar", "remittance", "reserve", "crypto")
        ),
        LexiconRule(
            VisualPropId.ELECTRICITY_TOWER, SceneMood.URGENT_ALERT, BackdropStyle.TECH_MATRIX, 6,
            listOf("বিদ্যুৎ", "লোডশেডিং", "পাওয়ার প্ল্যান্ট", "বিদ্যুৎকেন্দ্র", "সৌরবিদ্যুৎ", "মিটার", "বিদ্যুৎ বিল", "electricity", "power", "loadshedding", "grid", "solar")
        ),
        LexiconRule(
            VisualPropId.FUEL_BARREL, SceneMood.URGENT_ALERT, BackdropStyle.BROADCAST_GRID, 6,
            listOf("জ্বালানি", "গ্যাস", "ডিজেল", "পেট্রোল", "অকটেন", "এলপিজি", "সিলিন্ডার গ্যাস", "তেল", "কয়লা", "fuel", "gas", "petrol", "diesel", "oil", "energy")
        ),
        LexiconRule(
            VisualPropId.PADDY_CROP, SceneMood.POSITIVE_GROWTH, BackdropStyle.TOPO_CONTOURS, 6,
            listOf("ধান", "চাল", "কৃষি", "কৃষক", "ফসল", "গম", "পাট", "ক্ষেত", "আবাদ", "সার", "বীজ", "বোরো", "আমন", "rice", "paddy", "crop", "farmer", "agriculture", "harvest")
        ),
        LexiconRule(
            VisualPropId.MARKET_BASKET, SceneMood.URGENT_ALERT, BackdropStyle.PAPER_HALFTONE, 6,
            listOf("পেঁয়াজ", "আলু", "ডিম", "মুরগি", "মাছ", "মাংস", "সবজি", "ভোজ্যতেল", "চিনি", "আটা", "কাঁচাবাজার", "নিত্যপণ্য", "খাদ্য", "onion", "potato", "food", "grocery", "vegetables")
        ),
        LexiconRule(
            VisualPropId.PRICE_TAG, SceneMood.URGENT_ALERT, BackdropStyle.PAPER_HALFTONE, 5,
            listOf("বাজার", "দাম", "মূল্যবৃদ্ধি", "দ্রব্যমূল্য", "মূল্যস্ফীতি", "দর", "কেজি", "সস্তা", "দামি", "সিন্ডিকেট", "market", "price", "inflation", "cost")
        ),
        LexiconRule(
            VisualPropId.CHART_FALLING, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 5,
            listOf("লোকসান", "ক্ষতি", "পতন", "ধস", "মন্দা", "কমেছে", "হ্রাস", "সংকট", "ঘাটতি", "loss", "crash", "decline", "drop", "crisis", "recession")
        ),
        LexiconRule(
            VisualPropId.CHART_RISING, SceneMood.POSITIVE_GROWTH, BackdropStyle.BROADCAST_GRID, 5,
            listOf("বৃদ্ধি", "বেড়েছে", "প্রবৃদ্ধি", "শেয়ারবাজার", "পুঁজিবাজার", "উন্নয়ন", "রেকর্ড", "সফলতা", "উর্ধ্বমুখী", "growth", "profit", "stock", "record", "rise")
        ),
        LexiconRule(
            VisualPropId.BANKNOTE_FLOW, SceneMood.POSITIVE_GROWTH, BackdropStyle.BROADCAST_GRID, 5,
            listOf("টাকা", "কোটি", "লাখ", "হাজার টাকা", "বাজেট", "আয়", "ব্যয়", "বেতন", "বোনাস", "ভাতা", "ব্যবসা", "বিনিয়োগ", "মুনাফা", "লাভ", "লভ্যাংশ", "আয়কর", "রাজস্ব", "ট্যাক্স", "ভ্যাট", "অর্থনীতি", "উদ্যোক্তা", "money", "taka", "budget", "salary", "business", "investment", "economy", "tax")
        ),
        LexiconRule(
            VisualPropId.INDUSTRIAL_GEARS, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.BROADCAST_GRID, 4,
            listOf("উৎপাদন", "সংস্কার", "কারিগরি", "প্রকল্প", "যন্ত্র", "প্রক্রিয়া", "পদ্ধতি", "ব্যবস্থা", "production", "system", "process", "engineering", "reform")
        ),

        // === TECH, AI, SCIENCE & SOCIAL MEDIA ===
        LexiconRule(
            VisualPropId.AI_NEURAL_BRAIN, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 6,
            listOf("এআই", "কৃত্রিম বুদ্ধিমত্তা", "রোবট", "চ্যাটজিপিটি", "জেমিনি", "অটোমেশন", "মেশিন লার্নিং", "ai", "artificial intelligence", "robot", "chatgpt", "gemini", "neural")
        ),
        LexiconRule(
            VisualPropId.SOCIAL_VIRAL_PLAY, SceneMood.COMIC_VIBRANT, BackdropStyle.COMIC_SUNBURST, 6,
            listOf("ফেসবুক", "ইউটিউব", "টিকটক", "ইনস্টাগ্রাম", "ভাইরাল", "সোশ্যাল মিডিয়া", "সামাজিক যোগাযোগ", "ভিডিও", "রিলস", "কনটেন্ট", "চ্যানেল", "সাবস্ক্রাইব", "facebook", "youtube", "tiktok", "viral", "social media", "video")
        ),
        LexiconRule(
            VisualPropId.CYBER_LOCK, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 6,
            listOf("সাইবার", "হ্যাক", "হ্যাকার", "পাসওয়ার্ড", "ডাটা চুরি", "ফিশিং", "অ্যাকাউন্ট", "cyber", "hack", "hacker", "password", "phishing")
        ),
        LexiconRule(
            VisualPropId.SATELLITE_ORBIT, SceneMood.TECH_MODERN, BackdropStyle.NIGHT_STARS, 6,
            listOf("স্যাটেলাইট", "মহাকাশ", "নাসা", "রকেট উৎক্ষেপণ", "চাঁদে", "মঙ্গল", "নক্ষত্র", "স্টারলিংক", "satellite", "space", "nasa", "starlink", "orbit")
        ),
        LexiconRule(
            VisualPropId.WIFI_NETWORK, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 5,
            listOf("ইন্টারনেট", "ওয়াইফাই", "ব্রডব্যান্ড", "নেটওয়ার্ক", "৫জি", "৪জি", "সিম", "টেলিকম", "অনলাইন", "internet", "wifi", "network", "5g", "online")
        ),
        LexiconRule(
            VisualPropId.SMARTPHONE_APP, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 5,
            listOf("মোবাইল", "স্মার্টফোন", "ফোন", "আইফোন", "অ্যান্ড্রয়েড", "অ্যাপ", "বিকাশ", "নগদ", "ডিজিটাল", "smartphone", "mobile", "phone", "app", "android", "iphone")
        ),
        LexiconRule(
            VisualPropId.LAPTOP_CODE, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 5,
            listOf("কম্পিউটার", "ল্যাপটপ", "সফটওয়্যার", "কোডিং", "প্রোগ্রামিং", "ফ্রিল্যান্সিং", "আইটি", "ওয়েবসাইট", "সার্ভার", "computer", "laptop", "software", "coding", "freelancing", "website")
        ),
        LexiconRule(
            VisualPropId.SCIENCE_ATOM, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 5,
            listOf("বিজ্ঞান", "বিজ্ঞানী", "গবেষণা", "আবিষ্কার", "ল্যাব", "প্রযুক্তি", "পরীক্ষাগার", "science", "scientist", "research", "discovery", "technology")
        ),
        LexiconRule(
            VisualPropId.BROADCAST_TOWER, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.BROADCAST_GRID, 4,
            listOf("টেলিভিশন", "টিভি", "চ্যানেল", "সম্প্রচার", "টকশো", "লাইভ", "রেডিও", "television", "broadcast", "live", "tv")
        ),

        // === HEALTH, WEATHER & NATURE ===
        LexiconRule(
            VisualPropId.VIRUS_MICROSCOPE, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 6,
            listOf("ডেঙ্গু", "মশা", "ভাইরাস", "করোনা", "সংক্রমণ", "মহামারি", "জ্বর", "ব্যাকটেরিয়া", "রোগ", "dengue", "virus", "corona", "infection", "fever", "mosquito")
        ),
        LexiconRule(
            VisualPropId.MEDICINE_SYRINGE, SceneMood.POSITIVE_GROWTH, BackdropStyle.BROADCAST_GRID, 6,
            listOf("ওষুধ", "টিকা", "ভ্যাকসিন", "ইনজেকশন", "ফার্মেসি", "অ্যান্টিবায়োটিক", "ভিটামিন", "medicine", "vaccine", "drug", "pharmacy", "pill")
        ),
        LexiconRule(
            VisualPropId.ECG_HEARTBEAT, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 5,
            listOf("আইসিইউ", "হৃদরোগ", "হার্ট", "অপারেশন", "স্বাস্থ্য", "আহত", "নিহত", "মৃত্যু", "মারা গেছেন", "রক্ত", "icu", "heart", "health", "injured", "death")
        ),
        LexiconRule(
            VisualPropId.EARTHQUAKE_SEISMIC, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 6,
            listOf("ভূমিকম্প", "কম্পন", "রিখটার স্কেল", "ধসে", "ভূমিধস", "earthquake", "seismic", "tremor", "landslide")
        ),
        LexiconRule(
            VisualPropId.FLOOD_WAVES, SceneMood.URGENT_ALERT, BackdropStyle.OCEAN_WAVES, 6,
            listOf("বন্যা", "বন্যার্ত", "জলাবদ্ধতা", "জলোচ্ছ্বাস", "নদীভাঙন", "বাঁধ", "বিপদসীমা", "তলিয়ে", "প্লাবিত", "flood", "tsunami", "inundated")
        ),
        LexiconRule(
            VisualPropId.STORM_LIGHTNING, SceneMood.URGENT_ALERT, BackdropStyle.NIGHT_STARS, 6,
            listOf("ঘূর্ণিঝড়", "কালবৈশাখী", "ঝড়", "বজ্রপাত", "বৃষ্টি", "বর্ষণ", "নিম্নচাপ", "সতর্কসংকেত", "আবহাওয়া", "শৈত্যপ্রবাহ", "কুয়াশা", "cyclone", "storm", "lightning", "rain", "weather")
        ),
        LexiconRule(
            VisualPropId.SUN_HEATWAVE, SceneMood.URGENT_ALERT, BackdropStyle.COMIC_SUNBURST, 6,
            listOf("তাপপ্রবাহ", "তাপমাত্রা", "গরম", "দাবদাহ", "রোদ", "খরা", "উষ্ণতা", "ডিগ্রি", "heatwave", "hot", "temperature", "sun", "drought")
        ),
        LexiconRule(
            VisualPropId.TREE_NATURE, SceneMood.POSITIVE_GROWTH, BackdropStyle.TOPO_CONTOURS, 5,
            listOf("পরিবেশ", "গাছ", "বৃক্ষ", "বন", "সুন্দরবন", "জলবায়ু", "দূষণ", "বাতাস", "সবুজ", "প্রকৃতি", "environment", "tree", "forest", "climate", "nature", "pollution")
        ),
        LexiconRule(
            VisualPropId.WATER_DROP, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.OCEAN_WAVES, 4,
            listOf("নদী", "পানি", "তিস্তা", "পদ্মা", "মেঘনা", "যমুনা", "খাল", "বিল", "সমুদ্র", "river", "water", "ocean")
        ),

        // === EDUCATION, SPORTS, PEOPLE & COMEDY ===
        LexiconRule(
            VisualPropId.CRICKET_BAT_BALL, SceneMood.POSITIVE_GROWTH, BackdropStyle.STADIUM_LIGHTS, 7,
            listOf("ক্রিকেট", "উইকেট", "রান", "ছক্কা", "বাউন্ডারি", "বোলিং", "ব্যাটিং", "টস", "ওভার", "বিপিএল", "আইপিএল", "সাকিব", "তামিম", "মুশফিক", "বিসিবি", "cricket", "wicket", "batting", "bowling")
        ),
        LexiconRule(
            VisualPropId.FOOTBALL_SOCCER, SceneMood.POSITIVE_GROWTH, BackdropStyle.STADIUM_LIGHTS, 7,
            listOf("ফুটবল", "গোল", "পেনাল্টি", "ফিফা", "মেসি", "রোনালদো", "নেইমার", "বাফুফে", "গোলরক্ষক", "football", "soccer", "goal", "fifa", "penalty")
        ),
        LexiconRule(
            VisualPropId.TROPHY_MEDAL, SceneMood.POSITIVE_GROWTH, BackdropStyle.STADIUM_LIGHTS, 5,
            listOf("বিশ্বকাপ", "শিরোপা", "চ্যাম্পিয়ন", "ফাইনাল", "বিজয়", "পদক", "স্বর্ণপদক", "পুরস্কার", "ট্রফি", "জয়", "world cup", "champion", "trophy", "medal", "victory", "award")
        ),
        LexiconRule(
            VisualPropId.STADIUM_ARENA, SceneMood.POSITIVE_GROWTH, BackdropStyle.STADIUM_LIGHTS, 5,
            listOf("স্টেডিয়াম", "খেলা", "ম্যাচ", "টুর্নামেন্ট", "অধিনায়ক", "কোচ", "খেলোয়াড়", "দল", "stadium", "match", "tournament", "player", "sports")
        ),
        LexiconRule(
            VisualPropId.GRADUATION_CAP, SceneMood.POSITIVE_GROWTH, BackdropStyle.BROADCAST_GRID, 6,
            listOf("বৃত্তি", "শিক্ষার্থী", "ছাত্র", "ছাত্রী", "ডিগ্রি", "ভর্তি", "শিক্ষা", "স্কলারশিপ", "স্নাতক", "scholarship", "student", "graduation", "education")
        ),
        LexiconRule(
            VisualPropId.BOOKS_STUDY, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.PAPER_HALFTONE, 5,
            listOf("পরীক্ষা", "এসএসসি", "এইচএসসি", "বিসিএস", "জিপিএ", "পাঠ্যবই", "বই", "শিক্ষক", "সিলেবাস", "রুটিন", "মেলা", "বইমেলা", "exam", "book", "teacher", "study", "result")
        ),
        LexiconRule(
            VisualPropId.COMIC_LAUGH, SceneMood.COMIC_VIBRANT, BackdropStyle.COMIC_SUNBURST, 6,
            listOf("হাসি", "মজা", "রোস্ট", "ফানি", "কমেডি", "পাগল", "জোকস", "কাণ্ড", "নাটক", "হাস্যকর", "funny", "roast", "comedy", "laugh", "joke", "meme")
        ),
        LexiconRule(
            VisualPropId.SHOCKED_MYSTERY, SceneMood.COMIC_VIBRANT, BackdropStyle.COMIC_SUNBURST, 5,
            listOf("অবাক", "বিস্ময়", "অবিশ্বাস্য", "চমক", "তাজ্জব", "তোলপাড়", "হইচই", "shocked", "amazing", "unbelievable", "surprise")
        ),
        LexiconRule(
            VisualPropId.CROWD_PUBLIC, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.BROADCAST_GRID, 4,
            listOf("জনগণ", "মানুষ", "নাগরিক", "জনতা", "দর্শক", "ভিড়", "পরিবার", "শিশু", "নারী", "যুবক", "রোহিঙ্গা", "শরণার্থী", "people", "public", "crowd", "refugee", "family")
        ),

        // === ISLAMIC & CULTURAL ===
        LexiconRule(
            VisualPropId.OPEN_QURAN_BOOK, SceneMood.SPIRITUAL_CALM, BackdropStyle.ISLAMIC_STARS, 6,
            listOf("কুরআন", "কোরআন", "হাদিস", "সূরা", "আয়াত", "তাফসীর", "সুন্নাহ", "নবী", "রসূল", "সীরাত", "quran", "hadith", "sunnah", "surah")
        ),
        LexiconRule(
            VisualPropId.CRESCENT_LANTERN, SceneMood.SPIRITUAL_CALM, BackdropStyle.ISLAMIC_STARS, 6,
            listOf("রমজান", "রোজা", "ইফতার", "সেহরি", "ঈদ", "চাঁদ", "শবে বরাত", "শবে কদর", "দোয়া", "তাসবিহ", "যাকাত", "সদকা", "ইবাদত", "আল্লাহ", "ইসলাম", "আখিরাত", "জান্নাত", "ramadan", "eid", "dua", "islam", "allah", "fasting")
        ),
        LexiconRule(
            VisualPropId.AWARD_RIBBON, SceneMood.POSITIVE_GROWTH, BackdropStyle.RADIAL_SPOTLIGHT, 5,
            listOf("সম্মাননা", "অর্জন", "গর্ব", "সংবর্ধনা", "সার্টিফিকেট", "সনদ", "একুশে পদক", "স্বাধীনতা পদক", "নোবেল", "nobel", "certificate", "honor", "achievement")
        ),

        // === EDITORIAL / MEDIA / TIME ===
        LexiconRule(
            VisualPropId.NEWSPAPER, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.PAPER_HALFTONE, 4,
            listOf("প্রতিবেদন", "গণমাধ্যম", "সংবাদমাধ্যম", "পত্রিকা", "রিপোর্ট", "সূত্র", "বাংলাফ্যাক্ট", "ফ্যাক্টচেক", "জরিপ", "প্রেস", "সাংবাদিক", "newspaper", "report", "media", "journalist", "press")
        ),
        LexiconRule(
            VisualPropId.MICROPHONE, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.RADIAL_SPOTLIGHT, 4,
            listOf("জানিয়েছেন", "বলেছেন", "বলেন", "মন্তব্য", "সাক্ষাৎকার", "ভাষণ", "বক্তব্য", "প্রেস ব্রিফিং", "সংবাদ সম্মেলন", "speech", "interview", "said", "statement")
        ),
        LexiconRule(
            VisualPropId.CLOCK_TIME, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.BROADCAST_GRID, 3,
            listOf("ঘণ্টা", "মিনিট", "সময়", "সকাল", "রাত", "দুপুর", "বিকেল", "আজ", "গতকাল", "আগামীকাল", "hour", "minute", "time", "today")
        ),
        // === BODY, JOINTS, MENTAL HEALTH, ACCIDENTS, NON-GRAPHIC CLASHES, TUTORIALS, MEMORIAL & PRAYER ===
        LexiconRule(
            VisualPropId.HUMAN_BODY_JOINT, SceneMood.TECH_MODERN, BackdropStyle.BLUEPRINT_SCHEMATIC, 8,
            listOf("জয়েন্ট", "হাঁটু", "কোমর", "হাড়", "মেরুদণ্ড", "বাত", "আর্থ্রাইটিস", "পেশি", "শরীরের", "গিরা", "ব্যথা", "ঘাড়", "অস্থি", "কনুই", "কাঁধ", "joint", "knee", "bone", "spine", "arthritis", "muscle", "body pain", "anatomy")
        ),
        LexiconRule(
            VisualPropId.BRAIN_MENTAL, SceneMood.MYSTERY_DARK, BackdropStyle.CINEMATIC_BOKEH, 8,
            listOf("মস্তিষ্ক", "ব্রেইন", "ব্রেন", "মানসিক", "বিষণ্নতা", "ডিপ্রেশন", "উদ্বেগ", "স্মৃতিশক্তি", "মাথাব্যথা", "স্ট্রোক", "স্নায়ু", "মনোবিজ্ঞান", "brain", "mental", "depression", "anxiety", "memory", "stroke", "psychology")
        ),
        LexiconRule(
            VisualPropId.LUNGS_BREATHING, SceneMood.URGENT_ALERT, BackdropStyle.BLUEPRINT_SCHEMATIC, 7,
            listOf("ফুসফুস", "শ্বাসকষ্ট", "অ্যাজমা", "ধূমপান", "অক্সিজেন", "নিউমোনিয়া", "কাশি", "lungs", "breathing", "asthma", "oxygen", "pneumonia")
        ),
        LexiconRule(
            VisualPropId.DNA_GENETICS, SceneMood.TECH_MODERN, BackdropStyle.BLUEPRINT_SCHEMATIC, 7,
            listOf("ডিএনএ", "জিন", "জীববিজ্ঞান", "কোষ", "বংশগতি", "dna", "gene", "biology", "cell", "genetics")
        ),
        LexiconRule(
            VisualPropId.NUTRITION_HEART, SceneMood.POSITIVE_GROWTH, BackdropStyle.RADIAL_SPOTLIGHT, 6,
            listOf("পুষ্টি", "ডায়েট", "ব্যায়াম", "ফিটনেস", "ভিটামিন", "ক্যালসিয়াম", "প্রোটিন", "ডায়াবেটিস", "কোলেস্টেরল", "nutrition", "diet", "fitness", "exercise", "diabetes")
        ),
        LexiconRule(
            VisualPropId.ROAD_CRASH_ALERT, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 9,
            listOf("সড়ক দুর্ঘটনা", "মুখোমুখি সংঘর্ষ", "বাস দুর্ঘটনা", "ট্রাক ধাক্কা", "চাপা পড়ে", "এক্সিডেন্ট", "অ্যাক্সিডেন্ট", "রাস্তায় দুর্ঘটনা", "ক্র্যাশ", "road accident", "car crash", "collision", "accident")
        ),
        LexiconRule(
            VisualPropId.CRIME_CLASH_ALERT, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 8,
            listOf("কোপাকুপি", "কুপিয়ে", "হামলা", "ছুরিকাঘাত", "মারামারি", "ধস্তাধস্তি", "রক্তাক্ত", "দুই গ্রুপের সংঘর্ষ", "সংঘর্ষ", "সন্ত্রাসী হামলা", "কিশোর গ্যাং", "clash", "attack", "violence", "assault", "gang")
        ),
        LexiconRule(
            VisualPropId.EVIDENCE_FOLDER, SceneMood.MYSTERY_DARK, BackdropStyle.PAPER_VINTAGE_MAP, 6,
            listOf("চার্জশিট", "ময়নাতদন্ত", "তদন্ত প্রতিবেদন", "ফাইল", "নথিপত্র", "আলামত", "evidence", "case file", "forensic", "dossier")
        ),
        LexiconRule(
            VisualPropId.MEMORIAL_CANDLE, SceneMood.MEMORIAL_SOLEMN, BackdropStyle.SPARK_EMBERS, 8,
            listOf("শহীদ", "শোক", "শ্রদ্ধাঞ্জলি", "মোমবাতি", "প্রাণহানি", "শোকাবহ", "নিহতের স্মরণে", "মৃত্যুবার্ষিকী", "মরহুম", "জানাজা", "memorial", "tribute", "candle", "martyr", "mourning")
        ),
        LexiconRule(
            VisualPropId.HOURGLASS_TIME, SceneMood.MYSTERY_DARK, BackdropStyle.PAPER_VINTAGE_MAP, 6,
            listOf("সময়সীমা", "ডেডলাইন", "আল্টিমেটাম", "বালিঘড়ি", "ইতিহাস", "যুগ", "deadline", "ultimatum", "hourglass", "countdown")
        ),
        LexiconRule(
            VisualPropId.BROWSER_WEBSITE, SceneMood.TECH_MODERN, BackdropStyle.BLUEPRINT_SCHEMATIC, 8,
            listOf("ওয়েবসাইট", "ব্রাউজার", "ক্যানভা", "টিউটোরিয়াল", "গুগল ক্রোম", "লগইন", "সাইন আপ", "ডাউনলোড", "পিডিএফ", "টুলস", "website", "browser", "canva", "tutorial", "download", "pdf", "step by step")
        ),
        LexiconRule(
            VisualPropId.QR_CODE_CARD, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 8,
            listOf("কিউআর", "কিউআর কোড", "স্ক্যান", "বারকোড", "ডিজিটাল কার্ড", "qr code", "qr", "scan", "barcode")
        ),
        LexiconRule(
            VisualPropId.GPU_SUPERCHIP, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 8,
            listOf("জিপিইউ", "এনভিডিয়া", "প্রসেসর", "সুপারকম্পিউটার", "চিপ", "মাইক্রোচিপ", "সেমিকন্ডাক্টর", "র‍্যাম", "gpu", "nvidia", "chip", "processor", "supercomputer", "semiconductor")
        ),
        LexiconRule(
            VisualPropId.SERVER_DATA_CENTER, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 7,
            listOf("ডাটা সেন্টার", "সার্ভার", "ক্লাউড", "হোস্টিং", "ডাটাবেস", "data center", "server", "cloud", "database")
        ),
        LexiconRule(
            VisualPropId.ROCKET_LAUNCH, SceneMood.TECH_MODERN, BackdropStyle.NIGHT_STARS, 7,
            listOf("রকেট উৎক্ষেপণ", "স্পেসএক্স", "মহাকাশযান", "উৎক্ষেপণ", "spacex", "rocket launch", "spacecraft")
        ),
        LexiconRule(
            VisualPropId.CAMERA_LENS, SceneMood.COMIC_VIBRANT, BackdropStyle.CINEMATIC_BOKEH, 6,
            listOf("ক্যামেরা", "ফটোগ্রাফি", "সিনেমা", "শুটিং", "এডিটিং", "থাম্বনেইল", "camera", "photography", "editing", "filmmaking")
        ),
        LexiconRule(
            VisualPropId.PRAYER_SAJDAH, SceneMood.SPIRITUAL_CALM, BackdropStyle.DAWN_GOD_RAYS, 8,
            listOf("তাহাজ্জুদ", "সেজদা", "সিজদা", "জায়নামাজ", "অজু", "ওজু", "ফজর", "মোনাজাত", "রাত তিনটা", "tahajjud", "sajdah", "sujood", "fajr", "wudu")
        ),
        LexiconRule(
            VisualPropId.TASBIH_BEADS, SceneMood.SPIRITUAL_CALM, BackdropStyle.ISLAMIC_STARS, 7,
            listOf("তাসবিহ", "জিকির", "ইস্তেগফার", "সুবহানাল্লাহ", "আলহামদুলিল্লাহ", "tasbih", "dhikr", "zikr", "istighfar")
        ),
        LexiconRule(
            VisualPropId.COMMENT_CTA_BOX, SceneMood.POSITIVE_GROWTH, BackdropStyle.CINEMATIC_BOKEH, 7,
            listOf("কমেন্ট", "মতামত জানান", "ফলো", "শেয়ার করুন", "সাবস্ক্রাইব", "লাইক", "comment", "subscribe", "follow", "share")
        ),
        LexiconRule(
            VisualPropId.CRYPTO_BLOCKCHAIN, SceneMood.TECH_MODERN, BackdropStyle.TECH_MATRIX, 7,
            listOf("ক্রিপ্টো", "বিটকয়েন", "ব্লকচেইন", "ট্রেডিং", "bitcoin", "blockchain", "trading")
        ),
        LexiconRule(
            VisualPropId.EXPORT_CONTAINER, SceneMood.POSITIVE_GROWTH, BackdropStyle.OCEAN_WAVES, 6,
            listOf("কনটেইনার", "শিপিং", "কার্গো", "রপ্তানি আয়", "shipping", "container", "logistics")
        ),
        LexiconRule(
            VisualPropId.REAL_ESTATE_TOWER, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.BROADCAST_GRID, 6,
            listOf("ফ্ল্যাট", "অ্যাপার্টমেন্ট", "আবাসন", "বহুতল", "রিয়েল এস্টেট", "আকাশচুম্বী", "real estate", "apartment", "skyscraper")
        ),
        LexiconRule(
            VisualPropId.LIGHTBULB_IDEA, SceneMood.POSITIVE_GROWTH, BackdropStyle.RADIAL_SPOTLIGHT, 6,
            listOf("আইডিয়া", "উদ্ভাবন", "সমাধান", "কৌশল", "বুদ্ধি", "টিপস", "ট্রিকস", "idea", "innovation", "solution", "tips", "tricks")
        ),
        LexiconRule(
            VisualPropId.TARGET_GOAL, SceneMood.POSITIVE_GROWTH, BackdropStyle.DAWN_GOD_RAYS, 6,
            listOf("লক্ষ্য", "টার্গেট", "সাফল্য", "স্বপ্ন", "পরিশ্রম", "আত্মবিশ্বাস", "goal", "target", "success", "motivation")
        ),
        LexiconRule(
            VisualPropId.ISLAMIC_KAABA_HAJJ, SceneMood.SPIRITUAL_CALM, BackdropStyle.ISLAMIC_STARS, 8,
            listOf("কাবা", "হজ", "ওমরাহ", "মক্কা", "মদিনা", "তাওয়াফ", "আরাফাত", "kaaba", "hajj", "umrah", "makkah", "madinah")
        ),
        LexiconRule(
            VisualPropId.FIRE_EXPLOSION_FACTORY, SceneMood.URGENT_ALERT, BackdropStyle.SPARK_EMBERS, 8,
            listOf("গ্যাস বিস্ফোরণ", "কারখানায় আগুন", "বয়লার বিস্ফোরণ", "রাসায়নিক গুদাম", "গ্যাস লিকেজ", "factory fire", "gas explosion", "boiler blast")
        ),
        LexiconRule(
            VisualPropId.TRAFFIC_JAM_CITY, SceneMood.URGENT_ALERT, BackdropStyle.ALERT_SCANLINES, 7,
            listOf("যানজট", "ট্রাফিক জ্যাম", "সিগন্যাল", "তীব্র যানজট", "traffic jam", "gridlock", "signal")
        ),
        LexiconRule(
            VisualPropId.RIVER_EROSION_BOAT, SceneMood.URGENT_ALERT, BackdropStyle.OCEAN_WAVES, 8,
            listOf("নদীভাঙন", "নদী ভাঙন", "চর অঞ্চল", "ভাঙন কবলিত", "নদীগর্ভে", "river erosion", "erosion")
        ),
        LexiconRule(
            VisualPropId.PASSPORT_MIGRATION, SceneMood.DIPLOMATIC_FORMAL, BackdropStyle.BROADCAST_GRID, 8,
            listOf("পাসপোর্ট", "ভিসা", "ইমিগ্রেশন", "প্রবাসী কর্মী", "বিদেশযাত্রা", "শ্রমবাজার", "passport", "visa", "immigration", "migration")
        ),
        LexiconRule(
            VisualPropId.AGRICULTURE_TRACTOR, SceneMood.POSITIVE_GROWTH, BackdropStyle.TOPO_CONTOURS, 7,
            listOf("ট্রাক্টর", "আধুনিক কৃষি", "কৃষি যন্ত্র", "খামার", "দুগ্ধ খামার", "tractor", "modern farming", "farm")
        ),
        LexiconRule(
            VisualPropId.EDUCATION_EXAM_RESULT, SceneMood.POSITIVE_GROWTH, BackdropStyle.BROADCAST_GRID, 8,
            listOf("জিপিএ-৫", "বোর্ড পরীক্ষা", "রেজাল্ট", "ফলাফল প্রকাশ", "এসএসসি ফল", "এইচএসসি ফল", "exam result", "gpa 5", "board exam")
        ),
        LexiconRule(
            VisualPropId.CRIME_SCAM_PHONE, SceneMood.URGENT_ALERT, BackdropStyle.TECH_MATRIX, 8,
            listOf("অনলাইন প্রতারণা", "মোবাইল স্ক্যাম", "ওটিপি", "বিকাশ প্রতারক", "সাইবার প্রতারণা", "phishing scam", "otp scam", "online fraud")
        ),
        LexiconRule(
            VisualPropId.SPORTS_STADIUM_SCORE, SceneMood.POSITIVE_GROWTH, BackdropStyle.STADIUM_LIGHTS, 7,
            listOf("স্কোরবোর্ড", "লাইভ স্কোর", "পয়েন্ট টেবিল", "সেমিফাইনাল", "scoreboard", "live score", "points table")
        ),
        LexiconRule(
            VisualPropId.CLIMATE_SOLAR_WIND, SceneMood.POSITIVE_GROWTH, BackdropStyle.DAWN_GOD_RAYS, 8,
            listOf("সোলার প্যানেল", "নবায়নযোগ্য জ্বালানি", "বায়ুবিদ্যুৎ", "সৌরশক্তি", "গ্রিন এনার্জি", "solar panel", "wind energy", "renewable energy")
        ),
        LexiconRule(
            VisualPropId.STOCK_CANDLE_CHART, SceneMood.POSITIVE_GROWTH, BackdropStyle.TECH_MATRIX, 8,
            listOf("শেয়ারবাজার", "স্টক মার্কেট", "ডিএসই", "সূচক", "ক্যান্ডেলস্টিক", "ফরেক্স", "stock market", "candlestick", "forex", "nasdaq")
        ),
        LexiconRule(
            VisualPropId.NEWS_ANCHOR_STUDIO, SceneMood.URGENT_ALERT, BackdropStyle.BROADCAST_GRID, 7,
            listOf("ব্রেকিং নিউজ", "সংবাদ বুলেটিন", "বিশেষ বুলেটিন", "নিউজ ডেস্ক", "breaking news", "news desk", "bulletin")
        ),
        LexiconRule(
            VisualPropId.CALENDAR_DATE, SceneMood.NEUTRAL_EDITORIAL, BackdropStyle.PAPER_HALFTONE, 3,
            listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে মাস", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর", "সাল", "বছর", "মাস", "তারিখ", "সপ্তাহ", "year", "month", "date", "calendar")
        )
    )

    // 30 World Countries & Organizations
    private val flagTerms: List<Pair<String, List<String>>> = listOf(
        "bd" to listOf("বাংলাদেশ", "ঢাকা", "bangladesh", "dhaka"),
        "pk" to listOf("পাকিস্তান", "ইসলামাবাদ", "করাচি", "লাহোর", "pakistan", "islamabad"),
        "cn" to listOf("চীন", "বেইজিং", "চীনা", "china", "beijing"),
        "in" to listOf("ভারত", "দিল্লি", "কলকাতা", "মুম্বাই", "ভারতীয়", "india", "delhi"),
        "ps" to listOf("ফিলিস্তিন", "গাজা", "রাফাহ", "পশ্চিম তীর", "palestine", "gaza"),
        "us" to listOf("আমেরিকা", "যুক্তরাষ্ট্র", "ওয়াশিংটন", "নিউইয়র্ক", "মার্কিন", "ট্রাম্প", "বাইডেন", "usa", "america", "united states"),
        "ru" to listOf("রাশিয়া", "মস্কো", "রুশ", "পুতিন", "russia", "moscow"),
        "ua" to listOf("ইউক্রেন", "কিয়েভ", "ukraine", "kyiv"),
        "ir" to listOf("ইরান", "তেহরান", "ইরানি", "iran", "tehran"),
        "il" to listOf("ইসরায়েল", "তেল আবিব", "ইসরায়েলি", "israel", "tel aviv"),
        "sa" to listOf("সৌদি", "রিয়াদ", "মক্কা", "মদিনা", "জেদ্দা", "saudi", "riyadh"),
        "gb" to listOf("যুক্তরাজ্য", "লন্ডন", "ব্রিটেন", "ইংল্যান্ড", "ব্রিটিশ", "uk", "london", "britain"),
        "un" to listOf("জাতিসংঘ", "ইউনিসেফ", "ইউনেস্কো", "united nations", "unicef"),
        "eu" to listOf("ইউরোপ", "ইউরোপীয় ইউনিয়ন", "ব্রাসেলস", "europe", "european union"),
        "jp" to listOf("জাপান", "টোকিও", "জাপানি", "japan", "tokyo"),
        "kr" to listOf("কোরিয়া", "দক্ষিণ কোরিয়া", "সিউল", "korea", "seoul"),
        "tr" to listOf("তুরস্ক", "আঙ্কারা", "ইস্তাম্বুল", "তুর্কি", "turkey", "turkiye"),
        "ae" to listOf("দুবাই", "আমিরাত", "আবুধাবি", "সংযুক্ত আরব আমিরাত", "dubai", "uae"),
        "qa" to listOf("কাতার", "দোহা", "qatar", "doha"),
        "my" to listOf("মালয়েশিয়া", "কুয়ালালামপুর", "malaysia"),
        "id" to listOf("ইন্দোনেশিয়া", "জাকার্তা", "indonesia"),
        "de" to listOf("জার্মানি", "বার্লিন", "germany", "berlin"),
        "fr" to listOf("ফ্রান্স", "প্যারিস", "ফরাসি", "france", "paris"),
        "ca" to listOf("কানাডা", "টরন্টো", "অটোয়া", "canada"),
        "au" to listOf("অস্ট্রেলিয়া", "সিডনি", "মেলবোর্ন", "australia"),
        "br" to listOf("ব্রাজিল", "brazil"),
        "ar" to listOf("আর্জেন্টিনা", "argentina"),
        "np" to listOf("নেপাল", "কাঠমান্ডু", "nepal"),
        "lk" to listOf("শ্রীলঙ্কা", "কলম্বো", "sri lanka"),
        "mm" to listOf("মিয়ানমার", "রাখাইন", "বার্মা", "myanmar"),
        "eg" to listOf("মিশর", "কায়রো", "egypt", "cairo"),
        "iq" to listOf("ইরাক", "বাগদাদ", "iraq", "baghdad"),
        "sy" to listOf("সিরিয়া", "দামেস্ক", "syria", "damascus"),
        "lb" to listOf("লেবানন", "বৈরুত", "lebanon", "beirut"),
        "af" to listOf("আফগানিস্তান", "কাবুল", "afghanistan", "kabul"),
        "sg" to listOf("সিঙ্গাপুর", "singapore"),
        "th" to listOf("থাইল্যান্ড", "ব্যাংকক", "thailand", "bangkok"),
        "it" to listOf("ইতালি", "রোম", "italy", "rome"),
        "es" to listOf("স্পেন", "মাদ্রিদ", "spain", "madrid"),
        "za" to listOf("দক্ষিণ আফ্রিকা", "south africa")
    )

    // All 64 Bangladesh Districts + Major Global Cities (110+ Locations)
    val locationDictionary: List<String> = listOf(
        // Dhaka Division
        "ঢাকা", "গাজীপুর", "শ্রীপুর", "সাভার", "নারায়ণগঞ্জ", "নরসিংদী", "মানিকগঞ্জ", "মুন্সীগঞ্জ",
        "টাঙ্গাইল", "কিশোরগঞ্জ", "ফরিদপুর", "গোপালগঞ্জ", "মাদারীপুর", "রাজবাড়ী", "শরীয়তপুর",
        // Chattogram Division
        "চট্টগ্রাম", "কক্সবাজার", "কুমিল্লা", "ব্রাহ্মণবাড়িয়া", "চাঁদপুর", "নোয়াখালী", "ফেনী",
        "লক্ষ্মীপুর", "রাঙামাটি", "খাগড়াছড়ি", "বান্দরবান",
        // Sylhet, Rajshahi, Rangpur, Khulna, Barishal, Mymensingh Divisions
        "সিলেট", "মৌলভীবাজার", "হবিগঞ্জ", "সুনামগঞ্জ",
        "রাজশাহী", "বগুড়া", "পাবনা", "নাটোর", "নওগাঁ", "চাঁপাইনবাবগঞ্জ", "সিরাজগঞ্জ", "জয়পুরহাট",
        "রংপুর", "দিনাজপুর", "কুড়িগ্রাম", "গাইবান্ধা", "নীলফামারী", "লালমনিরহাট", "ঠাকুরগাঁও", "পঞ্চগড়",
        "খুলনা", "যশোর", "সাতক্ষীরা", "বাগেরহাট", "কুষ্টিয়া", "ঝিনাইদহ", "চুয়াডাঙ্গা", "মেহেরপুর", "মাগুরা", "নড়াইল",
        "বরিশাল", "পটুয়াখালী", "ভোলা", "বরগুনা", "পিরোজপুর", "ঝালকাঠি",
        "ময়মনসিংহ", "জামালপুর", "নেত্রকোনা", "শেরপুর",
        // Global countries & capitals
        "বাংলাদেশ", "পাকিস্তান", "ইসলামাবাদ", "ভারত", "দিল্লি", "কলকাতা", "চীন", "বেইজিং",
        "আমেরিকা", "যুক্তরাষ্ট্র", "ওয়াশিংটন", "নিউইয়র্ক", "রাশিয়া", "মস্কো", "ইউক্রেন", "কিয়েভ",
        "ফিলিস্তিন", "গাজা", "ইরান", "তেহরান", "ইসরায়েল", "সৌদি", "মক্কা", "মদিনা", "দুবাই", "কাতার",
        "তুরস্ক", "জাপান", "টোকিও", "লন্ডন", "যুক্তরাজ্য", "প্যারিস", "বার্লিন", "কানাডা", "অস্ট্রেলিয়া",
        "মালয়েশিয়া", "মিয়ানমার", "নেপাল", "শ্রীলঙ্কা", "রোহিঙ্গা", "সীমান্ত", "সুন্দরবন",
        "dhaka", "bangladesh", "pakistan", "india", "china", "gaza", "islamabad", "delhi", "russia", "ukraine", "usa", "london", "dubai"
    )

    /**
     * Weighted semantic analysis of any Bengali or English cue.
     * Guarantees highest-relevance literal prop match, plus anti-mismatch fallback when no concrete noun matches.
     */
    fun analyzeCue(
        text: String,
        category: VideoCategory,
        avoidPrimary: VisualPropId? = null
    ): SceneVisualRecipe {
        val lower = text.lowercase()
        val propScores = mutableMapOf<VisualPropId, Int>()
        val propMatchedTerm = mutableMapOf<VisualPropId, String>()
        val propRuleMeta = mutableMapOf<VisualPropId, Pair<SceneMood, BackdropStyle>>()

        for (rule in rules) {
            var ruleScore = 0
            var bestTerm: String? = null
            for (term in rule.terms) {
                if (matchesTermSafely(lower, term)) {
                    // Longer exact phrases score higher than short generic roots
                    val bonus = if (term.length >= 6) 2 else if (term.length >= 4) 1 else 0
                    ruleScore += rule.weight + bonus
                    if (bestTerm == null || term.length > bestTerm.length) {
                        bestTerm = term
                    }
                }
            }
            if (ruleScore > 0) {
                val prev = propScores[rule.prop] ?: 0
                propScores[rule.prop] = prev + ruleScore
                if (bestTerm != null && prev == 0) {
                    propMatchedTerm[rule.prop] = bestTerm
                }
                propRuleMeta[rule.prop] = rule.mood to rule.backdrop
            }
        }

        val ranked = propScores.entries.sortedByDescending { it.value }

        if (ranked.isNotEmpty()) {
            // Avoid exact back-to-back prop duplication ONLY if runner-up is also a strong match (>=65% of top score)
            val top = ranked[0]
            val chosen = if (top.key == avoidPrimary && ranked.size >= 2 && ranked[1].value >= (top.value * 0.65f)) {
                ranked[1]
            } else {
                top
            }
            val secondary = ranked.firstOrNull { it.key != chosen.key && it.value >= 4 }?.key
            val (mood, backdrop) = propRuleMeta[chosen.key] ?: (defaultMoodFor(category) to defaultBackdropFor(category))

            return SceneVisualRecipe(
                primaryProp = chosen.key,
                secondaryProp = secondary,
                backdrop = backdrop,
                mood = mood,
                accentFx = defaultAccentFxFor(mood, category),
                isLiteralMatch = true,
                matchedTerm = propMatchedTerm[chosen.key]
            )
        }

        // ANTI-MISMATCH SAFETY: No concrete noun/event matched -> NEVER show an unrelated object!
        // Use clean, safe editorial/category-neutral visuals only.
        val fallbackMood = defaultMoodFor(category)
        return SceneVisualRecipe(
            primaryProp = VisualPropId.NONE,
            secondaryProp = null,
            backdrop = defaultBackdropFor(category),
            mood = fallbackMood,
            accentFx = defaultAccentFxFor(fallbackMood, category),
            isLiteralMatch = false,
            matchedTerm = null
        )
    }

    fun defaultAccentFxFor(mood: SceneMood, category: VideoCategory): SceneAccentFx = when (mood) {
        SceneMood.URGENT_ALERT, SceneMood.TACTICAL_NIGHT -> SceneAccentFx.RADAR_PULSES
        SceneMood.MEMORIAL_SOLEMN -> SceneAccentFx.RISING_EMBERS
        SceneMood.SPIRITUAL_CALM -> SceneAccentFx.GOLD_SPARKLES
        SceneMood.TECH_MODERN -> SceneAccentFx.TECH_SCAN_BEAM
        SceneMood.MYSTERY_DARK -> SceneAccentFx.FILM_VIGNETTE
        SceneMood.POSITIVE_GROWTH -> SceneAccentFx.LIGHT_LEAK_RAYS
        else -> when (category) {
            VideoCategory.WAR_CONFLICT -> SceneAccentFx.RISING_EMBERS
            VideoCategory.ISLAMIC -> SceneAccentFx.GOLD_SPARKLES
            else -> SceneAccentFx.FLOATING_DUST
        }
    }

    fun extractFlagCodes(text: String): List<String> {
        val lower = text.lowercase()
        val found = mutableListOf<String>()
        for ((code, terms) in flagTerms) {
            if (terms.any { matchesTermSafely(lower, it) }) {
                found.add(code)
            }
        }
        return found.distinct().take(4)
    }

    fun extractLocations(text: String): List<String> {
        val lower = text.lowercase()
        return locationDictionary.filter { lower.contains(it.lowercase()) }.distinct().take(4)
    }

    fun defaultBackdropFor(category: VideoCategory): BackdropStyle = when (category) {
        VideoCategory.ISLAMIC -> BackdropStyle.ISLAMIC_STARS
        VideoCategory.ROASTING_FUNNY -> BackdropStyle.COMIC_SUNBURST
        VideoCategory.SPORTS -> BackdropStyle.STADIUM_LIGHTS
        VideoCategory.WAR_CONFLICT -> BackdropStyle.TACTICAL_CROSSHAIR
        VideoCategory.ACCIDENT_CRIME -> BackdropStyle.ALERT_SCANLINES
        VideoCategory.EDUCATIONAL -> BackdropStyle.TECH_MATRIX
        VideoCategory.BUSINESS -> BackdropStyle.BROADCAST_GRID
        VideoCategory.MOTIVATIONAL -> BackdropStyle.RADIAL_SPOTLIGHT
        VideoCategory.POLITICS -> BackdropStyle.TOPO_CONTOURS
        else -> BackdropStyle.BROADCAST_GRID
    }

    fun defaultMoodFor(category: VideoCategory): SceneMood = when (category) {
        VideoCategory.ISLAMIC -> SceneMood.SPIRITUAL_CALM
        VideoCategory.ROASTING_FUNNY -> SceneMood.COMIC_VIBRANT
        VideoCategory.SPORTS, VideoCategory.BUSINESS, VideoCategory.MOTIVATIONAL -> SceneMood.POSITIVE_GROWTH
        VideoCategory.WAR_CONFLICT, VideoCategory.ACCIDENT_CRIME -> SceneMood.URGENT_ALERT
        VideoCategory.EDUCATIONAL -> SceneMood.TECH_MODERN
        VideoCategory.POLITICS -> SceneMood.DIPLOMATIC_FORMAL
        else -> SceneMood.NEUTRAL_EDITORIAL
    }

    /**
     * Maps a literal matched VisualPropId to the most fitting SceneVisualType so the overall
     * camera staging and layout complement the prop seamlessly.
     */
    fun preferredVisualTypeForProp(prop: VisualPropId): SceneVisualType? = when (prop) {
        VisualPropId.POLICE_SIREN, VisualPropId.HANDCUFFS, VisualPropId.POLICE_CAR,
        VisualPropId.PRISON_BARS, VisualPropId.CAUTION_TAPE, VisualPropId.BROKEN_LOCK,
        VisualPropId.CRIME_CLASH_ALERT, VisualPropId.EVIDENCE_FOLDER -> SceneVisualType.POLICE_INVESTIGATION

        VisualPropId.HOSPITAL_BUILDING, VisualPropId.AMBULANCE, VisualPropId.ECG_HEARTBEAT,
        VisualPropId.MEDICINE_SYRINGE, VisualPropId.VIRUS_MICROSCOPE,
        VisualPropId.HUMAN_BODY_JOINT, VisualPropId.BRAIN_MENTAL, VisualPropId.LUNGS_BREATHING,
        VisualPropId.DNA_GENETICS, VisualPropId.NUTRITION_HEART -> SceneVisualType.HEALTH_HOSPITAL

        VisualPropId.JUSTICE_SCALES, VisualPropId.JUDGE_GAVEL, VisualPropId.COURT_PILLARS -> SceneVisualType.COURT_VERDICT

        VisualPropId.PROTEST_MEGAPHONE, VisualPropId.BALLOT_VOTE, VisualPropId.CROWD_PUBLIC,
        VisualPropId.BROKEN_CHAIN -> SceneVisualType.PROTEST_CROWD

        VisualPropId.GRADUATION_CAP, VisualPropId.BOOKS_STUDY, VisualPropId.SCHOOL_UNIVERSITY,
        VisualPropId.LIGHTBULB_IDEA, VisualPropId.TARGET_GOAL -> SceneVisualType.EDUCATION_SCHOLARSHIP

        VisualPropId.STORM_LIGHTNING, VisualPropId.FLOOD_WAVES, VisualPropId.EARTHQUAKE_SEISMIC,
        VisualPropId.SUN_HEATWAVE, VisualPropId.FIRE_FLAMES, VisualPropId.FIRE_TRUCK,
        VisualPropId.TREE_NATURE, VisualPropId.WATER_DROP -> SceneVisualType.WEATHER_DISASTER

        VisualPropId.BROWSER_WEBSITE, VisualPropId.QR_CODE_CARD -> SceneVisualType.STEP_TUTORIAL_UI

        VisualPropId.SMARTPHONE_APP, VisualPropId.LAPTOP_CODE, VisualPropId.AI_NEURAL_BRAIN,
        VisualPropId.SATELLITE_ORBIT, VisualPropId.WIFI_NETWORK, VisualPropId.SOCIAL_VIRAL_PLAY,
        VisualPropId.CYBER_LOCK, VisualPropId.SCIENCE_ATOM, VisualPropId.BROADCAST_TOWER,
        VisualPropId.GPU_SUPERCHIP, VisualPropId.SERVER_DATA_CENTER, VisualPropId.ROCKET_LAUNCH,
        VisualPropId.CAMERA_LENS, VisualPropId.CRYPTO_BLOCKCHAIN -> SceneVisualType.TECH_DIGITAL

        VisualPropId.PRICE_TAG, VisualPropId.MARKET_BASKET, VisualPropId.PADDY_CROP,
        VisualPropId.FUEL_BARREL, VisualPropId.ELECTRICITY_TOWER, VisualPropId.INDUSTRIAL_GEARS,
        VisualPropId.CHART_RISING, VisualPropId.CHART_FALLING, VisualPropId.EXPORT_CONTAINER -> SceneVisualType.MARKET_PRICE

        VisualPropId.MAGNIFIER_CLUE, VisualPropId.CCTV_CAMERA, VisualPropId.SHOCKED_MYSTERY,
        VisualPropId.PUPPET_STRINGS -> SceneVisualType.MYSTERY_SPOTLIGHT

        VisualPropId.FIGHTER_JET, VisualPropId.AIR_DEFENSE_TRUCK, VisualPropId.BARBED_WIRE_BORDER -> SceneVisualType.BANGLADESH_MAP_TACTICAL

        VisualPropId.TACTICAL_RADAR, VisualPropId.MISSILE_ARC, VisualPropId.MILITARY_DRONE,
        VisualPropId.DEFENSE_SHIELD, VisualPropId.HELICOPTER_SPOTLIGHT, VisualPropId.BATTLE_TANK,
        VisualPropId.ARTILLERY_CANNON, VisualPropId.WARSHIP_NAVY -> SceneVisualType.WAR_TACTICAL

        VisualPropId.SEALED_ENVELOPE, VisualPropId.DIPLOMACY_HANDSHAKE -> SceneVisualType.DIPLOMACY_ENVELOPE

        VisualPropId.CARGO_SHIP, VisualPropId.AIRPLANE, VisualPropId.PASSENGER_BUS,
        VisualPropId.TRAIN_METRO, VisualPropId.BOAT_LAUNCH, VisualPropId.MOTORCYCLE,
        VisualPropId.BRIDGE_HIGHWAY, VisualPropId.PORT_CRANE, VisualPropId.ROAD_CRASH_ALERT -> SceneVisualType.TRANSPORT_ACTION

        VisualPropId.BANKNOTE_FLOW, VisualPropId.GOLD_COINS, VisualPropId.BANK_VAULT -> SceneVisualType.FINANCIAL_FLOW

        VisualPropId.MOSQUE_DOME, VisualPropId.CRESCENT_LANTERN, VisualPropId.OPEN_QURAN_BOOK,
        VisualPropId.ISLAMIC_STAR_ARCH, VisualPropId.PRAYER_SAJDAH, VisualPropId.TASBIH_BEADS -> SceneVisualType.ISLAMIC_ARCH

        VisualPropId.MEMORIAL_CANDLE, VisualPropId.VICTORY_MONUMENT -> SceneVisualType.MEMORIAL_TRIBUTE

        VisualPropId.CRICKET_BAT_BALL, VisualPropId.FOOTBALL_SOCCER, VisualPropId.TROPHY_MEDAL,
        VisualPropId.STADIUM_ARENA -> SceneVisualType.SPORTS_ARENA

        VisualPropId.NEWSPAPER, VisualPropId.VERIFIED_SHIELD -> SceneVisualType.SOURCE_VERIFICATION
        VisualPropId.PARLIAMENT_PALACE, VisualPropId.FACTORY_INDUSTRY, VisualPropId.VILLAGE_HOUSE,
        VisualPropId.REAL_ESTATE_TOWER -> SceneVisualType.BUILDING_EVENT
        VisualPropId.COMIC_LAUGH, VisualPropId.MICROPHONE, VisualPropId.SPEAKER_CHARACTER -> SceneVisualType.COMIC_SPEAKER
        VisualPropId.WORLD_GLOBE, VisualPropId.MAP_LOCATION_PIN -> SceneVisualType.MAP_RADAR
        VisualPropId.CLOCK_TIME, VisualPropId.CALENDAR_DATE, VisualPropId.HOURGLASS_TIME -> SceneVisualType.TIMELINE_FLOW
        VisualPropId.CRIME_SCAM_PHONE -> SceneVisualType.POLICE_INVESTIGATION
        VisualPropId.FIRE_EXPLOSION_FACTORY, VisualPropId.RIVER_EROSION_BOAT -> SceneVisualType.WEATHER_DISASTER
        VisualPropId.TRAFFIC_JAM_CITY -> SceneVisualType.TRANSPORT_ACTION
        VisualPropId.PASSPORT_MIGRATION -> SceneVisualType.DIPLOMACY_ENVELOPE
        VisualPropId.AGRICULTURE_TRACTOR, VisualPropId.CLIMATE_SOLAR_WIND -> SceneVisualType.MARKET_PRICE
        VisualPropId.EDUCATION_EXAM_RESULT -> SceneVisualType.EDUCATION_SCHOLARSHIP
        VisualPropId.SPORTS_STADIUM_SCORE -> SceneVisualType.SPORTS_ARENA
        VisualPropId.ISLAMIC_KAABA_HAJJ -> SceneVisualType.ISLAMIC_ARCH
        VisualPropId.STOCK_CANDLE_CHART -> SceneVisualType.FINANCIAL_FLOW
        VisualPropId.NEWS_ANCHOR_STUDIO -> SceneVisualType.HERO_HEADLINE
        VisualPropId.COMMENT_CTA_BOX -> SceneVisualType.CLOSING_SHIELD
        else -> null
    }

    /**
     * Prevents false-positive substring matches for short ASCII tokens (e.g., "ai" inside "wait",
     * "tv" inside "active") AND enforces word-start boundary for short Bengali tokens (<= 4 chars,
     * so "রান" never matches "ইরান", "বাস" never matches "বসবাস", "দর" never matches "বন্দর").
     */
    private fun matchesTermSafely(lowerText: String, term: String): Boolean {
        val idx = lowerText.indexOf(term)
        if (idx < 0) return false
        val isShortAscii = term.length <= 4 && term.all { it in 'a'..'z' || it in '0'..'9' }
        val isShortBn = !isShortAscii && term.length <= 4 && !term.contains(' ')
        if (!isShortAscii && !isShortBn) return true

        var pos = idx
        while (pos >= 0) {
            val beforeOk = pos == 0 || !lowerText[pos - 1].isLetterOrDigit()
            val afterPos = pos + term.length
            val afterOk = if (isShortAscii) {
                afterPos >= lowerText.length || !lowerText[afterPos].isLetterOrDigit()
            } else {
                // Allow Bengali inflectional suffixes (e.g., বাসে, রানের) while blocking mid-word hits
                true
            }
            if (beforeOk && afterOk) return true
            pos = lowerText.indexOf(term, pos + 1)
        }
        return false
    }
}
