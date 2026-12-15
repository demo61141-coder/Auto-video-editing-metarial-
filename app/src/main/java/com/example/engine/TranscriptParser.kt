package com.example.engine

import com.example.model.TimedWord
import com.example.model.TranscriptCue
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

object TranscriptParser {

    data class ParseResult(
        val cues: List<TranscriptCue>,
        val detectedFormat: String,
        val generatedSrt: String
    )

    fun parseAuto(rawContent: String, targetAudioDurationSec: Float? = null): ParseResult {
        val trimmed = rawContent.trim().removePrefix("\uFEFF")
        if (trimmed.isEmpty()) {
            return ParseResult(emptyList(), "Empty", "")
        }
        return when {
            looksLikeJson(trimmed) -> {
                val cues = parseJson(trimmed)
                if (cues.isNotEmpty()) {
                    ParseResult(cues, "JSON Timing", exportToSrt(cues))
                } else {
                    generateFromPlainScript(trimmed, targetAudioDurationSec)
                }
            }
            looksLikeSrt(trimmed) -> {
                val cues = parseSrt(trimmed)
                if (cues.isNotEmpty()) {
                    ParseResult(cues, "SRT Subtitle", exportToSrt(cues))
                } else {
                    generateFromPlainScript(trimmed, targetAudioDurationSec)
                }
            }
            else -> generateFromPlainScript(trimmed, targetAudioDurationSec)
        }
    }

    private fun looksLikeJson(text: String): Boolean {
        return (text.startsWith("{") && text.endsWith("}")) ||
            (text.startsWith("[") && text.endsWith("]"))
    }

    private fun looksLikeSrt(text: String): Boolean {
        return Regex("""\d{1,2}:\d{2}:\d{2}[,.]\d{2,3}\s*-->\s*\d{1,2}:\d{2}:\d{2}[,.]\d{2,3}""")
            .containsMatchIn(text)
    }

