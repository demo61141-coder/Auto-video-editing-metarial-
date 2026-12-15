package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MotionCanvasRenderer
import com.example.engine.UserMediaFrameProvider
import com.example.model.AspectRatio
import com.example.model.BgmStyle
import com.example.model.BrandingConfig
import com.example.model.ExportedVideoItem
import com.example.model.MediaAutoEditMode
import com.example.model.OverlayBlendMode
import com.example.model.RenderProgressState
import com.example.model.RenderQuality
import com.example.model.RenderSpeedMode
import com.example.model.SceneVisualType
import com.example.model.UserMediaType
import com.example.model.VideoCategory
import com.example.model.VisualPropId
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

enum class EditorToolTab(val labelBn: String) {
    CLIPS("ক্লিপস"),
    AUDIO("অডিও"),
    SRT("SRT"),
    OVERLAY("ওভারলে"),
    TEXT("টেক্সট"),
    STYLE("স্টাইল"),
    LOGO("লোগো");

    fun tabIcon(): ImageVector = when (this) {
        CLIPS -> Icons.Filled.Movie
        AUDIO -> Icons.Filled.MusicNote
        SRT -> Icons.Filled.Subtitles
        OVERLAY -> Icons.Filled.Layers
        TEXT -> Icons.Filled.Title
        STYLE -> Icons.Filled.GridView
        LOGO -> Icons.Filled.Verified
    }
}

