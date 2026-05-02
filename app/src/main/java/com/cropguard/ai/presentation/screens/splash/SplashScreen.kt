package com.cropguard.ai.presentation.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.CropGuardColors

@Composable
fun SplashScreen(
    navController: NavHostController,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state) {
        when (state) {
            is SplashUiState.NavigateToOnboarding -> navController.navigate(NavRoute.Onboarding.route) {
                popUpTo(NavRoute.Splash.route) { inclusive = true }
            }
            is SplashUiState.NavigateToHome -> navController.navigate(NavRoute.Home.route) {
                popUpTo(NavRoute.Splash.route) { inclusive = true }
            }
            else -> { }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CropGuardColors.Primary),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🌿", fontSize = 40.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "CropGuard",
                style = MaterialTheme.typography.headlineLarge,
                color = CropGuardColors.Primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Detect crop diseases instantly",
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.Muted,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "Version 1.0.0",
                style = MaterialTheme.typography.labelSmall,
                color = CropGuardColors.Muted.copy(alpha = 0.5f)
            )
        }
    }
}
