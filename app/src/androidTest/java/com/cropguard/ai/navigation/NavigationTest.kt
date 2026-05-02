package com.cropguard.ai.navigation

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cropguard.ai.presentation.MainActivity
import com.cropguard.ai.presentation.navigation.NavRoute
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumentation tests for navigation flow and route constants.
 */
@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesWithoutCrashing() {
        composeTestRule.waitForIdle()
    }

    @Test
    fun splashRoute_isCorrect() {
        assertEquals("splash", NavRoute.Splash.route)
    }

    @Test
    fun homeRoute_isCorrect() {
        assertEquals("home", NavRoute.Home.route)
    }

    @Test
    fun resultRoute_withArg_formatsCorrectly() {
        assertEquals("result/42", NavRoute.Result.createRoute(42L))
    }
}
