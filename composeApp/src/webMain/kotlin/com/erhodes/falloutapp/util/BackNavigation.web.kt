package com.erhodes.falloutapp.util

import androidx.navigation.NavHostController
import kotlinx.browser.window

// The browser history binding sees the resulting popstate event and pops the back stack to match.
actual fun NavHostController.popScreens(count: Int) {
    if (count > 0) window.history.go(-count)
}
