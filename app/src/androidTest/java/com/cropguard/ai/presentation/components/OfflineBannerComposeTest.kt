package com.cropguard.ai.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflineBannerComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offlineBanner_showsWithTestTagWhenOffline() {
        composeRule.setContent {
            MaterialTheme {
                OfflineBanner(isOffline = true)
            }
        }
        composeRule.onNodeWithTag("offline_banner").assertIsDisplayed()
    }
}
