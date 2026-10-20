package com.wayshot.app.ui.components

import android.graphics.Bitmap
import android.opengl.GLSurfaceView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.wayshot.app.data.gl.WayShotRenderer
import com.wayshot.app.domain.model.EditState
import com.wayshot.app.domain.model.Preset

@Composable
fun GLPreviewSurface(
    bitmap: Bitmap?,
    state: EditState,
    preset: Preset?,
    isComparingOriginal: Boolean,
    modifier: Modifier = Modifier
) {
    val renderer = remember { WayShotRenderer() }

    // Cập nhật bitmap khi có ảnh mới
    LaunchedEffect(bitmap) {
        if (bitmap != null) {
            renderer.setImageBitmap(bitmap)
        }
    }

    // Cập nhật state và trigger render
    LaunchedEffect(state, preset, isComparingOriginal) {
        renderer.isComparingOriginal = isComparingOriginal
        renderer.updateState(state, preset)
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            GLSurfaceView(context).apply {
                setEGLContextClientVersion(3)
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY // Giữ 60fps mượt mà khi tương tác
            }
        },
        update = { glView ->
            renderer.isComparingOriginal = isComparingOriginal
            renderer.updateState(state, preset)
            glView.requestRender()
        }
    )

    DisposableEffect(Unit) {
        onDispose {
            renderer.release()
        }
    }
}
