package com.erhodes.falloutapp.util

import androidx.navigation.NavGraph
import androidx.navigation.NavHostController

/**
 * Pops [count] screens off the back stack. Use this (not popBackStack/navigateUp) for in-app back
 * navigation.
 *
 * On web the NavController is bound to browser history (see webMain main.kt), and that binding
 * pushes a new history entry for any back stack change it didn't cause, so a direct pop would leave
 * the old screen as the browser's "Back" target. The web actual goes back through browser history
 * instead, and the binding performs the pop. Other platforms pop the NavController directly.
 */
expect fun NavHostController.popScreens(count: Int = 1)

/** Pops back to the most recent [route] on the back stack, leaving it on top. */
fun NavHostController.popBackTo(route: String) {
    val routes = currentBackStack.value
        .filter { it.destination !is NavGraph }
        .map { it.destination.route }
    val index = routes.lastIndexOf(route)
    if (index >= 0) popScreens(routes.size - 1 - index)
}
