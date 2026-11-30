package com.wayshot.app.ui.editor

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wayshot.app.data.gl.HeadlessGLExporter
import com.wayshot.app.data.image.ImageDecoderHelper
import com.wayshot.app.data.image.MediaStoreSaver
import com.wayshot.app.data.repository.PresetRepositoryImpl
import com.wayshot.app.domain.model.Adjustments
import com.wayshot.app.domain.model.Border
import com.wayshot.app.domain.model.CropTransform
import com.wayshot.app.domain.model.EditSession
import com.wayshot.app.domain.model.EditState
import com.wayshot.app.domain.model.Effects
import com.wayshot.app.domain.model.Preset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditorUiState(
    val selectedImageUri: Uri? = null,
    val previewBitmap: Bitmap? = null,
    val presets: List<Preset> = emptyList(),
    val selectedPreset: Preset? = null,
    val editState: EditState = EditState(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isComparingOriginal: Boolean = false,
    val isExporting: Boolean = false,
    val exportMessage: String? = null,
    val exportedUri: Uri? = null
)

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val presetRepository = PresetRepositoryImpl(application)
    private val editSession = EditSession()

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    init {
        loadPresets()
    }

    private fun loadPresets() {
        viewModelScope.launch {
            val presets = presetRepository.getPresets()
            _uiState.update { it.copy(presets = presets) }
        }
    }

    fun onImageSelected(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedImageUri = uri, isExporting = true, exportMessage = "Loading image...") }
            val bitmap = ImageDecoderHelper.decodeSampledBitmapFromUri(getApplication(), uri)
            if (bitmap == null) {
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        exportMessage = "Cannot open image. Please try again!"
                    )
                }
                return@launch
            }
            editSession.reset()
            _uiState.update {
                it.copy(
                    previewBitmap = bitmap,
                    editState = editSession.currentState,
                    selectedPreset = null,
                    canUndo = editSession.canUndo,
                    canRedo = editSession.canRedo,
                    isExporting = false,
                    exportMessage = null
                )
            }
        }
    }

    fun loadSampleImage(initialPresetId: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, exportMessage = "Loading sample photo...") }
            val sampleBitmap = com.wayshot.app.data.image.SampleImageGenerator.generateAestheticSampleBitmap()
            editSession.reset()
            val initialPreset = if (initialPresetId != null) {
                _uiState.value.presets.find { it.id == initialPresetId }
            } else null

            if (initialPreset != null) {
                val stateWithPreset = editSession.currentState.copy(
                    selectedPresetId = initialPreset.id,
                    presetIntensity = initialPreset.defaultIntensity
                )
                editSession.pushState(stateWithPreset)
            }

            _uiState.update {
                it.copy(
                    selectedImageUri = Uri.parse("content://wayshot.sample/sample.jpg"),
                    previewBitmap = sampleBitmap,
                    editState = editSession.currentState,
                    selectedPreset = initialPreset,
                    canUndo = editSession.canUndo,
                    canRedo = editSession.canRedo,
                    isExporting = false,
                    exportMessage = null
                )
            }
        }
    }

    fun clearImage() {
        editSession.reset()
        _uiState.update {
            it.copy(
                selectedImageUri = null,
                previewBitmap = null,
                selectedPreset = null,
                editState = editSession.currentState,
                canUndo = false,
                canRedo = false,
                isComparingOriginal = false,
                exportMessage = null,
                exportedUri = null
            )
        }
    }

    fun selectPreset(preset: Preset?) {
        val newState = editSession.currentState.copy(
            selectedPresetId = preset?.id,
            presetIntensity = preset?.defaultIntensity ?: 1.0f
        )
        editSession.pushState(newState)
        _uiState.update {
            it.copy(
                editState = newState,
                selectedPreset = preset,
                canUndo = editSession.canUndo,
                canRedo = editSession.canRedo
            )
        }
    }

    fun setPresetIntensity(intensity: Float) {
        val newState = editSession.currentState.copy(presetIntensity = intensity)
        editSession.pushState(newState)
        _uiState.update {
            it.copy(
                editState = newState,
                canUndo = editSession.canUndo,
                canRedo = editSession.canRedo
            )
        }
    }

    fun updateAdjustments(adjustments: Adjustments) {
        val newState = editSession.currentState.copy(adjustments = adjustments)
        editSession.pushState(newState)
        _uiState.update {
            it.copy(
                editState = newState,
                canUndo = editSession.canUndo,
                canRedo = editSession.canRedo
            )
        }
    }

    fun updateEffects(effects: Effects) {
        val newState = editSession.currentState.copy(effects = effects)
        editSession.pushState(newState)
        _uiState.update {
            it.copy(
                editState = newState,
                canUndo = editSession.canUndo,
                canRedo = editSession.canRedo
            )
        }
    }

    fun updateBorder(border: Border) {
        val newState = editSession.currentState.copy(border = border)
        editSession.pushState(newState)
        _uiState.update {
            it.copy(
                editState = newState,
                canUndo = editSession.canUndo,
                canRedo = editSession.canRedo
            )
        }
    }

    fun updateCrop(crop: CropTransform) {
        val newState = editSession.currentState.copy(crop = crop)
        editSession.pushState(newState)
        _uiState.update {
            it.copy(
                editState = newState,
                canUndo = editSession.canUndo,
                canRedo = editSession.canRedo
            )
        }
    }

    fun undo() {
        if (editSession.undo()) {
            val state = editSession.currentState
            val preset = _uiState.value.presets.find { it.id == state.selectedPresetId }
            _uiState.update {
                it.copy(
                    editState = state,
                    selectedPreset = preset,
                    canUndo = editSession.canUndo,
                    canRedo = editSession.canRedo
                )
            }
        }
    }

    fun redo() {
        if (editSession.redo()) {
            val state = editSession.currentState
            val preset = _uiState.value.presets.find { it.id == state.selectedPresetId }
            _uiState.update {
                it.copy(
                    editState = state,
                    selectedPreset = preset,
                    canUndo = editSession.canUndo,
                    canRedo = editSession.canRedo
                )
            }
        }
    }

    fun setComparingOriginal(isComparing: Boolean) {
        _uiState.update { it.copy(isComparingOriginal = isComparing) }
    }

    fun exportImage(
        format: Bitmap.CompressFormat,
        quality: Int,
        onComplete: (Uri?) -> Unit
    ) {
        val uri = _uiState.value.selectedImageUri ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, exportMessage = "Rendering high-resolution image...") }

            try {
                // Decode full resolution image
                val fullBitmap = if (uri.toString().startsWith("content://wayshot.sample")) {
                    com.wayshot.app.data.image.SampleImageGenerator.generateAestheticSampleBitmap(1600, 2000)
                } else {
                    ImageDecoderHelper.decodeFullBitmapFromUri(getApplication(), uri)
                }
                if (fullBitmap == null) {
                    _uiState.update { it.copy(isExporting = false, exportMessage = "Failed to load source image") }
                    onComplete(null)
                    return@launch
                }

                // Render through Headless OpenGL ES FBO
                val renderedBitmap = HeadlessGLExporter.renderFullResolution(
                    sourceBitmap = fullBitmap,
                    state = _uiState.value.editState,
                    preset = _uiState.value.selectedPreset
                )
                fullBitmap.recycle()

                // Save to MediaStore Pictures/WayShot
                val savedUri = MediaStoreSaver.saveImageToGallery(
                    context = getApplication(),
                    bitmap = renderedBitmap,
                    format = format,
                    quality = quality
                )
                renderedBitmap.recycle()

                _uiState.update {
                    it.copy(
                        isExporting = false,
                        exportedUri = savedUri,
                        exportMessage = if (savedUri != null) "Saved successfully to Pictures/WayShot!" else "Failed to save image"
                    )
                }
                onComplete(savedUri)
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isExporting = false, exportMessage = "Export error: ${e.message}") }
                onComplete(null)
            }
        }
    }
}
