package com.cropguard.ai.presentation.screens.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Help
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cropguard.ai.presentation.components.BottomNavBar
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.CropGuardColors
import java.io.File
import java.util.*

@Composable
fun ResultScreen(
    navController: NavHostController,
    @Suppress("UNUSED_PARAMETER") scanId: Long,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scan = state.scan
    val context = LocalContext.current

    Scaffold(
        bottomBar = { BottomNavBar(navController, NavRoute.Result.route) },
        containerColor = CropGuardColors.Background,
        topBar = {
            val toolbarBg = when {
                scan == null            -> CropGuardColors.PrimaryDark
                scan.confidence < 0.60  -> Color(0xFF5A3D00)
                scan.isHealthy          -> Color(0xFF1A3D0A)
                else                    -> Color(0xFF7B1C1C)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(toolbarBg)
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column {
                        Text(
                            text = when {
                                scan == null            -> "Scan Result"
                                scan.confidence < 0.60  -> "Could not identify clearly"
                                scan.isHealthy          -> "Leaf looks healthy!"
                                else                    -> "Disease detected"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        if (scan != null) {
                            Text(
                                text = if (scan.confidence < 0.60) "Image unclear" else scan.diseaseName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CropGuardColors.Primary)
            }
        } else if (scan == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Result not found", color = CropGuardColors.Muted)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = "Go Back", onClick = { navController.popBackStack() })
            }
        } else {
            // Correct low-confidence logic: any scan below threshold is uncertain
            val isLowConfidence = scan.confidence < 0.60
            val isHealthy = scan.isHealthy && !isLowConfidence

            val (bgColor, statusColor, statusIcon, statusTitle) = when {
                isHealthy       -> Quad(CropGuardColors.HealthyBg,  CropGuardColors.Healthy,  Icons.Default.CheckCircle, "Healthy")
                isLowConfidence -> Quad(CropGuardColors.LowConfBg,  CropGuardColors.Warning,  Icons.Default.Help,        "Uncertain")
                else            -> Quad(CropGuardColors.DiseasedBg, CropGuardColors.Disease,  Icons.Default.Error,       "Diseased")
            }

            val diseaseInfo = state.diseaseInfo

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // 1. Leaf thumbnail (full-width, 90dp)
                val imageFile = File(scan.imagePath)
                if (imageFile.exists()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(imageFile).build(),
                        contentDescription = "Scanned leaf",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(16.dp))
                }

                // 2. Result card with badge + confidence bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .border(0.5.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isLowConfidence) "Could not identify clearly" else scan.diseaseName,
                            style = MaterialTheme.typography.titleSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        val (badgeBg, badgeTextColor) = when {
                            isHealthy       -> CropGuardColors.BadgeHealthyBg   to CropGuardColors.BadgeHealthyText
                            isLowConfidence -> CropGuardColors.BadgeUncertainBg to CropGuardColors.BadgeUncertainText
                            else            -> CropGuardColors.BadgeDiseasedBg  to CropGuardColors.BadgeDiseasedText
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(badgeBg)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(statusTitle, color = badgeTextColor, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    if (!isHealthy && !isLowConfidence && (diseaseInfo?.scientificName != null || diseaseInfo?.pathogenKind != null)) {
                        Text(
                            text = "Caused by ${diseaseInfo.scientificName ?: diseaseInfo.pathogenKind}",
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColor.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("AI confidence", style = MaterialTheme.typography.labelSmall, color = CropGuardColors.Muted)
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { scan.confidence.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)),
                        color = statusColor,
                        trackColor = CropGuardColors.Border
                    )
                    Text(
                        text = "${(scan.confidence * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = CropGuardColors.Muted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                // 3. Treatment / care steps
                Text(
                    text = when {
                        isHealthy       -> "Keep your crop healthy"
                        isLowConfidence -> "What to do next"
                        else            -> "What to do"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CropGuardColors.OnBackground
                )
                Spacer(Modifier.height(12.dp))

                val steps: List<String> = when {
                    isLowConfidence -> listOf(
                        "Take a clearer photo in better light",
                        "Centre the leaf fully in the frame",
                        "Avoid shadows or blurry photos"
                    )
                    isHealthy -> diseaseInfo?.prevention
                        ?.split(".")
                        ?.filter { it.isNotBlank() }
                        ?.take(3)
                        ?: listOf(
                            "Continue regular watering schedule",
                            "Monitor weekly for any new spots or yellowing",
                            "Apply preventative fertiliser as needed"
                        )
                    else -> diseaseInfo?.treatment
                        ?.split(".")
                        ?.filter { it.isNotBlank() }
                        ?.take(4)
                        ?: listOf(
                            "Remove and destroy infected leaves immediately",
                            "Apply mancozeb or chlorothalonil fungicide",
                            "Improve air circulation around the crop",
                            "Rescan in 14 days to monitor recovery"
                        )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    steps.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CropGuardColors.SurfaceSecondary)
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(statusColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${index + 1}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(step.trim(), style = MaterialTheme.typography.bodyMedium, color = CropGuardColors.OnBackground)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // 4. Disclaimer (always shown)
                Text(
                    text = "This is an AI suggestion. Consult an agronomist for serious outbreaks.",
                    style = MaterialTheme.typography.labelSmall,
                    color = CropGuardColors.Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                )

                Spacer(Modifier.height(24.dp))

                PrimaryButton(
                    text = "Scan again",
                    onClick = { navController.navigate(NavRoute.Scanner.route) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
