package com.wayshot.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class HslBand {
    RED, ORANGE, YELLOW, GREEN, AQUA, BLUE, PURPLE, MAGENTA
}

@Serializable
data class HslChannel(
    val hue: Float = 0f,        // -180 to +180
    val saturation: Float = 0f, // -100 to +100
    val luminance: Float = 0f   // -100 to +100
)

@Serializable
data class HslAdjustment(
    val bands: Map<HslBand, HslChannel> = HslBand.values().associateWith { HslChannel() }
) {
    fun isDefault(): Boolean {
        return bands.values.all { it.hue == 0f && it.saturation == 0f && it.luminance == 0f }
    }
}
