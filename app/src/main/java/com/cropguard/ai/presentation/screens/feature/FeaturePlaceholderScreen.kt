package com.cropguard.ai.presentation.screens.feature

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding
import com.cropguard.ai.presentation.theme.minimumTouchTarget

@Composable
fun FeaturePlaceholderScreen(
    navController: NavHostController,
    titleRes: Int
) {
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background)
            .imePadding()
            .padding(screenPadding)
    ) {
        Text(
            text = "\u2190",
            style = MaterialTheme.typography.bodyMedium,
            color = CropGuardColors.Muted,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .minimumTouchTarget()
                .clickable { navController.popBackStack() }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.headlineSmall,
                color = CropGuardColors.OnBackground,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(R.string.feature_placeholder_title),
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.Muted,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}
