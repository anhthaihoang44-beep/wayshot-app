package com.wayshot.app.ui.export

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wayshot.app.R
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.BgSurfaceElevated
import com.wayshot.app.ui.theme.BorderSubtle
import com.wayshot.app.ui.theme.CherryPrimary
import com.wayshot.app.ui.theme.TextMuted
import com.wayshot.app.ui.theme.TextPrimary
import com.wayshot.app.ui.theme.TextSecondary

@Composable
fun ExportDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onConfirmExport: (format: Bitmap.CompressFormat, quality: Int, shouldShare: Boolean) -> Unit
) {
    if (!isOpen) return

    var selectedFormat by remember { mutableStateOf(Bitmap.CompressFormat.JPEG) }
    var selectedQuality by remember { mutableStateOf(95) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurfaceElevated,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Export High Resolution",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Image will be rendered at full camera resolution via GPU and saved to Pictures/WayShot.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )

                // Format selector
                Text(
                    text = "FILE FORMAT",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = TextMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val formats = listOf(
                        Bitmap.CompressFormat.JPEG to ("JPEG" to "Standard"),
                        Bitmap.CompressFormat.PNG to ("PNG" to "Lossless")
                    )
                    formats.forEach { (fmt, info) ->
                        val (title, sub) = info
                        val isSelected = selectedFormat == fmt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CherryPrimary else BgSurface)
                                .border(1.dp, if (isSelected) CherryPrimary else BorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { selectedFormat = fmt }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                                Text(
                                    text = sub,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextMuted
                                )
                            }
                        }
                    }
                }

                // Quality selector (for JPEG)
                if (selectedFormat == Bitmap.CompressFormat.JPEG) {
                    Text(
                        text = "QUALITY",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = TextMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple(100, "100%", "Ultra"),
                            Triple(95, "95%", "Best"),
                            Triple(85, "85%", "Compact")
                        ).forEach { (q, title, sub) ->
                            val isSelected = selectedQuality == q
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CherryPrimary else BgSurface)
                                    .border(1.dp, if (isSelected) CherryPrimary else BorderSubtle, RoundedCornerShape(10.dp))
                                    .clickable { selectedQuality = q }
                                    .padding(vertical = 10.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else TextPrimary
                                    )
                                    Text(
                                        text = sub,
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        onConfirmExport(selectedFormat, selectedQuality, true)
                        onDismiss()
                    }
                ) {
                    Text("Share", color = TextSecondary, fontWeight = FontWeight.SemiBold)
                }

                TextButton(
                    onClick = {
                        onConfirmExport(selectedFormat, selectedQuality, false)
                        onDismiss()
                    }
                ) {
                    Text("Save to Gallery", color = CherryPrimary, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TextMuted)
            }
        }
    )
}
