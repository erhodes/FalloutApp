package com.erhodes.falloutapp.util

import androidx.navigation.NavHostController

actual fun NavHostController.popScreens(count: Int) {
    repeat(count) { popBackStack() }
}
