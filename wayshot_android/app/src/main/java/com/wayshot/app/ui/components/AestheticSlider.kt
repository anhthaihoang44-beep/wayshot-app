package com.wayshot.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextPrimary
import com.wayshot.app.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun AestheticSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = -100f..100f,
    defaultValue: Float = if (valueRange.start < 0f) 0f else valueRange.start,
    modifier: Modifier = Modifier,
    isPercentage: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )

            val displayValue = if (isPercentage) {
                "${(value * 100).roundToInt()}%"
            } else {
                val intVal = value.roundToInt()
                if (intVal > 0) "+$intVal" else "$intVal"
            }

            val isChanged = if (isPercentage) {
                (value - defaultValue).let { kotlin.math.abs(it) > 0.01f }
            } else {
                value.roundToInt() != defaultValue.roundToInt()
            }

            // Clickable badge to reset to defaultValue
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isChanged) AccentPrimary.copy(alpha = 0.18f) else BgSurfaceElevated)
                    .clickable(enabled = isChanged) { onValueChange(defaultValue) }
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = displayValue,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (isChanged) AccentPrimary else TextMuted
                )
            }
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = AccentPrimary,
                inactiveTrackColor = Color.White.copy(alpha = 0.12f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
