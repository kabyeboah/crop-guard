package com.cropguard.ai.presentation.screens.forgotpassword

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.CropGuardTextField
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.components.SectionLabel
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.maxReadableContentWidth
import com.cropguard.ai.presentation.theme.minimumTouchTarget
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding

@Composable
fun ForgotPasswordScreen(
    navController: NavHostController,
    viewModel: ForgotPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(screenPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = deviceClass.maxReadableContentWidth()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
            text = "\u2190 Back to Login",
            style = MaterialTheme.typography.bodyMedium,
            color = CropGuardColors.Muted,
            modifier = Modifier
                .align(Alignment.Start)
                .minimumTouchTarget()
                .clickable { navController.popBackStack() }
        )
            Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            Text(
                text = "\uD83D\uDD11",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = "Reset Password",
                style = MaterialTheme.typography.headlineLarge,
                color = CropGuardColors.OnBackground
            )
            Text(
                text = "Enter your email address and we'll send you an OTP code to reset your password.",
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.Muted
            )
        }
            SectionLabel(text = "EMAIL ADDRESS", modifier = Modifier.fillMaxWidth())
            CropGuardTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            placeholder = "you@example.com",
            modifier = Modifier.fillMaxWidth()
            )
            when (state.step) {
            ForgotStep.EMAIL -> {
                state.errorMessageRes?.let { res ->
                    Text(
                        text = stringResource(res),
                        style = MaterialTheme.typography.labelSmall,
                        color = CropGuardColors.Error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                PrimaryButton(
                    text = stringResource(R.string.forgot_password_send_code),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading,
                    onClick = viewModel::onSendCode
                )
            }
            ForgotStep.OTP -> {
                SectionLabel(text = "ENTER RESET CODE", modifier = Modifier.fillMaxWidth())
                CropGuardTextField(
                    value = state.otp,
                    onValueChange = viewModel::onOtpChanged,
                    placeholder = "Paste code from password reset email",
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Check your email for the reset link/code.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CropGuardColors.Muted,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                PrimaryButton(
                    text = "Verify & Continue",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.otp.isNotBlank() && !state.isLoading,
                    onClick = viewModel::onVerifyCode
                )
            }
            ForgotStep.RESET -> {
                SectionLabel(text = "NEW PASSWORD", modifier = Modifier.fillMaxWidth())
                CropGuardTextField(
                    value = state.newPassword,
                    onValueChange = viewModel::onNewPasswordChanged,
                    placeholder = "••••••••",
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                state.errorMessageRes?.let { res ->
                    Text(
                        text = stringResource(res),
                        style = MaterialTheme.typography.labelSmall,
                        color = CropGuardColors.Error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                PrimaryButton(
                    text = stringResource(R.string.forgot_password_reset_button),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading,
                    onClick = { viewModel.onResetPassword { navController.popBackStack() } }
                )
            }
        }
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = CropGuardColors.Primary
                )
            }
        }
    }
}
