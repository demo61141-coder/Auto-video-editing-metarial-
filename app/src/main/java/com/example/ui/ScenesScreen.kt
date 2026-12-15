package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.SemanticVisualLexicon
import com.example.model.PropGroup
import com.example.model.SceneVisualType
import com.example.model.UserMediaItem
import com.example.model.VideoScene
import com.example.model.VisualPropId
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScenesScreen(
    state: StudioUiState,
    onJumpToScene: (Float) -> Unit,
    onChangeSceneVisualType: (Int, SceneVisualType) -> Unit,
    onChangeSceneProp: (Int, VisualPropId) -> Unit,
    onAssignSceneMedia: (Int, String?) -> Unit,
    onUpdateSceneText: (Int, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingScene by remember { mutableStateOf<VideoScene?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "অটো স্টোরিবোর্ড ও দৃশ্যপট",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "মোট ${state.scenes.size}টি দৃশ্য · যেকোনো দৃশ্যে ট্যাপ করে অ্যানিমেশন, প্রপ বা শিরোনাম বদলান",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    val comboLakhs = SemanticVisualLexicon.TOTAL_COMBINATORIAL_VISUALS / 100_000L
                    Text(
                        text = "অফলাইন ভিজ্যুয়াল ইঞ্জিন: ${comboLakhs} লক্ষ+ কম্বিনেশন · ${VisualPropId.entries.size} প্রপ · ৪০ পতাকা · ৬৪ জেলা",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        itemsIndexed(state.scenes, key = { _, sc -> sc.id }) { idx, scene ->
            val isActive = state.currentTimeSec in scene.startSec..scene.endSec
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingScene = scene }
                    .testTag("scene_card_$idx"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (isActive) 1.5.dp else 1.dp,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "দৃশ্য ${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${StudioViewModel.formatSec(scene.startSec)} – ${StudioViewModel.formatSec(scene.endSec)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row {
                            IconButton(
                                onClick = { onJumpToScene(scene.startSec) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = "এই দৃশ্য দেখুন",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { editingScene = scene },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "দৃশ্য এডিট করুন",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = scene.headline,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = scene.fullText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SceneMetaPill(label = scene.visualType.labelBn, highlight = true)
                        if (scene.assignedMediaId != null) {
                            val mName = state.userMediaItems.firstOrNull { it.id == scene.assignedMediaId }?.displayName ?: "ফুটেজ/ফটো"
                            SceneMetaPill(label = "মিডিয়া: ${mName.take(14)}", highlight = true)
                        }
                        if (scene.recipe.primaryProp != VisualPropId.NONE) {
                            SceneMetaPill(label = "প্রপ: ${scene.recipe.primaryProp.labelBn}", highlight = false)
                        }
                        scene.secondaryVisualType?.let { sec ->
                            SceneMetaPill(label = "২-বিট কাট: ${sec.labelBn}", highlight = false)
                        }
                        scene.detectedNumber?.let {
                            SceneMetaPill(label = "সংখ্যা: $it", highlight = false)
                        }
                        scene.stampText?.let {
                            SceneMetaPill(label = "সিল: $it", highlight = false)
                        }
                        if (scene.locationLabels.isNotEmpty()) {
                            SceneMetaPill(label = "স্থান: ${scene.locationLabels.first()}", highlight = false)
                        }
                        if (scene.soundEvents.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${scene.soundEvents.size} SFX",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    editingScene?.let { sc ->
        SceneEditDialog(
            scene = sc,
            userMediaItems = state.userMediaItems,
            onDismiss = { editingScene = null },
            onSave = { visualType, prop, mediaId, headline, fullText ->
                onChangeSceneVisualType(sc.id, visualType)
                onChangeSceneProp(sc.id, prop)
                onAssignSceneMedia(sc.id, mediaId)
                onUpdateSceneText(sc.id, headline, fullText)
                editingScene = null
            }
        )
    }
}

@Composable
private fun SceneMetaPill(label: String, highlight: Boolean) {
    Surface(
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlight) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SceneEditDialog(
    scene: VideoScene,
    userMediaItems: List<UserMediaItem>,
    onDismiss: () -> Unit,
    onSave: (SceneVisualType, VisualPropId, String?, String, String) -> Unit
) {
    var selectedType by remember(scene) { mutableStateOf(scene.visualType) }
    var selectedProp by remember(scene) { mutableStateOf(scene.recipe.primaryProp) }
    var selectedPropGroup by remember(scene) { mutableStateOf(scene.recipe.primaryProp.group) }
    var selectedMediaId by remember(scene) { mutableStateOf(scene.assignedMediaId) }
    var headline by remember(scene) { mutableStateOf(scene.headline) }
    var fullText by remember(scene) { mutableStateOf(scene.fullText) }

    val propsInGroup = remember(selectedPropGroup) {
        VisualPropId.entries.filter { it.group == selectedPropGroup || it == VisualPropId.NONE }.distinct()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("দৃশ্য ${scene.id + 1} কাস্টমাইজ করুন") },
        text = {
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = headline,
                        onValueChange = { headline = it },
                        label = { Text("মূল শিরোনাম (অন-স্ক্রিন)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = fullText,
                        onValueChange = { fullText = it },
                        label = { Text("সাবটাইটেল / ক্যাপশন টেক্সট") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (userMediaItems.isNotEmpty()) {
                    item {
                        Text("নিজের ফুটেজ / ফটো এই দৃশ্যে:", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = selectedMediaId == null,
                                onClick = { selectedMediaId = null },
                                label = { Text("মোশন গ্রাফিক্স", style = MaterialTheme.typography.labelSmall) }
                            )
                            userMediaItems.forEach { item ->
                                FilterChip(
                                    selected = selectedMediaId == item.id,
                                    onClick = { selectedMediaId = item.id },
                                    label = { Text(item.displayName.take(14), style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = "ভিজ্যুয়াল প্রপ / অবজেক্ট (${selectedProp.labelBn}):",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PropGroup.entries.forEach { grp ->
                            FilterChip(
                                selected = selectedPropGroup == grp,
                                onClick = { selectedPropGroup = grp },
                                label = { Text(grp.labelBn, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        propsInGroup.forEach { prop ->
                            FilterChip(
                                selected = selectedProp == prop,
                                onClick = { selectedProp = prop },
                                label = { Text(prop.labelBn, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }
                item {
                    Text("মোশন গ্রাফিক্স লেআউট স্টাইল:", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SceneVisualType.entries.forEach { vt ->
                            FilterChip(
                                selected = selectedType == vt,
                                onClick = { selectedType = vt },
                                label = { Text(vt.labelBn, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedType, selectedProp, selectedMediaId, headline, fullText) }) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}
