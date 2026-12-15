package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ExportedVideoItem
import com.example.model.StudioTemplate
import com.example.model.StudioTemplateCatalog
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.EmeraldBoardBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@Composable
fun HomeHubScreen(
    state: StudioUiState,
    onNewVideo: () -> Unit,
    onDocReel: () -> Unit,
    onSampleReel: () -> Unit,
    onOpenExplainerStudio: () -> Unit,
    onSelectTemplate: (StudioTemplate) -> Unit,
    onResumeCurrentDraft: () -> Unit,
    onOpenLogoSettings: () -> Unit,
    onOpenGuide: () -> Unit,
    onPlayExported: (ExportedVideoItem) -> Unit,
    onShareExported: (ExportedVideoItem) -> Unit,
    onDeleteExported: (ExportedVideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAllTemplates by remember { mutableStateOf(false) }
    val templates = StudioTemplateCatalog.templates

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Dark Broadcast Hero Section with Studio Waveform Art
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianBg)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_studio_banner_1797313967129),
                    contentDescription = "AutoCut Broadcast Studio",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xB8070B12),
                                    Color(0xAA070B12),
                                    Color(0xF5070B12)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    // Top status row: Auto Logo Pill + Guide Help
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AutoCut Studio",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            ),
                            color = Color(0xFFE2E8F0)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = onOpenLogoSettings,
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xCC0D1320),
                                border = BorderStroke(1.dp, OutlineSubtle),
                                modifier = Modifier.testTag("home_auto_logo_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (state.logoBitmap != null) {
                                        Image(
                                            bitmap = state.logoBitmap.asImageBitmap(),
                                            contentDescription = "চ্যানেল লোগো",
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = BroadcastCrimson,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (state.branding.enabled) "অটো লোগো ON" else "লোগো OFF",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenGuide,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("open_guide_button")
                            ) {
                                Icon(
                                    Icons.Filled.HelpOutline,
                                    contentDescription = "ব্যবহারের নিয়ম",
                                    tint = BroadcastCyan,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = "অডিও, ফটো ও স্ক্রিপ্ট থেকে\nঅটো নিউজ ও রিল ভিডিও",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 34.sp
                        ),
                        color = Color.White
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "অটো অ্যানিমেশন, ফুটেজ ছাড়াই ডকুমেন্টারি রিল, ৩ কোটি+ অফলাইন রিসোর্স ও দ্রুত MP4 এক্সপোর্ট",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFB6C4DA)
                    )

                    Spacer(Modifier.height(20.dp))

                    // Primary Crimson CTA: + নতুন ভিডিও
                    Button(
                        onClick = onNewVideo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("home_new_video_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BroadcastCrimson,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "নতুন ভিডিও তৈরি করুন",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Secondary Dual Outlined CTAs: Doc Reel (Amber) & Sample Reel (Cyan)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDocReel,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_doc_reel_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, BroadcastAmber.copy(alpha = 0.8f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0x661C1506),
                                contentColor = BroadcastAmber
                            )
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "ডক রিল",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onSampleReel,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_sample_reel_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, BroadcastCyan.copy(alpha = 0.8f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0x66061D24),
                                contentColor = BroadcastCyan
                            )
                        ) {
                            Icon(Icons.Filled.SmartDisplay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "স্যাম্পল রিল",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 2. Featured Emerald-Gold ELI5 2D Explainer Studio Card
        item {
            Surface(
                onClick = onOpenExplainerStudio,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("home_explainer_studio_card"),
                shape = RoundedCornerShape(18.dp),
                color = EmeraldBoardBg,
                border = BorderStroke(1.5.dp, BroadcastAmber.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = BroadcastAmber,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "ELI5 ২ডি",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF1A1102),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "২ডি এক্সপ্লেইনার স্টুডিও",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "ডার্ক এমারেল্ড বোর্ড, ফ্ল্যাট ভেক্টর অ্যানিমেশন ও বাংলা ক্যাপশন তৈরি করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA7F3D0)
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF174534)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = "২ডি এক্সপ্লেইনার খুলুন",
                            tint = BroadcastAmber,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        // 3. News & Video Templates Carousel Header + Horizontal Cards
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ভিডিও টেমপ্লেট (${templates.size})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "প্রি-স্টাইলড হেডলাইন, টিকার ও অটো-ট্রানজিশন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = { showAllTemplates = true },
                        modifier = Modifier.testTag("home_see_all_templates")
                    ) {
                        Text(
                            text = "সব দেখুন ${templates.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BroadcastCyan
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(templates, key = { it.id }) { tpl ->
                        TemplatePreviewCard(
                            template = tpl,
                            onClick = { onSelectTemplate(tpl) }
                        )
                    }
                }
            }
        }

        // 4. Saved Projects & Exported Videos Section
        item {
            val totalSaved = 1 + state.exportedVideos.size
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "সেভড প্রজেক্ট ও ভিডিও ($totalSaved)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp
                    ),
                    color = Color.White
                )

                // Current Active Draft Project Row
                Surface(
                    onClick = onResumeCurrentDraft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_resume_draft_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = SlateSurface,
                    border = BorderStroke(1.dp, OutlineSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF421123))
                                .border(1.dp, BroadcastCrimson.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "প্রজেক্ট খুলুন",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.projectTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${state.scenes.size} দৃশ্য",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BroadcastCyan
                                )
                                Text(
                                    text = StudioViewModel.formatSec(state.totalDurationSec),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BroadcastAmber
                                )
                                Text(
                                    text = state.aspectRatio.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            color = Color(0xFF16243D),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "ড্রাফট",
                                style = MaterialTheme.typography.labelSmall,
                                color = BroadcastCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Exported MP4 Library Items
                state.exportedVideos.forEach { item ->
                    Surface(
                        onClick = { onPlayExported(item) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SlateSurface,
                        border = BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF142D24))
                                    .border(1.dp, EmeraldSuccess.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = "প্লে করুন",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "MP4",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldSuccess
                                    )
                                    Text(
                                        text = StudioViewModel.formatSec(item.durationSec),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BroadcastAmber
                                    )
                                    Text(
                                        text = item.aspectRatioId,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BroadcastCyan
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onShareExported(item) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Share,
                                    contentDescription = "শেয়ার",
                                    tint = BroadcastCyan,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteExported(item) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "মুছুন",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAllTemplates) {
        AlertDialog(
            onDismissRequest = { showAllTemplates = false },
            containerColor = SlateSurface,
            title = { Text("সব ভিডিও টেমপ্লেট (${templates.size})", color = Color.White) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(templates, key = { it.id }) { tpl ->
                        Surface(
                            onClick = {
                                showAllTemplates = false
                                onSelectTemplate(tpl)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = SlateSurfaceElevated,
                            border = BorderStroke(1.dp, OutlineSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = tpl.badgeColor,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = tpl.badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tpl.titleBn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${tpl.aspectRatio.label} · ${tpl.descriptionBn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllTemplates = false }) {
                    Text("বন্ধ", color = BroadcastCyan)
                }
            }
        )
    }
}

@Composable
private fun TemplatePreviewCard(
    template: StudioTemplate,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(218.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("template_card_${template.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Broadcast Mini Preview Header matching Screenshot 2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(template.cardTopTint, Color(0xFF171C2B))
                        )
                    )
                    .padding(10.dp)
            ) {
                // Top Row: Colored Badge + Aspect Ratio Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = template.badgeColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = template.badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        color = Color(0xB3070B12),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = template.aspectRatio.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE2E8F0),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                // Bottom Mini Broadcast Lower-Third Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    Surface(
                        color = Color(0xD90A0F1A),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, template.badgeColor.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = template.previewTickerText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(BroadcastAmber)
                    )
                }
            }

            // Card Info Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Text(
                    text = template.titleBn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = template.descriptionBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
