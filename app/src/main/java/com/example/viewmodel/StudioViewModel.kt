package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ProceduralAudioEngine
import com.example.data.BrandingRepository
import com.example.engine.StoryboardEngine
import com.example.engine.TranscriptParser
import com.example.engine.UserMediaFrameProvider
import com.example.model.AspectRatio
import com.example.model.AudioMixConfig
import com.example.model.BgmStyle
import com.example.model.BrandingConfig
import com.example.model.ExportedVideoItem
import com.example.model.MediaAutoEditMode
import com.example.model.OverlayVideoConfig
import com.example.model.RenderProgressState
import com.example.model.RenderQuality
import com.example.model.RenderSpeedMode
import com.example.model.SceneVisualType
import com.example.model.StudioTemplate
import com.example.model.UserMediaItem
import com.example.model.UserMediaType
import com.example.model.VideoCategory
import com.example.model.VideoScene
import com.example.model.VisualPropId
import com.example.render.FastMp4Exporter
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min

data class StudioUiState(
    val projectTitle: String = "বাংলাদেশ-পাকিস্তান কূটনৈতিক সংবাদ",
    val rawScriptInput: String = TranscriptParser.DEMO_NEWS_SRT,
    val generatedSrt: String = TranscriptParser.DEMO_NEWS_SRT,
    val detectedInputFormat: String = "SRT Subtitle",
    val selectedCategory: VideoCategory = VideoCategory.AUTO,
    val resolvedCategory: VideoCategory = VideoCategory.POLITICS,
    val aspectRatio: AspectRatio = AspectRatio.PORTRAIT_9_16,
    val renderQuality: RenderQuality = RenderQuality.P480_FAST,
    val renderSpeedMode: RenderSpeedMode = RenderSpeedMode.FAST_20,
    val scenes: List<VideoScene> = emptyList(),
    val totalDurationSec: Float = 37f,
    val currentTimeSec: Float = 0f,
    val isPlaying: Boolean = false,
    val isAudioPreparing: Boolean = false,
    val voiceoverUri: Uri? = null,
    val voiceoverName: String? = null,
    val voiceoverDurationSec: Float? = null,
    val customBgmUri: Uri? = null,
    val customBgmName: String? = null,
    val audioMix: AudioMixConfig = AudioMixConfig(),
    val branding: BrandingConfig = BrandingConfig(),
    val logoBitmap: Bitmap? = null,
    val userMediaItems: List<UserMediaItem> = emptyList(),
    val mediaAutoEditMode: MediaAutoEditMode = MediaAutoEditMode.MIX_WITH_MOTION,
    val overlayVideo: OverlayVideoConfig = OverlayVideoConfig(),
    val renderState: RenderProgressState = RenderProgressState.Idle,
    val exportedVideos: List<ExportedVideoItem> = emptyList(),
    val statusMessage: String? = null
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val brandingRepo = BrandingRepository(appContext)
    private val exporter = FastMp4Exporter(appContext)
    private val previewAudio = ProceduralAudioEngine.PreviewAudioPlayer()
    val previewMediaProvider = UserMediaFrameProvider(appContext, videoQuantizeMs = 110L)

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null
    private var renderJob: Job? = null

    // Compact 22.05 kHz mono ShortArrays — ultra-low RAM footprint for 1 GB phones
    private var cachedVoiceMono: ShortArray = ShortArray(0)
    private var cachedVoiceUri: Uri? = null
    private var cachedBgmMono: ShortArray = ShortArray(0)
    private var cachedBgmUri: Uri? = null
    private var cachedPreviewPcm: ShortArray = ShortArray(0)
    private var previewAudioDirty: Boolean = true

    init {
        viewModelScope.launch {
            val savedBranding = brandingRepo.brandingFlow.first()
            val savedRatio = brandingRepo.defaultRatioFlow.first()
            val savedQuality = brandingRepo.defaultQualityFlow.first()
            val bmp = brandingRepo.loadLogoBitmap(savedBranding.logoPath)
            val history = brandingRepo.loadExportHistory()

            _uiState.update {
                it.copy(
                    branding = savedBranding,
                    logoBitmap = bmp,
                    aspectRatio = savedRatio,
                    renderQuality = savedQuality,
                    exportedVideos = history
                )
            }
            rebuildStoryboardFromRaw(TranscriptParser.DEMO_NEWS_SRT, VideoCategory.AUTO, syncBgm = true)
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun loadDemoPreset(presetIndex: Int) {
        stopPlayback()
        val (title, raw, cat) = when (presetIndex) {
            1 -> Triple("ব্যাংক ও মুনাফা এক্সপ্লেনার", TranscriptParser.DEMO_BUSINESS_SCRIPT, VideoCategory.BUSINESS)
            2 -> Triple("প্রতিদিনের প্রশান্তি ও দোয়া", TranscriptParser.DEMO_ISLAMIC_SCRIPT, VideoCategory.ISLAMIC)
            else -> Triple("বাংলাদেশ-পাকিস্তান কূটনৈতিক সংবাদ", TranscriptParser.DEMO_NEWS_SRT, VideoCategory.NEWS)
        }
        _uiState.update { it.copy(projectTitle = title, currentTimeSec = 0f) }
        rebuildStoryboardFromRaw(raw, cat, syncBgm = true)
        postStatus("ডেমো লোড হয়েছে — প্লে বাটনে ট্যাপ করে দেখুন!")
    }

    fun applyTemplate(template: StudioTemplate) {
        stopPlayback()
        previewAudioDirty = true
        val raw = when (template.demoPresetIndex) {
            1 -> TranscriptParser.DEMO_BUSINESS_SCRIPT
            2 -> TranscriptParser.DEMO_ISLAMIC_SCRIPT
            else -> _uiState.value.rawScriptInput.ifBlank { TranscriptParser.DEMO_NEWS_SRT }
        }
        _uiState.update { state ->
            state.copy(
                projectTitle = template.titleBn,
                selectedCategory = template.category,
                aspectRatio = template.aspectRatio,
                currentTimeSec = 0f,
                audioMix = state.audioMix.copy(bgmStyle = template.bgmStyle),
                branding = state.branding.copy(
                    showHeadlineBox = template.showHeadlineBox,
                    showBreakingTicker = template.showBreakingTicker,
                    headlineBoxStyle = template.headlineStyle,
                    breakingLabel = template.breakingLabel
                )
            )
        }
        viewModelScope.launch {
            brandingRepo.saveDefaultRatio(template.aspectRatio)
            brandingRepo.saveBranding(_uiState.value.branding)
        }
        rebuildStoryboardFromRaw(raw, template.category, syncBgm = false)
        postStatus("টেমপ্লেট চালু হয়েছে: ${template.titleBn}")
    }

    fun startNewProject() {
        stopPlayback()
        previewAudioDirty = true
        _uiState.update { it.copy(currentTimeSec = 0f) }
        if (_uiState.value.scenes.isEmpty()) {
            rebuildStoryboardFromRaw(TranscriptParser.DEMO_NEWS_SRT, VideoCategory.AUTO, syncBgm = true)
        }
    }

    fun startDocReelMode() {
        stopPlayback()
        previewMediaProvider.evictAll()
        _uiState.update { state ->
            state.copy(
                userMediaItems = emptyList(),
                scenes = state.scenes.map { it.copy(assignedMediaId = null) },
                currentTimeSec = 0f
            )
        }
        if (_uiState.value.scenes.isEmpty()) {
            rebuildStoryboardFromRaw(TranscriptParser.DEMO_NEWS_SRT, VideoCategory.NEWS, syncBgm = true)
        }
        postStatus("ডক রিল (ফুটেজ ছাড়া অটো অ্যানিমেশন) মোড চালু হয়েছে!")
    }

    fun importVoiceoverAudio(uri: Uri) {
        stopPlayback()
        viewModelScope.launch {
            val fileName = resolveDisplayName(uri) ?: "Voiceover Audio"
            val durationSec = withContext(Dispatchers.IO) {
                ProceduralAudioEngine.probeAudioDurationSec(appContext, uri)
            }
            cachedVoiceUri = null
            cachedVoiceMono = ShortArray(0)
            previewAudioDirty = true

            _uiState.update {
                it.copy(
                    voiceoverUri = uri,
                    voiceoverName = fileName,
                    voiceoverDurationSec = durationSec
                )
            }

            val state = _uiState.value
            if (state.detectedInputFormat.startsWith("Auto-SRT") && durationSec != null && durationSec >= 2f) {
                rebuildStoryboardFromRaw(state.rawScriptInput, state.selectedCategory, syncBgm = false)
            }
            val durLabel = durationSec?.let { formatSec(it) } ?: "লোড হয়েছে"
            postStatus("ভয়েস অডিও যুক্ত হয়েছে: $fileName ($durLabel)")
        }
    }

    fun removeVoiceoverAudio() {
        stopPlayback()
        cachedVoiceUri = null
        cachedVoiceMono = ShortArray(0)
        previewAudioDirty = true
        _uiState.update {
            it.copy(voiceoverUri = null, voiceoverName = null, voiceoverDurationSec = null)
        }
    }

    fun importCustomBgm(uri: Uri) {
        stopPlayback()
        viewModelScope.launch {
            val fileName = resolveDisplayName(uri) ?: "Custom BGM"
            cachedBgmUri = null
            cachedBgmMono = ShortArray(0)
            previewAudioDirty = true
            _uiState.update {
                it.copy(
                    customBgmUri = uri,
                    customBgmName = fileName
                )
            }
            postStatus("নিজের ব্যাকগ্রাউন্ড মিউজিক যুক্ত হয়েছে: $fileName (অটো-ডাকিং চালু)")
        }
    }

    fun removeCustomBgm() {
        stopPlayback()
        cachedBgmUri = null
        cachedBgmMono = ShortArray(0)
        previewAudioDirty = true
        _uiState.update { it.copy(customBgmUri = null, customBgmName = null) }
        postStatus("কাস্টম BGM সরানো হয়েছে — বিল্ট-ইন মিউজিক চালু")
    }

    // ---- User Footage / Photo Auto-Edit & Overlay Video ----

    fun importUserMedia(uris: List<Uri>) {
        if (uris.isEmpty()) return
        stopPlayback()
        viewModelScope.launch {
            val added = withContext(Dispatchers.IO) {
                uris.mapNotNull { uri ->
                    val mime = appContext.contentResolver.getType(uri).orEmpty()
                    val isVideo = mime.startsWith("video/")
                    val name = resolveDisplayName(uri) ?: if (isVideo) "ভিডিও ক্লিপ" else "ফটো"
                    val dur = if (isVideo) UserMediaFrameProvider.probeVideoDurationSec(appContext, uri) else 4f
                    UserMediaItem(
                        id = UUID.randomUUID().toString(),
                        uriString = uri.toString(),
                        displayName = name,
                        type = if (isVideo) UserMediaType.VIDEO else UserMediaType.PHOTO,
                        durationSec = dur
                    )
                }
            }
            if (added.isEmpty()) return@launch
            _uiState.update { state ->
                val merged = (state.userMediaItems + added).take(15)
                val autoEditedScenes = StoryboardEngine.applyUserMediaAutoEdit(
                    state.scenes, merged, state.mediaAutoEditMode
                )
                state.copy(userMediaItems = merged, scenes = autoEditedScenes)
            }
            postStatus("${added.size}টি ফুটেজ/ফটো যুক্ত হয়ে দৃশ্যে অটো-এডিট হয়েছে!")
        }
    }

    fun removeUserMediaItem(mediaId: String) {
        stopPlayback()
        previewMediaProvider.evictAll()
        _uiState.update { state ->
            val remaining = state.userMediaItems.filterNot { it.id == mediaId }
            val updatedScenes = if (remaining.isEmpty()) {
                state.scenes.map { it.copy(assignedMediaId = null) }
            } else {
                StoryboardEngine.applyUserMediaAutoEdit(state.scenes, remaining, state.mediaAutoEditMode)
            }
            state.copy(userMediaItems = remaining, scenes = updatedScenes)
        }
    }

    fun clearAllUserMedia() {
        stopPlayback()
        previewMediaProvider.evictAll()
        _uiState.update { state ->
            state.copy(
                userMediaItems = emptyList(),
                scenes = state.scenes.map { it.copy(assignedMediaId = null) }
            )
        }
        postStatus("সব ফুটেজ ও ফটো সরানো হয়েছে — মোশন গ্রাফিক্স চালু")
    }

    fun setMediaAutoEditMode(mode: MediaAutoEditMode) {
        _uiState.update { state ->
            val updated = StoryboardEngine.applyUserMediaAutoEdit(state.scenes, state.userMediaItems, mode)
            state.copy(mediaAutoEditMode = mode, scenes = updated)
        }
    }

    fun assignMediaToScene(sceneId: Int, mediaId: String?) {
        _uiState.update { state ->
            val updated = state.scenes.map { sc ->
                if (sc.id == sceneId) sc.copy(assignedMediaId = mediaId) else sc
            }
            state.copy(scenes = updated)
        }
    }

    fun importOverlayVideo(uri: Uri) {
        stopPlayback()
        viewModelScope.launch {
            val name = resolveDisplayName(uri) ?: "Overlay Video"
            val dur = withContext(Dispatchers.IO) {
                UserMediaFrameProvider.probeVideoDurationSec(appContext, uri)
            }
            previewMediaProvider.evictAll()
            _uiState.update { state ->
                state.copy(
                    overlayVideo = state.overlayVideo.copy(
                        uriString = uri.toString(),
                        displayName = name,
                        durationSec = dur,
                        enabled = true
                    )
                )
            }
            postStatus("ওভারলে ভিডিও যুক্ত হয়েছে: $name")
        }
    }

    fun removeOverlayVideo() {
        stopPlayback()
        previewMediaProvider.evictAll()
        _uiState.update { it.copy(overlayVideo = OverlayVideoConfig()) }
        postStatus("ওভারলে ভিডিও সরানো হয়েছে।")
    }

    fun updateOverlayConfig(transform: (OverlayVideoConfig) -> OverlayVideoConfig) {
        _uiState.update { it.copy(overlayVideo = transform(it.overlayVideo)) }
    }

    fun importTranscriptFile(uri: Uri) {
        stopPlayback()
        viewModelScope.launch {
            val fileName = resolveDisplayName(uri) ?: "script"
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    appContext.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }.getOrNull()
            }
            if (content.isNullOrBlank()) {
                postStatus("ফাইলটি পড়া যায়নি। UTF-8 টেক্সট, SRT বা JSON দিন।")
                return@launch
            }
            val cleanTitle = fileName.substringBeforeLast('.').ifBlank { _uiState.value.projectTitle }
            _uiState.update { it.copy(projectTitle = cleanTitle, currentTimeSec = 0f) }
            rebuildStoryboardFromRaw(content, _uiState.value.selectedCategory, syncBgm = true)
            postStatus("$fileName ইমপোর্ট হয়েছে (${_uiState.value.detectedInputFormat})")
        }
    }

    fun applyScriptOrSubtitleText(rawText: String, forceAutoSrt: Boolean = false) {
        stopPlayback()
        if (rawText.isBlank()) {
            postStatus("অনুগ্রহ করে স্ক্রিপ্ট, SRT বা JSON লিখুন।")
            return
        }
        val targetDur = _uiState.value.voiceoverDurationSec
        val parsed = if (forceAutoSrt) {
            TranscriptParser.generateFromPlainScript(rawText, targetDur)
        } else {
            TranscriptParser.parseAuto(rawText, targetDur)
        }
        applyParseResult(rawText, parsed, _uiState.value.selectedCategory, syncBgm = true)
        postStatus(
            if (forceAutoSrt) "স্ক্রিপ্ট থেকে ${parsed.cues.size}টি দৃশ্যের অটো SRT তৈরি হয়েছে!"
            else "${parsed.cues.size}টি দৃশ্য তৈরি হয়েছে (${parsed.detectedFormat})"
        )
    }

    fun saveGeneratedSrtToUri(uri: Uri) {
        val srt = _uiState.value.generatedSrt
        if (srt.isBlank()) {
            postStatus("সেভ করার মতো কোনো SRT সাবটাইটেল নেই।")
            return
        }
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    appContext.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(srt.toByteArray(Charsets.UTF_8))
                    }
                    true
                }.getOrDefault(false)
            }
            postStatus(if (ok) "SRT সাবটাইটেল ফাইল সফলভাবে সেভ হয়েছে!" else "SRT ফাইল সেভ করা যায়নি।")
        }
    }

    fun selectCategory(category: VideoCategory) {
        val state = _uiState.value
        val parsed = TranscriptParser.parseAuto(state.rawScriptInput, state.voiceoverDurationSec)
        applyParseResult(state.rawScriptInput, parsed, category, syncBgm = true)
    }

    fun selectAspectRatio(ratio: AspectRatio) {
        _uiState.update { it.copy(aspectRatio = ratio) }
        viewModelScope.launch { brandingRepo.saveDefaultRatio(ratio) }
    }

    fun selectRenderQuality(quality: RenderQuality) {
        _uiState.update { it.copy(renderQuality = quality) }
        viewModelScope.launch { brandingRepo.saveDefaultQuality(quality) }
    }

    fun updateAudioMix(transform: (AudioMixConfig) -> AudioMixConfig) {
        previewAudioDirty = true
        _uiState.update { it.copy(audioMix = transform(it.audioMix)) }
        if (_uiState.value.isPlaying) stopPlayback()
    }

    fun updateSceneVisualType(sceneId: Int, newType: SceneVisualType) {
        previewAudioDirty = true
        _uiState.update { state ->
            val updated = state.scenes.map { sc ->
                if (sc.id == sceneId) sc.copy(visualType = newType, tagLabel = newType.labelBn) else sc
            }
            state.copy(scenes = updated)
        }
    }

    fun updateScenePrimaryProp(sceneId: Int, newProp: VisualPropId) {
        _uiState.update { state ->
            val updated = state.scenes.map { sc ->
                if (sc.id == sceneId) {
                    val updatedRecipe = sc.recipe.copy(
                        primaryProp = newProp,
                        isLiteralMatch = newProp != VisualPropId.NONE
                    )
                    val updatedTag = if (newProp != VisualPropId.NONE) newProp.labelBn else sc.visualType.labelBn
                    sc.copy(recipe = updatedRecipe, tagLabel = updatedTag)
                } else sc
            }
            state.copy(scenes = updated)
        }
    }

    fun updateSceneHeadlineAndText(sceneId: Int, headline: String, fullText: String) {
        _uiState.update { state ->
            val updated = state.scenes.map { sc ->
                if (sc.id == sceneId) {
                    val words = TranscriptParser.spreadWordsAcrossSegment(fullText, sc.startSec, sc.endSec)
                    sc.copy(headline = headline.trim(), fullText = fullText.trim(), words = words)
                } else sc
            }
            state.copy(scenes = updated)
        }
    }

    // ---- Branding (Persisted Permanently as Default) ----

    fun uploadDefaultLogo(uri: Uri) {
        viewModelScope.launch {
            val saved = brandingRepo.importAndSaveDefaultLogo(uri)
            if (saved != null) {
                val (path, bmp) = saved
                _uiState.update {
                    it.copy(
                        logoBitmap = bmp,
                        branding = it.branding.copy(logoPath = path, enabled = true)
                    )
                }
                postStatus("ডিফল্ট লোগো সেভ হয়েছে — সব ভিডিওতে অটো যুক্ত হবে!")
            } else {
                postStatus("লোগো ছবি লোড করা যায়নি।")
            }
        }
    }

    fun removeDefaultLogo() {
        viewModelScope.launch {
            brandingRepo.clearDefaultLogo()
            _uiState.update {
                it.copy(logoBitmap = null, branding = it.branding.copy(logoPath = null))
            }
            postStatus("লোগো মুছে ফেলা হয়েছে।")
        }
    }

    fun updateBranding(transform: (BrandingConfig) -> BrandingConfig) {
        val next = transform(_uiState.value.branding)
        _uiState.update { it.copy(branding = next) }
        viewModelScope.launch { brandingRepo.saveBranding(next) }
    }

    // ---- Live Preview Playback (Low-RAM 22.05kHz Mono Sync) ----

    fun togglePlayback() {
        if (_uiState.value.isPlaying) stopPlayback() else startPlayback()
    }

    fun restartPlayback() {
        stopPlayback()
        _uiState.update { it.copy(currentTimeSec = 0f) }
        startPlayback()
    }

    fun seekTo(sec: Float) {
        val clamped = sec.coerceIn(0f, _uiState.value.totalDurationSec.coerceAtLeast(0.1f))
        val wasPlaying = _uiState.value.isPlaying
        if (wasPlaying) stopPlayback()
        _uiState.update { it.copy(currentTimeSec = clamped) }
        if (wasPlaying) startPlayback()
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        previewAudio.stop()
        _uiState.update { it.copy(isPlaying = false, isAudioPreparing = false) }
    }

    private fun startPlayback() {
        val state = _uiState.value
        if (state.scenes.isEmpty()) return

        val startAt = if (state.currentTimeSec >= state.totalDurationSec - 0.15f) 0f else state.currentTimeSec
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            _uiState.update { it.copy(isAudioPreparing = true, currentTimeSec = startAt) }
            val pcm = ensurePreviewAudioPcm()
            _uiState.update { it.copy(isAudioPreparing = false, isPlaying = true) }

            previewAudio.playFrom(pcm, startAt)
            val anchorMs = System.currentTimeMillis() - (startAt * 1000f).toLong()
            val total = _uiState.value.totalDurationSec

            while (isActive) {
                val elapsedSec = (System.currentTimeMillis() - anchorMs) / 1000f
                if (elapsedSec >= total) {
                    _uiState.update { it.copy(currentTimeSec = total, isPlaying = false) }
                    previewAudio.stop()
                    break
                }
                _uiState.update { it.copy(currentTimeSec = elapsedSec) }
                delay(33L) // lightweight ~30Hz preview refresh for 1GB phones
            }
        }
    }

    private suspend fun ensurePreviewAudioPcm(): ShortArray = withContext(Dispatchers.Default) {
        val state = _uiState.value
        val vUri = state.voiceoverUri
        if (vUri != null && cachedVoiceUri != vUri) {
            cachedVoiceMono = ProceduralAudioEngine.decodeAudioToCompactMonoShort(
                appContext, vUri, state.totalDurationSec
            )
            cachedVoiceUri = vUri
            previewAudioDirty = true
        }
        val bUri = state.customBgmUri
        if (bUri != null && cachedBgmUri != bUri) {
            cachedBgmMono = ProceduralAudioEngine.decodeAudioToCompactMonoShort(
                appContext, bUri, min(state.totalDurationSec, 120f)
            )
            cachedBgmUri = bUri
            previewAudioDirty = true
        }
        if (previewAudioDirty || cachedPreviewPcm.isEmpty()) {
            val allSfx = state.scenes.flatMap { it.soundEvents }.sortedBy { it.timeSec }
            cachedPreviewPcm = ProceduralAudioEngine.renderCompactPreviewPcm(
                durationSec = state.totalDurationSec,
                voiceMono = cachedVoiceMono,
                customBgmMono = cachedBgmMono,
                soundEvents = allSfx,
                mixConfig = state.audioMix
            )
            previewAudioDirty = false
        }
        cachedPreviewPcm
    }

    fun selectRenderSpeedMode(mode: RenderSpeedMode) {
        _uiState.update { it.copy(renderSpeedMode = mode) }
    }

    // ---- Ultra-Fast Low-RAM Hardware MP4 Rendering ----

    fun startMp4Render() {
        val state = _uiState.value
        if (state.scenes.isEmpty()) {
            postStatus("রেন্ডার করার জন্য প্রথমে স্ক্রিপ্ট বা SRT দিন।")
            return
        }
        stopPlayback()
        // Free preview PCM & bitmap caches immediately before hardware encoding for 1GB RAM headroom!
        previewMediaProvider.evictAll()
        cachedPreviewPcm = ShortArray(0)
        cachedVoiceMono = ShortArray(0)
        cachedVoiceUri = null
        cachedBgmMono = ShortArray(0)
        cachedBgmUri = null
        previewAudioDirty = true

        val qualityBadge = "${state.renderQuality.shortLabelBn} · ${state.renderSpeedMode.fps} FPS · ${state.aspectRatio.label}"

        renderJob?.cancel()
        renderJob = viewModelScope.launch {
            _uiState.update {
                it.copy(renderState = RenderProgressState.Preparing("$qualityBadge প্রস্তুত হচ্ছে..."))
            }
            try {
                val request = FastMp4Exporter.ExportRequest(
                    title = state.projectTitle,
                    scenes = state.scenes,
                    category = state.resolvedCategory,
                    aspectRatio = state.aspectRatio,
                    quality = state.renderQuality,
                    speedMode = state.renderSpeedMode,
                    branding = state.branding,
                    logoBitmap = state.logoBitmap,
                    audioMix = state.audioMix,
                    voiceoverUri = state.voiceoverUri,
                    customBgmUri = state.customBgmUri,
                    userMediaItems = state.userMediaItems,
                    overlayConfig = state.overlayVideo
                )
                val item = exporter.exportVideo(request) { progress, frame, totalFrames, stage ->
                    _uiState.update {
                        it.copy(
                            renderState = RenderProgressState.Rendering(
                                progress = progress,
                                currentFrame = frame,
                                totalFrames = totalFrames,
                                stageLabel = stage,
                                qualityBadge = qualityBadge
                            )
                        )
                    }
                }
                val updatedHistory = brandingRepo.addExportRecord(item)
                _uiState.update {
                    it.copy(
                        exportedVideos = updatedHistory,
                        renderState = RenderProgressState.Completed(item)
                    )
                }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                _uiState.update { it.copy(renderState = RenderProgressState.Idle) }
                postStatus("রেন্ডার বাতিল করা হয়েছে।")
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        renderState = RenderProgressState.Failed(
                            e.localizedMessage ?: "ভিডিও রেন্ডার করতে সমস্যা হয়েছে।"
                        )
                    )
                }
            }
        }
    }

    fun cancelRender() {
        renderJob?.cancel()
        renderJob = null
        _uiState.update { it.copy(renderState = RenderProgressState.Idle) }
    }

    fun dismissRenderDialog() {
        _uiState.update { it.copy(renderState = RenderProgressState.Idle) }
    }

    fun deleteExportedVideo(item: ExportedVideoItem) {
        viewModelScope.launch {
            val updated = brandingRepo.deleteExportRecord(item)
            _uiState.update { it.copy(exportedVideos = updated) }
            postStatus("ভিডিও মুছে ফেলা হয়েছে।")
        }
    }

    private fun rebuildStoryboardFromRaw(raw: String, category: VideoCategory, syncBgm: Boolean) {
        val parsed = TranscriptParser.parseAuto(raw, _uiState.value.voiceoverDurationSec)
        applyParseResult(raw, parsed, category, syncBgm)
    }

    private fun applyParseResult(
        raw: String,
        parsed: TranscriptParser.ParseResult,
        requestedCategory: VideoCategory,
        syncBgm: Boolean
    ) {
        val (resolved, scenes) = StoryboardEngine.buildStoryboard(parsed.cues, requestedCategory)
        val totalDur = (scenes.maxOfOrNull { it.endSec }?.plus(0.5f) ?: 10f).coerceAtLeast(2f)
        previewAudioDirty = true
        _uiState.update { state ->
            val updatedMix = if (syncBgm && state.audioMix.bgmStyle != BgmStyle.NONE) {
                state.audioMix.copy(bgmStyle = resolved.defaultBgm)
            } else {
                state.audioMix
            }
            val finalScenes = if (state.userMediaItems.isNotEmpty()) {
                StoryboardEngine.applyUserMediaAutoEdit(scenes, state.userMediaItems, state.mediaAutoEditMode)
            } else {
                scenes
            }
            state.copy(
                rawScriptInput = raw,
                generatedSrt = parsed.generatedSrt,
                detectedInputFormat = parsed.detectedFormat,
                selectedCategory = requestedCategory,
                resolvedCategory = resolved,
                scenes = finalScenes,
                totalDurationSec = totalDur,
                currentTimeSec = 0f,
                audioMix = updatedMix
            )
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    private fun postStatus(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
        renderJob?.cancel()
        previewMediaProvider.close()
    }

    companion object {
        fun formatSec(sec: Float): String {
            val total = sec.coerceAtLeast(0f).toInt()
            val m = total / 60
            val s = total % 60
            return String.format(java.util.Locale.US, "%02d:%02d", m, s)
        }
    }
}
