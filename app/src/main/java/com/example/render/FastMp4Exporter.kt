package com.example.render

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.view.Surface
import com.example.audio.ProceduralAudioEngine
import com.example.engine.MotionCanvasRenderer
import com.example.engine.UserMediaFrameProvider
import com.example.model.AspectRatio
import com.example.model.AudioMixConfig
import com.example.model.BrandingConfig
import com.example.model.ExportedVideoItem
import com.example.model.OverlayVideoConfig
import com.example.model.RenderQuality
import com.example.model.RenderSpeedMode
import com.example.model.SoundEvent
import com.example.model.UserMediaItem
import com.example.model.VideoCategory
import com.example.model.VideoScene
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.coroutines.coroutineContext
import kotlin.math.ceil
import kotlin.math.min

/**
 * Dual-Path Hardware-Accelerated Offline MP4 Renderer (Zero FFmpeg):
 * 1. PRIMARY: Hardware MediaCodec (H.264/AVC) + OpenGL ES 2.0 (EGL14) GPU Surface Engine
 *    with EGLExt.eglPresentationTimeANDROID() -> renders directly onto GPU surface at full hardware chip speed.
 * 2. AUTOMATIC FALLBACK: Fast Fixed-Point YUV420 ByteBuffer / Image Encoder (NV12 / I420 / Flexible)
 *    if any device rejects EGL14 GPU Surface encoding.
 * 3. Streaming Low-RAM Audio Mixer (22.05 kHz AAC) + Zero-Copy MediaStore Direct Save (1 GB RAM Ready).
 */
class FastMp4Exporter(private val context: Context) {

    data class ExportRequest(
        val title: String,
        val scenes: List<VideoScene>,
        val category: VideoCategory,
        val aspectRatio: AspectRatio,
        val quality: RenderQuality,
        val speedMode: RenderSpeedMode = RenderSpeedMode.FAST_20,
        val branding: BrandingConfig,
        val logoBitmap: Bitmap?,
        val audioMix: AudioMixConfig,
        val voiceoverUri: Uri?,
        val customBgmUri: Uri?,
        val userMediaItems: List<UserMediaItem> = emptyList(),
        val overlayConfig: OverlayVideoConfig? = null
    )

    private data class MuxTarget(
        val muxer: MediaMuxer,
        val directGalleryUri: Uri?,
        val directPfd: ParcelFileDescriptor?,
        val localFile: File?
    )

