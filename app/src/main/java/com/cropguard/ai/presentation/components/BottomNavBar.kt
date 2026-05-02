package com.cropguard.ai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.accessibleButton
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.minimumTouchTarget

@Composable
fun BottomNavBar(
    navController: NavController,
    currentRoute: String?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CropGuardColors.DarkM)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.bottom_nav_home),
            isActive = currentRoute == NavRoute.Home.route,
            onClick = { navController.navigate(NavRoute.Home.route) { launchSingleTop = true } }
        )
        ScanNavButton(
            onClick = { navController.navigate(NavRoute.Scanner.route) { launchSingleTop = true } }
        )
        NavItem(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.bottom_nav_history),
            isActive = currentRoute == NavRoute.History.route,
            onClick = { navController.navigate(NavRoute.History.route) { launchSingleTop = true } }
        )
        NavItem(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.bottom_nav_profile),
            isActive = currentRoute == NavRoute.Profile.route,
            onClick = { navController.navigate(NavRoute.Profile.route) { launchSingleTop = true } }
        )
    }
}

@Composable
private fun NavItem(
    modifier: Modifier = Modifier,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .padding(vertical = 4.dp)
            .minimumTouchTarget()
            .accessibleButton(label)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isActive) CropGuardColors.GreenXL else CropGuardColors.Muted
        )
    }
}

@Composable
private fun ScanNavButton(
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(CropGuardColors.PrimaryLight, CropGuardColors.Primary)
                )
            )
            .minimumTouchTarget()
            .accessibleButton(stringResource(R.string.bottom_nav_scan))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.bottom_nav_scan),
            style = MaterialTheme.typography.titleMedium,
            color = CropGuardColors.OnBackground
        )
    }
}
