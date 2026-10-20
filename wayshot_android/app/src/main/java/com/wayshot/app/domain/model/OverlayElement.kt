package com.wayshot.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
sealed class OverlayElement {
    abstract val id: String
    abstract val xNormalized: Float // 0f to 1f
    abstract val yNormalized: Float // 0f to 1f
    abstract val scale: Float
    abstract val rotationDegrees: Float
    abstract val zIndex: Int
}

@Serializable
data class TextOverlay(
    override val id: String,
    override val xNormalized: Float = 0.5f,
    override val yNormalized: Float = 0.5f,
    override val scale: Float = 1.0f,
    override val rotationDegrees: Float = 0f,
    override val zIndex: Int = 0,
    val text: String,
    val fontName: String = "Inter",
    val colorHex: String = "#FFFFFF",
    val fontSizeSp: Float = 24f
) : OverlayElement()

@Serializable
data class StickerOverlay(
    override val id: String,
    override val xNormalized: Float = 0.5f,
    override val yNormalized: Float = 0.5f,
    override val scale: Float = 1.0f,
    override val rotationDegrees: Float = 0f,
    override val zIndex: Int = 0,
    val stickerAssetPath: String
) : OverlayElement()
