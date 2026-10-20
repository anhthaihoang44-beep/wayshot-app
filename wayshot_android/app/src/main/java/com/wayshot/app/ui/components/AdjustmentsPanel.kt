package com.wayshot.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.R
import com.wayshot.app.domain.model.Adjustments
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.TextSecondary

enum class AdjustmentItem(val stringResId: Int) {
    BRIGHTNESS(R.string.adj_brightness),
    CONTRAST(R.string.adj_contrast),
    SATURATION(R.string.adj_saturation),
    SHARPEN(R.string.adj_sharpen),
    WARMTH(R.string.adj_warmth),
    HIGHLIGHTS(R.string.adj_highlights),
    SHADOWS(R.string.adj_shadows)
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
            AdjustmentItem.SHARPEN -> AestheticSlider(
                label = stringResource(R.string.adj_sharpen),
                value = adjustments.sharpen,
                onValueChange = { onAdjustmentsChange(adjustments.copy(sharpen = it)) },
                valueRange = 0f..100f
            )
            AdjustmentItem.WARMTH -> AestheticSlider(
                label = stringResource(R.string.adj_warmth),
                value = adjustments.warmth,
                onValueChange = { onAdjustmentsChange(adjustments.copy(warmth = it)) },
                valueRange = -100f..100f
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

        // Horizontal items selector
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdjustmentItem.values()) { item ->
                val isSelected = item == selectedItem
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) AccentPrimary else BgSurface)
                        .clickable { selectedItem = item }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(item.stringResId),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else TextSecondary
                    )
                }
            }
        }
    }
}
