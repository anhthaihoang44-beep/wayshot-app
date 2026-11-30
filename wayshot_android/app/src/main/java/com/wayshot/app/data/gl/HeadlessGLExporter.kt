package com.wayshot.app.data.gl

import android.graphics.Bitmap
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES30
import com.wayshot.app.domain.model.BorderType
import com.wayshot.app.domain.model.EditState
import com.wayshot.app.domain.model.Preset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder

object HeadlessGLExporter {

    suspend fun renderFullResolution(
        sourceBitmap: Bitmap,
        state: EditState,
        preset: Preset?
    ): Bitmap = withContext(Dispatchers.Default) {
        val width = sourceBitmap.width
        val height = sourceBitmap.height

        // Khởi tạo EGL 1.4 Headless Context
        val eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        EGL14.eglInitialize(eglDisplay, version, 0, version, 1)

        val configAttribs = intArrayOf(
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT or 0x0040 /* EGL_OPENGL_ES3_BIT */,
            EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
            EGL14.EGL_RED_SIZE, 8,
            EGL14.EGL_GREEN_SIZE, 8,
            EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_NONE
        )

        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        EGL14.eglChooseConfig(eglDisplay, configAttribs, 0, configs, 0, 1, numConfigs, 0)
        val eglConfig = configs[0] ?: error("Không thể tìm thấy EGLConfig phù hợp")

        val contextAttribs = intArrayOf(
            EGL14.EGL_CONTEXT_CLIENT_VERSION, 3,
            EGL14.EGL_NONE
        )
        val eglContext = EGL14.eglCreateContext(eglDisplay, eglConfig, EGL14.EGL_NO_CONTEXT, contextAttribs, 0)

        val pbufferAttribs = intArrayOf(
            EGL14.EGL_WIDTH, 1,
            EGL14.EGL_HEIGHT, 1,
            EGL14.EGL_NONE
        )
        val eglSurface = EGL14.eglCreatePbufferSurface(eglDisplay, eglConfig, pbufferAttribs, 0)
        EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)

        // Tạo Texture ảnh gốc và Framebuffer đích
        val texture = GLTexture()
        texture.loadBitmap(sourceBitmap)

        val fbo = GLFramebuffer(width, height)
        fbo.bind()

        val program = GLShaderProgram(Shaders.VERTEX_SHADER, Shaders.FRAGMENT_SHADER)
        program.use()

        texture.bind(GLES30.GL_TEXTURE0)
        program.setInt("uTexture", 0)
        program.setVec2("uTexelSize", 1.0f / width, 1.0f / height)

        // Set Adjustments
        val adj = state.adjustments
        program.setFloat("uBrightness", adj.brightness / 250.0f)
        program.setFloat("uContrast", 1.0f + adj.contrast / 100.0f)
        program.setFloat("uSaturation", 1.0f + adj.saturation / 100.0f)
        program.setFloat("uWarmth", adj.warmth / 500.0f)
        program.setFloat("uHighlights", adj.highlights / 300.0f)
        program.setFloat("uShadows", adj.shadows / 300.0f)
        program.setFloat("uSharpen", adj.sharpen / 100.0f)

        // Set Preset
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

        // Set Effects (scale tham số theo độ phân giải)
        val fx = state.effects
        program.setFloat("uGrainIntensity", fx.grain / 100.0f)
        program.setFloat("uChromaIntensity", fx.chroma / 100.0f)
        program.setFloat("uVhsIntensity", fx.vhs / 100.0f)

        // Set Border
        val borderTypeInt = when (state.border.type) {
            BorderType.NONE -> 0
            BorderType.POLAROID -> 1
            BorderType.FILM_STRIP -> 2
            BorderType.MINIMAL_WHITE -> 3
            BorderType.MINIMAL_BLACK -> 4
        }
        program.setInt("uBorderType", borderTypeInt)
        program.setFloat("uBorderWidth", state.border.widthPercent)
        program.setFloat("uSplitX", -1.0f)

        // Vertices & TexCoords
        val vertices = floatArrayOf(-1.0f, -1.0f, 1.0f, -1.0f, -1.0f, 1.0f, 1.0f, 1.0f)
        val texCoords = floatArrayOf(0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f)

        val vBuf = ByteBuffer.allocateDirect(vertices.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().put(vertices).apply { position(0) }
        val tBuf = ByteBuffer.allocateDirect(texCoords.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().put(texCoords).apply { position(0) }

        val posLoc = program.getAttribLocation("aPosition")
        val texLoc = program.getAttribLocation("aTexCoord")

        GLES30.glEnableVertexAttribArray(posLoc)
        GLES30.glVertexAttribPointer(posLoc, 2, GLES30.GL_FLOAT, false, 0, vBuf)
        GLES30.glEnableVertexAttribArray(texLoc)
        GLES30.glVertexAttribPointer(texLoc, 2, GLES30.GL_FLOAT, false, 0, tBuf)

        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)

        // Read pixels
        val pixelBuffer = ByteBuffer.allocateDirect(width * height * 4).order(ByteOrder.nativeOrder())
        GLES30.glReadPixels(0, 0, width, height, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, pixelBuffer)
        pixelBuffer.rewind()

        val outputBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        outputBitmap.copyPixelsFromBuffer(pixelBuffer)

        // Clean GL resources
        program.delete()
        fbo.delete()
        texture.delete()

        EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        EGL14.eglDestroySurface(eglDisplay, eglSurface)
        EGL14.eglDestroyContext(eglDisplay, eglContext)
        EGL14.eglTerminate(eglDisplay)

        outputBitmap
    }
}
