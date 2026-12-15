package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AspectRatio
import com.example.model.BgmStyle
import com.example.model.BrandingConfig
import com.example.model.ExportedVideoItem
import com.example.model.MediaAutoEditMode
import com.example.model.NewsOverlayStyle
import com.example.model.OverlayBlendMode
import com.example.model.RenderQuality
import com.example.model.SceneVisualType
import com.example.model.UserMediaType
import com.example.model.VideoCategory
import com.example.model.VisualPropId
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
internal fun EditorAudioToolPanel(
    state: StudioUiState,
    onPickAudio: () -> Unit,
    onRemoveAudio: () -> Unit,
    onPickCustomBgm: () -> Unit,
    onRemoveCustomBgm: () -> Unit,
    onSelectBgm: (BgmStyle) -> Unit,
    onBgmVolumeChange: (Float) -> Unit,
    onToggleDucking: (Boolean) -> Unit,
    onDuckingDepthChange: (Float) -> Unit,
    onToggleSfx: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPickAudio,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("upload_audio_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BroadcastCrimson)
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("ভয়েস অডিও", maxLines = 1)
            }
            OutlinedButton(
                onClick = onPickCustomBgm,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("upload_bgm_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BroadcastAmber)
            ) {
                Icon(Icons.Filled.LibraryMusic, contentDescription = null, tint = BroadcastAmber, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("নিজের BGM", color = BroadcastAmber, maxLines = 1)
            }
        }

        state.voiceoverName?.let { name ->
            CompactFilePill(
                icon = Icons.Filled.GraphicEq,
                label = "ভয়েস: $name (${state.voiceoverDurationSec?.let { StudioViewModel.formatSec(it) } ?: "লোড"})",
                accent = BroadcastCyan,
                onRemove = onRemoveAudio
            )
        }
        state.customBgmName?.let { name ->
            CompactFilePill(
                icon = Icons.Filled.MusicNote,
                label = "কাস্টম BGM: $name (অটো-ডাকিং চালু)",
                accent = BroadcastAmber,
                onRemove = onRemoveCustomBgm
            )
        }

        if (state.customBgmName == null) {
            Text("বিল্ট-ইন অফলাইন মিউজিক:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(BgmStyle.entries) { style ->
                    FilterChip(
                        selected = state.audioMix.bgmStyle == style,
                        onClick = { onSelectBgm(style) },
                        label = { Text(style.labelBn, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BroadcastCrimson.copy(alpha = 0.25f),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("bgm_${style.id}")
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("BGM ভলিউম", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(86.dp))
            Slider(
                value = state.audioMix.bgmVolume,
                onValueChange = onBgmVolumeChange,
                valueRange = 0f..0.85f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(thumbColor = BroadcastAmber, activeTrackColor = BroadcastAmber)
            )
            Text("${(state.audioMix.bgmVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = BroadcastAmber, modifier = Modifier.width(36.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("অটো অডিও ডাকিং", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text("ভয়েস চলার সময় BGM স্বয়ংক্রিয়ভাবে কমবে", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = state.audioMix.autoDucking,
                onCheckedChange = onToggleDucking,
                modifier = Modifier.testTag("auto_ducking_switch")
            )
        }

        if (state.audioMix.autoDucking) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ডাকিং মাত্রা", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(86.dp))
                Slider(
                    value = state.audioMix.duckingDepth,
                    onValueChange = onDuckingDepthChange,
                    valueRange = 0.25f..0.90f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = BroadcastCyan, activeTrackColor = BroadcastCyan)
                )
                Text("-${(state.audioMix.duckingDepth * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = BroadcastCyan, modifier = Modifier.width(38.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("মোশন সাউন্ড ইফেক্ট (SFX)", style = MaterialTheme.typography.titleSmall, color = Color.White)
            Switch(
                checked = state.audioMix.sfxEnabled,
                onCheckedChange = onToggleSfx,
                modifier = Modifier.testTag("sfx_enabled_switch")
            )
        }
    }
}

@Composable
internal fun EditorSrtScenesToolPanel(
    state: StudioUiState,
    onPickTranscriptFile: () -> Unit,
    onOpenScriptEditor: () -> Unit,
    onExportSrt: () -> Unit,
    onLoadDemo: (Int) -> Unit,
    onSeek: (Float) -> Unit,
    onChangeSceneVisualType: (Int, SceneVisualType) -> Unit,
    onChangeSceneProp: (Int, VisualPropId) -> Unit,
    onUpdateSceneText: (Int, String, String) -> Unit,
    onAssignSceneMedia: (Int, String?) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPickTranscriptFile,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("upload_script_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BroadcastCrimson)
            ) {
                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("SRT / JSON", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
            OutlinedButton(
                onClick = onOpenScriptEditor,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("paste_script_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BroadcastCyan)
            ) {
                Icon(Icons.Filled.EditNote, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("স্ক্রিপ্ট পেস্ট", color = BroadcastCyan, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
            OutlinedButton(
                onClick = onExportSrt,
                modifier = Modifier
                    .height(42.dp)
                    .testTag("export_srt_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = "SRT সেভ", modifier = Modifier.size(16.dp))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ডেমো:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FilterChip(selected = false, onClick = { onLoadDemo(0) }, label = { Text("নিউজ", style = MaterialTheme.typography.labelSmall) })
            FilterChip(selected = false, onClick = { onLoadDemo(1) }, label = { Text("ব্যাংক এক্সপ্লেনার", style = MaterialTheme.typography.labelSmall) })
            FilterChip(selected = false, onClick = { onLoadDemo(2) }, label = { Text("ইসলামিক", style = MaterialTheme.typography.labelSmall) })
        }

        ScenesScreen(
            state = state,
            onJumpToScene = onSeek,
            onChangeSceneVisualType = onChangeSceneVisualType,
            onChangeSceneProp = onChangeSceneProp,
            onUpdateSceneText = onUpdateSceneText,
            onAssignSceneMedia = onAssignSceneMedia,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
internal fun EditorOverlayToolPanel(
    state: StudioUiState,
    onPickOverlayVideo: () -> Unit,
    onRemoveOverlayVideo: () -> Unit,
    onToggleOverlayEnabled: (Boolean) -> Unit,
    onSelectOverlayBlend: (OverlayBlendMode) -> Unit,
    onOverlayOpacityChange: (Float) -> Unit,
    onPickUserMedia: () -> Unit,
    onRemoveUserMedia: (String) -> Unit,
    onClearAllUserMedia: () -> Unit,
    onSelectMediaMode: (MediaAutoEditMode) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPickOverlayVideo,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("upload_overlay_video_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BroadcastCrimson)
            ) {
                Icon(Icons.Filled.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("ওভারলে ভিডিও", maxLines = 1)
            }
            OutlinedButton(
                onClick = onPickUserMedia,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("upload_user_media_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BroadcastCyan)
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("ফুটেজ/ফটো (${state.userMediaItems.size})", color = BroadcastCyan, maxLines = 1)
            }
        }

        if (state.overlayVideo.uriString != null) {
            CompactFilePill(
                icon = Icons.Filled.Layers,
                label = "ওভারলে: ${state.overlayVideo.displayName ?: "ভিডিও"}",
                accent = BroadcastAmber,
                onRemove = onRemoveOverlayVideo
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("ওভারলে ইফেক্ট চালু রাখুন", style = MaterialTheme.typography.titleSmall, color = Color.White)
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
                            .testTag("overlay_opacity_slider"),
                        colors = SliderDefaults.colors(thumbColor = BroadcastAmber, activeTrackColor = BroadcastAmber)
                    )
                    Text("${(state.overlayVideo.opacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = BroadcastAmber, modifier = Modifier.width(38.dp))
                }
            }
        } else {
            Text(
                text = "কালো ব্যাকগ্রাউন্ডের ধোঁয়া, ফায়ার স্পার্ক বা লাইট-লিক ওভারলে ভিডিও আপলোড করলে 'স্ক্রিন' মোডে কালো অংশ গায়েব হয়ে সুন্দর ইফেক্ট বসবে।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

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
                TextButton(onClick = onClearAllUserMedia) { Text("সব সরান", color = BroadcastCrimson) }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(state.userMediaItems, key = { it.id }) { item ->
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (item.type == UserMediaType.VIDEO) Icons.Filled.VideoFile else Icons.Filled.PhotoLibrary,
                                contentDescription = null,
                                tint = BroadcastCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(item.displayName, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(96.dp))
                            IconButton(onClick = { onRemoveUserMedia(item.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "সরান", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun EditorTextOverlayToolPanel(
    state: StudioUiState,
    onUpdateBranding: ((BrandingConfig) -> BrandingConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("নিউজ হেডলাইন বক্স", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text("টিভি বা নিউজপেপার স্টাইল শিরোনাম বক্স", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = state.branding.showHeadlineBox,
                onCheckedChange = { on -> onUpdateBranding { it.copy(showHeadlineBox = on) } },
                modifier = Modifier.testTag("editor_headline_switch")
            )
        }

        if (state.branding.showHeadlineBox) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NewsOverlayStyle.entries.forEach { st ->
                    FilterChip(
                        selected = state.branding.headlineBoxStyle == st,
                        onClick = { onUpdateBranding { it.copy(headlineBoxStyle = st) } },
                        label = { Text(st.labelBn, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            OutlinedTextField(
                value = state.branding.customHeadlineText,
                onValueChange = { txt -> onUpdateBranding { it.copy(customHeadlineText = txt) } },
                label = { Text("কাস্টম হেডলাইন টেক্সট (খালি রাখলে অটো)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("ব্রেকিং নিউজ স্ক্রল টিকার", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text("নিচে চলমান ব্রেকিং নিউজ ব্যানার", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = state.branding.showBreakingTicker,
                onCheckedChange = { on -> onUpdateBranding { it.copy(showBreakingTicker = on) } },
                modifier = Modifier.testTag("editor_breaking_switch")
            )
        }

        if (state.branding.showBreakingTicker) {
            OutlinedTextField(
                value = state.branding.breakingLabel,
                onValueChange = { txt -> onUpdateBranding { it.copy(breakingLabel = txt) } },
                label = { Text("ব্যাজ টেক্সট (যেমন: ব্রেকিং নিউজ)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.branding.breakingTickerText,
                onValueChange = { txt -> onUpdateBranding { it.copy(breakingTickerText = txt) } },
                label = { Text("স্ক্রলিং নিউজ লেখা (খালি রাখলে অটো)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("বাংলা কাইনেটিক ক্যাপশন", style = MaterialTheme.typography.titleSmall, color = Color.White)
            Switch(
                checked = state.branding.showCaptions,
                onCheckedChange = { on -> onUpdateBranding { it.copy(showCaptions = on) } }
            )
        }
    }
}

@Composable
internal fun EditorStyleToolPanel(
    state: StudioUiState,
    onSelectCategory: (VideoCategory) -> Unit,
    onSelectAspectRatio: (AspectRatio) -> Unit,
    onSelectQuality: (RenderQuality) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ক্যাটাগরি ও থিম", style = MaterialTheme.typography.labelLarge, color = Color.White)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(VideoCategory.entries) { cat ->
                FilterChip(
                    selected = state.selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat.labelBn, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = if (cat == VideoCategory.AUTO) {
                        { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BroadcastCrimson.copy(alpha = 0.28f),
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("category_${cat.id}")
                )
            }
        }

        Text("ভিডিও রেশিও", style = MaterialTheme.typography.labelLarge, color = Color.White)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AspectRatio.entries.forEach { ratio ->
                val selected = state.aspectRatio == ratio
                Surface(
                    onClick = { onSelectAspectRatio(ratio) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("ratio_${ratio.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) BroadcastCrimson.copy(alpha = 0.24f) else SlateSurface,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) BroadcastCrimson else OutlineSubtle)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(ratio.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                        Text(ratio.subLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }

        Text("এক্সপোর্ট রেজোলিউশন (360p – 1080p)", style = MaterialTheme.typography.labelLarge, color = Color.White)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RenderQuality.entries.forEach { q ->
                val selected = state.renderQuality == q
                Surface(
                    onClick = { onSelectQuality(q) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("quality_${q.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) BroadcastAmber.copy(alpha = 0.22f) else SlateSurface,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) BroadcastAmber else OutlineSubtle)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (q == RenderQuality.P360_ULTRA) {
                            Icon(Icons.Filled.Speed, contentDescription = null, tint = BroadcastAmber, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                        }
                        Text(q.shortLabelBn, style = MaterialTheme.typography.titleSmall, color = if (selected) BroadcastAmber else Color.White)
                    }
                }
            }
        }
    }
}

@Composable
internal fun CompactFilePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    onRemove: () -> Unit
) {
    Surface(
        color = SlateSurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "সরান", modifier = Modifier.size(16.dp))
            }
        }
    }
}
