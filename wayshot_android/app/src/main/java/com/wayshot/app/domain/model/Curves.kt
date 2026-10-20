package com.wayshot.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CurvePoint(
    val x: Float, // 0.0 to 1.0
    val y: Float  // 0.0 to 1.0
)

@Serializable
data class Curves(
    val rgb: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f)),
    val red: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f)),
    val green: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f)),
    val blue: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f))
) {
    fun isLinear(): Boolean {
        return isChannelLinear(rgb) && isChannelLinear(red) &&
               isChannelLinear(green) && isChannelLinear(blue)
    }

    private fun isChannelLinear(points: List<CurvePoint>): Boolean {
        if (points.size != 2) return false
        return points[0].x == 0f && points[0].y == 0f &&
               points[1].x == 1f && points[1].y == 1f
    }
}
