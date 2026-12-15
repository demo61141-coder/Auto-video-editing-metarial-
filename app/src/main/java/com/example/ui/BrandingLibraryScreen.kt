package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BrandingConfig
import com.example.model.ExportedVideoItem
import com.example.model.LogoPosition
import com.example.model.NewsOverlayStyle
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BrandingLibraryScreen(
    state: StudioUiState,
    onPickLogo: () -> Unit,
    onRemoveLogo: () -> Unit,
    onUpdateBranding: ((BrandingConfig) -> BrandingConfig) -> Unit,
    onPlayExported: (ExportedVideoItem) -> Unit,
    onShareExported: (ExportedVideoItem) -> Unit,
    onDeleteExported: (ExportedVideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val branding = state.branding

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Default Persistent Branding Logo Settings
        item {
            StudioSectionCard(
                title = "ডিফল্ট চ্যানেল ব্র্যান্ডিং ও লোগো",
                subtitle = "একবার সেট করলে সব ভিডিওতে অটো যুক্ত হবে"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = state.logoBitmap
                        if (bmp != null && !bmp.isRecycled) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = stringResource(R.string.cd_logo_preview),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Filled.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPickLogo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("upload_logo_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.logoBitmap != null) "লোগো পরিবর্তন করুন" else "কাস্টম লোগো আপলোড")
                        }

                        if (state.logoBitmap != null) {
                            OutlinedButton(
                                onClick = onRemoveLogo,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .testTag("remove_logo_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("লোগো সরান")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = branding.channelName,
                    onValueChange = { name -> onUpdateBranding { it.copy(channelName = name.take(28)) } },
                    label = { Text("চ্যানেলের নাম / ওয়াটারমার্ক (ঐচ্ছিক)") },
                    placeholder = { Text("যেমন: আমার নিউজ টিভি") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_name_input")
                )

                Spacer(Modifier.height(12.dp))

                Text("লোগোর অবস্থান", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LogoPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = branding.position == pos,
                            onClick = { onUpdateBranding { it.copy(position = pos) } },
                            label = {
                                Text(
                                    pos.labelBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("logo_pos_${pos.id}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("অস্বচ্ছতা", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(74.dp))
                    Slider(
                        value = branding.opacity,
                        onValueChange = { v -> onUpdateBranding { it.copy(opacity = v) } },
                        valueRange = 0.25f..1.0f,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${(branding.opacity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(42.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("সাইজ", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(74.dp))
                    Slider(
                        value = branding.scale,
                        onValueChange = { v -> onUpdateBranding { it.copy(scale = v) } },
                        valueRange = 0.65f..1.5f,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${(branding.scale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(42.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ডিফল্ট ব্র্যান্ডিং চালু রাখুন", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = branding.enabled,
                        onCheckedChange = { on -> onUpdateBranding { it.copy(enabled = on) } }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("অ্যানিমেটেড বাংলা সাবটাইটেল (Captions)", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = branding.showCaptions,
                        onCheckedChange = { on -> onUpdateBranding { it.copy(showCaptions = on) } }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("উপরে ভিডিও প্রোগ্রেস বার", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = branding.showProgressBar,
                        onCheckedChange = { on -> onUpdateBranding { it.copy(showProgressBar = on) } }
                    )
                }
            }
        }

        // 1B. Persistent Global News Headline Box & Breaking News Ticker (applies to ALL projects!)
        item {
            StudioSectionCard(
                title = "নিউজ হেডলাইন ও ব্রেকিং নিউজ বক্স",
                subtitle = "সব প্রজেক্টে স্থায়ী (ON/OFF)"
            ) {
                Text(
                    text = "এখান থেকে বন্ধ রাখলে সব প্রজেক্টে বন্ধ থাকবে, চালু করলে সব প্রজেক্টে স্বয়ংক্রিয়ভাবে চালু থাকবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(10.dp))

                // Headline Box Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("নিউজ হেডলাইন বক্স (উপরে)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "টিভি নিউজ হেডার অথবা নিউজপেপার স্টাইল",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = branding.showHeadlineBox,
                        onCheckedChange = { on -> onUpdateBranding { it.copy(showHeadlineBox = on) } },
                        modifier = Modifier.testTag("headline_box_switch")
                    )
                }

                if (branding.showHeadlineBox) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NewsOverlayStyle.entries.forEach { style ->
                            FilterChip(
                                selected = branding.headlineBoxStyle == style,
                                onClick = { onUpdateBranding { it.copy(headlineBoxStyle = style) } },
                                label = { Text(style.labelBn, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("headline_style_${style.id}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = branding.customHeadlineText,
                        onValueChange = { txt -> onUpdateBranding { it.copy(customHeadlineText = txt.take(90)) } },
                        label = { Text("হেডলাইন টেক্সট (ফাঁকা রাখলে স্ক্রিপ্ট থেকে অটো নেবে)") },
                        placeholder = { Text("যেমন: আজকের প্রধান সংবাদ বিশ্লেষণ") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_headline_input")
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Breaking News Scrolling Ticker Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ব্রেকিং নিউজ স্ক্রল বক্স (নিচে)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "নিউজ চ্যানেলের মতো নিচে টেক্সট স্ক্রল হবে",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = branding.showBreakingTicker,
                        onCheckedChange = { on -> onUpdateBranding { it.copy(showBreakingTicker = on) } },
                        modifier = Modifier.testTag("breaking_ticker_switch")
                    )
                }

                if (branding.showBreakingTicker) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = branding.breakingLabel,
                        onValueChange = { lbl -> onUpdateBranding { it.copy(breakingLabel = lbl.take(20)) } },
                        label = { Text("ব্রেকিং ব্যাজ লেখা") },
                        placeholder = { Text("ব্রেকিং নিউজ") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("breaking_label_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = branding.breakingTickerText,
                        onValueChange = { txt -> onUpdateBranding { it.copy(breakingTickerText = txt.take(240)) } },
                        label = { Text("স্ক্রলিং টেক্সট (ফাঁকা রাখলে স্ক্রিপ্ট থেকে অটো চলবে)") },
                        placeholder = { Text("এখানে ব্রেকিং নিউজের স্ক্রলিং খবর লিখুন...") },
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("breaking_ticker_input")
                    )
                }
            }
        }

        // 2. Exported Videos Library
        item {
            Text(
                text = "সেভ করা ভিডিও (${state.exportedVideos.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (state.exportedVideos.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.Movie,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "এখনও কোনো MP4 রেন্ডার করা হয়নি",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "স্টুডিও ট্যাব থেকে রেন্ডার করলে এখানে ও গ্যালারিতে সেভ হবে",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(state.exportedVideos, key = { it.id }) { item ->
                ExportedVideoCard(
                    item = item,
                    onPlay = { onPlayExported(item) },
                    onShare = { onShareExported(item) },
                    onDelete = { onDeleteExported(item) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ExportedVideoCard(
    item: ExportedVideoItem,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(item.createdAtMs))
    val mb = String.format(Locale.US, "%.1f MB", item.fileSizeBytes / (1024f * 1024f))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = item.aspectRatioId,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${StudioViewModel.formatSec(item.durationSec)} · $mb · $dateStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onPlay, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Filled.PlayCircle, contentDescription = "প্লে করুন", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onShare, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.cd_share_video))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.cd_delete_video),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
