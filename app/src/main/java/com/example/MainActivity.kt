package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ExportedVideoItem
import com.example.model.StudioTemplateCatalog
import com.example.ui.EditorToolTab
import com.example.ui.EditorWorkspaceScreen
import com.example.ui.HomeHubScreen
import com.example.ui.theme.AutoCutStudioTheme
import com.example.ui.theme.ObsidianBg
import com.example.viewmodel.StudioViewModel
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoCutStudioTheme {
                AutoCutStudioApp()
            }
        }
    }
}

@Composable
fun AutoCutStudioApp(
    viewModel: StudioViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Two primary screens mirroring Screenshot 2 (Home Hub) & Screenshot 3 (Pro Video Editor)
    var isEditorOpen by rememberSaveable { mutableStateOf(false) }
    var activeEditorToolIndex by rememberSaveable { mutableIntStateOf(0) }
    val activeEditorTool = EditorToolTab.entries.getOrElse(activeEditorToolIndex) { EditorToolTab.CLIPS }
    fun selectEditorTool(tab: EditorToolTab) {
        activeEditorToolIndex = tab.ordinal
    }
    var showGuideDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Zero-permission SAF & Photo Picker launchers (with safe SAF fallbacks for all devices/emulators)
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importVoiceoverAudio(it) }
    }
    val customBgmPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importCustomBgm(it) }
    }
    val scriptPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importTranscriptFile(it) }
    }
    val srtSaver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/x-subrip")) { uri ->
        uri?.let { viewModel.saveGeneratedSrtToUri(it) }
    }
    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.uploadDefaultLogo(it) }
    }
    val logoFallbackPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.uploadDefaultLogo(it) }
    }
    val userMediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(15)) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importUserMedia(uris)
        }
    }
    val userMediaFallbackPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importUserMedia(uris)
        }
    }
    val overlayVideoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.importOverlayVideo(it) }
    }
    val overlayVideoFallbackPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importOverlayVideo(it) }
    }

    fun resolveVideoUri(item: ExportedVideoItem): Uri? {
        if (!item.contentUri.isNullOrBlank()) {
            return Uri.parse(item.contentUri)
        }
        val file = File(item.filePath)
        if (!file.exists()) return null
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun openVideoExternally(item: ExportedVideoItem) {
        val uri = resolveVideoUri(item) ?: return
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "video/mp4")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "ভিডিও প্লে করুন")) }
    }

    fun shareVideo(item: ExportedVideoItem) {
        val uri = resolveVideoUri(item) ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "ভিডিও শেয়ার করুন")) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val contentMod = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)

            if (!isEditorOpen) {
                HomeHubScreen(
                    state = state,
                    onNewVideo = {
                        viewModel.startNewProject()
                        selectEditorTool(EditorToolTab.CLIPS)
                        isEditorOpen = true
                    },
                    onDocReel = {
                        viewModel.startDocReelMode()
                        selectEditorTool(EditorToolTab.SRT)
                        isEditorOpen = true
                    },
                    onSampleReel = {
                        viewModel.loadDemoPreset(0)
                        selectEditorTool(EditorToolTab.CLIPS)
                        isEditorOpen = true
                    },
                    onOpenExplainerStudio = {
                        val explainerTpl = StudioTemplateCatalog.templates.firstOrNull { it.id == "eli5_explainer_2d" }
                            ?: StudioTemplateCatalog.templates.first()
                        viewModel.applyTemplate(explainerTpl)
                        selectEditorTool(EditorToolTab.CLIPS)
                        isEditorOpen = true
                    },
                    onSelectTemplate = { tpl ->
                        viewModel.applyTemplate(tpl)
                        selectEditorTool(EditorToolTab.CLIPS)
                        isEditorOpen = true
                    },
                    onResumeCurrentDraft = {
                        selectEditorTool(EditorToolTab.CLIPS)
                        isEditorOpen = true
                    },
                    onOpenLogoSettings = {
                        selectEditorTool(EditorToolTab.LOGO)
                        isEditorOpen = true
                    },
                    onOpenGuide = { showGuideDialog = true },
                    onPlayExported = { openVideoExternally(it) },
                    onShareExported = { shareVideo(it) },
                    onDeleteExported = { viewModel.deleteExportedVideo(it) },
                    modifier = contentMod
                )
            } else {
                EditorWorkspaceScreen(
                    state = state,
                    mediaProvider = viewModel.previewMediaProvider,
                    activeTool = activeEditorTool,
                    onSelectTool = { selectEditorTool(it) },
                    onBackToHome = {
                        if (state.isPlaying) viewModel.togglePlayback()
                        isEditorOpen = false
                    },
                    onPickAudio = { runCatching { audioPicker.launch(arrayOf("audio/*")) } },
                    onRemoveAudio = { viewModel.removeVoiceoverAudio() },
                    onPickCustomBgm = { runCatching { customBgmPicker.launch(arrayOf("audio/*")) } },
                    onRemoveCustomBgm = { viewModel.removeCustomBgm() },
                    onPickTranscriptFile = {
                        runCatching {
                            scriptPicker.launch(
                                arrayOf("text/*", "application/json", "application/x-subrip", "application/octet-stream")
                            )
                        }
                    },
                    onApplyScriptText = { text, forceSrt -> viewModel.applyScriptOrSubtitleText(text, forceSrt) },
                    onExportSrt = { runCatching { srtSaver.launch("autocut_subtitles.srt") } },
                    onLoadDemo = { viewModel.loadDemoPreset(it) },
                    onDocReelMode = { viewModel.startDocReelMode() },
                    onPickUserMedia = {
                        runCatching {
                            userMediaPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        }.onFailure {
                            runCatching {
                                userMediaFallbackPicker.launch(arrayOf("image/*", "video/*"))
                            }
                        }
                    },
                    onRemoveUserMedia = { viewModel.removeUserMediaItem(it) },
                    onClearAllUserMedia = { viewModel.clearAllUserMedia() },
                    onSelectMediaMode = { viewModel.setMediaAutoEditMode(it) },
                    onPickOverlayVideo = {
                        runCatching {
                            overlayVideoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }.onFailure {
                            runCatching {
                                overlayVideoFallbackPicker.launch(arrayOf("video/*"))
                            }
                        }
                    },
                    onRemoveOverlayVideo = { viewModel.removeOverlayVideo() },
                    onToggleOverlayEnabled = { on -> viewModel.updateOverlayConfig { it.copy(enabled = on) } },
                    onSelectOverlayBlend = { blend -> viewModel.updateOverlayConfig { it.copy(blendMode = blend) } },
                    onOverlayOpacityChange = { op -> viewModel.updateOverlayConfig { it.copy(opacity = op) } },
                    onSelectCategory = { viewModel.selectCategory(it) },
                    onSelectAspectRatio = { viewModel.selectAspectRatio(it) },
                    onSelectQuality = { viewModel.selectRenderQuality(it) },
                    onSelectSpeedMode = { viewModel.selectRenderSpeedMode(it) },
                    onSelectBgm = { style -> viewModel.updateAudioMix { it.copy(bgmStyle = style) } },
                    onBgmVolumeChange = { vol -> viewModel.updateAudioMix { it.copy(bgmVolume = vol) } },
                    onToggleDucking = { on -> viewModel.updateAudioMix { it.copy(autoDucking = on) } },
                    onDuckingDepthChange = { d -> viewModel.updateAudioMix { it.copy(duckingDepth = d) } },
                    onToggleSfx = { on -> viewModel.updateAudioMix { it.copy(sfxEnabled = on) } },
                    onUpdateBranding = { viewModel.updateBranding(it) },
                    onPickLogo = {
                        runCatching {
                            logoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }.onFailure {
                            runCatching {
                                logoFallbackPicker.launch(arrayOf("image/*"))
                            }
                        }
                    },
                    onRemoveLogo = { viewModel.removeDefaultLogo() },
                    onChangeSceneVisualType = { id, vt -> viewModel.updateSceneVisualType(id, vt) },
                    onChangeSceneProp = { id, prop -> viewModel.updateScenePrimaryProp(id, prop) },
                    onUpdateSceneText = { id, head, full -> viewModel.updateSceneHeadlineAndText(id, head, full) },
                    onAssignSceneMedia = { id, mediaId -> viewModel.assignMediaToScene(id, mediaId) },
                    onTogglePlay = { viewModel.togglePlayback() },
                    onRestartPlay = { viewModel.restartPlayback() },
                    onSeek = { viewModel.seekTo(it) },
                    onStartRender = { viewModel.startMp4Render() },
                    onCancelRender = { viewModel.cancelRender() },
                    onDismissRenderDialog = { viewModel.dismissRenderDialog() },
                    onPlayExported = { openVideoExternally(it) },
                    onShareExported = { shareVideo(it) },
                    onDeleteExported = { viewModel.deleteExportedVideo(it) },
                    modifier = contentMod
                )
            }
        }
    }

    if (showGuideDialog) {
        UserGuideDialog(onDismiss = { showGuideDialog = false })
    }
}

