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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.domain.model.AspectRatio
import com.wayshot.app.domain.model.Border
import com.wayshot.app.domain.model.BorderType
import com.wayshot.app.domain.model.CropTransform
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.BorderSubtle
import com.wayshot.app.ui.theme.CherryPrimary
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextSecondary

@Composable
fun BorderCropPanel(
    crop: CropTransform,
    border: Border,
    onCropChange: (CropTransform) -> Unit,
    onBorderChange: (Border) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Aspect Ratio Title
        Text(
            text = "ASPECT RATIO",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AspectRatio.values()) { ratio ->
                val isSelected = crop.aspectRatio == ratio
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) CherryPrimary else BgSurfaceElevated,
                    label = "cropChipBg"
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(chipBg)
                        .border(
                            1.dp,
                            if (isSelected) CherryPrimary else BorderSubtle,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onCropChange(crop.copy(aspectRatio = ratio)) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Visual mini ratio rectangle
                        Box(
                            modifier = Modifier
                                .then(
                                    when (ratio) {
                                        AspectRatio.ORIGINAL -> Modifier.size(13.dp)
                                        AspectRatio.RATIO_1_1 -> Modifier.size(13.dp)
                                        AspectRatio.RATIO_4_5 -> Modifier.width(10.dp).height(13.dp)
                                        AspectRatio.RATIO_3_4 -> Modifier.width(10.dp).height(13.dp)
                                        AspectRatio.RATIO_9_16 -> Modifier.width(8.dp).height(14.dp)
                                        AspectRatio.RATIO_16_9 -> Modifier.width(14.dp).height(8.dp)
                                        AspectRatio.RATIO_FACEBOOK -> Modifier.width(15.dp).height(8.dp)
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White else TextMuted,
                                    RoundedCornerShape(2.dp)
                                )
                        )

                        Text(
                            text = ratio.label,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else TextSecondary
                        )
                    }
                }
            }
        }

        // Artistic Border Title
        Text(
            text = "VINTAGE FRAMES",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(BorderType.values()) { bType ->
                val isSelected = border.type == bType
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) CherryPrimary else BgSurfaceElevated,
                    label = "borderChipBg"
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(chipBg)
                        .border(
                            1.dp,
                            if (isSelected) CherryPrimary else BorderSubtle,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onBorderChange(border.copy(type = bType)) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = bType.label,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else TextSecondary
                    )
                }
            }
        }

        if (border.type != BorderType.NONE) {
            AestheticSlider(
                label = "Frame Thickness",
                value = border.widthPercent,
                onValueChange = { onBorderChange(border.copy(widthPercent = it)) },
                valueRange = 0.02f..0.15f,
                defaultValue = 0.05f,
                isPercentage = true
            )
        }
    }
}
