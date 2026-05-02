package com.cropguard.ai.presentation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.cropguard.ai.domain.model.AppSettings
import com.cropguard.ai.domain.repository.SettingsRepository
import com.cropguard.ai.presentation.navigation.CropGuardNavGraph
import com.cropguard.ai.presentation.theme.CropGuardTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val appSettingsState = MutableStateFlow(
        AppSettings(
            notificationsEnabled = true,
            languageCode = "en",
            darkModeEnabled = false
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                settingsRepository.observeSettings().collect { settings ->
                    appSettingsState.value = settings
                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(settings.languageCode)
                    )
                }
            }
        }
        setContent {
            CropGuardRoot(appSettingsFlow = appSettingsState)
        }
    }
}

@Composable
private fun CropGuardRoot(appSettingsFlow: MutableStateFlow<AppSettings>) {
    val settings by appSettingsFlow.collectAsState()
    CropGuardTheme(
        darkTheme = false // Guide suggests a bright, green-themed UI
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CropGuardNavGraph()
        }
    }
}

