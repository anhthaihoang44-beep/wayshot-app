package com.wayshot.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgDark
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.BorderSubtle
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextSecondary

enum class ToolTab(val titleResId: Int, val icon: ImageVector) {
    FILTERS(R.string.tool_filters, Icons.Default.ColorLens),
    ADJUST(R.string.tool_adjust, Icons.Default.Tune),
    EFFECTS(R.string.tool_effects, Icons.Default.AutoAwesome),
    BORDER_CROP(R.string.tool_crop, Icons.Default.Crop)
}

@Composable
fun ToolNavigationBar(
    selectedTab: ToolTab,
    onTabSelected: (ToolTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(BgDark)
            .navigationBarsPadding()
    ) {
        // Top thin separator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderSubtle)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolTab.values().forEach { tab ->
                val isSelected = tab == selectedTab
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) AccentPrimary else TextMuted,
                    label = "iconTint"
                )
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) AccentPrimary.copy(alpha = 0.16f) else Color.Transparent,
                    label = "pillBg"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(tab) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(pillBg)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = stringResource(tab.titleResId),
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = stringResource(tab.titleResId),
                        fontSize = 10.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else TextSecondary
                    )

                    // Active dot indicator
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) AccentPrimary else Color.Transparent)
                    )
                }
            }
        }
    }
}
