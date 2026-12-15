package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import com.example.model.OverlayVideoConfig
import com.example.model.UserMediaItem
import com.example.model.UserMediaType
import java.io.Closeable
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * 1 GB RAM Optimized Frame Provider for User Photos, User Video Clips, and Overlay Videos.
 * - Zero heavy FFmpeg dependencies; uses native Android BitmapFactory downsampling + MediaMetadataRetriever.
 * - Quantizes video/overlay timestamps and keeps tiny bounded caches (<= 6 photos, <= 2 active retrievers)
 *   so memory usage stays flat even on low-end 1 GB RAM phones.
 */
class UserMediaFrameProvider(
    private val context: Context,
    private val videoQuantizeMs: Long = 100L
) : Closeable {

    private val lock = Any()

    // Bounded photo cache (max 6 downsampled photos in RAM at once)
    private val photoCache = LinkedHashMap<String, Bitmap>(8, 0.75f, true)

    // Single active retriever + single last-decoded frame for scene video clip
    private var clipUri: String? = null
    private var clipRetriever: MediaMetadataRetriever? = null
    private var clipLastBucket: Long = -1L
    private var clipLastBitmap: Bitmap? = null

    // Single active retriever + single last-decoded frame for overlay video
    private var overlayUri: String? = null
    private var overlayRetriever: MediaMetadataRetriever? = null
    private var overlayLastBucket: Long = -1L
    private var overlayLastBitmap: Bitmap? = null

    fun getSceneMediaBitmap(
        media: UserMediaItem,
        sceneLocalSec: Float,
        targetMaxDim: Int = 720
    ): Bitmap? = synchronized(lock) {
        return when (media.type) {
            UserMediaType.PHOTO -> loadPhotoDownsampled(media.uriString, targetMaxDim.coerceIn(240, 720))
            UserMediaType.VIDEO -> {
                val dur = media.durationSec.coerceAtLeast(0.5f)
                val loopedSec = ((sceneLocalSec % dur) + dur) % dur
                decodeClipFrame(media.uriString, loopedSec, targetMaxDim.coerceIn(240, 720))
            }
        }
    }

    fun getOverlayFrameBitmap(
        config: OverlayVideoConfig,
        globalTimeSec: Float,
        targetMaxDim: Int = 480
    ): Bitmap? = synchronized(lock) {
        val uriStr = config.uriString ?: return null
        if (!config.enabled) return null
        val dur = config.durationSec.coerceAtLeast(0.5f)
        val loopedSec = ((globalTimeSec % dur) + dur) % dur
        return decodeOverlayFrame(uriStr, loopedSec, targetMaxDim.coerceIn(240, 540))
    }

    private fun loadPhotoDownsampled(uriStr: String, maxDim: Int): Bitmap? {
        photoCache[uriStr]?.let { cached ->
            if (!cached.isRecycled) return cached
            photoCache.remove(uriStr)
        }
        val uri = runCatching { Uri.parse(uriStr) }.getOrNull() ?: return null
        val decoded = runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val srcMax = max(bounds.outWidth, bounds.outHeight)
            if (srcMax <= 0) return@runCatching null

            var sample = 1
            while (srcMax / (sample * 2) >= maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565 // 50% less RAM for 1 GB phones!
            }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        }.getOrNull() ?: return null

        // Evict oldest photo if over cap
        while (photoCache.size >= 6) {
            val eldestKey = photoCache.entries.firstOrNull()?.key ?: break
            val old = photoCache.remove(eldestKey)
            runCatching { old?.recycle() }
        }
        photoCache[uriStr] = decoded
        return decoded
    }

    private fun decodeClipFrame(uriStr: String, timeSec: Float, maxDim: Int): Bitmap? {
        if (clipUri != uriStr) {
            releaseClipRetriever()
            clipUri = uriStr
            clipRetriever = openRetriever(uriStr)
        }
        val retriever = clipRetriever ?: return null
        val bucket = ((timeSec * 1000f).toLong() / videoQuantizeMs.coerceAtLeast(33L))
        if (bucket == clipLastBucket && clipLastBitmap != null && !clipLastBitmap!!.isRecycled) {
            return clipLastBitmap
        }
        val timeUs = bucket * videoQuantizeMs.coerceAtLeast(33L) * 1000L
        val bmp = extractScaledFrame(retriever, timeUs, maxDim) ?: return clipLastBitmap
        if (clipLastBitmap != null && clipLastBitmap !== bmp) {
            runCatching { clipLastBitmap?.recycle() }
        }
        clipLastBitmap = bmp
        clipLastBucket = bucket
        return bmp
    }

    private fun decodeOverlayFrame(uriStr: String, timeSec: Float, maxDim: Int): Bitmap? {
        if (overlayUri != uriStr) {
            releaseOverlayRetriever()
            overlayUri = uriStr
            overlayRetriever = openRetriever(uriStr)
        }
        val retriever = overlayRetriever ?: return null
        val qMs = videoQuantizeMs.coerceAtLeast(50L)
        val bucket = ((timeSec * 1000f).toLong() / qMs)
        if (bucket == overlayLastBucket && overlayLastBitmap != null && !overlayLastBitmap!!.isRecycled) {
            return overlayLastBitmap
        }
        val timeUs = bucket * qMs * 1000L
        val bmp = extractScaledFrame(retriever, timeUs, maxDim) ?: return overlayLastBitmap
        if (overlayLastBitmap != null && overlayLastBitmap !== bmp) {
            runCatching { overlayLastBitmap?.recycle() }
        }
        overlayLastBitmap = bmp
        overlayLastBucket = bucket
        return bmp
    }

    private fun openRetriever(uriStr: String): MediaMetadataRetriever? {
        return runCatching {
            MediaMetadataRetriever().apply {
                setDataSource(context, Uri.parse(uriStr))
            }
        }.getOrNull()
    }

    private fun extractScaledFrame(
        retriever: MediaMetadataRetriever,
        timeUs: Long,
        maxDim: Int
    ): Bitmap? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                retriever.getScaledFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    maxDim,
                    maxDim
                ) ?: retriever.getScaledFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_PREVIOUS_SYNC,
                    maxDim,
                    maxDim
                )
            } else {
                val raw = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: return@runCatching null
                val srcMax = max(raw.width, raw.height)
                if (srcMax <= maxDim) {
                    raw
                } else {
                    val scale = maxDim.toFloat() / srcMax
                    val scaled = Bitmap.createScaledBitmap(
                        raw,
                        (raw.width * scale).roundToInt().coerceAtLeast(16),
                        (raw.height * scale).roundToInt().coerceAtLeast(16),
                        true
                    )
                    if (scaled !== raw) raw.recycle()
                    scaled
                }
            }
        }.getOrNull()
    }

    private fun releaseClipRetriever() {
        runCatching { clipRetriever?.release() }
        clipRetriever = null
        clipUri = null
        clipLastBucket = -1L
        runCatching { clipLastBitmap?.recycle() }
        clipLastBitmap = null
    }

    private fun releaseOverlayRetriever() {
        runCatching { overlayRetriever?.release() }
        overlayRetriever = null
        overlayUri = null
        overlayLastBucket = -1L
        runCatching { overlayLastBitmap?.recycle() }
        overlayLastBitmap = null
    }

    fun evictAll() = synchronized(lock) {
        photoCache.values.forEach { runCatching { it.recycle() } }
        photoCache.clear()
        releaseClipRetriever()
        releaseOverlayRetriever()
    }

    override fun close() {
        evictAll()
    }

    companion object {
        fun probeVideoDurationSec(context: Context, uri: Uri): Float {
            val retriever = MediaMetadataRetriever()
            return try {
                retriever.setDataSource(context, uri)
                val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 4000L
                (ms / 1000f).coerceIn(0.8f, 300f)
            } catch (_: Throwable) {
                4f
            } finally {
                runCatching { retriever.release() }
            }
        }
    }
}
