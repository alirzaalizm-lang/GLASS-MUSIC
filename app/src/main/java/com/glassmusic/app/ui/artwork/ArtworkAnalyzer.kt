package com.glassmusic.app.ui.artwork

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class AlbumPalette(
    val primary: Long,
    val secondary: Long,
    val accent: Long,
) {
    companion object {
        val DEFAULT = AlbumPalette(
            primary = 0xFF7DD3FC,
            secondary = 0xFFC084FC,
            accent = 0xFF76C7FF,
        )
    }
}

object ArtworkAnalyzer {
    fun extractPalette(bitmap: Bitmap): AlbumPalette {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return AlbumPalette.DEFAULT
        val sampleW = min(width, 56)
        val sampleH = min(height, 56)
        val scaled = Bitmap.createScaledBitmap(bitmap, sampleW, sampleH, true)
        val pixels = IntArray(sampleW * sampleH)
        scaled.getPixels(pixels, 0, sampleW, 0, 0, sampleW, sampleH)
        if (scaled !== bitmap) scaled.recycle()
        return extractFromPixels(pixels) ?: AlbumPalette.DEFAULT
    }

    fun extractFromPixels(pixels: IntArray, bins: Int = 4): AlbumPalette? {
        if (pixels.isEmpty()) return null
        val bucketCount = bins * bins * bins
        val sums = LongArray(bucketCount)
        val counts = IntArray(bucketCount)
        val reds = DoubleArray(bucketCount)
        val greens = DoubleArray(bucketCount)
        val blues = DoubleArray(bucketCount)
        for (pixel in pixels) {
            val a = (pixel ushr 24) and 0xFF
            if (a < 40) continue
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            val maxC = max(r, max(g, b))
            val minC = min(r, min(g, b))
            val saturation = if (maxC == 0) 0 else (maxC - minC) * 100 / maxC
            val weight = (30L + saturation) * (30L + maxC) / 4L
            val rb = (r * bins / 256).coerceIn(0, bins - 1)
            val gb = (g * bins / 256).coerceIn(0, bins - 1)
            val bb = (b * bins / 256).coerceIn(0, bins - 1)
            val index = (rb * bins + gb) * bins + bb
            sums[index] += weight
            counts[index]++
            reds[index] += r.toDouble()
            greens[index] += g.toDouble()
            blues[index] += b.toDouble()
        }
        val sorted = (0 until bucketCount)
            .filter { counts[it] > 0 }
            .sortedByDescending { sums[it] }
        if (sorted.isEmpty()) return null
        fun colorOf(index: Int): Long {
            val c = counts[index].coerceAtLeast(1)
            val r = (reds[index] / c).toInt().coerceIn(0, 255)
            val g = (greens[index] / c).toInt().coerceIn(0, 255)
            val b = (blues[index] / c).toInt().coerceIn(0, 255)
            return 0xFF000000L or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
        }
        val primaryIndex = sorted.first()
        val primary = colorOf(primaryIndex)
        val secondaryIndex = sorted.firstOrNull { it != primaryIndex && colorDistance(colorOf(it), primary) > 60 }
            ?: sorted.getOrNull(1) ?: primaryIndex
        val secondary = colorOf(secondaryIndex)
        val accent = blend(primary, secondary, 0.5f)
        return AlbumPalette(primary = primary, secondary = secondary, accent = accent)
    }

    private fun colorDistance(a: Long, b: Long): Int {
        val ar = ((a shr 16) and 0xFF).toInt()
        val ag = ((a shr 8) and 0xFF).toInt()
        val ab = (a and 0xFF).toInt()
        val br = ((b shr 16) and 0xFF).toInt()
        val bg = ((b shr 8) and 0xFF).toInt()
        val bb = (b and 0xFF).toInt()
        return abs(ar - br) + abs(ag - bg) + abs(ab - bb)
    }

    private fun blend(a: Long, b: Long, ratio: Float): Long {
        val ar = ((a shr 16) and 0xFF).toInt()
        val ag = ((a shr 8) and 0xFF).toInt()
        val ab = (a and 0xFF).toInt()
        val br = ((b shr 16) and 0xFF).toInt()
        val bg = ((b shr 8) and 0xFF).toInt()
        val bb = (b and 0xFF).toInt()
        val r = (ar * (1 - ratio) + br * ratio).toInt().coerceIn(0, 255)
        val g = (ag * (1 - ratio) + bg * ratio).toInt().coerceIn(0, 255)
        val bl = (ab * (1 - ratio) + bb * ratio).toInt().coerceIn(0, 255)
        return 0xFF000000L or (r.toLong() shl 16) or (g.toLong() shl 8) or bl.toLong()
    }
}