    suspend fun exportVideo(
        request: ExportRequest,
        onProgress: (progress: Float, frame: Int, totalFrames: Int, stageLabel: String) -> Unit
    ): ExportedVideoItem = withContext(Dispatchers.Default) {
        if (request.scenes.isEmpty()) {
            throw IllegalStateException("ভিডিও রেন্ডার করার জন্য অন্তত একটি দৃশ্য প্রয়োজন।")
        }

        val totalDurationSec = (request.scenes.maxOf { it.endSec } + 0.5f).coerceAtLeast(2.0f)
        val fps = request.speedMode.fps
        val totalFrames = ceil(totalDurationSec * fps).toInt().coerceAtLeast(1)
        val width = align16(request.aspectRatio.width(request.quality))
        val height = align16(request.aspectRatio.height(request.quality))
        val qTag = "${request.quality.shortLabelBn} · ${fps} FPS"

        onProgress(0.03f, 0, totalFrames, "$qTag · অডিও প্রস্তুত হচ্ছে...")
        coroutineContext.ensureActive()

        val voiceMono = request.voiceoverUri?.let {
            ProceduralAudioEngine.decodeAudioToCompactMonoShort(context, it, totalDurationSec)
        } ?: ShortArray(0)

        val customBgmMono = request.customBgmUri?.let {
            ProceduralAudioEngine.decodeAudioToCompactMonoShort(context, it, min(totalDurationSec, 120f))
        } ?: ShortArray(0)

        val totalAudioFrames = (totalDurationSec * ProceduralAudioEngine.SAMPLE_RATE).toInt().coerceAtLeast(1)
        val duckTable = if (voiceMono.isNotEmpty() && request.audioMix.autoDucking) {
            ProceduralAudioEngine.computeCompactDuckingTable(voiceMono, totalAudioFrames, request.audioMix.duckingDepth)
        } else {
            FloatArray(1) { 1f }
        }
        val allSfx = request.scenes.flatMap { it.soundEvents }.sortedBy { it.timeSec }

        coroutineContext.ensureActive()

        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "AutoCut_${request.quality.shortLabelBn}_$stamp.mp4"

        // Attempt 1: Primary Pipelined OpenGL ES 2.0 (EGL14) GPU Surface Hardware Engine
        var target = openMuxTarget(fileName)
        try {
            onProgress(0.08f, 0, totalFrames, "$qTag · টার্বো GPU (EGL14) চালু হচ্ছে...")
            encodeWithEglGpuSurface(
                muxer = target.muxer,
                width = width,
                height = height,
                fps = fps,
                bitrate = request.quality.bitrateBps,
                totalFrames = totalFrames,
                totalDurationSec = totalDurationSec,
                totalAudioFrames = totalAudioFrames,
                voiceMono = voiceMono,
                customBgmMono = customBgmMono,
                duckTable = duckTable,
                allSfx = allSfx,
                request = request,
                onFrameProgress = { frameIdx ->
                    val frac = 0.09f + (frameIdx.toFloat() / totalFrames) * 0.89f
                    onProgress(frac, frameIdx, totalFrames, "$qTag · টার্বো GPU · $frameIdx/$totalFrames")
                }
            )
            return@withContext finalizeMuxTarget(target, request, stamp, totalDurationSec, totalFrames, onProgress)
        } catch (ce: CancellationException) {
            cleanupMuxTarget(target)
            throw ce
        } catch (_: Throwable) {
            // GPU EGL Surface unsupported on this device -> cleanly fall back to fast YUV420 ByteBuffer!
            cleanupMuxTarget(target)
        }

        // Attempt 2: Automatic Fast YUV420 ByteBuffer Fallback Pipeline
        coroutineContext.ensureActive()
        target = openMuxTarget(fileName)
        try {
            onProgress(0.10f, 0, totalFrames, "$qTag · YUV420 ফাস্ট বাফার চালু হচ্ছে...")
            encodeWithYuv420Buffer(
                muxer = target.muxer,
                width = width,
                height = height,
                fps = fps,
                bitrate = request.quality.bitrateBps,
                totalFrames = totalFrames,
                totalDurationSec = totalDurationSec,
                totalAudioFrames = totalAudioFrames,
                voiceMono = voiceMono,
                customBgmMono = customBgmMono,
                duckTable = duckTable,
                allSfx = allSfx,
                request = request,
                onFrameProgress = { frameIdx ->
                    val frac = 0.11f + (frameIdx.toFloat() / totalFrames) * 0.87f
                    onProgress(frac, frameIdx, totalFrames, "$qTag · YUV420 · $frameIdx/$totalFrames")
                }
            )
            return@withContext finalizeMuxTarget(target, request, stamp, totalDurationSec, totalFrames, onProgress)
        } catch (ce: CancellationException) {
            cleanupMuxTarget(target)
            throw ce
        } catch (e: Exception) {
            cleanupMuxTarget(target)
            throw e
        }
    }

