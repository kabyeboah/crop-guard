package com.cropguard.ai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cropguard.ai.R
import com.cropguard.ai.presentation.theme.CropGuardColors

/**
 * Simple banner shown when the device is offline.
 */
@Composable
fun OfflineBanner(
    isOffline: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isOffline) return

    Text(
        text = stringResource(R.string.offline_banner_message),
        modifier = modifier
            .testTag("offline_banner")
            .fillMaxWidth()
            .background(CropGuardColors.Warning)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = CropGuardColors.Background
    )
}

