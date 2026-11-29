package com.erhodes.falloutapp

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.bindToBrowserNavigation
import androidx.navigation.compose.rememberNavController
import com.erhodes.falloutapp.di.initKoin
import kotlinx.browser.window

@OptIn(ExperimentalComposeUiApi::class, ExperimentalBrowserHistoryApi::class)
fun main() {
    // Initialize DI
    initKoin()
    // Always start at the character list. Screens depend on in-memory state (active character,
    // creation state), so restoring e.g. #PerkSelectScreen from the URL on reload would break.
    clearUrlFragment()
    ComposeViewport {
        val navController = rememberNavController()
        App(navController)
        // Mirror the nav back stack into browser history so the browser/phone Back button
        // returns to the previous screen instead of leaving the page.
        LaunchedEffect(Unit) {
            navController.bindToBrowserNavigation()
        }
    }
}

private fun clearUrlFragment() {
    val location = window.location
    if (location.hash.isNotEmpty()) {
        window.history.replaceState(null, "", location.pathname + location.search)
    }
}
