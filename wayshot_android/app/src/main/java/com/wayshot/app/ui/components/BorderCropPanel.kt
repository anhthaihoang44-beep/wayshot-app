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
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgSurface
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
        // Aspect ratio selection
        Text(
            text = "TỶ LỆ CẮT GÓC (ASPECT RATIO)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) AccentPrimary else BgSurface)
                        .clickable { onCropChange(crop.copy(aspectRatio = ratio)) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = ratio.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else TextSecondary
                    )
                }
            }
        }

        // Border type selection
        Text(
            text = "KHUNG VIỀN NGHỆ THUẬT (BORDER)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) AccentPrimary else BgSurface)
                        .clickable { onBorderChange(border.copy(type = bType)) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = bType.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else TextSecondary
                    )
                }
            }
        }

        if (border.type != BorderType.NONE) {
            AestheticSlider(
                label = "Độ dày viền",
                value = border.widthPercent,
                onValueChange = { onBorderChange(border.copy(widthPercent = it)) },
                valueRange = 0.02f..0.15f,
                isPercentage = true
            )
        }
    }
}
