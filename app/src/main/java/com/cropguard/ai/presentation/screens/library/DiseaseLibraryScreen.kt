package com.cropguard.ai.presentation.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.CropGuardCard
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding
import com.cropguard.ai.presentation.theme.minimumTouchTarget

private data class LibraryEntry(val crop: String, val diseases: List<String>)

private val libraryData = listOf(
    LibraryEntry(
        "Maize",
        listOf("Maize rust", "Maize streak virus (symptoms)", "Northern corn leaf blight", "Gray leaf spot", "Common rust")
    ),
    LibraryEntry(
        "Tomato",
        listOf("Early blight", "Late blight", "Septoria leaf spot", "Bacterial spot", "Yellow leaf curl (virus symptoms)")
    ),
    LibraryEntry(
        "Cassava",
        listOf("Cassava mosaic disease", "Cassava brown streak", "Anthracnose", "Bacterial blight")
    ),
    LibraryEntry(
        "Yam",
        listOf("Anthracnose", "Dry rot", "Nematode damage (symptoms)")
    )
)

@Composable
fun DiseaseLibraryScreen(navController: NavHostController) {
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background)
    ) {
        Text(
            text = stringResource(R.string.common_back),
            style = MaterialTheme.typography.bodyMedium,
            color = CropGuardColors.Muted,
            modifier = Modifier
                .padding(screenPadding)
                .minimumTouchTarget()
                .clickable { navController.popBackStack() }
        )
        Text(
            text = stringResource(R.string.disease_library_title),
            style = MaterialTheme.typography.headlineSmall,
            color = CropGuardColors.OnBackground,
            modifier = Modifier.padding(horizontal = screenPadding)
        )
        Text(
            text = stringResource(R.string.disease_library_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = CropGuardColors.Muted,
            modifier = Modifier.padding(horizontal = screenPadding, vertical = 8.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(screenPadding, 0.dp, screenPadding, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(libraryData, key = { it.crop }) { entry ->
                CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = entry.crop,
                        style = MaterialTheme.typography.titleSmall,
                        color = CropGuardColors.OnBackground
                    )
                    entry.diseases.forEach { d ->
                        Text(
                            text = "\u2022 $d",
                            style = MaterialTheme.typography.bodySmall,
                            color = CropGuardColors.Muted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
