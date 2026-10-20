package com.wayshot.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class EditState(
    val crop: CropTransform = CropTransform(),
    val adjustments: Adjustments = Adjustments(),
    val curves: Curves = Curves(),
    val hsl: HslAdjustment = HslAdjustment(),
    val selectedPresetId: String? = null,
    val presetIntensity: Float = 1.0f,
    val effects: Effects = Effects(),
    val border: Border = Border(),
    val overlays: List<OverlayElement> = emptyList()
)

class EditSession(
    initialState: EditState = EditState(),
    private val maxHistoryDepth: Int = 30
) {
    var currentState: EditState = initialState
        private set

    private val undoStack = ArrayDeque<EditState>()
    private val redoStack = ArrayDeque<EditState>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun pushState(newState: EditState) {
        if (newState == currentState) return
        undoStack.addLast(currentState)
        if (undoStack.size > maxHistoryDepth) {
            undoStack.removeFirst()
        }
        redoStack.clear()
        currentState = newState
    }

    fun undo(): Boolean {
        if (!canUndo) return false
        val previousState = undoStack.removeLast()
        redoStack.addLast(currentState)
        currentState = previousState
        return true
    }

    fun redo(): Boolean {
        if (!canRedo) return false
        val nextState = redoStack.removeLast()
        undoStack.addLast(currentState)
        currentState = nextState
        return true
    }

    fun reset() {
        pushState(EditState())
    }
}
