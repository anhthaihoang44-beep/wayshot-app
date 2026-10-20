package com.wayshot.app.ui.editor

import android.graphics.Bitmap
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.R
import com.wayshot.app.ui.components.AdjustmentsPanel
import com.wayshot.app.ui.components.BorderCropPanel
import com.wayshot.app.ui.components.EffectsPanel
import com.wayshot.app.ui.components.GLPreviewSurface
import com.wayshot.app.ui.components.PresetStrip
import com.wayshot.app.ui.components.ToolNavigationBar
import com.wayshot.app.ui.components.ToolTab
import com.wayshot.app.ui.components.TopActionBar
import com.wayshot.app.ui.export.ExportDialog
import com.wayshot.app.ui.theme.AccentEmerald
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgDark
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextPrimary
import com.wayshot.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedToolTab by remember { mutableStateOf(ToolTab.FILTERS) }
    var isExportDialogOpen by remember { mutableStateOf(false) }

    // Android Photo Picker launcher (PickVisualMedia)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onImageSelected(uri)
        }
    }

    LaunchedEffect(uiState.exportMessage) {
        uiState.exportMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopActionBar(
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                onPickImage = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onCompareChange = { isComparing ->
                    viewModel.setComparingOriginal(isComparing)
                },
                onExportClick = {
                    if (uiState.selectedImageUri != null) {
                        isExportDialogOpen = true
                    } else {
                        Toast.makeText(context, "Vui lòng chọn ảnh trước khi xuất", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        },
        bottomBar = {
            ToolNavigationBar(
                selectedTab = selectedToolTab,
                onTabSelected = { selectedToolTab = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Preview Area (OpenGL ES Preview Surface)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.previewBitmap != null) {
                    GLPreviewSurface(
                        bitmap = uiState.previewBitmap,
                        state = uiState.editState,
                        preset = uiState.selectedPreset,
                        isComparingOriginal = uiState.isComparingOriginal
                    )

                    // Comparing banner indicator
                    if (uiState.isComparingOriginal) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.75f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "ĐANG XEM ẢNH GỐC",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    // Empty state: Tap to choose photo
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(BgSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = AccentPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Text(
                            text = "Chạm để chọn ảnh từ thư viện",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "100% xử lý ảnh an toàn cục bộ trên thiết bị của bạn",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                // Loading overlay while exporting full resolution
                if (uiState.isExporting) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = AccentPrimary)
                            Text(
                                text = uiState.exportMessage ?: stringResource(R.string.exporting),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Bottom Tool Controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgDark)
                    .padding(bottom = 6.dp)
            ) {
                when (selectedToolTab) {
                    ToolTab.FILTERS -> PresetStrip(
                        presets = uiState.presets,
                        selectedPresetId = uiState.editState.selectedPresetId,
                        presetIntensity = uiState.editState.presetIntensity,
                        onSelectPreset = { viewModel.selectPreset(it) },
                        onIntensityChange = { viewModel.setPresetIntensity(it) }
                    )
                    ToolTab.ADJUST -> AdjustmentsPanel(
                        adjustments = uiState.editState.adjustments,
                        onAdjustmentsChange = { viewModel.updateAdjustments(it) }
                    )
                    ToolTab.EFFECTS -> EffectsPanel(
                        effects = uiState.editState.effects,
                        onEffectsChange = { viewModel.updateEffects(it) }
                    )
                    ToolTab.BORDER_CROP -> BorderCropPanel(
                        crop = uiState.editState.crop,
                        border = uiState.editState.border,
                        onCropChange = { viewModel.updateCrop(it) },
                        onBorderChange = { viewModel.updateBorder(it) }
                    )
                }
            }
        }
    }

    // Export Dialog
    ExportDialog(
        isOpen = isExportDialogOpen,
        onDismiss = { isExportDialogOpen = false },
        onConfirmExport = { format, quality, shouldShare ->
            viewModel.exportImage(format, quality) { uri ->
                if (uri != null && shouldShare) {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = if (format == Bitmap.CompressFormat.PNG) "image/png" else "image/jpeg"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ ảnh WayShot"))
                }
            }
        }
    )
}
