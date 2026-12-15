package com.example.model

/**
 * High-level semantic category for modular procedural vector props.
 */
enum class PropGroup(val labelBn: String) {
    EDITORIAL("সংবাদ ও সাধারণ"),
    TRANSPORT("যানবাহন ও যোগাযোগ"),
    BUILDING("ভবন ও স্থাপনা"),
    CRIME_LAW("আইন, দুর্ঘটনা ও সতর্কতা"),
    WAR_POLITICS("রাজনীতি ও প্রতিরক্ষা"),
    FINANCE_MARKET("অর্থনীতি, বাজার ও কৃষি"),
    TECH_MEDIA("প্রযুক্তি, এআই ও টিউটোরিয়াল"),
    HEALTH_NATURE("শরীর, স্বাস্থ্য ও প্রকৃতি"),
    SPORTS_PEOPLE("মানুষ, শিক্ষা ও খেলাধুলা"),
    ISLAMIC_CULTURE("ইসলামিক, স্মরণ ও সংস্কৃতি")
}

/**
 * 120 distinct procedural vector subjects/props rendered at 30fps on Canvas with zero heavy bitmaps.
 * Combined with 32 scene templates × 18 backdrops × 10 moods × 5 camera motions × 8 procedural accent FX
 * = 27,648,000+ unique offline visual compositions tailored literally to any Bengali or English script.
 */
enum class VisualPropId(val labelBn: String, val group: PropGroup) {
    // Editorial / Universal Safe Fallbacks (11)
    NONE("সাধারণ শিরোনাম", PropGroup.EDITORIAL),
    NEWS_DESK("নিউজ ডেস্ক", PropGroup.EDITORIAL),
    NEWSPAPER("সংবাদপত্র", PropGroup.EDITORIAL),
    MICROPHONE("মাইক্রোফোন", PropGroup.EDITORIAL),
    VERIFIED_SHIELD("যাচাই সিল", PropGroup.EDITORIAL),
    CLOCK_TIME("সময় ও ঘড়ি", PropGroup.EDITORIAL),
    CALENDAR_DATE("তারিখ ও ক্যালেন্ডার", PropGroup.EDITORIAL),
    SPEAKER_CHARACTER("বক্তা চরিত্র", PropGroup.EDITORIAL),
    ALERT_BELL("সতর্কতা ঘণ্টা", PropGroup.EDITORIAL),
    HOURGLASS_TIME("বালিঘড়ি / সময় সীমা", PropGroup.EDITORIAL),
    COMMENT_CTA_BOX("কমেন্ট ও ফলো CTA", PropGroup.EDITORIAL),

    // Transport & Infrastructure (11)
    CARGO_SHIP("জাহাজ / বন্দর", PropGroup.TRANSPORT),
    AIRPLANE("বিমান / ফ্লাইট", PropGroup.TRANSPORT),
    PASSENGER_BUS("বাস / সড়ক", PropGroup.TRANSPORT),
    TRAIN_METRO("ট্রেন / মেট্রোরেল", PropGroup.TRANSPORT),
    BOAT_LAUNCH("লঞ্চ / নৌকা", PropGroup.TRANSPORT),
    AMBULANCE("অ্যাম্বুলেন্স", PropGroup.TRANSPORT),
    POLICE_CAR("পুলিশ ভ্যান", PropGroup.TRANSPORT),
    FIRE_TRUCK("ফায়ার সার্ভিস", PropGroup.TRANSPORT),
    MOTORCYCLE("মোটরসাইকেল / যান", PropGroup.TRANSPORT),
    BRIDGE_HIGHWAY("সেতু / মহাসড়ক", PropGroup.TRANSPORT),
    ROAD_CRASH_ALERT("সড়ক দুর্ঘটনা সতর্কতা", PropGroup.TRANSPORT),

