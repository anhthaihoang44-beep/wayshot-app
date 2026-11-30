package com.wayshot.app.data.gl

import android.graphics.Bitmap
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import com.wayshot.app.domain.model.BorderType
import com.wayshot.app.domain.model.EditState
import com.wayshot.app.domain.model.Preset
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class WayShotRenderer : GLSurfaceView.Renderer {

    private var shaderProgram: GLShaderProgram? = null
    private val imageTexture = GLTexture()

    private var vertexBuffer: FloatBuffer
    private var texCoordBuffer: FloatBuffer

    private val editStateRef = AtomicReference(EditState())
    private val activePresetRef = AtomicReference<Preset?>(null)
    private val pendingBitmapRef = AtomicReference<Bitmap?>(null)

    // Temporary flag to hold original compare view
    @Volatile
    var isComparingOriginal: Boolean = false

    // Split position: -1.0f = disabled, 0.0f..1.0f = interactive Before/After split line
    @Volatile
    var splitPosition: Float = -1.0f

    init {
        // Fullscreen quad
        val vertices = floatArrayOf(
            -1.0f, -1.0f,
             1.0f, -1.0f,
            -1.0f,  1.0f,
             1.0f,  1.0f
        )
        // Texture coords (inverted Y for OpenGL)
        val texCoords = floatArrayOf(
            0.0f, 1.0f,
            1.0f, 1.0f,
            0.0f, 0.0f,
            1.0f, 0.0f
        )

        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(vertices)
                position(0)
            }

        texCoordBuffer = ByteBuffer.allocateDirect(texCoords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(texCoords)
                position(0)
            }
    }

    fun setImageBitmap(bitmap: Bitmap) {
        pendingBitmapRef.set(bitmap)
    }

    fun updateState(state: EditState, preset: Preset?) {
        editStateRef.set(state)
        activePresetRef.set(preset)
    }

    private var surfaceWidth: Int = 0
    private var surfaceHeight: Int = 0

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.04f, 0.05f, 0.08f, 1.0f)
        shaderProgram = GLShaderProgram(Shaders.VERTEX_SHADER, Shaders.FRAGMENT_SHADER)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        surfaceWidth = width
        surfaceHeight = height
    }

    override fun onDrawFrame(gl: GL10?) {
        // Upload pending bitmap if available
        val pendingBitmap = pendingBitmapRef.getAndSet(null)
        if (pendingBitmap != null && !pendingBitmap.isRecycled) {
            imageTexture.loadBitmap(pendingBitmap)
            pendingBitmap.recycle()
        }

        // Clear entire surface view
        if (surfaceWidth > 0 && surfaceHeight > 0) {
            GLES30.glViewport(0, 0, surfaceWidth, surfaceHeight)
        }
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT)

        if (imageTexture.textureId == 0 || surfaceWidth <= 0 || surfaceHeight <= 0) return
        val program = shaderProgram ?: return

        // Compute aspect-ratio-preserving fitCenter viewport
        val imgW = imageTexture.width.toFloat()
        val imgH = imageTexture.height.toFloat()
        if (imgW <= 0f || imgH <= 0f) return

        val imageAspect = imgW / imgH
        val surfaceAspect = surfaceWidth.toFloat() / surfaceHeight.toFloat()

        val viewW: Int
        val viewH: Int
        if (imageAspect > surfaceAspect) {
            // Image is wider than surface: fit width
            viewW = surfaceWidth
            viewH = (surfaceWidth / imageAspect).toInt().coerceAtLeast(1)
        } else {
            // Image is taller than surface: fit height
            viewH = surfaceHeight
            viewW = (surfaceHeight * imageAspect).toInt().coerceAtLeast(1)
        }
        val viewX = (surfaceWidth - viewW) / 2
        val viewY = (surfaceHeight - viewH) / 2

        // Set viewport to the exact aspect ratio of the photo
        GLES30.glViewport(viewX, viewY, viewW, viewH)

        program.use()

        // Bind image texture
        imageTexture.bind(GLES30.GL_TEXTURE0)
        program.setInt("uTexture", 0)
        program.setVec2("uTexelSize", 1.0f / imageTexture.width, 1.0f / imageTexture.height)

        val state = editStateRef.get()
        val preset = activePresetRef.get()

        if (isComparingOriginal) {
            // Hiển thị ảnh gốc: tắt toàn bộ adjustments, preset và effects
            program.setFloat("uBrightness", 0f)
            program.setFloat("uContrast", 1.0f)
            program.setFloat("uSaturation", 1.0f)
            program.setFloat("uWarmth", 0f)
            program.setFloat("uHighlights", 0f)
            program.setFloat("uShadows", 0f)
            program.setFloat("uSharpen", 0f)
            program.setInt("uHasPreset", 0)
            program.setFloat("uGrainIntensity", 0f)
            program.setFloat("uChromaIntensity", 0f)
            program.setFloat("uVhsIntensity", 0f)
            program.setInt("uBorderType", 0)
            program.setFloat("uBorderWidth", 0f)
            program.setFloat("uSplitX", -1.0f)
        } else {
            // Adjustments
            val adj = state.adjustments
            program.setFloat("uBrightness", adj.brightness / 250.0f)
            program.setFloat("uContrast", 1.0f + adj.contrast / 100.0f)
            program.setFloat("uSaturation", 1.0f + adj.saturation / 100.0f)
            program.setFloat("uWarmth", adj.warmth / 500.0f)
            program.setFloat("uHighlights", adj.highlights / 300.0f)
            program.setFloat("uShadows", adj.shadows / 300.0f)
            program.setFloat("uSharpen", adj.sharpen / 100.0f)
            program.setFloat("uSplitX", splitPosition)

            // Preset
            if (preset != null && state.presetIntensity > 0.001f) {
                program.setInt("uHasPreset", 1)
                program.setFloat("uPresetIntensity", state.presetIntensity)
                program.setFloat("uPresetSaturation", preset.saturation)
                program.setFloat("uPresetContrast", preset.contrast)
                program.setFloat("uPresetWarmth", preset.warmth)
                program.setFloat("uPresetFade", preset.fade)
                program.setVec3(
                    "uPresetShadowTint",
                    preset.shadowTint.getOrElse(0) { 0f },
                    preset.shadowTint.getOrElse(1) { 0f },
                    preset.shadowTint.getOrElse(2) { 0f }
                )
                program.setVec3(
                    "uPresetHighlightTint",
                    preset.highlightTint.getOrElse(0) { 0f },
                    preset.highlightTint.getOrElse(1) { 0f },
                    preset.highlightTint.getOrElse(2) { 0f }
                )
                program.setFloat("uPresetGrain", preset.grain)
            } else {
                program.setInt("uHasPreset", 0)
            }

            // Effects
            val fx = state.effects
            program.setFloat("uGrainIntensity", fx.grain / 100.0f)
            program.setFloat("uChromaIntensity", fx.chroma / 100.0f)
            program.setFloat("uVhsIntensity", fx.vhs / 100.0f)

            // Border
            val borderTypeInt = when (state.border.type) {
                BorderType.NONE -> 0
                BorderType.POLAROID -> 1
                BorderType.FILM_STRIP -> 2
                BorderType.MINIMAL_WHITE -> 3
                BorderType.MINIMAL_BLACK -> 4
            }
            program.setInt("uBorderType", borderTypeInt)
            program.setFloat("uBorderWidth", state.border.widthPercent)
        }

        // Draw quad
        val posLoc = program.getAttribLocation("aPosition")
        val texLoc = program.getAttribLocation("aTexCoord")

        GLES30.glEnableVertexAttribArray(posLoc)
        GLES30.glVertexAttribPointer(posLoc, 2, GLES30.GL_FLOAT, false, 0, vertexBuffer)

        GLES30.glEnableVertexAttribArray(texLoc)
        GLES30.glVertexAttribPointer(texLoc, 2, GLES30.GL_FLOAT, false, 0, texCoordBuffer)

        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)

        GLES30.glDisableVertexAttribArray(posLoc)
        GLES30.glDisableVertexAttribArray(texLoc)
    }

    fun release() {
        imageTexture.delete()
        shaderProgram?.delete()
        shaderProgram = null
    }
}
