package com.wayshot.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Adjustments(
    val brightness: Float = 0f,   // -100 to +100
    val contrast: Float = 0f,     // -100 to +100
    val saturation: Float = 0f,   // -100 to +100
    val sharpen: Float = 0f,      // 0 to 100
    val warmth: Float = 0f,       // -100 to +100
    val highlights: Float = 0f,   // -100 to +100
    val shadows: Float = 0f       // -100 to +100
) {
    fun isDefault(): Boolean =
        brightness == 0f && contrast == 0f && saturation == 0f &&
        sharpen == 0f && warmth == 0f && highlights == 0f && shadows == 0f
}
