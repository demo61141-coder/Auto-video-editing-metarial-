package com.example.render

import android.graphics.Bitmap
import android.media.Image

/**
 * Fast Fixed-Point ARGB_8888 to YUV420 (NV12 / I420 / MediaCodec Image) Converter.
 * Used as an automatic zero-allocation fallback whenever a device's GPU EGL Surface encoder
 * is unavailable or rejects COLOR_FormatSurface.
 */
object Yuv420Converter {

    /**
     * Converts [argbPixels] into semi-planar NV12 or planar I420 inside [outYuv] using pure
     * integer bit-shift arithmetic (zero float math, zero per-frame allocations).
     */
    fun argbToYuv420(
        argbPixels: IntArray,
        width: Int,
        height: Int,
        semiPlanar: Boolean,
        outYuv: ByteArray
    ) {
        val frameSize = width * height
        var yIndex = 0
        var uvIndex = frameSize
        var uIndex = frameSize
        var vIndex = frameSize + (frameSize / 4)

        var pixelIndex = 0
        for (j in 0 until height) {
            val isEvenRow = (j and 1) == 0
            for (i in 0 until width) {
                val argb = argbPixels[pixelIndex++]
                val r = (argb ushr 16) and 0xFF
                val g = (argb ushr 8) and 0xFF
                val b = argb and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                outYuv[yIndex++] = y.coerceIn(0, 255).toByte()

                if (isEvenRow && (i and 1) == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    val uByte = u.coerceIn(0, 255).toByte()
                    val vByte = v.coerceIn(0, 255).toByte()
                    if (semiPlanar) {
                        outYuv[uvIndex++] = uByte
                        outYuv[uvIndex++] = vByte
                    } else {
                        outYuv[uIndex++] = uByte
                        outYuv[vIndex++] = vByte
                    }
                }
            }
        }
    }

    /**
     * Writes ARGB bitmap directly into a MediaCodec COLOR_FormatYUV420Flexible [Image],
     * automatically respecting chipset rowStride and pixelStride across all Android vendors.
     */
    fun writeBitmapToMediaCodecImage(
        bitmap: Bitmap,
        pixelScratch: IntArray,
        image: Image
    ) {
        val width = bitmap.width
        val height = bitmap.height
        bitmap.getPixels(pixelScratch, 0, width, 0, 0, width, height)

        val planes = image.planes
        val yBuf = planes[0].buffer
        val uBuf = planes[1].buffer
        val vBuf = planes[2].buffer

        val yRowStride = planes[0].rowStride
        val yPixelStride = planes[0].pixelStride
        val uRowStride = planes[1].rowStride
        val uPixelStride = planes[1].pixelStride
        val vRowStride = planes[2].rowStride
        val vPixelStride = planes[2].pixelStride

        var pIdx = 0
        for (j in 0 until height) {
            val yRowOffset = j * yRowStride
            val isEvenRow = (j and 1) == 0
            val uvRow = j ushr 1
            val uRowOffset = uvRow * uRowStride
            val vRowOffset = uvRow * vRowStride

            for (i in 0 until width) {
                val argb = pixelScratch[pIdx++]
                val r = (argb ushr 16) and 0xFF
                val g = (argb ushr 8) and 0xFF
                val b = argb and 0xFF

                val y = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255).toByte()
                yBuf.put(yRowOffset + i * yPixelStride, y)

                if (isEvenRow && (i and 1) == 0) {
                    val uvCol = i ushr 1
                    val u = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                    val v = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255).toByte()
                    uBuf.put(uRowOffset + uvCol * uPixelStride, u)
                    vBuf.put(vRowOffset + uvCol * vPixelStride, v)
                }
            }
        }
    }
}
