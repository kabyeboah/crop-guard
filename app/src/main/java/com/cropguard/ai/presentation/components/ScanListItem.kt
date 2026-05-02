package com.cropguard.ai.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cropguard.ai.R
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.presentation.theme.CropGuardColors
import java.io.File

private val cropEmoji = mapOf(
    "maize" to "\uD83C\uDF3D", "corn" to "\uD83C\uDF3D",
    "tomato" to "\uD83C\uDF45", "potato" to "\uD83E\uDD54",
    "cassava" to "\uD83C\uDF3F", "yam" to "\uD83C\uDF60"
)

@Composable
fun ScanListItem(
    scan: ScanResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val emoji = cropEmoji[scan.cropType.lowercase()] ?: "\uD83C\uDF3F"
    val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        .format(java.util.Date(scan.timestampMillis))
    val imgFile = File(scan.imagePath)

    CropGuardCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (imgFile.exists()) {
                AsyncImage(
                    model = ImageRequest.Builder(context).data(imgFile).crossfade(true).build(),
                    contentDescription = stringResource(R.string.accessibility_scan_item),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(text = emoji, style = MaterialTheme.typography.headlineSmall)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scan.diseaseName,
                    style = MaterialTheme.typography.titleSmall,
                    color = CropGuardColors.OnBackground
                )
                Text(
                    text = "${scan.cropType} \u2022 $dateStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = CropGuardColors.Muted
                )
            }
            StatusBadge(status = scan.severity)
        }
    }
}
