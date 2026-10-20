package com.wayshot.app.ui.export

import android.graphics.Bitmap
import androidx.compose.foundation.background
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
import com.wayshot.app.ui.theme.AccentPrimary
import com.wayshot.app.ui.theme.BgSurface
import com.wayshot.app.ui.theme.BgSurfaceElevated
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
        title = {
            Text(
                text = "Tuỳ chọn xuất ảnh chất lượng cao",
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
                    text = "Ảnh sẽ được render lại trực tiếp trên độ phân giải gốc của ảnh ban đầu và lưu vào thư mục Pictures/WayShot.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )

                // Format selector
                Text(
                    text = "ĐỊNH DẠNG TỆP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val formats = listOf(
                        Bitmap.CompressFormat.JPEG to "JPEG (Aesthetic)",
                        Bitmap.CompressFormat.PNG to "PNG (Không nén)"
                    )
                    formats.forEach { (fmt, label) ->
                        val isSelected = selectedFormat == fmt
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) AccentPrimary else BgSurface)
                                .clickable { selectedFormat = fmt }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else TextSecondary
                            )
                        }
                    }
                }

                // Quality selector (for JPEG)
                if (selectedFormat == Bitmap.CompressFormat.JPEG) {
                    Text(
                        text = "CHẤT LƯỢNG NÉN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100 to "100% (Gốc)", 95 to "95% (Chuẩn)", 90 to "90% (Nhẹ)").forEach { (q, label) ->
                            val isSelected = selectedQuality == q
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) AccentPrimary else BgSurface)
                                    .clickable { selectedQuality = q }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else TextSecondary
                                )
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
                    Text("Lưu & Chia sẻ", color = AccentPrimary, fontWeight = FontWeight.SemiBold)
                }

                TextButton(
                    onClick = {
                        onConfirmExport(selectedFormat, selectedQuality, false)
                        onDismiss()
                    }
                ) {
                    Text("Lưu vào máy", color = AccentPrimary, fontWeight = FontWeight.Bold)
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
