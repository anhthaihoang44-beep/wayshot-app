package com.wayshot.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ColorMathTest {

    private fun getLuma(r: Float, g: Float, b: Float): Float {
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }

    private fun clamp(v: Float, min: Float = 0f, max: Float = 1f): Float {
        return if (v < min) min else if (v > max) max else v
    }

    private fun lerp(start: Float, stop: Float, amount: Float): Float {
        return start + (stop - start) * amount
    }

    @Test
    fun `test luma calculation matches Rec 709`() {
        val lumaWhite = getLuma(1f, 1f, 1f)
        assertEquals(1.0f, lumaWhite, 0.001f)

        val lumaBlack = getLuma(0f, 0f, 0f)
        assertEquals(0.0f, lumaBlack, 0.001f)

        val lumaGreen = getLuma(0f, 1f, 0f)
        assertEquals(0.7152f, lumaGreen, 0.001f)
    }

    @Test
    fun `test brightness adjustment formula`() {
        val baseR = 0.5f
        val brightnessParam = 25f // b / 250.0 -> +0.10
        val adjustedR = clamp(baseR + brightnessParam / 250.0f)
        assertEquals(0.60f, adjustedR, 0.001f)
    }

    @Test
    fun `test contrast adjustment formula preserves mid-gray`() {
        val midGray = 0.5f
        val contrastParam = 30f // c / 100.0
        val adjustedMid = (midGray - 0.5f) * (1.0f + contrastParam / 100.0f) + 0.5f
        assertEquals(0.5f, adjustedMid, 0.001f)

        val white = 1.0f
        val adjustedWhite = (white - 0.5f) * (1.0f + contrastParam / 100.0f) + 0.5f
        assertTrue(adjustedWhite > 1.0f)
    }

    @Test
    fun `test warmth adjustment increases red and decreases blue`() {
        val baseR = 0.5f
        val baseB = 0.5f
        val warmthParam = 50f // w / 500.0 -> +0.10

        val adjustedR = clamp(baseR + warmthParam / 500.0f)
        val adjustedB = clamp(baseB - warmthParam / 500.0f)

        assertEquals(0.60f, adjustedR, 0.001f)
        assertEquals(0.40f, adjustedB, 0.001f)
    }

    @Test
    fun `test shadows adjustment predominantly affects dark pixels`() {
        val darkPixelLuma = 0.1f
        val lightPixelLuma = 0.9f
        val shadowParam = 60f // / 300.0 -> 0.20

        val darkWeight = (1.0f - darkPixelLuma) * (1.0f - darkPixelLuma)
        val lightWeight = (1.0f - lightPixelLuma) * (1.0f - lightPixelLuma)

        val darkShadowEffect = (shadowParam / 300.0f) * darkWeight
        val lightShadowEffect = (shadowParam / 300.0f) * lightWeight

        assertTrue(darkShadowEffect > lightShadowEffect * 10f)
    }

    @Test
    fun `test preset fade raises dark levels`() {
        val pureBlack = 0.0f
        val fade = 0.12f

        val fadedBlack = pureBlack * (1.0f - fade) + fade
        assertEquals(0.12f, fadedBlack, 0.001f)
    }

    @Test
    fun `test preset intensity blending lerp`() {
        val originalColor = 0.4f
        val presetColor = 0.8f

        // At 0% intensity
        val blended0 = lerp(originalColor, presetColor, 0.0f)
        assertEquals(0.4f, blended0, 0.001f)

        // At 50% intensity
        val blended50 = lerp(originalColor, presetColor, 0.5f)
        assertEquals(0.6f, blended50, 0.001f)

        // At 100% intensity
        val blended100 = lerp(originalColor, presetColor, 1.0f)
        assertEquals(0.8f, blended100, 0.001f)
    }
}
