package com.wayshot.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.R
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgDark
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BgDark)
            .padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolTab.values().forEach { tab ->
            val isSelected = tab == selectedTab
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clickable { onTabSelected(tab) }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = stringResource(tab.titleResId),
                    tint = if (isSelected) AccentPrimary else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = stringResource(tab.titleResId),
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) AccentPrimary else TextSecondary
                )
            }
        }
    }
}
