package com.cropguard.ai.presentation.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.CropGuardTextField
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.minimumTouchTarget

@Composable
fun EditProfileScreen(
    navController: NavHostController,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showAddCrop by remember { mutableStateOf(false) }
    var newCropDraft by remember { mutableStateOf("") }
    val cropTags = remember(state.cropTypesGrown) {
        state.cropTypesGrown.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    if (showAddCrop) {
        AlertDialog(
            onDismissRequest = { showAddCrop = false },
            title = { Text(stringResource(R.string.edit_profile_add_crop)) },
            text = {
                OutlinedTextField(
                    value = newCropDraft,
                    onValueChange = { newCropDraft = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.edit_profile_new_crop_hint)) }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onCropTagAdded(newCropDraft)
                        newCropDraft = ""
                        showAddCrop = false
                    }
                ) {
                    Text(stringResource(R.string.common_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCrop = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        viewModel.onAvatarPicked(uri?.toString())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(20.dp)
    ) {
        Text(
            text = stringResource(R.string.common_back),
            style = MaterialTheme.typography.bodyMedium,
            color = CropGuardColors.Muted,
            modifier = Modifier
                .minimumTouchTarget()
                .clickable { navController.popBackStack() }
                .padding(bottom = 12.dp)
        )
        Text(
            text = stringResource(R.string.edit_profile_title),
            style = MaterialTheme.typography.headlineSmall,
            color = CropGuardColors.OnBackground
        )
        Text(
            text = stringResource(R.string.edit_profile_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = CropGuardColors.Muted,
            modifier = Modifier.padding(top = 4.dp)
        )
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(state.avatarUri)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(R.string.edit_profile_change_photo),
            modifier = Modifier
                .padding(top = 16.dp)
                .size(72.dp)
                .clip(CircleShape)
                .background(CropGuardColors.Surface)
                .minimumTouchTarget()
                .clickable { pickImage.launch("image/*") },
            contentScale = ContentScale.Crop
        )
        Text(
            text = stringResource(R.string.edit_profile_change_photo),
            style = MaterialTheme.typography.labelMedium,
            color = CropGuardColors.GreenXL,
            modifier = Modifier
                .minimumTouchTarget()
                .clickable { pickImage.launch("image/*") }
                .padding(top = 6.dp)
        )
        CropGuardTextField(
            value = state.name,
            onValueChange = viewModel::onNameChanged,
            label = stringResource(R.string.edit_profile_farmer_name).uppercase(),
            placeholder = stringResource(R.string.edit_profile_placeholder_name),
            modifier = Modifier.padding(top = 16.dp)
        )
        CropGuardTextField(
            value = state.email,
            onValueChange = { },
            label = stringResource(R.string.edit_profile_account_email).uppercase(),
            placeholder = stringResource(R.string.edit_profile_email_read_only),
            modifier = Modifier.padding(top = 12.dp)
        )
        CropGuardTextField(
            value = state.phone,
            onValueChange = viewModel::onPhoneChanged,
            label = stringResource(R.string.edit_profile_contact_phone).uppercase(),
            placeholder = stringResource(R.string.edit_profile_placeholder_phone),
            modifier = Modifier.padding(top = 12.dp)
        )
        CropGuardTextField(
            value = state.farmName,
            onValueChange = viewModel::onFarmNameChanged,
            label = stringResource(R.string.edit_profile_farm_name).uppercase(),
            placeholder = stringResource(R.string.edit_profile_placeholder_farm),
            modifier = Modifier.padding(top = 12.dp)
        )
        CropGuardTextField(
            value = state.farmLocation,
            onValueChange = viewModel::onFarmLocationChanged,
            label = stringResource(R.string.edit_profile_farm_location).uppercase(),
            placeholder = stringResource(R.string.edit_profile_placeholder_location),
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = stringResource(R.string.edit_profile_crops_grown).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = CropGuardColors.Muted,
            modifier = Modifier.padding(top = 12.dp)
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            cropTags.forEach { tag ->
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelMedium,
                    color = CropGuardColors.GreenXL,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(CropGuardColors.Primary.copy(alpha = 0.18f))
                        .border(1.dp, CropGuardColors.PrimaryLight, RoundedCornerShape(20.dp))
                        .minimumTouchTarget()
                        .clickable { viewModel.onCropTagRemoved(tag) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Text(
                text = "+ ${stringResource(R.string.edit_profile_add_crop)}",
                style = MaterialTheme.typography.labelMedium,
                color = CropGuardColors.Muted,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, CropGuardColors.Border, RoundedCornerShape(20.dp))
                    .minimumTouchTarget()
                    .clickable {
                        newCropDraft = ""
                        showAddCrop = true
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        PrimaryButton(
            text = stringResource(R.string.edit_profile_save),
            enabled = !state.isSaving && state.name.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            onClick = { viewModel.onSave { navController.popBackStack() } }
        )
    }
}
