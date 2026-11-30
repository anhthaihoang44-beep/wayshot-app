package com.wayshot.app.ui.editor

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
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
import com.wayshot.app.ui.theme.BgCanvas
import com.wayshot.app.ui.theme.BgDark
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.BorderSubtle
import com.wayshot.app.ui.theme.BrandGradient
import com.wayshot.app.ui.theme.CherryPrimary
import com.wayshot.app.ui.theme.RetroOrange
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextPrimary
import com.wayshot.app.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedToolTab by remember { mutableStateOf(ToolTab.FILTERS) }
    var isExportDialogOpen by remember { mutableStateOf(false) }
    var isSplitActive by remember { mutableStateOf(false) }
    var splitPosition by remember { mutableFloatStateOf(0.5f) }

    // Android Photo Picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onImageSelected(uri)
        }
    }

    // Camera capture launcher with persistent state across process death
    var cameraImageUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var cameraFilePath by rememberSaveable { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val savedUri = cameraImageUriString?.let { Uri.parse(it) }
        val filePath = cameraFilePath
        val fileHasData = filePath?.let { File(it).run { exists() && length() > 0 } } == true

        if ((result.resultCode == Activity.RESULT_OK || fileHasData) && savedUri != null) {
            viewModel.onImageSelected(savedUri)
        } else if (result.resultCode != Activity.RESULT_CANCELED) {
            Toast.makeText(context, "Could not capture photo. Please try again!", Toast.LENGTH_SHORT).show()
        }
    }

    // Helper: build and launch the actual camera intent
    fun launchCamera() {
        try {
            val storageDir = File(context.externalCacheDir ?: context.cacheDir, "captures").also { it.mkdirs() }
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val photoFile = File(storageDir, "IMG_${timeStamp}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            cameraImageUriString = uri.toString()
            cameraFilePath = photoFile.absolutePath

            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(MediaStore.EXTRA_OUTPUT, uri)
                clipData = ClipData.newRawUri("Photo", uri)
                addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            // Explicitly grant URI permission to all camera apps that can handle the intent
            val resInfoList = context.packageManager.queryIntentActivities(
                intent,
                PackageManager.MATCH_DEFAULT_ONLY
            )
            for (resolveInfo in resInfoList) {
                val packageName = resolveInfo.activityInfo.packageName
                context.grantUriPermission(
                    packageName,
                    uri,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            cameraLauncher.launch(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Camera error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // Runtime CAMERA permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(context, "Camera permission required to take photos", Toast.LENGTH_LONG).show()
        }
    }

    val onTakePhotoRequest = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            launchCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Handle system back button to exit editor gracefully to home
    BackHandler(enabled = uiState.previewBitmap != null) {
        viewModel.clearImage()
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
                hasImage = uiState.previewBitmap != null,
                isSplitActive = isSplitActive,
                onCloseImage = { viewModel.clearImage() },
                onPickImage = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onTakePhoto = onTakePhotoRequest,
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onToggleSplit = {
                    isSplitActive = !isSplitActive
                    if (isSplitActive) splitPosition = 0.5f
                },
                onCompareChange = { isComparing ->
                    viewModel.setComparingOriginal(isComparing)
                },
                onExportClick = {
                    if (uiState.selectedImageUri != null) {
                        isExportDialogOpen = true
                    } else {
                        Toast.makeText(context, "Please select or take a photo before exporting", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        },
        bottomBar = {
            if (uiState.previewBitmap != null) {
                ToolNavigationBar(
                    selectedTab = selectedToolTab,
                    onTabSelected = { selectedToolTab = it }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.previewBitmap != null) {
                // Main Preview Area (OpenGL ES Preview Surface)
                // Lock GL surface size with bitmap's aspect ratio so it NEVER resizes
                // when PresetStrip slider appears/disappears → fixes CAMS distortion
                val bitmapAspect = remember(uiState.previewBitmap) {
                    uiState.previewBitmap!!.width.toFloat() / uiState.previewBitmap!!.height.toFloat()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(BgCanvas),
                    contentAlignment = Alignment.Center
                ) {
                    // Aspect-ratio-locked inner box — GL surface never resizes
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(bitmapAspect)
                    ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val canvasWidth = constraints.maxWidth.toFloat()

                        // OpenGL Surface
                        GLPreviewSurface(
                            bitmap = uiState.previewBitmap,
                            state = uiState.editState,
                            preset = uiState.selectedPreset,
                            isComparingOriginal = uiState.isComparingOriginal,
                            splitPosition = if (isSplitActive) splitPosition else -1.0f
                        )

                        // Interactive Draggable Split Divider Line & Handle
                        if (isSplitActive && !uiState.isComparingOriginal) {
                            val canvasHeight = constraints.maxHeight.toFloat()
                            val density = LocalDensity.current
                            val handleSizeDp = 38.dp
                            val handleRadiusPx = with(density) { (handleSizeDp / 2).toPx() }
                            val splitX = splitPosition * canvasWidth

                            // Full screen drag detector for split slider
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            val newPos = (splitPosition + dragAmount.x / canvasWidth)
                                                .coerceIn(0.02f, 0.98f)
                                            splitPosition = newPos
                                        }
                                    }
                            )

                            // Vertical crisp white divider line (exactly centered at splitX)
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(2.dp)
                                    .offset {
                                        IntOffset(
                                            x = (splitX - with(density) { 1.dp.toPx() }).roundToInt(),
                                            y = 0
                                        )
                                    }
                                    .background(Color.White)
                            )

                            // Floating Before / After Badges
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black.copy(alpha = 0.75f))
                                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "AFTER",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp,
                                        color = CherryPrimary
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black.copy(alpha = 0.75f))
                                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "BEFORE",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            // Draggable Center Handle on the divider (exact subpixel center)
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = (splitX - handleRadiusPx).roundToInt(),
                                            y = ((canvasHeight - with(density) { handleSizeDp.toPx() }) / 2f).roundToInt()
                                        )
                                    }
                                    .size(handleSizeDp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.5.dp, CherryPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = "Drag to compare",
                                    tint = Color.Black,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Comparing RAW indicator
                        if (uiState.isComparingOriginal) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 16.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.Black.copy(alpha = 0.85f))
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(CherryPrimary)
                                    )
                                    Text(
                                        text = "VIEWING RAW ORIGINAL",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Retro LED Date Stamp Simulation in Bottom Right
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 12.dp)
                        ) {
                            Text(
                                text = "'26 10 21",
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = RetroOrange.copy(alpha = 0.85f),
                                letterSpacing = 2.sp
                            )
                        }
                    }

                    // Loading overlay while exporting full resolution
                    if (uiState.isExporting) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.75f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = CherryPrimary,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    text = uiState.exportMessage ?: stringResource(R.string.exporting),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                    } // end aspectRatio inner box
                } // end outer weight(1f) Box

                // Bottom Tool Controls (Only shown during photo editing)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BgDark)
                        .padding(vertical = 4.dp)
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
            } else {
                // Dedicated Studio Home Mode when no photo is loaded
                StudioHomeScreen(
                    presets = uiState.presets,
                    isExporting = uiState.isExporting,
                    exportMessage = uiState.exportMessage,
                    onTakePhoto = onTakePhotoRequest,
                    onPickImage = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onTrySample = { presetId: String? ->
                        viewModel.loadSampleImage(presetId)
                    }
                )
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
                    context.startActivity(Intent.createChooser(shareIntent, "Share WayShot Photo"))
                }
            }
        }
    )
}