    // Buildings & Landmarks (12)
    PARLIAMENT_PALACE("সংসদ / প্রাসাদ", PropGroup.BUILDING),
    HOSPITAL_BUILDING("হাসপাতাল", PropGroup.BUILDING),
    MOSQUE_DOME("মসজিদ", PropGroup.BUILDING),
    SCHOOL_UNIVERSITY("স্কুল / বিশ্ববিদ্যালয়", PropGroup.BUILDING),
    FACTORY_INDUSTRY("কারখানা / শিল্প", PropGroup.BUILDING),
    BANK_VAULT("ব্যাংক ভবন", PropGroup.BUILDING),
    COURT_PILLARS("আদালত ভবন", PropGroup.BUILDING),
    VILLAGE_HOUSE("গ্রাম / বাড়ি", PropGroup.BUILDING),
    STADIUM_ARENA("স্টেডিয়াম", PropGroup.BUILDING),
    PORT_CRANE("বন্দর / ক্রেন", PropGroup.BUILDING),
    VICTORY_MONUMENT("জাতীয় স্মৃতিসৌধ", PropGroup.BUILDING),
    REAL_ESTATE_TOWER("বহুতল ভবন / আবাসন", PropGroup.BUILDING),

    // Crime, Law & Emergency (12)
    POLICE_SIREN("পুলিশ সাইরেন", PropGroup.CRIME_LAW),
    HANDCUFFS("হাতকড়া / গ্রেপ্তার", PropGroup.CRIME_LAW),
    JUSTICE_SCALES("ন্যায়বিচারের পাল্লা", PropGroup.CRIME_LAW),
    JUDGE_GAVEL("বিচারকের হাতুড়ি", PropGroup.CRIME_LAW),
    MAGNIFIER_CLUE("তদন্ত / আতশী কাঁচ", PropGroup.CRIME_LAW),
    FIRE_FLAMES("আগুন / অগ্নিকাণ্ড", PropGroup.CRIME_LAW),
    CCTV_CAMERA("সিসিটিভি ক্যামেরা", PropGroup.CRIME_LAW),
    CAUTION_TAPE("সতর্কতা ব্যারিকেড", PropGroup.CRIME_LAW),
    BROKEN_LOCK("নিরাপত্তা ঝুঁকি", PropGroup.CRIME_LAW),
    PRISON_BARS("কারাগার / জেল", PropGroup.CRIME_LAW),
    CRIME_CLASH_ALERT("সংঘর্ষ ও হামলা সতর্কতা", PropGroup.CRIME_LAW),
    EVIDENCE_FOLDER("তদন্ত ফাইল ও প্রমাণ", PropGroup.CRIME_LAW),

    // War, Politics & International (19)
    TACTICAL_RADAR("সামরিক রাডার", PropGroup.WAR_POLITICS),
    MISSILE_ARC("ক্ষেপণাস্ত্র / হামলা", PropGroup.WAR_POLITICS),
    MILITARY_DRONE("ড্রোন / নজরদারি", PropGroup.WAR_POLITICS),
    DEFENSE_SHIELD("প্রতিরক্ষা ঢাল", PropGroup.WAR_POLITICS),
    WORLD_GLOBE("বিশ্ব মানচিত্র", PropGroup.WAR_POLITICS),
    MAP_LOCATION_PIN("লোকেশন পিন", PropGroup.WAR_POLITICS),
    DIPLOMACY_HANDSHAKE("কূটনৈতিক করমর্দন", PropGroup.WAR_POLITICS),
    SEALED_ENVELOPE("কূটনৈতিক চিঠি", PropGroup.WAR_POLITICS),
    BALLOT_VOTE("ভোট ও ব্যালট বক্স", PropGroup.WAR_POLITICS),
    PROTEST_MEGAPHONE("সমাবেশ ও মাইক", PropGroup.WAR_POLITICS),
    FIGHTER_JET("যুদ্ধবিমান / ফাইটার জেট", PropGroup.WAR_POLITICS),
    AIR_DEFENSE_TRUCK("আকাশ প্রতিরক্ষা / SAM", PropGroup.WAR_POLITICS),
    HELICOPTER_SPOTLIGHT("হেলিকপ্টার ও সার্চলাইট", PropGroup.WAR_POLITICS),
    BATTLE_TANK("সাঁজোয়া ট্যাংক", PropGroup.WAR_POLITICS),
    ARTILLERY_CANNON("কামান ও আর্টিলারি", PropGroup.WAR_POLITICS),
    BARBED_WIRE_BORDER("কাঁটাতার ও সীমান্ত", PropGroup.WAR_POLITICS),
    BROKEN_CHAIN("শিকল ভাঙা / মুক্তি", PropGroup.WAR_POLITICS),
    PUPPET_STRINGS("ষড়যন্ত্র / পুতুলনাচ", PropGroup.WAR_POLITICS),
    WARSHIP_NAVY("রণতরী / নৌবাহিনী", PropGroup.WAR_POLITICS),

