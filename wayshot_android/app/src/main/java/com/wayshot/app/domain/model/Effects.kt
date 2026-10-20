package com.wayshot.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Effects(
    val grain: Float = 0f,    // 0 to 100
    val dust: Float = 0f,     // 0 to 100
    val leaks: Float = 0f,    // 0 to 100
    val glow: Float = 0f,     // 0 to 100
    val chroma: Float = 0f,   // 0 to 100
    val vhs: Float = 0f       // 0 to 100
) {
    fun hasActiveEffects(): Boolean =
        grain > 0f || dust > 0f || leaks > 0f || glow > 0f || chroma > 0f || vhs > 0f
}