@Composable
private fun UserGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("কীভাবে ব্যবহার করবেন?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("১. হোম স্ক্রিন থেকে '+ নতুন ভিডিও', 'ডক রিল', '২ডি এক্সপ্লেইনার' অথবা যেকোনো একটি নিউজ টেমপ্লেট বেছে নিন।", style = MaterialTheme.typography.bodySmall)
                Text("২. এডিটরের নিচে 'অডিও' ও 'SRT' টুলে গিয়ে আপনার ভয়েস অডিও, নিজের BGM এবং স্ক্রিপ্ট/SRT/JSON যুক্ত করুন।", style = MaterialTheme.typography.bodySmall)
                Text("৩. 'ক্লিপস' ও 'ওভারলে' টুল থেকে নিজের ফটো/ভিডিও ফুটেজ (সর্বোচ্চ ১৫টি) অটো-এডিট করতে এবং কালো ব্যাকগ্রাউন্ডের ওভারলে ভিডিও যুক্ত করতে পারবেন।", style = MaterialTheme.typography.bodySmall)
                Text("৪. 'টেক্সট', 'স্টাইল' ও 'লোগো' টুলে নিউজ হেডলাইন বক্স, ব্রেকিং টিকার, রেশিও ও 360p–1080p রেজোলিউশন সেট করে উপরের 'এক্সপোর্ট' বাটনে ট্যাপ করুন!", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("বুঝেছি") }
        }
    )
}
