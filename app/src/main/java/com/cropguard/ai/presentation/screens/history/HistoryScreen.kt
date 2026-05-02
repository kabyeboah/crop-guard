package com.cropguard.ai.presentation.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.presentation.components.BottomNavBar
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.CropGuardColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    navController: NavHostController,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val filteredScans = when (state.filter) {
        HistoryFilter.ALL -> state.scans
        HistoryFilter.HEALTHY -> state.scans.filter { it.severity.equals("healthy", true) }
        HistoryFilter.DISEASED -> state.scans.filter { it.severity.equals("diseased", true) }
        else -> state.scans
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController, NavRoute.History.route) },
        containerColor = CropGuardColors.Background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CropGuardColors.PrimaryDark)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "History",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "All your past crop scans",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(HistoryFilter.ALL, HistoryFilter.HEALTHY, HistoryFilter.DISEASED).forEach { filter ->
                    val selected = state.filter == filter
                    FilterChip(
                        label = filter.name.lowercase().capitalize(),
                        selected = selected,
                        onClick = { viewModel.onFilterChanged(filter) }
                    )
                }
            }

            if (filteredScans.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No scans found", color = CropGuardColors.Muted)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredScans, key = { it.id }) { scan ->
                        HistoryItem(
                            scan = scan,
                            onClick = { navController.navigate(NavRoute.Result.createRoute(scan.id)) },
                            onDelete = { viewModel.deleteScan(scan) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) CropGuardColors.Primary else CropGuardColors.Surface,
        contentColor = if (selected) Color.White else CropGuardColors.Muted,
        modifier = Modifier.height(36.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun HistoryItem(
    scan: ScanResult,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val imageFile = File(scan.imagePath)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CropGuardColors.Surface)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (imageFile.exists()) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(imageFile).build(),
                contentDescription = null,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CropGuardColors.Background),
                contentAlignment = Alignment.Center
            ) {
                Text("🌿", fontSize = 24.sp)
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = scan.diseaseName,
                style = MaterialTheme.typography.titleSmall,
                color = CropGuardColors.OnBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(scan.timestampMillis)),
                style = MaterialTheme.typography.bodySmall,
                color = CropGuardColors.Muted
            )
        }

        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (scan.severity.equals("healthy", true)) CropGuardColors.GreenXL else CropGuardColors.Error)
        )

        Spacer(Modifier.width(8.dp))

        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CropGuardColors.Muted.copy(alpha = 0.5f))
        }
    }
}

private fun String.capitalize() = replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
