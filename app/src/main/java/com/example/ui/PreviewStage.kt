package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.engine.MotionCanvasRenderer
import com.example.engine.UserMediaFrameProvider
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
fun LivePreviewMonitor(
    state: StudioUiState,
    mediaProvider: UserMediaFrameProvider?,
    onTogglePlay: () -> Unit,
    onRestart: () -> Unit,
    onSeek: (Float) -> Unit,
    onOpenFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember(context) { MotionCanvasRenderer(context) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Top monitor status strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.isPlaying) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.primary
                            )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${state.resolvedCategory.labelBn} · ${state.aspectRatio.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${StudioViewModel.formatSec(state.currentTimeSec)} / ${StudioViewModel.formatSec(state.totalDurationSec)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(10.dp))

            // Aspect-ratio locked live canvas stage
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(272.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF04070D))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                val stageRatio = state.aspectRatio.aspectFloat.coerceAtLeast(0.2f)
                if (maxWidth > 2.dp && maxHeight > 2.dp) {
                    val boxRatio = maxWidth / maxHeight
                    val canvasModifier = if (stageRatio < boxRatio) {
                        Modifier
                            .height(maxHeight)
                            .aspectRatio(stageRatio)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(stageRatio)
                    }

                    Canvas(
                        modifier = canvasModifier
                            .clip(RoundedCornerShape(8.dp))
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
                    Surface(
                        color = Color(0xCC070B14),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "অডিও প্রস্তুত হচ্ছে...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Playback controls & timeline scrubber
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_play_pause_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause)
                    )
                }

                IconButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = stringResource(R.string.cd_restart),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Slider(
                    value = state.currentTimeSec.coerceIn(0f, state.totalDurationSec.coerceAtLeast(1f)),
                    onValueChange = onSeek,
                    valueRange = 0f..state.totalDurationSec.coerceAtLeast(1f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("preview_timeline_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )

                IconButton(
                    onClick = onOpenFullscreen,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_fullscreen_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Fullscreen,
                        contentDescription = stringResource(R.string.cd_fullscreen),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun FullscreenPreviewDialog(
    state: StudioUiState,
    mediaProvider: UserMediaFrameProvider?,
    onTogglePlay: () -> Unit,
    onRestart: () -> Unit,
    onSeek: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val renderer = remember(context) { MotionCanvasRenderer(context) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onDismiss() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 84.dp),
                contentAlignment = Alignment.Center
            ) {
                val stageRatio = state.aspectRatio.aspectFloat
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
                Canvas(modifier = canvasMod) {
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

            // Close button top-right
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xAA101727))
                    .testTag("fullscreen_close_button")
            ) {
                Icon(Icons.Filled.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
            }

            // Bottom transport bar
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xDD101727)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledIconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause)
                        )
                    }
                    IconButton(onClick = onRestart, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Replay, contentDescription = stringResource(R.string.cd_restart), tint = Color.White)
                    }
                    Slider(
                        value = state.currentTimeSec.coerceIn(0f, state.totalDurationSec.coerceAtLeast(1f)),
                        onValueChange = onSeek,
                        valueRange = 0f..state.totalDurationSec.coerceAtLeast(1f),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = StudioViewModel.formatSec(state.currentTimeSec),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}