    // Finance, Business & Agriculture (12)
    BANKNOTE_FLOW("টাকা / মুদ্রা", PropGroup.FINANCE_MARKET),
    GOLD_COINS("স্বর্ণ / ডলার রিজার্ভ", PropGroup.FINANCE_MARKET),
    CHART_RISING("উর্ধ্বমুখী গ্রাফ", PropGroup.FINANCE_MARKET),
    CHART_FALLING("নিম্নমুখী গ্রাফ", PropGroup.FINANCE_MARKET),
    PRICE_TAG("বাজারদর / মূল্য", PropGroup.FINANCE_MARKET),
    PADDY_CROP("ধান / কৃষি ফসল", PropGroup.FINANCE_MARKET),
    INDUSTRIAL_GEARS("যন্ত্র ও উৎপাদন", PropGroup.FINANCE_MARKET),
    FUEL_BARREL("জ্বালানি তেল ও গ্যাস", PropGroup.FINANCE_MARKET),
    ELECTRICITY_TOWER("বিদ্যুৎ ও গ্রিড", PropGroup.FINANCE_MARKET),
    MARKET_BASKET("নিত্যপণ্য ও বাজার", PropGroup.FINANCE_MARKET),
    CRYPTO_BLOCKCHAIN("ক্রিপ্টো ও ডিজিটাল মুদ্রা", PropGroup.FINANCE_MARKET),
    EXPORT_CONTAINER("কনটেইনার ও রপ্তানি", PropGroup.FINANCE_MARKET),

    // Tech, Science, Tutorials & Media (15)
    SMARTPHONE_APP("মোবাইল ও অ্যাপ", PropGroup.TECH_MEDIA),
    LAPTOP_CODE("কম্পিউটার ও ডাটা", PropGroup.TECH_MEDIA),
    AI_NEURAL_BRAIN("এআই ও রোবট", PropGroup.TECH_MEDIA),
    SATELLITE_ORBIT("স্যাটেলাইট / মহাকাশ", PropGroup.TECH_MEDIA),
    WIFI_NETWORK("ইন্টারনেট / নেটওয়ার্ক", PropGroup.TECH_MEDIA),
    SOCIAL_VIRAL_PLAY("ভাইরাল ভিডিও / সোশ্যাল", PropGroup.TECH_MEDIA),
    BROADCAST_TOWER("টিভি / রেডিও সম্প্রচার", PropGroup.TECH_MEDIA),
    CYBER_LOCK("সাইবার নিরাপত্তা", PropGroup.TECH_MEDIA),
    SCIENCE_ATOM("বিজ্ঞান ও গবেষণা", PropGroup.TECH_MEDIA),
    BROWSER_WEBSITE("ওয়েবসাইট / ব্রাউজার", PropGroup.TECH_MEDIA),
    QR_CODE_CARD("কিউআর কোড / স্ক্যান", PropGroup.TECH_MEDIA),
    GPU_SUPERCHIP("জিপিইউ / সুপারচিপ", PropGroup.TECH_MEDIA),
    SERVER_DATA_CENTER("সার্ভার ও ডাটা সেন্টার", PropGroup.TECH_MEDIA),
    ROCKET_LAUNCH("রকেট উৎক্ষেপণ", PropGroup.TECH_MEDIA),
    CAMERA_LENS("ফটোগ্রাফি ও ভিডিও", PropGroup.TECH_MEDIA),