    private fun configureFastVideoEncoder(
        encoder: MediaCodec,
        width: Int,
        height: Int,
        colorFormat: Int,
        bitrate: Int,
        fps: Int
    ) {
        val fastFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
            setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 3)
            setInteger(MediaFormat.KEY_PRIORITY, 0)
            // Unlock maximum hardware encoder clock rate (non-realtime turbo encoding)
            setInteger(MediaFormat.KEY_OPERATING_RATE, Short.MAX_VALUE.toInt())
        }
        try {
            encoder.configure(fastFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        } catch (_: Throwable) {
            val compatFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
                setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 3)
            }
            encoder.configure(compatFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        }
    }

    private class FrameBufferSlot(
        val bitmap: Bitmap,
        val canvas: Canvas
    )

    private data class RenderedFramePacket(
        val frameIdx: Int,
        val slot: FrameBufferSlot
    )

    /**
     * PRIMARY ENGINE (TURBO PIPELINED):
     * Double-buffered CPU Canvas Producer (RGB_565 — 50% less RAM & 2x faster GPU texture upload)
     * running in parallel on Dispatchers.Default while a dedicated single-thread EGL14 GPU Surface
     * + Hardware MediaCodec H.264 + AAC Audio consumer thread encodes at maximum operating rate.
     */
    private suspend fun encodeWithEglGpuSurface(
        muxer: MediaMuxer,
        width: Int,
        height: Int,
        fps: Int,
        bitrate: Int,
        totalFrames: Int,
        totalDurationSec: Float,
        totalAudioFrames: Int,
        voiceMono: ShortArray,
        customBgmMono: ShortArray,
        duckTable: FloatArray,
        allSfx: List<SoundEvent>,
        request: ExportRequest,
        onFrameProgress: (Int) -> Unit
    ) {
        val eglDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
        try {
            withContext(eglDispatcher) {
                val renderer = MotionCanvasRenderer(context)
                val mediaProvider = UserMediaFrameProvider(context, videoQuantizeMs = (1000L / fps).coerceAtLeast(50L))
                // Two compact RGB_565 bitmaps + reusable Canvas objects -> half upload bandwidth & half RAM!
                val slotA = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565).let { FrameBufferSlot(it, Canvas(it)) }
                val slotB = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565).let { FrameBufferSlot(it, Canvas(it)) }

                var videoEncoder: MediaCodec? = null
                var audioEncoder: MediaCodec? = null
                var inputSurface: Surface? = null
                var eglRenderer: EglSurfaceRenderer? = null

                try {
                    videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
                    configureFastVideoEncoder(
                        encoder = videoEncoder,
                        width = width,
                        height = height,
                        colorFormat = MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface,
                        bitrate = bitrate,
                        fps = fps
                    )
                    inputSurface = videoEncoder.createInputSurface()
                    videoEncoder.start()

                    // Attach OpenGL ES 2.0 (EGL14) directly on this dedicated EGL thread
                    eglRenderer = EglSurfaceRenderer(inputSurface, width, height)

                    audioEncoder = createStartedAacEncoder()
                    val muxSession = MuxSession(
                        muxer = muxer,
                        videoEncoder = videoEncoder,
                        audioEncoder = audioEncoder,
                        fps = fps,
                        totalAudioFrames = totalAudioFrames,
                        voiceMono = voiceMono,
                        customBgmMono = customBgmMono,
                        duckTable = duckTable,
                        allSfx = allSfx,
                        audioMix = request.audioMix
                    )

                    val frameDurationUs = 1_000_000L / fps
                    val frameDurationNs = 1_000_000_000L / fps

                    // Double-buffered producer-consumer pipeline: CPU renders Frame N+1 while EGL thread encodes Frame N!
                    val freePool = Channel<FrameBufferSlot>(capacity = 2)
                    val readyQueue = Channel<RenderedFramePacket>(capacity = 2)
                    freePool.send(slotA)
                    freePool.send(slotB)

                    coroutineScope {
                        val producer = launch(Dispatchers.Default) {
                            try {
                                for (frameIdx in 0 until totalFrames) {
                                    coroutineContext.ensureActive()
                                    val slot = freePool.receive()
                                    val timeSec = frameIdx.toFloat() / fps
                                    renderer.drawFrame(
                                        canvas = slot.canvas,
                                        width = width,
                                        height = height,
                                        timeSec = timeSec,
                                        totalDurationSec = totalDurationSec,
                                        scenes = request.scenes,
                                        category = request.category,
                                        branding = request.branding,
                                        logoBitmap = request.logoBitmap,
                                        projectTitle = request.title,
                                        mediaProvider = mediaProvider,
                                        userMediaItems = request.userMediaItems,
                                        overlayConfig = request.overlayConfig
                                    )
                                    readyQueue.send(RenderedFramePacket(frameIdx, slot))
                                }
                            } finally {
                                readyQueue.close()
                            }
                        }

                        try {
                            for (packet in readyQueue) {
                                coroutineContext.ensureActive()
                                val fIdx = packet.frameIdx
                                // Runs strictly on eglDispatcher single OS thread -> 100% safe EGL14 context affinity!
                                eglRenderer.renderFrame(packet.slot.bitmap, fIdx * frameDurationNs)
                                freePool.send(packet.slot)

                                muxSession.drainVideo(endOfStream = false)
                                if (fIdx % 6 == 0 || fIdx == totalFrames - 1) {
                                    muxSession.streamAudioUpTo(fIdx * frameDurationUs, flushAll = false)
                                    onFrameProgress(fIdx + 1)
                                }
                            }
                            producer.join()
                        } catch (t: Throwable) {
                            producer.cancel()
                            throw t
                        } finally {
                            freePool.close()
                        }
                    }

                    muxSession.finish(signalSurfaceEos = true)
                } finally {
                    runCatching { mediaProvider.close() }
                    runCatching { eglRenderer?.close() }
                    runCatching { inputSurface?.release() }
                    runCatching { slotA.bitmap.recycle() }
                    runCatching { slotB.bitmap.recycle() }
                    runCatching { videoEncoder?.stop() }
                    runCatching { videoEncoder?.release() }
                    runCatching { audioEncoder?.stop() }
                    runCatching { audioEncoder?.release() }
                    runCatching { muxer.release() }
                }
            }
        } finally {
            runCatching { eglDispatcher.close() }
        }
    }

    /**
     * AUTOMATIC FALLBACK ENGINE: Fast Fixed-Point YUV420 ByteBuffer / Flexible Image Encoder.
     */
    private suspend fun encodeWithYuv420Buffer(
        muxer: MediaMuxer,
        width: Int,
        height: Int,
        fps: Int,
        bitrate: Int,
        totalFrames: Int,
        totalDurationSec: Float,
        totalAudioFrames: Int,
        voiceMono: ShortArray,
        customBgmMono: ShortArray,
        duckTable: FloatArray,
        allSfx: List<SoundEvent>,
        request: ExportRequest,
        onFrameProgress: (Int) -> Unit
    ) {
        val renderer = MotionCanvasRenderer(context)
        val mediaProvider = UserMediaFrameProvider(context, videoQuantizeMs = 67L)
        val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val frameCanvas = Canvas(frameBitmap)
        val pixelScratch = IntArray(width * height)
        val yuvScratch = ByteArray(width * height * 3 / 2)

        var videoEncoder: MediaCodec? = null
        var audioEncoder: MediaCodec? = null

        try {
            val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            videoEncoder = encoder

            val caps = encoder.codecInfo.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC)
            val chosenColorFormat = when {
                caps.colorFormats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible) ->
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
                caps.colorFormats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) ->
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
                else -> MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
            }
            val semiPlanar = chosenColorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar

            configureFastVideoEncoder(
                encoder = encoder,
                width = width,
                height = height,
                colorFormat = chosenColorFormat,
                bitrate = bitrate,
                fps = fps
            )
            encoder.start()

            audioEncoder = createStartedAacEncoder()
            val muxSession = MuxSession(
                muxer = muxer,
                videoEncoder = encoder,
                audioEncoder = audioEncoder,
                fps = fps,
                totalAudioFrames = totalAudioFrames,
                voiceMono = voiceMono,
                customBgmMono = customBgmMono,
                duckTable = duckTable,
                allSfx = allSfx,
                audioMix = request.audioMix
            )

            val frameDurationUs = 1_000_000L / fps

            for (frameIdx in 0 until totalFrames) {
                coroutineContext.ensureActive()

                val timeSec = frameIdx.toFloat() / fps
                renderer.drawFrame(
                    canvas = frameCanvas,
                    width = width,
                    height = height,
                    timeSec = timeSec,
                    totalDurationSec = totalDurationSec,
                    scenes = request.scenes,
                    category = request.category,
                    branding = request.branding,
                    logoBitmap = request.logoBitmap,
                    projectTitle = request.title,
                    mediaProvider = mediaProvider,
                    userMediaItems = request.userMediaItems,
                    overlayConfig = request.overlayConfig
                )

                val ptsUs = frameIdx * frameDurationUs
                var queued = false
                while (!queued) {
                    coroutineContext.ensureActive()
                    val inIdx = encoder.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val img = if (chosenColorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible) {
                            runCatching { encoder.getInputImage(inIdx) }.getOrNull()
                        } else null

                        if (img != null) {
                            Yuv420Converter.writeBitmapToMediaCodecImage(frameBitmap, pixelScratch, img)
                            encoder.queueInputBuffer(inIdx, 0, yuvScratch.size, ptsUs, 0)
                        } else {
                            frameBitmap.getPixels(pixelScratch, 0, width, 0, 0, width, height)
                            Yuv420Converter.argbToYuv420(pixelScratch, width, height, semiPlanar, yuvScratch)
                            val inBuf = encoder.getInputBuffer(inIdx)!!
                            inBuf.clear()
                            val toPut = min(inBuf.capacity(), yuvScratch.size)
                            inBuf.put(yuvScratch, 0, toPut)
                            encoder.queueInputBuffer(inIdx, 0, toPut, ptsUs, 0)
                        }
                        queued = true
                    } else {
                        muxSession.drainVideo(endOfStream = false)
                    }
                }

                muxSession.drainVideo(endOfStream = false)
                muxSession.streamAudioUpTo(ptsUs, flushAll = false)

                if (frameIdx % 6 == 0 || frameIdx == totalFrames - 1) {
                    onFrameProgress(frameIdx + 1)
                }
            }

            // Queue EOS on ByteBuffer video input
            var eosQueued = false
            while (!eosQueued) {
                val inIdx = encoder.dequeueInputBuffer(10_000L)
                if (inIdx >= 0) {
                    encoder.queueInputBuffer(inIdx, 0, 0, totalFrames * frameDurationUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    eosQueued = true
                } else {
                    muxSession.drainVideo(endOfStream = false)
                }
            }

            muxSession.finish(signalSurfaceEos = false)
        } finally {
            runCatching { mediaProvider.close() }
            runCatching { frameBitmap.recycle() }
            runCatching { videoEncoder?.stop() }
            runCatching { videoEncoder?.release() }
            runCatching { audioEncoder?.stop() }
            runCatching { audioEncoder?.release() }
            runCatching { muxer.release() }
        }
    }

    private fun createStartedAacEncoder(): MediaCodec {
        val audioFormat = MediaFormat.createAudioFormat(
            MediaFormat.MIMETYPE_AUDIO_AAC,
            ProceduralAudioEngine.SAMPLE_RATE,
            ProceduralAudioEngine.CHANNELS
        ).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 64_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 8_192)
        }
        return MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
            configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            start()
        }
    }

    private class MuxSession(
        private val muxer: MediaMuxer,
        private val videoEncoder: MediaCodec,
        private val audioEncoder: MediaCodec,
        fps: Int,
        private val totalAudioFrames: Int,
        private val voiceMono: ShortArray,
        private val customBgmMono: ShortArray,
        private val duckTable: FloatArray,
        private val allSfx: List<SoundEvent>,
        private val audioMix: AudioMixConfig
    ) {
        private var muxerStarted = false
        private var videoTrackIndex = -1
        private var audioTrackIndex = -1
        private val pendingVideo = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()
        private val pendingAudio = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()

        private val vInfo = MediaCodec.BufferInfo()
        private val aInfo = MediaCodec.BufferInfo()
        private var encodedVideoFrames = 0L
        private val frameDurationUs = 1_000_000L / fps

        private val audioChunkShorts = ShortArray(2048)
        private val audioChunkBytes = ByteArray(4096)
        private val audioChunkBuf = ByteBuffer.wrap(audioChunkBytes).order(ByteOrder.LITTLE_ENDIAN)
        private var audioFrameCursor = 0
        private var audioInputEos = false
        private var audioOutputDone = false
        private var videoOutputDone = false

        private fun maybeStartMuxer() {
            if (!muxerStarted && videoTrackIndex >= 0 && audioTrackIndex >= 0) {
                muxer.start()
                muxerStarted = true
                for ((bytes, info) in pendingVideo) {
                    muxer.writeSampleData(videoTrackIndex, ByteBuffer.wrap(bytes), info)
                }
                pendingVideo.clear()
                for ((bytes, info) in pendingAudio) {
                    muxer.writeSampleData(audioTrackIndex, ByteBuffer.wrap(bytes), info)
                }
                pendingAudio.clear()
            }
        }

        fun drainVideo(endOfStream: Boolean) {
            while (!videoOutputDone) {
                val outIdx = videoEncoder.dequeueOutputBuffer(vInfo, if (endOfStream) 8_000L else 0L)
                when {
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> if (!endOfStream) break
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        videoTrackIndex = muxer.addTrack(videoEncoder.outputFormat)
                        maybeStartMuxer()
                    }
                    outIdx >= 0 -> {
                        val outBuf = videoEncoder.getOutputBuffer(outIdx)
                        if (outBuf != null && vInfo.size > 0 && (vInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            outBuf.position(vInfo.offset)
                            outBuf.limit(vInfo.offset + vInfo.size)
                            val fixed = MediaCodec.BufferInfo().apply {
                                offset = 0
                                size = vInfo.size
                                flags = vInfo.flags
                                presentationTimeUs = encodedVideoFrames * frameDurationUs
                            }
                            encodedVideoFrames++
                            if (muxerStarted) {
                                muxer.writeSampleData(videoTrackIndex, outBuf, fixed)
                            } else {
                                val copy = ByteArray(vInfo.size)
                                outBuf.get(copy)
                                pendingVideo.add(copy to fixed)
                            }
                        }
                        videoEncoder.releaseOutputBuffer(outIdx, false)
                        if ((vInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            videoOutputDone = true
                            break
                        }
                    }
                }
            }
        }

        fun streamAudioUpTo(targetTimeUs: Long, flushAll: Boolean) {
            while (!audioInputEos) {
                val currentAudioTimeUs = (audioFrameCursor.toLong() * 1_000_000L) / ProceduralAudioEngine.SAMPLE_RATE
                if (!flushAll && currentAudioTimeUs > targetTimeUs + 120_000L) break

                val inIdx = audioEncoder.dequeueInputBuffer(if (flushAll) 8_000L else 0L)
                if (inIdx < 0) break

                val inBuf = audioEncoder.getInputBuffer(inIdx)!!
                inBuf.clear()
                val remainingFrames = totalAudioFrames - audioFrameCursor
                if (remainingFrames <= 0) {
                    audioEncoder.queueInputBuffer(inIdx, 0, 0, currentAudioTimeUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    audioInputEos = true
                } else {
                    val maxFrames = min(audioChunkShorts.size, inBuf.capacity() / 2)
                    val count = min(maxFrames, remainingFrames)
                    ProceduralAudioEngine.mixWindowMono(
                        startFrame = audioFrameCursor,
                        frameCount = count,
                        totalFrames = totalAudioFrames,
                        voiceMono = voiceMono,
                        customBgmMono = customBgmMono,
                        duckTable = duckTable,
                        soundEvents = allSfx,
                        mixConfig = audioMix,
                        outShorts = audioChunkShorts
                    )
                    audioChunkBuf.clear()
                    for (i in 0 until count) {
                        audioChunkBuf.putShort(audioChunkShorts[i])
                    }
                    inBuf.put(audioChunkBytes, 0, count * 2)
                    audioEncoder.queueInputBuffer(inIdx, 0, count * 2, currentAudioTimeUs, 0)
                    audioFrameCursor += count
                }
            }

            while (!audioOutputDone) {
                val outIdx = audioEncoder.dequeueOutputBuffer(aInfo, if (flushAll) 8_000L else 0L)
                when {
                    outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> if (!flushAll) break
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        audioTrackIndex = muxer.addTrack(audioEncoder.outputFormat)
                        maybeStartMuxer()
                    }
                    outIdx >= 0 -> {
                        val outBuf = audioEncoder.getOutputBuffer(outIdx)
                        if (outBuf != null && aInfo.size > 0 && (aInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                            outBuf.position(aInfo.offset)
                            outBuf.limit(aInfo.offset + aInfo.size)
                            val fixed = MediaCodec.BufferInfo().apply {
                                offset = 0
                                size = aInfo.size
                                flags = aInfo.flags
                                presentationTimeUs = aInfo.presentationTimeUs
                            }
                            if (muxerStarted) {
                                muxer.writeSampleData(audioTrackIndex, outBuf, fixed)
                            } else {
                                val copy = ByteArray(aInfo.size)
                                outBuf.get(copy)
                                pendingAudio.add(copy to fixed)
                            }
                        }
                        audioEncoder.releaseOutputBuffer(outIdx, false)
                        if ((aInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            audioOutputDone = true
                            break
                        }
                    }
                }
            }
        }

        fun finish(signalSurfaceEos: Boolean) {
            if (signalSurfaceEos) {
                videoEncoder.signalEndOfInputStream()
            }
            if (!videoOutputDone) drainVideo(endOfStream = true)
            if (!audioOutputDone) streamAudioUpTo(Long.MAX_VALUE, flushAll = true)
            if (muxerStarted) muxer.stop()
        }
    }

    private fun openMuxTarget(fileName: String): MuxTarget {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AutoCutStudio")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            val pfd = uri?.let { context.contentResolver.openFileDescriptor(it, "rw") }
            if (uri != null && pfd != null) {
                return MuxTarget(
                    muxer = MediaMuxer(pfd.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4),
                    directGalleryUri = uri,
                    directPfd = pfd,
                    localFile = null
                )
            }
        }
        val fallback = File(File(context.filesDir, "exports").apply { mkdirs() }, fileName)
        return MuxTarget(
            muxer = MediaMuxer(fallback.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4),
            directGalleryUri = null,
            directPfd = null,
            localFile = fallback
        )
    }

    private fun finalizeMuxTarget(
        target: MuxTarget,
        request: ExportRequest,
        stamp: String,
        totalDurationSec: Float,
        totalFrames: Int,
        onProgress: (Float, Int, Int, String) -> Unit
    ): ExportedVideoItem {
        val sizeBytes: Long = if (target.directGalleryUri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val sz = runCatching { target.directPfd?.statSize ?: 0L }.getOrDefault(0L)
            runCatching { target.directPfd?.close() }
            val done = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
            runCatching { context.contentResolver.update(target.directGalleryUri, done, null, null) }
            sz.coerceAtLeast(1L)
        } else {
            target.localFile?.length() ?: 0L
        }

        onProgress(1f, totalFrames, totalFrames, "সেভ সম্পন্ন হয়েছে!")
        return ExportedVideoItem(
            id = UUID.randomUUID().toString(),
            title = request.title.ifBlank { "AutoCut $stamp" },
            filePath = target.localFile?.absolutePath ?: "",
            contentUri = target.directGalleryUri?.toString(),
            durationSec = totalDurationSec,
            aspectRatioId = request.aspectRatio.id,
            createdAtMs = System.currentTimeMillis(),
            fileSizeBytes = sizeBytes,
            qualityLabel = "${request.quality.shortLabelBn} · ${request.speedMode.fps} FPS"
        )
    }

    private fun cleanupMuxTarget(target: MuxTarget) {
        runCatching { target.directPfd?.close() }
        if (target.directGalleryUri != null) {
            runCatching { context.contentResolver.delete(target.directGalleryUri, null, null) }
        }
        runCatching { target.localFile?.delete() }
    }

    private fun align16(v: Int): Int = ((v + 15) / 16) * 16
}
