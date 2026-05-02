package com.cropguard.ai.presentation.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.cropguard.ai.presentation.components.BottomNavBar
import com.cropguard.ai.presentation.components.ScanListItem
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.CropGuardColors

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = { BottomNavBar(navController, NavRoute.Home.route) },
        containerColor = CropGuardColors.Background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CropGuardColors.PrimaryDark)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "CropGuard",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Welcome",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Tip Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CropGuardColors.HealthyBg)
                        .border(0.5.dp, CropGuardColors.Healthy, RoundedCornerShape(10.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "TODAY'S TIP",
                        style = MaterialTheme.typography.labelSmall,
                        color = CropGuardColors.Healthy,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = state.seasonalTip.ifBlank { "Check maize leaves for grey spots — early blight season." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = CropGuardColors.OnBackground
                    )
                }
            }

            // 2. Primary Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "What do you want to do?",
                        style = MaterialTheme.typography.titleSmall,
                        color = CropGuardColors.OnBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    // Large Scan Button
                    Button(
                        onClick = { navController.navigate(NavRoute.Scanner.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CropGuardColors.Primary)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Scan a leaf now", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Gallery Button
                        OutlinedButton(
                            onClick = { /* TODO: Open Gallery */ },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, CropGuardColors.Primary)
                        ) {
                            Text("Gallery", color = CropGuardColors.Primary, fontWeight = FontWeight.Medium)
                        }

                        // History Button
                        OutlinedButton(
                            onClick = { navController.navigate(NavRoute.History.route) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, CropGuardColors.Primary)
                        ) {
                            Text("History", color = CropGuardColors.Primary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // 3. Recent Scans
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent scans",
                        style = MaterialTheme.typography.titleSmall,
                        color = CropGuardColors.OnBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "See all history →",
                        style = MaterialTheme.typography.labelLarge,
                        color = CropGuardColors.Healthy,
                        modifier = Modifier.clickable { navController.navigate(NavRoute.History.route) }
                    )
                }
            }

            if (state.recentScans.isEmpty()) {
                item {
                    Text(
                        text = "No scans yet. Scan your first crop leaf to get started.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CropGuardColors.Muted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(state.recentScans.take(3), key = { it.id }) { scan ->
                    ScanListItem(
                        scan = scan,
                        onClick = { navController.navigate(NavRoute.Result.createRoute(scan.id)) }
                    )
                }
            }
        }
    }
}
