package com.cropguard.ai.presentation.screens.treatmenttracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.CropGuardCard
import com.cropguard.ai.presentation.components.OfflineBanner
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.maxReadableContentWidth
import com.cropguard.ai.presentation.theme.minimumTouchTarget
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding

@Composable
fun TreatmentTrackerScreen(
    navController: NavHostController,
    viewModel: TreatmentTrackerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background),
    ) {
        OfflineBanner(isOffline = state.isOffline)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(screenPadding)
                .widthIn(max = deviceClass.maxReadableContentWidth()),
            verticalArrangement = Arrangement.spacedBy(screenPadding),
        ) {
            Text(
                text = stringResource(R.string.common_back),
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.Muted,
                modifier = Modifier
                    .minimumTouchTarget()
                    .clickable { navController.popBackStack() },
            )
            Text(
                text = stringResource(R.string.feature_treatment_title),
                style = MaterialTheme.typography.headlineSmall,
                color = CropGuardColors.OnBackground,
            )
            when {
                state.isLoading -> {
                    Text(
                        text = stringResource(R.string.result_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CropGuardColors.Muted,
                    )
                }

                !state.errorMessage.isNullOrBlank() -> {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CropGuardColors.Error,
                    )
                }

                state.tasks.isEmpty() -> {
                    CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.treatment_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = CropGuardColors.OnBackground,
                        )
                        Text(
                            text = stringResource(R.string.treatment_empty_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = CropGuardColors.Muted,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.tasks, key = { it.id }) { task ->
                            CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Checkbox(
                                        checked = task.done,
                                        onCheckedChange = { viewModel.toggleTaskDone(task.id) },
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CropGuardColors.OnBackground,
                                        )
                                        Text(
                                            text = "${task.priority} priority",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CropGuardColors.Muted,
                                        )
                                        Text(
                                            text = task.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CropGuardColors.Muted,
                                            modifier = Modifier.padding(top = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
