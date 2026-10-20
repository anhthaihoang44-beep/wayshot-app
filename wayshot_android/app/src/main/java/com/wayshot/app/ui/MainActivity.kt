package com.wayshot.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wayshot.app.ui.editor.EditorScreen
import com.wayshot.app.ui.editor.EditorViewModel
import com.wayshot.app.ui.theme.WayShotTheme

class MainActivity : ComponentActivity() {

    private val editorViewModel: EditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            WayShotTheme {
                EditorScreen(viewModel = editorViewModel)
            }
        }
    }
}
