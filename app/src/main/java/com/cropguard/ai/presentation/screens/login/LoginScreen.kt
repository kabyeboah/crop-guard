package com.cropguard.ai.presentation.screens.login

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.CropGuardTextField
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.CropGuardShapes
import com.cropguard.ai.presentation.theme.maxReadableContentWidth
import com.cropguard.ai.presentation.theme.minimumTouchTarget
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@Composable
fun LoginScreen(
    navController: NavHostController,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            viewModel.onGoogleIdTokenReceived(account.idToken) {
                navController.navigate(NavRoute.Home.route) {
                    popUpTo(NavRoute.Login.route) { inclusive = true }
                }
            }
        } catch (_: ApiException) {
            viewModel.onGoogleIdTokenReceived(null) { }
        }
    }
    LoginContent(
        state = state,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLoginClicked = {
            viewModel.onLoginClicked(
                onSuccess = {
                    navController.navigate(NavRoute.Home.route) {
                        popUpTo(NavRoute.Login.route) { inclusive = true }
                    }
                }
            )
        },
        onForgotPasswordClicked = {
            navController.navigate(NavRoute.ForgotPassword.route)
        },
        onSignUpClicked = {
            navController.navigate(NavRoute.Register.route)
        },
        onGoogleClicked = {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
            val client = GoogleSignIn.getClient(context, gso)
            googleLauncher.launch(client.signInIntent)
        },
        onGuestClicked = {
            viewModel.onGuestSignInClicked {
                navController.navigate(NavRoute.Home.route) {
                    popUpTo(NavRoute.Login.route) { inclusive = true }
                }
            }
        }
    )
}

@Composable
private fun LoginContent(
    state: LoginUiState.Content,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLoginClicked: () -> Unit,
    onForgotPasswordClicked: () -> Unit,
    onSignUpClicked: () -> Unit,
    onGoogleClicked: () -> Unit,
    onGuestClicked: () -> Unit
) {
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = deviceClass.maxReadableContentWidth())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(CropGuardColors.DarkM, CropGuardColors.Background)
                            )
                        )
                        .padding(screenPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "\uD83C\uDF3E", style = MaterialTheme.typography.displayMedium)
                    Text(
                        text = "Welcome Back",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CropGuardColors.OnBackground
                    )
                    Text(
                        text = "Sign in to your CropGuard account",
                        style = MaterialTheme.typography.bodySmall,
                        color = CropGuardColors.Muted
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(screenPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
            CropGuardTextField(
                value = state.email,
                onValueChange = onEmailChanged,
                label = "EMAIL ADDRESS",
                placeholder = "you@example.com",
                modifier = Modifier.fillMaxWidth()
            )
            CropGuardTextField(
                value = state.password,
                onValueChange = onPasswordChanged,
                label = "PASSWORD",
                placeholder = "••••••••",
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = stringResource(R.string.auth_forgot_password),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CropGuardColors.Info,
                    modifier = Modifier
                        .minimumTouchTarget()
                        .clickable(onClick = onForgotPasswordClicked)
                )
            }
            PrimaryButton(
                text = stringResource(R.string.auth_login_button),
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading,
                onClick = onLoginClicked
            )
            PrimaryButton(
                text = stringResource(R.string.auth_continue_google),
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading,
                onClick = onGoogleClicked
            )
            PrimaryButton(
                text = stringResource(R.string.auth_continue_guest),
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading,
                onClick = onGuestClicked
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No account? ",
                    style = MaterialTheme.typography.bodySmall,
                    color = CropGuardColors.Muted
                )
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.labelLarge,
                    color = CropGuardColors.GreenXL,
                    modifier = Modifier
                        .minimumTouchTarget()
                        .clickable(onClick = onSignUpClicked)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CropGuardShapes.medium)
                    .background(CropGuardColors.SurfaceVariant)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "\uD83D\uDC46", style = MaterialTheme.typography.bodyMedium)
                Column {
                    Text(
                        text = "Use Biometrics",
                        style = MaterialTheme.typography.labelMedium,
                        color = CropGuardColors.OnBackground
                    )
                    Text(
                        text = "Sign in with fingerprint",
                        style = MaterialTheme.typography.labelSmall,
                        color = CropGuardColors.Muted
                    )
                }
            }
                }

                state.errorMessageRes?.let { res ->
                    Text(
                        text = stringResource(res),
                        color = CropGuardColors.Error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(screenPadding)
                    )
                }
            }
        }
    }
}