    // Health, Human Body, Nature & Weather (14)
    ECG_HEARTBEAT("হৃদস্পন্দন / আইসিইউ", PropGroup.HEALTH_NATURE),
    MEDICINE_SYRINGE("ওষুধ / টিকা", PropGroup.HEALTH_NATURE),
    VIRUS_MICROSCOPE("ভাইরাস / ডেঙ্গু", PropGroup.HEALTH_NATURE),
    STORM_LIGHTNING("ঝড় ও বজ্রপাত", PropGroup.HEALTH_NATURE),
    FLOOD_WAVES("বন্যা ও জলোচ্ছ্বাস", PropGroup.HEALTH_NATURE),
    EARTHQUAKE_SEISMIC("ভূমিকম্প / কম্পন", PropGroup.HEALTH_NATURE),
    SUN_HEATWAVE("তাপপ্রবাহ / রোদ", PropGroup.HEALTH_NATURE),
    TREE_NATURE("পরিবেশ ও বৃক্ষ", PropGroup.HEALTH_NATURE),
    WATER_DROP("পানি ও নদী", PropGroup.HEALTH_NATURE),
    HUMAN_BODY_JOINT("শরীর, হাড় ও জয়েন্ট", PropGroup.HEALTH_NATURE),
    BRAIN_MENTAL("মস্তিষ্ক ও মানসিক স্বাস্থ্য", PropGroup.HEALTH_NATURE),
    LUNGS_BREATHING("ফুসফুস ও শ্বাসকষ্ট", PropGroup.HEALTH_NATURE),
    DNA_GENETICS("ডিএনএ ও জীববিজ্ঞান", PropGroup.HEALTH_NATURE),
    NUTRITION_HEART("খাদ্যপুষ্টি ও ফিটনেস", PropGroup.HEALTH_NATURE),

    // People, Education, Sports & Comedy (10)
    GRADUATION_CAP("শিক্ষা ও বৃত্তি", PropGroup.SPORTS_PEOPLE),
    BOOKS_STUDY("বই ও পরীক্ষা", PropGroup.SPORTS_PEOPLE),
    CRICKET_BAT_BALL("ক্রিকেট খেলা", PropGroup.SPORTS_PEOPLE),
    FOOTBALL_SOCCER("ফুটবল ও গোল", PropGroup.SPORTS_PEOPLE),
    TROPHY_MEDAL("শিরোপা ও বিজয়", PropGroup.SPORTS_PEOPLE),
    CROWD_PUBLIC("জনসাধারণ / ভিড়", PropGroup.SPORTS_PEOPLE),
    COMIC_LAUGH("হাসি / ফানি রোস্ট", PropGroup.SPORTS_PEOPLE),
    SHOCKED_MYSTERY("বিস্ময় / রহস্য", PropGroup.SPORTS_PEOPLE),
    LIGHTBULB_IDEA("আইডিয়া ও সমাধান", PropGroup.SPORTS_PEOPLE),
    TARGET_GOAL("লক্ষ্য ও সাফল্য", PropGroup.SPORTS_PEOPLE),

    // Islamic, Memorial & Culture (8)
    CRESCENT_LANTERN("চাঁদ ও ফানুস", PropGroup.ISLAMIC_CULTURE),
    OPEN_QURAN_BOOK("কুরআন ও হাদিস", PropGroup.ISLAMIC_CULTURE),
    ISLAMIC_STAR_ARCH("ইসলামিক জ্যামিতি", PropGroup.ISLAMIC_CULTURE),
    AWARD_RIBBON("সম্মাননা ও অর্জন", PropGroup.ISLAMIC_CULTURE),
    PRAYER_SAJDAH("নামাজ ও সেজদা (তাহাজ্জুদ)", PropGroup.ISLAMIC_CULTURE),
    MEMORIAL_CANDLE("শোক ও স্মরণ মোমবাতি", PropGroup.ISLAMIC_CULTURE),
    TASBIH_BEADS("তাসবিহ ও জিকির", PropGroup.ISLAMIC_CULTURE),
    ISLAMIC_KAABA_HAJJ("কাবা শরীফ ও হজ", PropGroup.ISLAMIC_CULTURE),

