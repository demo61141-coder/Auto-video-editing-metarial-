package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AspectRatio
import com.example.model.BrandingConfig
import com.example.model.ExportedVideoItem
import com.example.model.LogoPosition
import com.example.model.NewsOverlayStyle
import com.example.model.RenderQuality
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "autocut_studio_prefs")

/**
 * Offline persistence repository for permanent Default Branding Logo settings,
 * global News Headline / Breaking News Ticker toggles, render preferences, and local exported MP4 history.
 */
class BrandingRepository(private val context: Context) {

    private object Keys {
        val BRANDING_ENABLED = booleanPreferencesKey("branding_enabled")
        val LOGO_PATH = stringPreferencesKey("logo_path")
        val CHANNEL_NAME = stringPreferencesKey("channel_name")
        val LOGO_POSITION = stringPreferencesKey("logo_position")
        val LOGO_OPACITY = floatPreferencesKey("logo_opacity")
        val LOGO_SCALE = floatPreferencesKey("logo_scale")
        val SHOW_CAPTIONS = booleanPreferencesKey("show_captions")
        val SHOW_PROGRESS_BAR = booleanPreferencesKey("show_progress_bar")
        val SHOW_HEADLINE_BOX = booleanPreferencesKey("show_headline_box")
        val HEADLINE_BOX_STYLE = stringPreferencesKey("headline_box_style")
        val CUSTOM_HEADLINE_TEXT = stringPreferencesKey("custom_headline_text")
        val SHOW_BREAKING_TICKER = booleanPreferencesKey("show_breaking_ticker")
        val BREAKING_LABEL = stringPreferencesKey("breaking_label")
        val BREAKING_TICKER_TEXT = stringPreferencesKey("breaking_ticker_text")
        val DEFAULT_RATIO = stringPreferencesKey("default_ratio")
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
    }

    private val historyFile: File get() = File(context.filesDir, "exports_history.json")
    private val logoFile: File get() = File(context.filesDir, "default_brand_logo.png")

    val brandingFlow: Flow<BrandingConfig> = context.studioDataStore.data.map { prefs ->
        val posId = prefs[Keys.LOGO_POSITION] ?: LogoPosition.TOP_RIGHT.id
        val styleId = prefs[Keys.HEADLINE_BOX_STYLE] ?: NewsOverlayStyle.TV_BROADCAST.id
        BrandingConfig(
            enabled = prefs[Keys.BRANDING_ENABLED] ?: true,
            logoPath = prefs[Keys.LOGO_PATH]?.takeIf { File(it).exists() },
            channelName = prefs[Keys.CHANNEL_NAME] ?: "",
            position = LogoPosition.entries.firstOrNull { it.id == posId } ?: LogoPosition.TOP_RIGHT,
            opacity = prefs[Keys.LOGO_OPACITY] ?: 0.85f,
            scale = prefs[Keys.LOGO_SCALE] ?: 1.0f,
            showCaptions = prefs[Keys.SHOW_CAPTIONS] ?: true,
            showProgressBar = prefs[Keys.SHOW_PROGRESS_BAR] ?: true,
            showHeadlineBox = prefs[Keys.SHOW_HEADLINE_BOX] ?: false,
            headlineBoxStyle = NewsOverlayStyle.entries.firstOrNull { it.id == styleId } ?: NewsOverlayStyle.TV_BROADCAST,
            customHeadlineText = prefs[Keys.CUSTOM_HEADLINE_TEXT] ?: "",
            showBreakingTicker = prefs[Keys.SHOW_BREAKING_TICKER] ?: false,
            breakingLabel = prefs[Keys.BREAKING_LABEL]?.ifBlank { "ব্রেকিং নিউজ" } ?: "ব্রেকিং নিউজ",
            breakingTickerText = prefs[Keys.BREAKING_TICKER_TEXT] ?: ""
        )
    }

    val defaultRatioFlow: Flow<AspectRatio> = context.studioDataStore.data.map { prefs ->
        val id = prefs[Keys.DEFAULT_RATIO] ?: AspectRatio.PORTRAIT_9_16.id
        AspectRatio.entries.firstOrNull { it.id == id } ?: AspectRatio.PORTRAIT_9_16
    }

    val defaultQualityFlow: Flow<RenderQuality> = context.studioDataStore.data.map { prefs ->
        val id = prefs[Keys.DEFAULT_QUALITY] ?: RenderQuality.P480_FAST.id
        RenderQuality.entries.firstOrNull { it.id == id } ?: RenderQuality.P480_FAST
    }

