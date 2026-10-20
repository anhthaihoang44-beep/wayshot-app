package com.wayshot.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Preset(
    val id: String,
    val name: String,
    val category: String, // Vintage, Retro, Film, Minimalist, Indie, Y2K, Modern
    val isPro: Boolean = false,
    val defaultIntensity: Float = 1.0f,
    // Thông số filter toán học khớp prototype web
    val saturation: Float = 0f,
    val contrast: Float = 0f,
    val warmth: Float = 0f,
    val fade: Float = 0f,
    val shadowTint: List<Float> = listOf(0f, 0f, 0f),      // RGB r,g,b in 0f..1f
    val highlightTint: List<Float> = listOf(0f, 0f, 0f),   // RGB r,g,b in 0f..1f
    val grain: Float = 0f,
    val lutFile: String? = null
)
