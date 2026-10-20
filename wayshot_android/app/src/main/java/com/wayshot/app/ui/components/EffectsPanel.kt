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
import com.wayshot.app.domain.model.Effects
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.TextSecondary

enum class EffectItem(val stringResId: Int) {
    GRAIN(R.string.fx_grain),
    DUST(R.string.fx_dust),
    LEAKS(R.string.fx_leaks),
    GLOW(R.string.fx_glow),
    CHROMA(R.string.fx_chroma),
    VHS(R.string.fx_vhs)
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
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(EffectItem.values()) { item ->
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
