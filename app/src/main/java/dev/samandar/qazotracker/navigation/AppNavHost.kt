package dev.samandar.qazotracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import dev.samandar.feature.dashboard.presentation.DashboardViewModel

/**
 * Root navigation host.
 *
 * It owns only graph setup. Destinations, typed routes and motion policy are
 * intentionally separated into dedicated files to keep this composition root
 * small and easy to audit.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Any,
    dashboardViewModel: DashboardViewModel,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { AppNavigationTransitions.pushEnter },
        exitTransition = { AppNavigationTransitions.pushExit },
        popEnterTransition = { AppNavigationTransitions.popEnter },
        popExitTransition = { AppNavigationTransitions.popExit },
    ) {
        addAppDestinations(
            navController = navController,
            dashboardViewModel = dashboardViewModel,
        )
    }
}
