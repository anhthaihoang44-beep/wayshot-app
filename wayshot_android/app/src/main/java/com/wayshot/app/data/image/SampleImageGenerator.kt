package com.wayshot.app.data.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader

object SampleImageGenerator {

    fun generateAestheticSampleBitmap(width: Int = 1080, height: Int = 1350): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1. Sky Gradient: Deep twilight violet to warm sunset coral
        val skyShader = LinearGradient(
            0f, 0f, 0f, height * 0.75f,
            intArrayOf(
                Color.rgb(36, 42, 74),    // Twilight Navy
                Color.rgb(108, 63, 114),   // Dusk Purple
                Color.rgb(209, 98, 107),   // Coral Pink
                Color.rgb(243, 168, 112),  // Sunset Peach
                Color.rgb(253, 230, 138)   // Golden Warm Horizon
            ),
            floatArrayOf(0.0f, 0.35f, 0.60f, 0.85f, 1.0f),
            Shader.TileMode.CLAMP
        )
        paint.shader = skyShader
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // 2. Soft Ambient Golden Sun Glow
        paint.shader = RadialGradient(
            width * 0.5f, height * 0.52f, width * 0.45f,
            intArrayOf(
                Color.argb(230, 255, 245, 205),
                Color.argb(120, 255, 175, 90),
                Color.argb(0, 240, 120, 80)
            ),
            floatArrayOf(0.0f, 0.45f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(width * 0.5f, height * 0.52f, width * 0.45f, paint)

        // 3. Crisp Sun Core
        paint.shader = null
        paint.color = Color.rgb(255, 252, 235)
        canvas.drawCircle(width * 0.5f, height * 0.52f, width * 0.11f, paint)

        // 4. Distant Mist Layer
        paint.shader = LinearGradient(
            0f, height * 0.55f, 0f, height * 0.72f,
            Color.argb(0, 253, 230, 138),
            Color.argb(140, 243, 168, 112),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, height * 0.55f, width.toFloat(), height * 0.72f, paint)

        // 5. Layer 1: Distant Mountain Silhouette
        val mountainPath1 = Path().apply {
            moveTo(0f, height * 0.65f)
            lineTo(width * 0.22f, height * 0.58f)
            lineTo(width * 0.45f, height * 0.63f)
            lineTo(width * 0.72f, height * 0.57f)
            lineTo(width.toFloat(), height * 0.64f)
            lineTo(width.toFloat(), height.toFloat())
            lineTo(0f, height.toFloat())
            close()
        }
        paint.shader = LinearGradient(
            0f, height * 0.57f, 0f, height.toFloat(),
            Color.rgb(102, 58, 88),
            Color.rgb(65, 38, 62),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(mountainPath1, paint)

        // 6. Layer 2: Foreground Hill Silhouette
        val mountainPath2 = Path().apply {
            moveTo(0f, height * 0.74f)
            cubicTo(
                width * 0.3f, height * 0.68f,
                width * 0.5f, height * 0.78f,
                width.toFloat(), height * 0.72f
            )
            lineTo(width.toFloat(), height.toFloat())
            lineTo(0f, height.toFloat())
            close()
        }
        paint.shader = LinearGradient(
            0f, height * 0.68f, 0f, height.toFloat(),
            Color.rgb(42, 25, 48),
            Color.rgb(20, 12, 25),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(mountainPath2, paint)

        // 7. Minimalist Pines Silhouettes on the Foreground Ridge
        paint.shader = null
        paint.color = Color.rgb(22, 14, 28)
        val treePositions = listOf(0.12f, 0.16f, 0.22f, 0.26f, 0.82f, 0.88f)
        for (treeXRel in treePositions) {
            val treeX = width * treeXRel
            val treeBaseY = height * 0.76f
            val treeHeight = height * 0.07f
            val treePath = Path().apply {
                moveTo(treeX, treeBaseY - treeHeight)
                lineTo(treeX + width * 0.022f, treeBaseY)
                lineTo(treeX - width * 0.022f, treeBaseY)
                close()
            }
            canvas.drawPath(treePath, paint)
        }

        return bitmap
    }
}
