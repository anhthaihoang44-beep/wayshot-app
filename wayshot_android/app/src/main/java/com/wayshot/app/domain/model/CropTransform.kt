package com.wayshot.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AspectRatio(val ratio: Float?, val label: String) {
    ORIGINAL(null, "Original"),
    RATIO_1_1(1.0f, "1:1"),
    RATIO_4_5(4f / 5f, "4:5"),
    RATIO_3_4(3f / 4f, "3:4"),
    RATIO_9_16(9f / 16f, "9:16"),
    RATIO_16_9(16f / 9f, "16:9"),
    RATIO_FACEBOOK(1.91f, "1.91:1")
}

@Serializable
data class CropTransform(
    val aspectRatio: AspectRatio = AspectRatio.ORIGINAL,
    val rotationDegrees: Int = 0, // 0, 90, 180, 270
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false
) {
    fun isDefault(): Boolean =
        aspectRatio == AspectRatio.ORIGINAL && rotationDegrees == 0 &&
        !flipHorizontal && !flipVertical
}

@Serializable
enum class BorderType(val label: String) {
    NONE("None"),
    POLAROID("Polaroid"),
    FILM_STRIP("Film Strip"),
    MINIMAL_WHITE("White Frame"),
    MINIMAL_BLACK("Black Frame")
}

@Serializable
data class Border(
    val type: BorderType = BorderType.NONE,
    val widthPercent: Float = 0.05f // 0f to 0.2f
)
