package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.UserMediaFrameProvider
import com.example.model.AspectRatio
import com.example.model.BgmStyle
import com.example.model.ExportedVideoItem
import com.example.model.MediaAutoEditMode
import com.example.model.OverlayBlendMode
import com.example.model.RenderProgressState
import com.example.model.RenderQuality
import com.example.model.UserMediaType
import com.example.model.VideoCategory
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
fun StudioScreen(
    state: StudioUiState,
    mediaProvider: UserMediaFrameProvider?,
    onPickAudio: () -> Unit,
    onRemoveAudio: () -> Unit,
    onPickCustomBgm: () -> Unit,
    onRemoveCustomBgm: () -> Unit,
    onPickTranscriptFile: () -> Unit,
    onApplyScriptText: (String, Boolean) -> Unit,
    onExportSrt: () -> Unit,
    onLoadDemo: (Int) -> Unit,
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
    onSelectBgm: (BgmStyle) -> Unit,
    onBgmVolumeChange: (Float) -> Unit,
    onToggleDucking: (Boolean) -> Unit,
    onDuckingDepthChange: (Float) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleHeadlineBox: (Boolean) -> Unit,
    onToggleBreakingTicker: (Boolean) -> Unit,
    onOpenNewsSettings: () -> Unit,
    onTogglePlay: () -> Unit,
    onRestartPlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onStartRender: () -> Unit,
    onCancelRender: () -> Unit,
    onDismissRenderDialog: () -> Unit,
    onPlayExported: (ExportedVideoItem) -> Unit,
    onShareExported: (ExportedVideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var showScriptEditor by remember { mutableStateOf(false) }
    var showFullscreen by remember { mutableStateOf(false) }
    var showSoundControls by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Compact Live Preview Monitor
        item {
            LivePreviewMonitor(
                state = state,
                mediaProvider = mediaProvider,
                onTogglePlay = onTogglePlay,
                onRestart = onRestartPlay,
                onSeek = onSeek,
                onOpenFullscreen = { showFullscreen = true }
            )
        }

        // 2. Primary Ultra-Fast Save MP4 Button
        item {
            Button(
                onClick = onStartRender,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("render_mp4_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Filled.MovieCreation, contentDescription = null, modifier = Modifier.size(21.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "দ্রুত MP4 সেভ করুন · ${state.aspectRatio.label} (${state.renderQuality.shortLabelBn})",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 3. Step 1: Simple 3-Button File Deck (Voice + Script/SRT + Custom BGM)
        item {
            StudioSectionCard(
                title = "১. ফাইল ও স্ক্রিপ্ট দিন",
                subtitle = "${state.scenes.size} দৃশ্য · ${state.detectedInputFormat}"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Filled.AudioFile,
                        label = "ভয়েস অডিও",
                        active = state.voiceoverUri != null,
                        onClick = onPickAudio,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_audio_button")
                    )
                    QuickActionTile(
                        icon = Icons.Filled.UploadFile,
                        label = "SRT / JSON",
                        active = true,
                        onClick = onPickTranscriptFile,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_script_button")
                    )
                    QuickActionTile(
                        icon = Icons.Filled.LibraryMusic,
                        label = "নিজের BGM",
                        active = state.customBgmUri != null,
                        onClick = onPickCustomBgm,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_bgm_button")
                    )
                }

                // Active Voiceover & Custom BGM compact pills
                if (state.voiceoverName != null) {
                    Spacer(Modifier.height(8.dp))
                    ActiveFileChip(
                        icon = Icons.Filled.GraphicEq,
                        label = "ভয়েস: ${state.voiceoverName} (${state.voiceoverDurationSec?.let { StudioViewModel.formatSec(it) } ?: "লোড"})",
                        onRemove = onRemoveAudio
                    )
                }
                if (state.customBgmName != null) {
                    Spacer(Modifier.height(6.dp))
                    ActiveFileChip(
                        icon = Icons.Filled.MusicNote,
                        label = "BGM: ${state.customBgmName} (অটো-লুপ ও ডাকিং)",
                        onRemove = onRemoveCustomBgm
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showScriptEditor = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("paste_script_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("স্ক্রিপ্ট পেস্ট / অটো SRT")
                    }

                    OutlinedButton(
                        onClick = onExportSrt,
                        modifier = Modifier
                            .height(46.dp)
                            .testTag("export_srt_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("SRT সেভ")
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ডেমো:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilterChip(
                        selected = false,
                        onClick = { onLoadDemo(0) },
                        label = { Text("নিউজ", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("demo_news_chip")
                    )
                    FilterChip(
                        selected = false,
                        onClick = { onLoadDemo(1) },
                        label = { Text("ব্যাংক এক্সপ্লেনার", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("demo_business_chip")
                    )
                    FilterChip(
                        selected = false,
                        onClick = { onLoadDemo(2) },
                        label = { Text("ইসলামিক", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("demo_islamic_chip")
                    )
                }
            }
        }

        // 3.5 Optional User Footage / Photos & Overlay Video Card
        item {
            val mediaCount = state.userMediaItems.size
            val hasOverlay = state.overlayVideo.uriString != null
            StudioSectionCard(
                title = "নিজের ফুটেজ, ফটো ও ওভারলে ভিডিও",
                subtitle = when {
                    mediaCount > 0 && hasOverlay -> "${mediaCount}টি ফাইল · ওভারলে চালু"
                    mediaCount > 0 -> "${mediaCount}টি ফাইল অটো-এডিট"
                    hasOverlay -> "ওভারলে ভিডিও যুক্ত"
                    else -> "অপশনাল"
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Filled.PhotoLibrary,
                        label = if (mediaCount > 0) "ফুটেজ/ফটো ($mediaCount)" else "ফুটেজ / ফটো",
                        active = mediaCount > 0,
                        onClick = onPickUserMedia,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_user_media_button")
                    )
                    QuickActionTile(
                        icon = Icons.Filled.Layers,
                        label = if (hasOverlay) "ওভারলে যুক্ত" else "ওভারলে ভিডিও",
                        active = hasOverlay,
                        onClick = onPickOverlayVideo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_overlay_video_button")
                    )
                }

                if (mediaCount > 0) {
                    Spacer(Modifier.height(10.dp))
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
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("media_mode_${mode.name.lowercase()}")
                            )
                        }
                        TextButton(
                            onClick = onClearAllUserMedia,
                            modifier = Modifier.testTag("clear_all_user_media_button")
                        ) {
                            Text("সব সরান", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.userMediaItems, key = { it.id }) { item ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (item.type == UserMediaType.VIDEO) Icons.Filled.VideoFile else Icons.Filled.PhotoLibrary,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = item.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(105.dp)
                                    )
                                    IconButton(
                                        onClick = { onRemoveUserMedia(item.id) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = "মিডিয়া সরান",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (hasOverlay) {
                    Spacer(Modifier.height(10.dp))
                    ActiveFileChip(
                        icon = Icons.Filled.Layers,
                        label = "ওভারলে: ${state.overlayVideo.displayName ?: "ভিডিও"}",
                        onRemove = onRemoveOverlayVideo
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ওভারলে ইফেক্ট চালু রাখুন",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Switch(
                            checked = state.overlayVideo.enabled,
                            onCheckedChange = onToggleOverlayEnabled,
                            modifier = Modifier.testTag("overlay_enabled_switch")
                        )
                    }

                    if (state.overlayVideo.enabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OverlayBlendMode.entries.forEach { blend ->
                                FilterChip(
                                    selected = state.overlayVideo.blendMode == blend,
                                    onClick = { onSelectOverlayBlend(blend) },
                                    label = { Text(blend.labelBn, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("overlay_blend_${blend.name.lowercase()}")
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("স্বচ্ছতা", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(64.dp))
                            Slider(
                                value = state.overlayVideo.opacity,
                                onValueChange = onOverlayOpacityChange,
                                valueRange = 0.10f..1.0f,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("overlay_opacity_slider")
                            )
                            Text(
                                "${(state.overlayVideo.opacity * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(38.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Step 2: Category, Aspect Ratio & 1GB-RAM Fast Speed Preset
        item {
            StudioSectionCard(
                title = "২. ক্যাটাগরি, রেশিও ও স্পিড",
                subtitle = "${state.aspectRatio.width(state.renderQuality)}×${state.aspectRatio.height(state.renderQuality)} · ${state.renderQuality.fps} FPS"
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VideoCategory.entries) { cat ->
                        FilterChip(
                            selected = state.selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.labelBn) },
                            leadingIcon = if (cat == VideoCategory.AUTO) {
                                { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("category_${cat.id}")
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 4 Aspect Ratios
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
                                .height(54.dp)
                                .testTag("ratio_${ratio.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = ratio.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ratio.subLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 4 Resolution Presets: 360p · 480p · 720p · 1080p
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RenderQuality.entries.forEach { quality ->
                        val selected = state.renderQuality == quality
                        Surface(
                            onClick = { onSelectQuality(quality) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("quality_${quality.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (quality == RenderQuality.P360_ULTRA) {
                                    Icon(
                                        Icons.Filled.Speed,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                }
                                Text(
                                    text = quality.shortLabelBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Quick Persistent News Overlay Toggles (synced globally via DataStore)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = state.branding.showHeadlineBox,
                        onClick = { onToggleHeadlineBox(!state.branding.showHeadlineBox) },
                        label = {
                            Text(
                                text = if (state.branding.showHeadlineBox) "হেডলাইন বক্স: চালু" else "হেডলাইন বক্স: বন্ধ",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("studio_quick_headline_chip")
                    )
                    FilterChip(
                        selected = state.branding.showBreakingTicker,
                        onClick = { onToggleBreakingTicker(!state.branding.showBreakingTicker) },
                        label = {
                            Text(
                                text = if (state.branding.showBreakingTicker) "ব্রেকিং নিউজ: চালু" else "ব্রেকিং নিউজ: বন্ধ",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("studio_quick_breaking_chip")
                    )
                    FilterChip(
                        selected = false,
                        onClick = onOpenNewsSettings,
                        label = { Text("টেক্সট ও স্টাইল", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("studio_open_news_settings_chip")
                    )
                }
            }
        }

        // 5. Step 3: Clean Expandable Sound, BGM & Auto-Ducking Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSoundControls = !showSoundControls }
                            .testTag("toggle_sound_mixer_card"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "৩. মিউজিক, SFX ও অটো-ডাকিং",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = buildString {
                                    append(if (state.customBgmName != null) "নিজের BGM" else state.audioMix.bgmStyle.labelBn)
                                    append(if (state.audioMix.autoDucking) " · ডাকিং চালু" else " · ডাকিং বন্ধ")
                                    append(if (state.audioMix.sfxEnabled) " · SFX চালু" else "")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = if (showSoundControls) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "সাউন্ড সেটিংস দেখুন"
                        )
                    }

                    AnimatedVisibility(visible = showSoundControls) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            if (state.customBgmName == null) {
                                Text("বিল্ট-ইন অফলাইন BGM (অথবা উপরে নিজের BGM আপলোড করুন):", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(BgmStyle.entries) { style ->
                                        FilterChip(
                                            selected = state.audioMix.bgmStyle == style,
                                            onClick = { onSelectBgm(style) },
                                            label = { Text(style.labelBn, style = MaterialTheme.typography.labelSmall) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier.testTag("bgm_${style.id}")
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("BGM ভলিউম", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(88.dp))
                                Slider(
                                    value = state.audioMix.bgmVolume,
                                    onValueChange = onBgmVolumeChange,
                                    valueRange = 0f..0.85f,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "${(state.audioMix.bgmVolume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.width(36.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("অটো অডিও ডাকিং", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "ভয়েস চলার সময় মিউজিক অটো কমবে",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = state.audioMix.autoDucking,
                                    onCheckedChange = onToggleDucking,
                                    modifier = Modifier.testTag("auto_ducking_switch")
                                )
                            }

                            if (state.audioMix.autoDucking) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("ডাকিং মাত্রা", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(88.dp))
                                    Slider(
                                        value = state.audioMix.duckingDepth,
                                        onValueChange = onDuckingDepthChange,
                                        valueRange = 0.25f..0.90f,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "-${(state.audioMix.duckingDepth * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.width(36.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("মোশন সাউন্ড ইফেক্ট (SFX)", style = MaterialTheme.typography.titleSmall)
                                Switch(
                                    checked = state.audioMix.sfxEnabled,
                                    onCheckedChange = onToggleSfx,
                                    modifier = Modifier.testTag("sfx_enabled_switch")
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showScriptEditor) {
        ScriptEditorDialog(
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

    RenderStatusDialog(
        renderState = state.renderState,
        onCancel = onCancelRender,
        onDismiss = onDismissRenderDialog,
        onPlay = onPlayExported,
        onShare = onShareExported
    )
}

@Composable
private fun QuickActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (active) 1.5.dp else 1.dp,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActiveFileChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onRemove: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRemove, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "সরান", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun StudioSectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ScriptEditorDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onApplyAutoDetect: (String) -> Unit,
    onGenerateAutoSrt: (String) -> Unit
) {
    var text by remember(initialText) { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Subtitles, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("স্ক্রিপ্ট / SRT / JSON")
            }
        },
        text = {
            Column {
                Text(
                    text = "সাধারণ বাংলা লেখা পেস্ট করলে 'অটো SRT' ট্যাপ করলেই টাইমিং ও ভিডিও দৃশ্য তৈরি হয়ে যাবে।",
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
                modifier = Modifier.testTag("apply_script_button")
            ) {
                Text("ভিডিও তৈরি")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = { onGenerateAutoSrt(text) },
                    modifier = Modifier.testTag("auto_srt_button")
                ) {
                    Text("অটো SRT")
                }
                TextButton(onClick = onDismiss) {
                    Text("বাতিল")
                }
            }
        }
    )
}

@Composable
private fun RenderStatusDialog(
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
                title = { Text("প্রস্তুত হচ্ছে...") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(renderState.message, style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = onCancel) { Text("বাতিল") } }
            )
        }
        is RenderProgressState.Rendering -> {
            val pct = (renderState.progress * 100f).toInt().coerceIn(0, 100)
            AlertDialog(
                onDismissRequest = {},
                title = { Text("দ্রুত সেভ হচ্ছে · $pct%") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(renderState.stageLabel, style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(
                            progress = { renderState.progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "সরাসরি গ্যালারিতে স্ট্রিম রেন্ডার হচ্ছে (লো-র‍্যাম মোড)।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = onCancel) { Text("বাতিল") } }
            )
        }
        is RenderProgressState.Completed -> {
            val mb = String.format(java.util.Locale.US, "%.1f MB", renderState.item.fileSizeBytes / (1024f * 1024f))
            AlertDialog(
                onDismissRequest = onDismiss,
                icon = {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = { Text("ভিডিও গ্যালারিতে সেভ হয়েছে!") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Movies/AutoCutStudio ফোল্ডারে সরাসরি সেভ হয়েছে।")
                        Text(
                            text = "${renderState.item.aspectRatioId} · ${StudioViewModel.formatSec(renderState.item.durationSec)} · $mb",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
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
                        Button(onClick = { onPlay(renderState.item) }) {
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
                title = { Text("রেন্ডার ব্যর্থ হয়েছে") },
                text = { Text(renderState.reason, style = MaterialTheme.typography.bodyMedium) },
                confirmButton = { Button(onClick = onDismiss) { Text("ঠিক আছে") } }
            )
        }
    }
}
