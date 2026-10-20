package com.wayshot.app

import com.wayshot.app.domain.model.Adjustments
import com.wayshot.app.domain.model.EditSession
import com.wayshot.app.domain.model.EditState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditSessionTest {

    @Test
    fun `test initial state cannot undo or redo`() {
        val session = EditSession()
        assertFalse(session.canUndo)
        assertFalse(session.canRedo)
        assertEquals(0f, session.currentState.adjustments.brightness, 0.001f)
    }

    @Test
    fun `test pushState enables undo and clears redo`() {
        val session = EditSession()
        val newState = EditState(adjustments = Adjustments(brightness = 25f))

        session.pushState(newState)

        assertTrue(session.canUndo)
        assertFalse(session.canRedo)
        assertEquals(25f, session.currentState.adjustments.brightness, 0.001f)
    }

    @Test
    fun `test undo and redo flow`() {
        val session = EditSession()
        val state1 = EditState(adjustments = Adjustments(brightness = 10f))
        val state2 = EditState(adjustments = Adjustments(brightness = 20f))

        session.pushState(state1)
        session.pushState(state2)

        assertEquals(20f, session.currentState.adjustments.brightness, 0.001f)

        // Undo 1 step
        val undoSuccess1 = session.undo()
        assertTrue(undoSuccess1)
        assertEquals(10f, session.currentState.adjustments.brightness, 0.001f)
        assertTrue(session.canRedo)

        // Undo to initial
        val undoSuccess2 = session.undo()
        assertTrue(undoSuccess2)
        assertEquals(0f, session.currentState.adjustments.brightness, 0.001f)
        assertFalse(session.canUndo)

        // Redo 1 step
        val redoSuccess1 = session.redo()
        assertTrue(redoSuccess1)
        assertEquals(10f, session.currentState.adjustments.brightness, 0.001f)

        // Redo to latest
        val redoSuccess2 = session.redo()
        assertTrue(redoSuccess2)
        assertEquals(20f, session.currentState.adjustments.brightness, 0.001f)
        assertFalse(session.canRedo)
    }

    @Test
    fun `test max history depth limits stack size`() {
        val maxDepth = 5
        val session = EditSession(maxHistoryDepth = maxDepth)

        for (i in 1..10) {
            session.pushState(EditState(adjustments = Adjustments(brightness = i.toFloat())))
        }

        assertEquals(10f, session.currentState.adjustments.brightness, 0.001f)

        var undoCount = 0
        while (session.canUndo) {
            session.undo()
            undoCount++
        }

        assertEquals(maxDepth, undoCount)
    }
}