    fun parseSrt(srt: String): List<TranscriptCue> {
        val blocks = srt.replace("\r\n", "\n").replace("\r", "\n")
            .split(Regex("""\n\s*\n+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val timeRegex = Regex(
            """(\d{1,2}):(\d{2}):(\d{2})[,.](\d{1,3})\s*-->\s*(\d{1,2}):(\d{2}):(\d{2})[,.](\d{1,3})"""
        )

        val cues = mutableListOf<TranscriptCue>()
        var idx = 1
        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val timeLineIdx = lines.indexOfFirst { timeRegex.containsMatchIn(it) }
            if (timeLineIdx == -1) continue
            val match = timeRegex.find(lines[timeLineIdx]) ?: continue

            val startSec = toSeconds(
                match.groupValues[1].toInt(),
                match.groupValues[2].toInt(),
                match.groupValues[3].toInt(),
                padMillis(match.groupValues[4])
            )
            val endSec = toSeconds(
                match.groupValues[5].toInt(),
                match.groupValues[6].toInt(),
                match.groupValues[7].toInt(),
                padMillis(match.groupValues[8])
            ).coerceAtLeast(startSec + 0.4f)

            val text = lines.drop(timeLineIdx + 1)
                .joinToString(" ")
                .replace(Regex("<[^>]+>"), "")
                .replace(Regex("\\s+"), " ")
                .trim()

            if (text.isNotEmpty()) {
                val words = spreadWordsAcrossSegment(text, startSec, endSec)
                cues.add(TranscriptCue(idx++, startSec, endSec, text, words))
            }
        }
        return cues.sortedBy { it.startSec }
    }

    fun parseJson(jsonText: String): List<TranscriptCue> {
        return try {
            val trimmed = jsonText.trim()
            val timedWords = mutableListOf<TimedWord>()
            val segmentCues = mutableListOf<TranscriptCue>()

            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                extractFromArray(arr, timedWords, segmentCues)
            } else {
                val obj = JSONObject(trimmed)
                when {
                    obj.has("words") -> extractFromArray(obj.getJSONArray("words"), timedWords, segmentCues)
                    obj.has("characters") && obj.has("character_start_times_seconds") -> {
                        timedWords.addAll(parseCharacterTiming(obj))
                    }
                    obj.has("alignment") -> {
                        val align = obj.getJSONObject("alignment")
                        if (align.has("characters") && align.has("character_start_times_seconds")) {
                            timedWords.addAll(parseCharacterTiming(align))
                        }
                    }
                    obj.has("segments") -> extractFromArray(obj.getJSONArray("segments"), timedWords, segmentCues)
                    obj.has("chunks") -> extractFromArray(obj.getJSONArray("chunks"), timedWords, segmentCues)
                    obj.has("subtitles") -> extractFromArray(obj.getJSONArray("subtitles"), timedWords, segmentCues)
                    obj.has("cues") -> extractFromArray(obj.getJSONArray("cues"), timedWords, segmentCues)
                }
            }

            if (segmentCues.isNotEmpty()) {
                normalizeCueUnits(segmentCues)
            } else if (timedWords.isNotEmpty()) {
                val normalized = normalizeWordUnits(timedWords)
                groupWordsIntoCues(normalized)
            } else {
                emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun extractFromArray(
        arr: JSONArray,
        timedWords: MutableList<TimedWord>,
        segmentCues: MutableList<TranscriptCue>
    ) {
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val wordText = item.optString("word").ifBlank { item.optString("token") }
            val segText = item.optString("text").ifBlank { item.optString("transcript") }

            val start = readTimeField(item, "start", "startTime", "start_time", "from", "timestamp", isStart = true)
            val end = readTimeField(item, "end", "endTime", "end_time", "to", "timestamp", isStart = false)

            if (wordText.isNotBlank() && start != null) {
                val safeEnd = (end ?: (start + 0.35f)).coerceAtLeast(start + 0.08f)
                timedWords.add(TimedWord(wordText.trim(), start, safeEnd))
            } else if (segText.isNotBlank() && start != null) {
                val safeEnd = (end ?: (start + 2.5f)).coerceAtLeast(start + 0.4f)
                val nestedWords = mutableListOf<TimedWord>()
                if (item.has("words")) {
                    val wArr = item.optJSONArray("words")
                    if (wArr != null) {
                        for (wIdx in 0 until wArr.length()) {
                            val wObj = wArr.optJSONObject(wIdx) ?: continue
                            val wt = wObj.optString("word").ifBlank { wObj.optString("text") }.trim()
                            val ws = readTimeField(wObj, "start", "startTime", "start_time", isStart = true)
                            val we = readTimeField(wObj, "end", "endTime", "end_time", isStart = false)
                            if (wt.isNotBlank() && ws != null) {
                                nestedWords.add(TimedWord(wt, ws, (we ?: (ws + 0.25f)).coerceAtLeast(ws + 0.05f)))
                            }
                        }
                    }
                }
                val finalWords = if (nestedWords.isNotEmpty()) nestedWords else spreadWordsAcrossSegment(segText.trim(), start, safeEnd)
                segmentCues.add(TranscriptCue(segmentCues.size + 1, start, safeEnd, segText.trim(), finalWords))
            }
        }
    }

    private fun readTimeField(obj: JSONObject, vararg keys: String, isStart: Boolean): Float? {
        for (k in keys) {
            if (!obj.has(k) || obj.isNull(k)) continue
            val value = obj.opt(k)
            when (value) {
                is Number -> return value.toFloat()
                is JSONArray -> {
                    val idx = if (isStart) 0 else 1
                    if (value.length() > idx && !value.isNull(idx)) {
                        return value.optDouble(idx).toFloat()
                    }
                }
                is String -> value.toFloatOrNull()?.let { return it }
            }
        }
        return null
    }

    private fun parseCharacterTiming(obj: JSONObject): List<TimedWord> {
        val chars = obj.optJSONArray("characters") ?: return emptyList()
        val starts = obj.optJSONArray("character_start_times_seconds") ?: return emptyList()
        val ends = obj.optJSONArray("character_end_times_seconds")
        val result = mutableListOf<TimedWord>()
        val buf = StringBuilder()
        var wordStart = -1f
        var wordEnd = 0f

        for (i in 0 until minOf(chars.length(), starts.length())) {
            val ch = chars.optString(i)
            val st = starts.optDouble(i, 0.0).toFloat()
            val en = ends?.optDouble(i, st + 0.06)?.toFloat() ?: (st + 0.06f)
            if (ch.isBlank()) {
                if (buf.isNotEmpty()) {
                    result.add(TimedWord(buf.toString(), wordStart, wordEnd.coerceAtLeast(wordStart + 0.08f)))
                    buf.clear()
                    wordStart = -1f
                }
            } else {
                if (wordStart < 0f) wordStart = st
                wordEnd = en
                buf.append(ch)
            }
        }
        if (buf.isNotEmpty()) {
            result.add(TimedWord(buf.toString(), wordStart, wordEnd.coerceAtLeast(wordStart + 0.08f)))
        }
        return result
    }

    private fun normalizeWordUnits(words: List<TimedWord>): List<TimedWord> {
        val maxTime = words.maxOfOrNull { it.endSec } ?: 0f
        val looksLikeMs = maxTime > 600f && words.size < maxTime / 2f
        if (!looksLikeMs) return words
        return words.map { it.copy(startSec = it.startSec / 1000f, endSec = it.endSec / 1000f) }
    }

    private fun normalizeCueUnits(cues: List<TranscriptCue>): List<TranscriptCue> {
        val maxTime = cues.maxOfOrNull { it.endSec } ?: 0f
        val looksLikeMs = maxTime > 600f && cues.size < maxTime / 15f
        if (!looksLikeMs) return cues
        return cues.map { cue ->
            cue.copy(
                startSec = cue.startSec / 1000f,
                endSec = cue.endSec / 1000f,
                words = cue.words.map { w -> w.copy(startSec = w.startSec / 1000f, endSec = w.endSec / 1000f) }
            )
        }
    }

    private fun groupWordsIntoCues(words: List<TimedWord>): List<TranscriptCue> {
        val cues = mutableListOf<TranscriptCue>()
        val bucket = mutableListOf<TimedWord>()
        var idx = 1

        fun flush() {
            if (bucket.isEmpty()) return
            val text = bucket.joinToString(" ") { it.text }
            cues.add(
                TranscriptCue(
                    index = idx++,
                    startSec = bucket.first().startSec,
                    endSec = bucket.last().endSec,
                    text = text,
                    words = bucket.toList()
                )
            )
            bucket.clear()
        }

        for (w in words) {
            if (bucket.isNotEmpty()) {
                val gap = w.startSec - bucket.last().endSec
                val span = w.endSec - bucket.first().startSec
                val prevEndedSentence = bucket.last().text.any { it == '।' || it == '.' || it == '?' || it == '!' }
                if (gap > 0.7f || prevEndedSentence || (span > 4.2f && bucket.size >= 6) || bucket.size >= 14) {
                    flush()
                }
            }
            bucket.add(w)
        }
        flush()
        return cues
    }

    /**
     * Generates a properly timed SRT subtitle track from plain Bengali or English script text.
     * If a voiceover audio duration is supplied, cues are scaled cleanly across the full audio length.
     */
    fun generateFromPlainScript(scriptText: String, targetAudioDurationSec: Float? = null): ParseResult {
        val normalized = scriptText.replace("\r\n", "\n").replace("\r", "\n").trim()
        if (normalized.isEmpty()) return ParseResult(emptyList(), "Plain Script", "")

        // Split by sentence terminators (Bengali Dari '।', '.', '?', '!') or blank/newline breaks
        val rawSegments = mutableListOf<String>()
        val lines = normalized.lines().map { it.trim() }.filter { it.isNotEmpty() }
        for (line in lines) {
            val sentences = line.split(Regex("(?<=[।.?!])\\s+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            for (sentence in sentences) {
                val words = sentence.split(Regex("\\s+")).filter { it.isNotBlank() }
                if (words.size <= 16) {
                    rawSegments.add(sentence)
                } else {
                    // Break long sentence cleanly into readable 8-13 word beats
                    var start = 0
                    while (start < words.size) {
                        val end = minOf(start + 11, words.size)
                        rawSegments.add(words.subList(start, end).joinToString(" "))
                        start = end
                    }
                }
            }
        }

        if (rawSegments.isEmpty()) return ParseResult(emptyList(), "Plain Script", "")

        val weights = rawSegments.map { seg ->
            max(12, seg.replace(" ", "").length).toFloat()
        }
        val totalWeight = weights.sum().coerceAtLeast(1f)
        // Natural Bengali news narration pace ~13.5 chars/sec; or match loaded voiceover duration
        val estimatedTotalSec = (totalWeight / 13.5f).coerceIn(6f, 600f)
        val totalDurationSec = (targetAudioDurationSec?.takeIf { it >= 2f } ?: estimatedTotalSec)

        val cues = mutableListOf<TranscriptCue>()
        var cursor = 0f
        rawSegments.forEachIndexed { index, text ->
            val segDur = ((weights[index] / totalWeight) * totalDurationSec).coerceAtLeast(1.4f)
            val start = cursor
            val end = if (index == rawSegments.lastIndex) {
                max(start + 1.2f, totalDurationSec)
            } else {
                start + segDur
            }
            val words = spreadWordsAcrossSegment(text, start, end)
            cues.add(TranscriptCue(index + 1, start, end, text, words))
            cursor = end
        }

        return ParseResult(cues, "Auto-SRT (Script)", exportToSrt(cues))
    }

    fun spreadWordsAcrossSegment(text: String, startSec: Float, endSec: Float): List<TimedWord> {
        val tokens = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()
        val totalDur = (endSec - startSec).coerceAtLeast(0.25f)
        val totalChars = tokens.sumOf { max(2, it.length) }.toFloat()
        var cursor = startSec
        return tokens.mapIndexed { idx, token ->
            val frac = max(2, token.length) / totalChars
            val wDur = totalDur * frac
            val wEnd = if (idx == tokens.lastIndex) endSec else (cursor + wDur)
            val tw = TimedWord(token, cursor, wEnd)
            cursor = wEnd
            tw
        }
    }

    fun exportToSrt(cues: List<TranscriptCue>): String {
        val sb = StringBuilder()
        cues.forEachIndexed { index, cue ->
            sb.append(index + 1).append('\n')
            sb.append(formatSrtTimestamp(cue.startSec))
                .append(" --> ")
                .append(formatSrtTimestamp(cue.endSec))
                .append('\n')
            sb.append(cue.text).append("\n\n")
        }
        return sb.toString().trim()
    }

    fun formatSrtTimestamp(sec: Float): String {
        val totalMs = (sec.coerceAtLeast(0f) * 1000f).roundToLong()
        val hours = totalMs / 3_600_000
        val minutes = (totalMs % 3_600_000) / 60_000
        val seconds = (totalMs % 60_000) / 1000
        val millis = totalMs % 1000
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, minutes, seconds, millis)
    }

    private fun padMillis(raw: String): Int {
        return when (raw.length) {
            1 -> raw.toInt() * 100
            2 -> raw.toInt() * 10
            else -> raw.take(3).toInt()
        }
    }

    private fun toSeconds(h: Int, m: Int, s: Int, ms: Int): Float {
        return h * 3600f + m * 60f + s + ms / 1000f
    }

    val DEMO_NEWS_SRT = """
1
00:00:00,000 --> 00:00:06,900
বাংলাদেশের সঙ্গে প্রতিরক্ষা, বাণিজ্য, শিক্ষা ও সংসদীয় সহযোগিতা জোরদারে আগ্রহ প্রকাশ করেছে পাকিস্তান।

2
00:00:07,200 --> 00:00:14,500
বুধবার ইসলামাবাদের প্রেসিডেন্ট ভবনে বাংলাদেশের স্পিকার ও পাকিস্তানের প্রেসিডেন্ট আসিফ আলী জারদারির বৈঠক অনুষ্ঠিত হয়।

3
00:00:14,800 --> 00:00:21,500
বৈঠকে ২৬টি সমঝোতা স্মারক দ্রুত চূড়ান্ত করে দুই দেশের সম্পর্ক জোরদারের বিষয়ে আলোচনা হয়েছে।

4
00:00:21,800 --> 00:00:29,500
সমুদ্র ও বিমানপথে সরাসরি যোগাযোগ বৃদ্ধি, ৫০০ শিক্ষার্থীকে পূর্ণ বৃত্তি এবং চিনিকল সংস্কারে কারিগরি সহায়তার ঘোষণা দেওয়া হয়।

5
00:00:29,800 --> 00:00:36,500
এছাড়া রোহিঙ্গা প্রত্যাবাসনে সমর্থন পুনর্ব্যক্ত এবং চীন-বাংলাদেশ-পাকিস্তান ত্রিপক্ষীয় সহযোগিতা নিয়েও আলোচনা হয়।
""".trimIndent()

    val DEMO_BUSINESS_SCRIPT = """
একটি ব্যাংক গ্রাহকের কাছ থেকে ১০,০০০ টাকা জমা নিয়ে কীভাবে মুনাফা তৈরি করে তা সহজভাবে বুঝুন।
প্রথমে গ্রাহক তার সঞ্চয় ব্যাংকে জমা রাখে এবং ব্যাংক সেই অর্থের একটি অংশ নিরাপদ রিজার্ভে সংরক্ষণ করে।
বাকি ৭৫ শতাংশ অর্থ বিভিন্ন ব্যবসা, শিল্প কারখানা ও উদ্যোক্তাদের ঋণ হিসেবে দেওয়া হয়।
ব্যবসা থেকে অর্জিত লভ্যাংশের একটি অংশ গ্রাহককে মুনাফা হিসেবে ফেরত দেওয়া হয় এবং বাকিটা ব্যাংকের আয় হিসেবে থাকে।
সঠিক আর্থিক পরিকল্পনা ও স্বচ্ছ বিনিয়োগ দেশের অর্থনীতিকে দ্রুত এগিয়ে নিয়ে যায়।
""".trimIndent()

    val DEMO_ISLAMIC_SCRIPT = """
প্রতিদিন সকালে মাত্র পাঁচ মিনিট কৃতজ্ঞতা ও দোয়া আমাদের জীবনের মানসিক প্রশান্তি ফিরিয়ে আনতে পারে।
কুরআন ও হাদিসে সত্যবাদিতা, ধৈর্য এবং মানুষের উপকার করাকে সবচেয়ে বড় ইবাদত হিসেবে উল্লেখ করা হয়েছে।
অন্যের বিপদে পাশে দাঁড়ানো এবং মসজিদে জামাতের সাথে নামাজ আদায় সমাজে ভ্রাতৃত্ববোধ তৈরি করে।
আসুন আমরা প্রতিদিন অন্তত একটি ভালো কাজের মাধ্যমে আমাদের জীবনকে আলোকিত করি।
""".trimIndent()
}