@Composable
fun StudioHomeScreen(
    presets: List<com.wayshot.app.domain.model.Preset>,
    isExporting: Boolean,
    exportMessage: String?,
    onTakePhoto: () -> Unit,
    onPickImage: () -> Unit,
    onTrySample: (presetId: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Intro Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(BgSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(26.dp))
                    .padding(22.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(BrandGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Aesthetic DigiCam & Film",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Shoot & create 35mm film tones, Y2K digicam & vintage aesthetics",
                            fontSize = 12.5.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // Primary Action 1: Take Photo with Camera
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BrandGradient)
                    .clickable(onClick = onTakePhoto)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Take Photo",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Shoot live with retro camera tones",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Primary Action 2: Choose from Gallery
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BgSurfaceElevated)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                    .clickable(onClick = onPickImage)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(BgSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = CherryPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Open from Gallery",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Choose existing photo to grade & add effects",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Quick Action: Try aesthetic sample shot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(BgSurfaceElevated.copy(alpha = 0.6f))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .clickable { onTrySample(null) }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = CherryPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "✨ Try with aesthetic sample photo",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
            }

            // Featured Cameras / Presets Showcase Section
            if (presets.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FEATURED FILM TONES & AESTHETICS",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "${presets.size} Cams",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CherryPrimary
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(presets) { preset ->
                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BgSurfaceElevated)
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                                    .clickable { onTrySample(preset.id) }
                                    .padding(12.dp)
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(BrandGradient),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = preset.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = preset.category,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Privacy guarantee badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "100% on-device GPU processing • Completely private",
                    fontSize = 11.5.sp,
                    color = TextMuted
                )
            }
        }

        // Loading overlay
        if (isExporting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = CherryPrimary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(38.dp)
                    )
                    Text(
                        text = exportMessage ?: "Processing...",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