    suspend fun saveBranding(config: BrandingConfig) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.BRANDING_ENABLED] = config.enabled
            if (config.logoPath != null) prefs[Keys.LOGO_PATH] = config.logoPath else prefs.remove(Keys.LOGO_PATH)
            prefs[Keys.CHANNEL_NAME] = config.channelName
            prefs[Keys.LOGO_POSITION] = config.position.id
            prefs[Keys.LOGO_OPACITY] = config.opacity
            prefs[Keys.LOGO_SCALE] = config.scale
            prefs[Keys.SHOW_CAPTIONS] = config.showCaptions
            prefs[Keys.SHOW_PROGRESS_BAR] = config.showProgressBar
            prefs[Keys.SHOW_HEADLINE_BOX] = config.showHeadlineBox
            prefs[Keys.HEADLINE_BOX_STYLE] = config.headlineBoxStyle.id
            prefs[Keys.CUSTOM_HEADLINE_TEXT] = config.customHeadlineText
            prefs[Keys.SHOW_BREAKING_TICKER] = config.showBreakingTicker
            prefs[Keys.BREAKING_LABEL] = config.breakingLabel
            prefs[Keys.BREAKING_TICKER_TEXT] = config.breakingTickerText
        }
    }

    suspend fun saveDefaultRatio(ratio: AspectRatio) {
        context.studioDataStore.edit { it[Keys.DEFAULT_RATIO] = ratio.id }
    }

    suspend fun saveDefaultQuality(quality: RenderQuality) {
        context.studioDataStore.edit { it[Keys.DEFAULT_QUALITY] = quality.id }
    }

    /**
     * Copies user-selected logo image safely into internal app storage (downscaled to max 256px)
     * so it persists permanently with tiny memory footprint on 1 GB RAM phones.
     */
    suspend fun importAndSaveDefaultLogo(uri: Uri): Pair<String, Bitmap>? = withContext(Dispatchers.IO) {
        try {
            val rawBitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return@withContext null

            val maxDim = 256
            val scaled = if (rawBitmap.width > maxDim || rawBitmap.height > maxDim) {
                val ratio = minOf(maxDim.toFloat() / rawBitmap.width, maxDim.toFloat() / rawBitmap.height)
                val nw = (rawBitmap.width * ratio).toInt().coerceAtLeast(32)
                val nh = (rawBitmap.height * ratio).toInt().coerceAtLeast(32)
                Bitmap.createScaledBitmap(rawBitmap, nw, nh, true).also {
                    if (it != rawBitmap) rawBitmap.recycle()
                }
            } else {
                rawBitmap
            }

            FileOutputStream(logoFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 90, out)
            }

            context.studioDataStore.edit { prefs ->
                prefs[Keys.LOGO_PATH] = logoFile.absolutePath
                prefs[Keys.BRANDING_ENABLED] = true
            }
            logoFile.absolutePath to scaled
        } catch (_: Exception) {
            null
        }
    }

    suspend fun clearDefaultLogo() = withContext(Dispatchers.IO) {
        runCatching { logoFile.delete() }
        context.studioDataStore.edit { it.remove(Keys.LOGO_PATH) }
    }

    suspend fun loadLogoBitmap(path: String?): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val f = File(path)
        if (!f.exists()) return@withContext null
        runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull()
    }

    suspend fun loadExportHistory(): List<ExportedVideoItem> = withContext(Dispatchers.IO) {
        if (!historyFile.exists()) return@withContext emptyList()
        return@withContext try {
            val arr = JSONArray(historyFile.readText())
            val list = mutableListOf<ExportedVideoItem>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val path = o.optString("filePath")
                val cUri = o.optString("contentUri").ifBlank { null }
                val hasFile = path.isNotBlank() && File(path).exists()
                if (hasFile || cUri != null) {
                    list.add(
                        ExportedVideoItem(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            filePath = path,
                            contentUri = cUri,
                            durationSec = o.optDouble("durationSec", 0.0).toFloat(),
                            aspectRatioId = o.optString("aspectRatioId", "9:16"),
                            createdAtMs = o.optLong("createdAtMs", 0L),
                            fileSizeBytes = if (hasFile) File(path).length() else o.optLong("fileSizeBytes", 0L)
                        )
                    )
                }
            }
            list.sortedByDescending { it.createdAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun addExportRecord(item: ExportedVideoItem): List<ExportedVideoItem> = withContext(Dispatchers.IO) {
        val current = loadExportHistory().toMutableList()
        current.add(0, item)
        saveHistory(current.take(25))
        current.take(25)
    }

    suspend fun deleteExportRecord(item: ExportedVideoItem): List<ExportedVideoItem> = withContext(Dispatchers.IO) {
        if (item.filePath.isNotBlank()) runCatching { File(item.filePath).delete() }
        if (!item.contentUri.isNullOrBlank()) {
            runCatching { context.contentResolver.delete(Uri.parse(item.contentUri), null, null) }
        }
        val updated = loadExportHistory().filterNot { it.id == item.id }
        saveHistory(updated)
        updated
    }

    private fun saveHistory(items: List<ExportedVideoItem>) {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("filePath", item.filePath)
                    put("contentUri", item.contentUri ?: "")
                    put("durationSec", item.durationSec.toDouble())
                    put("aspectRatioId", item.aspectRatioId)
                    put("createdAtMs", item.createdAtMs)
                    put("fileSizeBytes", item.fileSizeBytes)
                }
            )
        }
        historyFile.writeText(arr.toString())
    }
}
