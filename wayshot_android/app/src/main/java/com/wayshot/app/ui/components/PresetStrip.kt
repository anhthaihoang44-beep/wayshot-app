package com.wayshot.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.R
import com.wayshot.app.domain.model.Preset
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.BorderSubtle
import com.wayshot.app.ui.theme.CherryPrimary
import com.wayshot.app.ui.theme.ProBadgeGradient
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextPrimary
import com.wayshot.app.ui.theme.TextSecondary

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PresetStrip(
    presets: List<Preset>,
    selectedPresetId: String?,
    presetIntensity: Float,
    onSelectPreset: (Preset?) -> Unit,
    onIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<String?>("All") }
    val categories = remember(presets) {
        listOf("All") + presets.map { it.category }.distinct()
    }

    val filteredPresets = remember(presets, selectedCategory) {
        if (selectedCategory == "All" || selectedCategory == null) presets
        else presets.filter { it.category == selectedCategory }
    }

    CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Intensity slider when cam is selected
        androidx.compose.animation.AnimatedVisibility(
            visible = selectedPresetId != null,
            enter = androidx.compose.animation.expandVertically() + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.shrinkVertically() + androidx.compose.animation.fadeOut()
        ) {
            AestheticSlider(
                label = stringResource(R.string.filter_intensity),
                value = presetIntensity,
                onValueChange = onIntensityChange,
                valueRange = 0f..1.0f,
                defaultValue = 1.0f,
                isPercentage = true
            )
        }

        // Category Pills
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val isSelected = cat == selectedCategory
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) CherryPrimary else BgSurfaceElevated,
                    label = "chipBg"
                )
                val chipTextTint by animateColorAsState(
                    targetValue = if (isSelected) Color.White else TextSecondary,
                    label = "chipText"
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(chipBg)
                        .border(
                            1.dp,
                            if (isSelected) CherryPrimary else BorderSubtle,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = chipTextTint
                    )
                }
            }
        }

        // Vintage Cams horizontal list
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // "Original" item
            item {
                val isNoneSelected = selectedPresetId == null
                PresetCard(
                    id = "none",
                    name = "Original",
                    isPro = false,
                    isSelected = isNoneSelected,
                    gradient = Brush.linearGradient(
                        listOf(Color(0xFF222634), Color(0xFF141722))
                    ),
                    onClick = { onSelectPreset(null) }
                )
            }

            items(filteredPresets) { preset ->
                val isSelected = preset.id == selectedPresetId
                PresetCard(
                    id = preset.id,
                    name = preset.name,
                    isPro = preset.isPro,
                    isSelected = isSelected,
                    gradient = getCamGradient(preset.id),
                    onClick = { onSelectPreset(preset) }
                )
            }
        }
    }
    } // end CompositionLocalProvider
}

@Composable
private fun PresetCard(
    id: String,
    name: String,
    isPro: Boolean,
    isSelected: Boolean,
    gradient: Brush,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) CherryPrimary else BorderSubtle,
        label = "presetBorder"
    )

    Box(
        modifier = Modifier
            .width(88.dp)
            .height(116.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) BgSurfaceElevated else BgSurface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.matchParentSize()
        ) {
            // Top tag: Checkmark indicator or PRO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(CherryPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                } else {
                    Box(modifier = Modifier.size(1.dp))
                }

                if (isPro) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ProBadgeGradient)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "PRO",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }
                }
            }

            // Camera lens simulation preview
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(gradient)
                    .border(1.5.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (id == "none") {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Name
            Text(
                text = name,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) TextPrimary else TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

private fun getCamGradient(presetId: String): Brush {
    return when (presetId) {
        "digicam_01" -> Brush.linearGradient(
            listOf(Color(0xFFFF2D55), Color(0xFF4F46E5), Color(0xFF06B6D4))
        )
        "portra_01" -> Brush.linearGradient(
            listOf(Color(0xFFFED7AA), Color(0xFFF472B6), Color(0xFFC084FC))
        )
        "dispo_01" -> Brush.linearGradient(
            listOf(Color(0xFFF97316), Color(0xFFEAB308), Color(0xFFDC2626))
        )
        "flash_01" -> Brush.linearGradient(
            listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFF1E293B))
        )
        "golden_01" -> Brush.linearGradient(
            listOf(Color(0xFFD97706), Color(0xFFB45309), Color(0xFFFEF3C7))
        )
        "cyber_01" -> Brush.linearGradient(
            listOf(Color(0xFF06B6D4), Color(0xFFA855F7), Color(0xFFEC4899))
        )
        "noir_01" -> Brush.linearGradient(
            listOf(Color(0xFFF8FAFC), Color(0xFF64748B), Color(0xFF0F172A))
        )
        else -> Brush.linearGradient(
            listOf(Color(0xFFFF2D55), Color(0xFFE11D48))
        )
    }
}