    // Additional Daily News, Economy, Tech & Society Resources (11)
    FIRE_EXPLOSION_FACTORY("কারখানা বিস্ফোরণ ও গ্যাস", PropGroup.CRIME_LAW),
    TRAFFIC_JAM_CITY("শহরের যানজট ও সিগন্যাল", PropGroup.TRANSPORT),
    RIVER_EROSION_BOAT("নদীভাঙন ও চর অঞ্চল", PropGroup.HEALTH_NATURE),
    PASSPORT_MIGRATION("পাসপোর্ট, ভিসা ও প্রবাসী", PropGroup.WAR_POLITICS),
    AGRICULTURE_TRACTOR("আধুনিক কৃষি ও ট্রাক্টর", PropGroup.FINANCE_MARKET),
    EDUCATION_EXAM_RESULT("বোর্ড পরীক্ষা ও জিপিএ-৫", PropGroup.SPORTS_PEOPLE),
    CRIME_SCAM_PHONE("অনলাইন প্রতারণা ও স্ক্যাম", PropGroup.CRIME_LAW),
    SPORTS_STADIUM_SCORE("লাইভ স্কোরবোর্ড ও ম্যাচ", PropGroup.SPORTS_PEOPLE),
    CLIMATE_SOLAR_WIND("সোলার ও নবায়নযোগ্য শক্তি", PropGroup.FINANCE_MARKET),
    STOCK_CANDLE_CHART("শেয়ারবাজার ক্যান্ডেলস্টিক", PropGroup.FINANCE_MARKET),
    NEWS_ANCHOR_STUDIO("নিউজ স্টুডিও ও ব্রেকিং ডেস্ক", PropGroup.EDITORIAL)
}

enum class BackdropStyle {
    BROADCAST_GRID,
    RADIAL_SPOTLIGHT,
    COMIC_SUNBURST,
    TOPO_CONTOURS,
    TECH_MATRIX,
    ISLAMIC_STARS,
    STADIUM_LIGHTS,
    ALERT_SCANLINES,
    PAPER_HALFTONE,
    OCEAN_WAVES,
    NIGHT_STARS,
    TACTICAL_CROSSHAIR,
    CINEMATIC_BOKEH,
    HEX_DEFENSE_GRID,
    DAWN_GOD_RAYS,
    BLUEPRINT_SCHEMATIC,
    SPARK_EMBERS,
    PAPER_VINTAGE_MAP
}

enum class SceneMood {
    NEUTRAL_EDITORIAL,
    URGENT_ALERT,
    POSITIVE_GROWTH,
    MYSTERY_DARK,
    DIPLOMATIC_FORMAL,
    TECH_MODERN,
    SPIRITUAL_CALM,
    COMIC_VIBRANT,
    MEMORIAL_SOLEMN,
    TACTICAL_NIGHT
}

enum class SceneAccentFx {
    NONE,
    FLOATING_DUST,
    RISING_EMBERS,
    RADAR_PULSES,
    LIGHT_LEAK_RAYS,
    FILM_VIGNETTE,
    TECH_SCAN_BEAM,
    GOLD_SPARKLES
}

enum class UserMediaType(val labelBn: String) {
    PHOTO("ফটো"),
    VIDEO("ভিডিও ক্লিপ")
}

data class UserMediaItem(
    val id: String,
    val uriString: String,
    val displayName: String,
    val type: UserMediaType,
    val durationSec: Float = 4f
)

enum class MediaAutoEditMode(val labelBn: String) {
    MIX_WITH_MOTION("মোশন + ফুটেজ মিক্স"),
    ALL_MEDIA_LOOP("সব দৃশ্যে নিজের ফুটেজ")
}

enum class OverlayBlendMode(val labelBn: String) {
    SCREEN("স্ক্রিন (কালো গায়েব)"),
    LIGHTEN("লাইটেন (উজ্জ্বল)"),
    NORMAL("স্বচ্ছ ওভারলে")
}

data class OverlayVideoConfig(
    val uriString: String? = null,
    val displayName: String? = null,
    val durationSec: Float = 8f,
    val opacity: Float = 0.45f,
    val blendMode: OverlayBlendMode = OverlayBlendMode.SCREEN,
    val enabled: Boolean = true
)

/**
 * Modular visual recipe calculated offline for every beat of every scene.
 * Guarantees literal keyword-to-prop fidelity and massive visual diversity.
 */
data class SceneVisualRecipe(
    val primaryProp: VisualPropId = VisualPropId.NONE,
    val secondaryProp: VisualPropId? = null,
    val backdrop: BackdropStyle = BackdropStyle.BROADCAST_GRID,
    val mood: SceneMood = SceneMood.NEUTRAL_EDITORIAL,
    val accentFx: SceneAccentFx = SceneAccentFx.NONE,
    val isLiteralMatch: Boolean = false,
    val matchedTerm: String? = null
)
