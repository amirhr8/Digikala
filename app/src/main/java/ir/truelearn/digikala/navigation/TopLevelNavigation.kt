package ir.truelearn.digikala.navigation

import androidx.navigation.NavHostController

internal fun NavHostController.openTopLevel(route: String) {
    if (currentDestination?.route == route) return
    val hasHome = runCatching { getBackStackEntry(Screen.Home.route) }.isSuccess
    navigate(route) {
        launchSingleTop = true
        restoreState = true
        if (hasHome) popUpTo(Screen.Home.route) { saveState = true }
        else popUpTo(graph.id) { saveState = true }
    }
}
