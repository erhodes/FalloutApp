package com.erhodes.falloutapp

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.erhodes.falloutapp.ui.theme.FalloutAppTheme

@Composable
fun App(navController: NavHostController = rememberNavController()) {
    FalloutAppTheme {
        FalloutApp(navController = navController)
    }
}
