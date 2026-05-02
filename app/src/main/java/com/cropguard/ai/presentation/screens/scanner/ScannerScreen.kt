package com.cropguard.ai.presentation.screens.scanner

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.cropguard.ai.data.image.BitmapDecodeUtils
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScannerScreen(
    navController: NavHostController,
    viewModel: ScannerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    val hasCameraPermission = cameraPermissionState.status is PermissionStatus.Granted

    val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            val file = File(context.filesDir, "scan_capture.jpg")
            if (file.exists()) {
                val bmp = BitmapDecodeUtils.decodeSampledFromFile(file.absolutePath)
                pendingBitmap = bmp
                bmp?.let {
                    viewModel.onScanImage(it, null) { scanId ->
                        navController.navigate(NavRoute.Result.createRoute(scanId))
                    }
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            context.contentResolver.openInputStream(it)?.use { stream ->
                val bmp = BitmapDecodeUtils.decodeSampledFromInputStream(stream)
                pendingBitmap = bmp
                bmp?.let {
                    viewModel.onScanImage(it, null) { scanId ->
                        navController.navigate(NavRoute.Result.createRoute(scanId))
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CropGuardColors.PrimaryDark)
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column {
                        Text(
                            text = "Scan crop leaf",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hold phone 20–30 cm from leaf",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        },
        containerColor = CropGuardColors.Background
    ) { padding ->
        if (state.isClassifying) {
            AnalyzingOverlay()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 1. Camera Viewfinder / Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    if (pendingBitmap != null) {
                        Image(
                            painter = rememberAsyncImagePainter(pendingBitmap),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        // Guide Frame Overlay
                        Canvas(modifier = Modifier.size(280.dp)) {
                            drawRoundRect(
                                color = Color.White,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                                ),
                                cornerRadius = CornerRadius(24.dp.toPx())
                            )
                        }
                        Text(
                            text = "Center the leaf inside the frame",
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Camera access is needed to scan leaves", color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { cameraPermissionState.launchPermissionRequest() },
                            colors = ButtonDefaults.buttonColors(containerColor = CropGuardColors.Primary)
                        ) {
                            Text("Allow Camera Access")
                        }
                    }
                }
            }

            // 2. Scan Tips Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CropGuardColors.SurfaceSecondary)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Tips for a good scan",
                    style = MaterialTheme.typography.titleSmall,
                    color = CropGuardColors.Primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                val tips = listOf(
                    "Place leaf flat with good lighting",
                    "Capture the whole leaf in frame",
                    "Avoid blurry or dark photos"
                )
                tips.forEach { tip ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(CropGuardColors.Healthy))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = CropGuardColors.Muted
                        )
                    }
                }
            }

            // 3. Shutter Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Large Shutter Button
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(4.dp, CropGuardColors.Primary, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(CropGuardColors.Primary)
                        .clickable {
                            if (hasCameraPermission) {
                                val file = File(context.filesDir, "scan_capture.jpg")
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                takePictureLauncher.launch(uri)
                            }
                        }
                )

                TextButton(onClick = { galleryLauncher.launch("image/*") }) {
                    Text(
                        text = "Choose from gallery instead",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CropGuardColors.Primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyzingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable(enabled = false) {}, 
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = CropGuardColors.Healthy, strokeWidth = 4.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Running AI analysis",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "This takes about 2–3 seconds",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Processing image...",
                style = MaterialTheme.typography.labelLarge,
                color = CropGuardColors.Healthy
            )
        }
    }
}
