package dev.samandar.qazotracker

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.samandar.core.designsystem.component.snackbar.LocalSnackbarController
import dev.samandar.feature.dashboard.presentation.DashboardViewModel
import dev.samandar.feature.dashboard.presentation.components.AddQazoBottomSheet
import dev.samandar.qazotracker.navigation.AppNavHost
import dev.samandar.qazotracker.navigation.QazoBottomBarPremium
import dev.samandar.qazotracker.navigation.Screen
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    startDestination: Any,
    dashboardViewModel: DashboardViewModel,
) {
    key(startDestination) {
        val navController = rememberNavController()

        val bottomBarRoutes = remember {
            setOf(
                Screen.Dashboard::class.qualifiedName,
                Screen.Stats::class.qualifiedName,
                Screen.Calendar::class.qualifiedName,
                Screen.Education::class.qualifiedName,
            )
        }

        var showAddSheet by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        val snackbar = LocalSnackbarController.current

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                val backStack = navController.currentBackStackEntryAsState()
                val route = backStack.value?.destination?.route

                if (route in bottomBarRoutes) {
                    QazoBottomBarPremium(
                        navController = navController,
                        onFabClick = { showAddSheet = true },
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->

            AppNavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding),
                dashboardViewModel = dashboardViewModel,
            )

            if (showAddSheet) {
                AddQazoBottomSheet(
                    onDismiss = { showAddSheet = false },
                    onSave = { selectedQazosMap ->
                        dashboardViewModel.onMarkMultipleQazos(selectedQazosMap)
                        scope.launch {
                            snackbar.show("Barcha tanlangan qazolar saqlandi ✓")
                        }
                    },
                )
            }
        }
    }
}