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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Lens
import androidx.compose.material.icons.filled.Videocam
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
import com.wayshot.app.domain.model.Effects
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.BorderSubtle
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextSecondary
import kotlin.math.roundToInt

enum class EffectItem(val stringResId: Int, val icon: ImageVector) {
    GRAIN(R.string.fx_grain, Icons.Default.Grain),
    DUST(R.string.fx_dust, Icons.Default.BlurOn),
    LEAKS(R.string.fx_leaks, Icons.Default.Flare),
    GLOW(R.string.fx_glow, Icons.Default.AutoAwesome),
    CHROMA(R.string.fx_chroma, Icons.Default.Lens),
    VHS(R.string.fx_vhs, Icons.Default.Videocam)
}

@Composable
fun EffectsPanel(
    effects: Effects,
    onEffectsChange: (Effects) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedItem by remember { mutableStateOf(EffectItem.GRAIN) }

    Column(modifier = modifier.fillMaxWidth()) {
        when (selectedItem) {
            EffectItem.GRAIN -> AestheticSlider(
                label = stringResource(R.string.fx_grain),
                value = effects.grain,
                onValueChange = { onEffectsChange(effects.copy(grain = it)) },
                valueRange = 0f..100f
            )
            EffectItem.DUST -> AestheticSlider(
                label = stringResource(R.string.fx_dust),
                value = effects.dust,
                onValueChange = { onEffectsChange(effects.copy(dust = it)) },
                valueRange = 0f..100f
            )
            EffectItem.LEAKS -> AestheticSlider(
                label = stringResource(R.string.fx_leaks),
                value = effects.leaks,
                onValueChange = { onEffectsChange(effects.copy(leaks = it)) },
                valueRange = 0f..100f
            )
            EffectItem.GLOW -> AestheticSlider(
                label = stringResource(R.string.fx_glow),
                value = effects.glow,
                onValueChange = { onEffectsChange(effects.copy(glow = it)) },
                valueRange = 0f..100f
            )
            EffectItem.CHROMA -> AestheticSlider(
                label = stringResource(R.string.fx_chroma),
                value = effects.chroma,
                onValueChange = { onEffectsChange(effects.copy(chroma = it)) },
                valueRange = 0f..100f
            )
            EffectItem.VHS -> AestheticSlider(
                label = stringResource(R.string.fx_vhs),
                value = effects.vhs,
                onValueChange = { onEffectsChange(effects.copy(vhs = it)) },
                valueRange = 0f..100f
            )
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(EffectItem.values()) { item ->
                val isSelected = item == selectedItem
                val itemValue = when (item) {
                    EffectItem.GRAIN -> effects.grain
                    EffectItem.DUST -> effects.dust
                    EffectItem.LEAKS -> effects.leaks
                    EffectItem.GLOW -> effects.glow
                    EffectItem.CHROMA -> effects.chroma
                    EffectItem.VHS -> effects.vhs
                }
                val isModified = itemValue.roundToInt() > 0

                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) AccentPrimary else BgSurfaceElevated,
                    label = "fxChipBg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) Color.White else if (isModified) AccentPrimary else TextSecondary,
                    label = "fxIconTint"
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