@Composable
fun EditorWorkspaceScreen(
    state: StudioUiState,
    mediaProvider: UserMediaFrameProvider?,
    activeTool: EditorToolTab,
    onSelectTool: (EditorToolTab) -> Unit,
    onBackToHome: () -> Unit,
    onPickAudio: () -> Unit,
    onRemoveAudio: () -> Unit,
    onPickCustomBgm: () -> Unit,
    onRemoveCustomBgm: () -> Unit,
    onPickTranscriptFile: () -> Unit,
    onApplyScriptText: (String, Boolean) -> Unit,
    onExportSrt: () -> Unit,
    onLoadDemo: (Int) -> Unit,
    onDocReelMode: () -> Unit,
    onPickUserMedia: () -> Unit,
    onRemoveUserMedia: (String) -> Unit,
    onClearAllUserMedia: () -> Unit,
    onSelectMediaMode: (MediaAutoEditMode) -> Unit,
    onPickOverlayVideo: () -> Unit,
    onRemoveOverlayVideo: () -> Unit,
    onToggleOverlayEnabled: (Boolean) -> Unit,
    onSelectOverlayBlend: (OverlayBlendMode) -> Unit,
    onOverlayOpacityChange: (Float) -> Unit,
    onSelectCategory: (VideoCategory) -> Unit,
    onSelectAspectRatio: (AspectRatio) -> Unit,
    onSelectQuality: (RenderQuality) -> Unit,
    onSelectSpeedMode: (RenderSpeedMode) -> Unit,
    onSelectBgm: (BgmStyle) -> Unit,
    onBgmVolumeChange: (Float) -> Unit,
    onToggleDucking: (Boolean) -> Unit,
    onDuckingDepthChange: (Float) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onUpdateBranding: ((BrandingConfig) -> BrandingConfig) -> Unit,
    onPickLogo: () -> Unit,
    onRemoveLogo: () -> Unit,
    onChangeSceneVisualType: (Int, SceneVisualType) -> Unit,
    onChangeSceneProp: (Int, VisualPropId) -> Unit,
    onUpdateSceneText: (Int, String, String) -> Unit,
    onAssignSceneMedia: (Int, String?) -> Unit,
    onTogglePlay: () -> Unit,
    onRestartPlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onStartRender: () -> Unit,
    onCancelRender: () -> Unit,
    onDismissRenderDialog: () -> Unit,
    onPlayExported: (ExportedVideoItem) -> Unit,
    onShareExported: (ExportedVideoItem) -> Unit,
    onDeleteExported: (ExportedVideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember(context) { MotionCanvasRenderer(context) }
    var showScriptEditor by remember { mutableStateOf(false) }
    var showFullscreen by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (activeTool != EditorToolTab.CLIPS) {
            onSelectTool(EditorToolTab.CLIPS)
        } else {
            onBackToHome()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // 1. Pro Editor Top Header (Back, Title + Meta, Quality Pill, Fullscreen, EXPORT CTA)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A0F1A))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackToHome,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("editor_back_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "হোম স্ক্রিনে ফিরুন",
                    tint = Color.White
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.projectTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${state.aspectRatio.label} · ${state.scenes.size} দৃশ্য · ${StudioViewModel.formatSec(state.totalDurationSec)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Surface(
                onClick = { showExportDialog = true },
                shape = RoundedCornerShape(8.dp),
                color = SlateSurfaceElevated,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.testTag("editor_quality_pill")
            ) {
                Text(
                    text = state.renderQuality.shortLabelBn,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = BroadcastAmber,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            IconButton(
                onClick = { showFullscreen = true },
                modifier = Modifier
                    .size(40.dp)
                    .testTag("preview_fullscreen_button")
            ) {
                Icon(Icons.Filled.Fullscreen, contentDescription = "ফুলস্ক্রিন", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }

            Button(
                onClick = { showExportDialog = true },
                modifier = Modifier
                    .height(40.dp)
                    .testTag("render_mp4_button"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BroadcastCrimson,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Filled.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("এক্সপোর্ট", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        // 2. Clean Broadcast Video Preview Monitor
        val monitorHeight = if (activeTool == EditorToolTab.CLIPS) 220.dp else 184.dp
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .height(monitorHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF04070D))
                .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            val stageRatio = state.aspectRatio.aspectFloat.coerceAtLeast(0.2f)
            if (maxWidth > 2.dp && maxHeight > 2.dp) {
                val boxRatio = maxWidth / maxHeight
                val canvasMod = if (stageRatio < boxRatio) {
                    Modifier
                        .height(maxHeight)
                        .aspectRatio(stageRatio)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(stageRatio)
                }

                Canvas(
                    modifier = canvasMod
                        .clip(RoundedCornerShape(6.dp))
                        .testTag("live_preview_canvas")
                ) {
                    val w = size.width.toInt()
                    val h = size.height.toInt()
                    if (w >= 2 && h >= 2) {
                        drawIntoCanvas { composeCanvas ->
                            runCatching {
                                renderer.drawFrame(
                                    canvas = composeCanvas.nativeCanvas,
                                    width = w,
                                    height = h,
                                    timeSec = state.currentTimeSec,
                                    totalDurationSec = state.totalDurationSec,
                                    scenes = state.scenes,
                                    category = state.resolvedCategory,
                                    branding = state.branding,
                                    logoBitmap = state.logoBitmap,
                                    projectTitle = state.projectTitle,
                                    mediaProvider = mediaProvider,
                                    userMediaItems = state.userMediaItems,
                                    overlayConfig = state.overlayVideo
                                )
                            }
                        }
                    }
                }
            }

            if (state.isAudioPreparing) {
                Surface(color = Color(0xCC070B14), shape = RoundedCornerShape(20.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = BroadcastCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("অডিও প্রস্তুত হচ্ছে...", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }

        // 3. Sleek Transport & Quick-FX Strip (mirrors Screenshot 3)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B111E))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("preview_play_pause_button")
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "প্লে/পজ",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = StudioViewModel.formatSec(state.currentTimeSec),
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                color = BroadcastCyan
            )

            Slider(
                value = state.currentTimeSec.coerceIn(0f, state.totalDurationSec.coerceAtLeast(1f)),
                onValueChange = onSeek,
                valueRange = 0f..state.totalDurationSec.coerceAtLeast(1f),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
                    .testTag("preview_timeline_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = BroadcastCrimson,
                    activeTrackColor = BroadcastCrimson,
                    inactiveTrackColor = SlateSurfaceElevated
                )
            )

            Text(
                text = StudioViewModel.formatSec(state.totalDurationSec),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            IconButton(
                onClick = onRestartPlay,
                modifier = Modifier
                    .size(38.dp)
                    .testTag("preview_restart_button")
            ) {
                Icon(Icons.Filled.Replay, contentDescription = "শুরু থেকে", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
            }

            IconButton(
                onClick = { onSelectTool(EditorToolTab.OVERLAY) },
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    Icons.Filled.Layers,
                    contentDescription = "ওভারলে",
                    tint = if (state.overlayVideo.uriString != null) BroadcastAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = { showScriptEditor = true },
                modifier = Modifier.size(38.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = "অটো স্ক্রিপ্ট", tint = BroadcastAmber, modifier = Modifier.size(19.dp))
            }
        }

        // 4. Visual Timeline Track (Crimson + Button & Horizontal Scene/Clip Cards) + Audio Bed Pill
        if (activeTool == EditorToolTab.CLIPS) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onPickUserMedia,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("timeline_add_clip_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = BroadcastCrimson
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Add, contentDescription = "ফটো/ভিডিও যুক্ত করুন", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }

                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(state.scenes) { idx, scene ->
                        val isCurrent = state.currentTimeSec >= scene.startSec && state.currentTimeSec < scene.endSec
                        val hasMedia = scene.assignedMediaId != null
                        Surface(
                            onClick = { onSeek(scene.startSec) },
                            modifier = Modifier
                                .height(54.dp)
                                .width(98.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isCurrent) Color(0xFF281221) else SlateSurface,
                            border = BorderStroke(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = if (isCurrent) BroadcastCrimson else OutlineSubtle
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isCurrent) BroadcastCrimson else BroadcastCyan
                                    )
                                    Text(
                                        text = if (hasMedia) "ফুটেজ" else "${String.format(java.util.Locale.US, "%.1fs", scene.durationSec)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (hasMedia) BroadcastAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = scene.headline.ifBlank { scene.visualType.labelBn },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Voiceover & BGM Bed Strip (exact mirror of Screenshot 3)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(12.dp),
                color = SlateSurface,
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onPickAudio)
                            .testTag("audio_strip_voice_tap"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.voiceoverName ?: "ভয়েস অডিও যুক্ত করতে ট্যাপ করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.voiceoverName != null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clickable { onSelectTool(EditorToolTab.AUDIO) }
                            .testTag("audio_strip_bgm_tap"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = BroadcastAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = state.customBgmName ?: state.audioMix.bgmStyle.labelBn,
                            style = MaterialTheme.typography.labelMedium,
                            color = BroadcastAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 5. Contextual Active Tool Workspace
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeTool) {
                EditorToolTab.CLIPS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Exact 2×2 Action Grid matching Screenshot 3
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onPickUserMedia,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("upload_user_media_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BroadcastCrimson,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (state.userMediaItems.isEmpty()) "ফটো / ভিডিও" else "ফুটেজ (${state.userMediaItems.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = { showScriptEditor = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("paste_script_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, BroadcastCyan),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0x330A2E38),
                                    contentColor = BroadcastCyan
                                )
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("অটো অ্যানিমেট", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onDocReelMode,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("editor_doc_reel_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BroadcastAmber,
                                    contentColor = Color(0xFF1A1102)
                                )
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "ডক রিল (মোশন)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (state.overlayVideo.uriString == null) onPickOverlayVideo()
                                    else onSelectTool(EditorToolTab.OVERLAY)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("upload_overlay_video_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, OutlineSubtle),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SlateSurface,
                                    contentColor = BroadcastCrimson
                                )
                            ) {
                                Icon(Icons.Filled.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (state.overlayVideo.uriString != null) "ওভারলে চালু" else "ওভারলে ভিডিও",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1
                                )
                            }
                        }

                        // Compact User Media / Quick SRT Row below the 2×2 grid
                        if (state.userMediaItems.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MediaAutoEditMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = state.mediaAutoEditMode == mode,
                                        onClick = { onSelectMediaMode(mode) },
                                        label = { Text(mode.labelBn, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("media_mode_${mode.name.lowercase()}")
                                    )
                                }
                                TextButton(onClick = onClearAllUserMedia) {
                                    Text("ফুটেজ সরান", style = MaterialTheme.typography.labelSmall, color = BroadcastCrimson)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = false,
                                    onClick = onPickTranscriptFile,
                                    label = { Text("SRT / JSON আপলোড", style = MaterialTheme.typography.labelSmall) }
                                )
                                FilterChip(
                                    selected = state.branding.showHeadlineBox,
                                    onClick = { onUpdateBranding { it.copy(showHeadlineBox = !it.showHeadlineBox) } },
                                    label = { Text(if (state.branding.showHeadlineBox) "হেডলাইন: ON" else "হেডলাইন: OFF", style = MaterialTheme.typography.labelSmall) }
                                )
                                FilterChip(
                                    selected = state.branding.showBreakingTicker,
                                    onClick = { onUpdateBranding { it.copy(showBreakingTicker = !it.showBreakingTicker) } },
                                    label = { Text(if (state.branding.showBreakingTicker) "ব্রেকিং: ON" else "ব্রেকিং: OFF", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }

                EditorToolTab.AUDIO -> EditorAudioToolPanel(
                    state = state,
                    onPickAudio = onPickAudio,
                    onRemoveAudio = onRemoveAudio,
                    onPickCustomBgm = onPickCustomBgm,
                    onRemoveCustomBgm = onRemoveCustomBgm,
                    onSelectBgm = onSelectBgm,
                    onBgmVolumeChange = onBgmVolumeChange,
                    onToggleDucking = onToggleDucking,
                    onDuckingDepthChange = onDuckingDepthChange,
                    onToggleSfx = onToggleSfx
                )

                EditorToolTab.SRT -> EditorSrtScenesToolPanel(
                    state = state,
                    onPickTranscriptFile = onPickTranscriptFile,
                    onOpenScriptEditor = { showScriptEditor = true },
                    onExportSrt = onExportSrt,
                    onLoadDemo = onLoadDemo,
                    onSeek = onSeek,
                    onChangeSceneVisualType = onChangeSceneVisualType,
                    onChangeSceneProp = onChangeSceneProp,
                    onUpdateSceneText = onUpdateSceneText,
                    onAssignSceneMedia = onAssignSceneMedia
                )

                EditorToolTab.OVERLAY -> EditorOverlayToolPanel(
                    state = state,
                    onPickOverlayVideo = onPickOverlayVideo,
                    onRemoveOverlayVideo = onRemoveOverlayVideo,
                    onToggleOverlayEnabled = onToggleOverlayEnabled,
                    onSelectOverlayBlend = onSelectOverlayBlend,
                    onOverlayOpacityChange = onOverlayOpacityChange,
                    onPickUserMedia = onPickUserMedia,
                    onRemoveUserMedia = onRemoveUserMedia,
                    onClearAllUserMedia = onClearAllUserMedia,
                    onSelectMediaMode = onSelectMediaMode
                )

                EditorToolTab.TEXT -> EditorTextOverlayToolPanel(
                    state = state,
                    onUpdateBranding = onUpdateBranding
                )

                EditorToolTab.STYLE -> EditorStyleToolPanel(
                    state = state,
                    onSelectCategory = onSelectCategory,
                    onSelectAspectRatio = onSelectAspectRatio,
                    onSelectQuality = onSelectQuality
                )

                EditorToolTab.LOGO -> BrandingLibraryScreen(
                    state = state,
                    onPickLogo = onPickLogo,
                    onRemoveLogo = onRemoveLogo,
                    onUpdateBranding = onUpdateBranding,
                    onPlayExported = onPlayExported,
                    onShareExported = onShareExported,
                    onDeleteExported = onDeleteExported
                )
            }
        }

        // 6. Pro Bottom Scrollable 7-Tool Dock (Clips | Audio | SRT | Overlay | Text | Style | Logo)
        HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A0F1A))
                .navigationBarsPadding()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EditorToolTab.entries.forEach { tab ->
                val selected = activeTool == tab
                Column(
                    modifier = Modifier
                        .width(66.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTool(tab) }
                        .padding(vertical = 6.dp)
                        .testTag("editor_tool_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.tabIcon(),
                        contentDescription = tab.labelBn,
                        tint = if (selected) BroadcastCrimson else Color(0xFF94A3B8),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = tab.labelBn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (selected) Color.White else Color(0xFF94A3B8),
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showScriptEditor) {
        EditorScriptDialog(
            initialText = state.rawScriptInput,
            onDismiss = { showScriptEditor = false },
            onApplyAutoDetect = { text ->
                onApplyScriptText(text, false)
                showScriptEditor = false
            },
            onGenerateAutoSrt = { text ->
                onApplyScriptText(text, true)
                showScriptEditor = false
            }
        )
    }

    if (showFullscreen) {
        FullscreenPreviewDialog(
            state = state,
            mediaProvider = mediaProvider,
            onTogglePlay = onTogglePlay,
            onRestart = onRestartPlay,
            onSeek = onSeek,
            onDismiss = { showFullscreen = false }
        )
    }

    if (showExportDialog) {
        EditorExportSettingsDialog(
            state = state,
            onSelectQuality = onSelectQuality,
            onSelectSpeedMode = onSelectSpeedMode,
            onSelectAspectRatio = onSelectAspectRatio,
            onDismiss = { showExportDialog = false },
            onConfirmExport = {
                showExportDialog = false
                onStartRender()
            }
        )
    }

    EditorRenderStatusDialog(
        renderState = state.renderState,
        onCancel = onCancelRender,
        onDismiss = onDismissRenderDialog,
        onPlay = onPlayExported,
        onShare = onShareExported
    )
}

@Composable
private fun EditorExportSettingsDialog(
    state: StudioUiState,
    onSelectQuality: (RenderQuality) -> Unit,
    onSelectSpeedMode: (RenderSpeedMode) -> Unit,
    onSelectAspectRatio: (AspectRatio) -> Unit,
    onDismiss: () -> Unit,
    onConfirmExport: () -> Unit
) {
    val durSec = state.totalDurationSec.coerceAtLeast(2f)
    val estMb = ((state.renderQuality.bitrateBps + 64_000L) * durSec / 8.0 / (1024.0 * 1024.0))
    val estFrames = (durSec * state.renderSpeedMode.fps).toInt().coerceAtLeast(1)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.RocketLaunch, contentDescription = null, tint = BroadcastCrimson, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("ভিডিও এক্সপোর্ট সেটিংস", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = "${StudioViewModel.formatSec(durSec)} · ~$estFrames ফ্রেম · আনুমানিক ${String.format(java.util.Locale.US, "%.1f MB", estMb)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BroadcastCyan
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Resolution Selection (360p / 480p / 720p / 1080p)
                Text("ভিডিও কোয়ালিটি (রেজোলিউশন)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                val qList = RenderQuality.entries
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(qList.take(2), qList.drop(2)).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { q ->
                                val selected = state.renderQuality == q
                                val w = state.aspectRatio.width(q)
                                val h = state.aspectRatio.height(q)
                                val subTag = when (q) {
                                    RenderQuality.P360_ULTRA -> "আল্ট্রা ফাস্ট"
                                    RenderQuality.P480_FAST -> "দ্রুত · ১GB ফোন"
                                    RenderQuality.P720_HD -> "HD · সেরা মান"
                                    RenderQuality.P1080_FHD -> "Full HD"
                                }
                                Surface(
                                    onClick = { onSelectQuality(q) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("export_dialog_quality_${q.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) BroadcastCrimson.copy(alpha = 0.24f) else ObsidianBg,
                                    border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) BroadcastCrimson else OutlineSubtle)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        Text(
                                            text = q.shortLabelBn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (selected) Color.White else BroadcastAmber
                                        )
                                        Text(
                                            text = "$subTag · ${w}×${h}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (selected) Color(0xFFFFD6E0) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Render Speed / FPS Selection (Turbo 15 / Fast 20 / Smooth 24 / 30 FPS)
                Text("রেন্ডার স্পিড (কম সময়ে সেভ)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                val sList = RenderSpeedMode.entries
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(sList.take(2), sList.drop(2)).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { mode ->
                                val selected = state.renderSpeedMode == mode
                                Surface(
                                    onClick = { onSelectSpeedMode(mode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("export_dialog_speed_${mode.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) BroadcastAmber.copy(alpha = 0.20f) else ObsidianBg,
                                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) BroadcastAmber else OutlineSubtle)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = mode.labelBn,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) BroadcastAmber else Color.White,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = mode.subLabelBn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Aspect Ratio Quick Confirm
                Text("ভিডিও রেশিও", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AspectRatio.entries.forEach { ratio ->
                        val selected = state.aspectRatio == ratio
                        Surface(
                            onClick = { onSelectAspectRatio(ratio) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_dialog_ratio_${ratio.id}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) BroadcastCyan.copy(alpha = 0.20f) else ObsidianBg,
                            border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) BroadcastCyan else OutlineSubtle)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ratio.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) BroadcastCyan else Color.White
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmExport,
                colors = ButtonDefaults.buttonColors(containerColor = BroadcastCrimson, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("export_dialog_confirm_button")
            ) {
                Icon(Icons.Filled.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "সেভ করুন (${state.renderQuality.shortLabelBn})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = Color(0xFFCBD5E1))
            }
        }
    )
}

@Composable
private fun EditorScriptDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onApplyAutoDetect: (String) -> Unit,
    onGenerateAutoSrt: (String) -> Unit
) {
    var text by remember(initialText) { mutableStateOf(initialText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Subtitles, contentDescription = null, tint = BroadcastCyan)
                Spacer(Modifier.width(8.dp))
                Text("স্ক্রিপ্ট / SRT / JSON", color = Color.White)
            }
        },
        text = {
            Column {
                Text(
                    text = "সাধারণ বাংলা লেখা পেস্ট করে 'অটো SRT' ট্যাপ করলেই টাইমিং ও অ্যানিমেশন দৃশ্য তৈরি হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .testTag("script_editor_input"),
                    placeholder = { Text("এখানে স্ক্রিপ্ট, SRT বা JSON পেস্ট করুন...") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onApplyAutoDetect(text) },
                colors = ButtonDefaults.buttonColors(containerColor = BroadcastCrimson),
                modifier = Modifier.testTag("apply_script_button")
            ) {
                Text("ভিডিও তৈরি")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onGenerateAutoSrt(text) }, modifier = Modifier.testTag("auto_srt_button")) {
                    Text("অটো SRT", color = BroadcastAmber)
                }
                TextButton(onClick = onDismiss) { Text("বাতিল", color = Color.White) }
            }
        }
    )
}

@Composable
private fun EditorRenderStatusDialog(
    renderState: RenderProgressState,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    onPlay: (ExportedVideoItem) -> Unit,
    onShare: (ExportedVideoItem) -> Unit
) {
    when (renderState) {
        RenderProgressState.Idle -> Unit
        is RenderProgressState.Preparing -> {
            AlertDialog(
                onDismissRequest = {},
                containerColor = SlateSurface,
                title = { Text("প্রস্তুত হচ্ছে...", color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(renderState.message, style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = BroadcastCrimson)
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = onCancel) { Text("বাতিল", color = BroadcastAmber) } }
            )
        }
        is RenderProgressState.Rendering -> {
            val pct = (renderState.progress * 100f).toInt().coerceIn(0, 100)
            AlertDialog(
                onDismissRequest = {},
                containerColor = SlateSurface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("দ্রুত সেভ হচ্ছে · $pct%", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        if (renderState.qualityBadge.isNotBlank()) {
                            Surface(
                                color = BroadcastCrimson.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BroadcastCrimson)
                            ) {
                                Text(
                                    text = renderState.qualityBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(renderState.stageLabel, style = MaterialTheme.typography.bodyMedium, color = BroadcastCyan)
                        LinearProgressIndicator(
                            progress = { renderState.progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = BroadcastCrimson
                        )
                        Text(
                            text = "ডাবল-বাফার টার্বো GPU (EGL14) পাইপলাইন চলছে — কম সময় ও ১ GB র‍্যাম অপটিমাইজড।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = onCancel) { Text("বাতিল", color = BroadcastAmber) } }
            )
        }
        is RenderProgressState.Completed -> {
            val mb = String.format(java.util.Locale.US, "%.1f MB", renderState.item.fileSizeBytes / (1024f * 1024f))
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = SlateSurface,
                icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(36.dp)) },
                title = { Text("ভিডিও গ্যালারিতে সেভ হয়েছে!", color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Movies/AutoCutStudio ফোল্ডারে সরাসরি সেভ হয়েছে।")
                        Text(
                            text = "${renderState.item.qualityLabel} · ${renderState.item.aspectRatioId} · ${StudioViewModel.formatSec(renderState.item.durationSec)} · $mb",
                            style = MaterialTheme.typography.labelMedium,
                            color = BroadcastAmber
                        )
                    }
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onShare(renderState.item) }) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("শেয়ার")
                        }
                        Button(
                            onClick = { onPlay(renderState.item) },
                            colors = ButtonDefaults.buttonColors(containerColor = BroadcastCrimson)
                        ) {
                            Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("প্লে")
                        }
                    }
                },
                dismissButton = { TextButton(onClick = onDismiss) { Text("বন্ধ") } }
            )
        }
        is RenderProgressState.Failed -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = SlateSurface,
                title = { Text("রেন্ডার ব্যর্থ হয়েছে", color = Color.White) },
                text = { Text(renderState.reason, style = MaterialTheme.typography.bodyMedium) },
                confirmButton = { Button(onClick = onDismiss) { Text("ঠিক আছে") } }
            )
        }
    }
}
