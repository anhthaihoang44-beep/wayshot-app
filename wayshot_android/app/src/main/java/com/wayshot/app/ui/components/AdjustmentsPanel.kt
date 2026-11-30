package com.wayshot.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Details
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.R
import com.wayshot.app.domain.model.Adjustments
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.BorderSubtle
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextSecondary
import kotlin.math.roundToInt

enum class AdjustmentItem(val stringResId: Int, val icon: ImageVector) {
    BRIGHTNESS(R.string.adj_brightness, Icons.Default.WbSunny),
    CONTRAST(R.string.adj_contrast, Icons.Default.Contrast),
    SATURATION(R.string.adj_saturation, Icons.Default.InvertColors),
    WARMTH(R.string.adj_warmth, Icons.Default.LocalFireDepartment),
    SHARPEN(R.string.adj_sharpen, Icons.Default.Details),
    HIGHLIGHTS(R.string.adj_highlights, Icons.Default.Brightness5),
    SHADOWS(R.string.adj_shadows, Icons.Default.Brightness4)
}

@Composable
fun AdjustmentsPanel(
    adjustments: Adjustments,
    onAdjustmentsChange: (Adjustments) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedItem by remember { mutableStateOf(AdjustmentItem.BRIGHTNESS) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Active slider based on selected adjustment
        when (selectedItem) {
            AdjustmentItem.BRIGHTNESS -> AestheticSlider(
                label = stringResource(R.string.adj_brightness),
                value = adjustments.brightness,
                onValueChange = { onAdjustmentsChange(adjustments.copy(brightness = it)) },
                valueRange = -100f..100f
            )
            AdjustmentItem.CONTRAST -> AestheticSlider(
                label = stringResource(R.string.adj_contrast),
                value = adjustments.contrast,
                onValueChange = { onAdjustmentsChange(adjustments.copy(contrast = it)) },
                valueRange = -100f..100f
            )
            AdjustmentItem.SATURATION -> AestheticSlider(
                label = stringResource(R.string.adj_saturation),
                value = adjustments.saturation,
                onValueChange = { onAdjustmentsChange(adjustments.copy(saturation = it)) },
                valueRange = -100f..100f
            )
            AdjustmentItem.WARMTH -> AestheticSlider(
                label = stringResource(R.string.adj_warmth),
                value = adjustments.warmth,
                onValueChange = { onAdjustmentsChange(adjustments.copy(warmth = it)) },
                valueRange = -100f..100f
            )
            AdjustmentItem.SHARPEN -> AestheticSlider(
                label = stringResource(R.string.adj_sharpen),
                value = adjustments.sharpen,
                onValueChange = { onAdjustmentsChange(adjustments.copy(sharpen = it)) },
                valueRange = 0f..100f
            )
            AdjustmentItem.HIGHLIGHTS -> AestheticSlider(
                label = stringResource(R.string.adj_highlights),
                value = adjustments.highlights,
                onValueChange = { onAdjustmentsChange(adjustments.copy(highlights = it)) },
                valueRange = -100f..100f
            )
            AdjustmentItem.SHADOWS -> AestheticSlider(
                label = stringResource(R.string.adj_shadows),
                value = adjustments.shadows,
                onValueChange = { onAdjustmentsChange(adjustments.copy(shadows = it)) },
                valueRange = -100f..100f
            )
        }

        // Horizontal items selector with icons & active dot indicators
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdjustmentItem.values()) { item ->
                val isSelected = item == selectedItem
                val itemValue = when (item) {
                    AdjustmentItem.BRIGHTNESS -> adjustments.brightness
                    AdjustmentItem.CONTRAST -> adjustments.contrast
                    AdjustmentItem.SATURATION -> adjustments.saturation
                    AdjustmentItem.WARMTH -> adjustments.warmth
                    AdjustmentItem.SHARPEN -> adjustments.sharpen
                    AdjustmentItem.HIGHLIGHTS -> adjustments.highlights
                    AdjustmentItem.SHADOWS -> adjustments.shadows
                }
                val isModified = itemValue.roundToInt() != 0

                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) AccentPrimary else BgSurfaceElevated,
                    label = "adjChipBg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) Color.White else if (isModified) AccentPrimary else TextSecondary,
                    label = "adjIconTint"
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(chipBg)
                        .border(
                            1.dp,
                            if (isSelected) AccentPrimary else BorderSubtle,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedItem = item }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = stringResource(item.stringResId),
                            tint = iconTint,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(item.stringResId),
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else TextSecondary
                        )

                        if (isModified && !isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(AccentPrimary)
                            )
                        }
                    }
                }
            }
        }
    }
}
