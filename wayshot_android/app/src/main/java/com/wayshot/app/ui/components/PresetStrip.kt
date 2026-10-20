package com.wayshot.app.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.R
import com.wayshot.app.domain.model.Preset
import com.wayshot.app.ui.theme.AccentAmber
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.BorderMedium
import com.wayshot.app.ui.theme.BorderSubtle
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextPrimary
import com.wayshot.app.ui.theme.TextSecondary

@Composable
fun PresetStrip(
    presets: List<Preset>,
    selectedPresetId: String?,
    presetIntensity: Float,
    onSelectPreset: (Preset?) -> Unit,
    onIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<String?>("Tất cả") }
    val categories = remember(presets) {
        listOf("Tất cả") + presets.map { it.category }.distinct()
    }

    val filteredPresets = remember(presets, selectedCategory) {
        if (selectedCategory == "Tất cả" || selectedCategory == null) presets
        else presets.filter { it.category == selectedCategory }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Intensity slider if preset is active
        if (selectedPresetId != null) {
            AestheticSlider(
                label = stringResource(R.string.filter_intensity),
                value = presetIntensity,
                onValueChange = onIntensityChange,
                valueRange = 0f..1.0f,
                isPercentage = true
            )
        }

        // Category tabs
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val isSelected = cat == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) AccentPrimary else BgSurface)
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = cat,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else TextSecondary
                    )
                }
            }
        }

        // Presets horizontal list
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // "Gốc / None" item
            item {
                val isNoneSelected = selectedPresetId == null
                PresetCard(
                    name = "Ảnh gốc",
                    category = "None",
                    isPro = false,
                    isSelected = isNoneSelected,
                    onClick = { onSelectPreset(null) }
                )
            }

            items(filteredPresets) { preset ->
                val isSelected = preset.id == selectedPresetId
                PresetCard(
                    name = preset.name,
                    category = preset.category,
                    isPro = preset.isPro,
                    isSelected = isSelected,
                    onClick = { onSelectPreset(preset) }
                )
            }
        }
    }
}

@Composable
private fun PresetCard(
    name: String,
    category: String,
    isPro: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(82.dp)
            .height(104.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) BgSurfaceElevated else BgSurface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) AccentPrimary else BorderSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.matchParentSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (isPro) {
                    Box(
                        modifier = Modifier
                            .background(AccentAmber, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "PRO",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }
                }
            }

            // Thumbnail simulation icon / preview box
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BorderMedium)
            )

            Text(
                text = name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) TextPrimary else TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
