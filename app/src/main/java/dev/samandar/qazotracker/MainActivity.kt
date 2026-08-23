package dev.samandar.qazotracker

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.AndroidEntryPoint
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.designsystem.component.snackbar.AppSnackbar
import dev.samandar.core.designsystem.component.snackbar.LocalSnackbarController
import dev.samandar.core.designsystem.component.snackbar.SnackbarController
import dev.samandar.core.designsystem.theme.DarkBackground
import dev.samandar.core.designsystem.theme.DarkSurface
import dev.samandar.core.designsystem.theme.LightBackground
import dev.samandar.core.designsystem.theme.LightSurface
import dev.samandar.core.designsystem.theme.QazoTrackerTheme
import dev.samandar.feature.dashboard.presentation.DashboardViewModel
import dev.samandar.feature.dashboard.workmanager.MidnightSyncWorker
import dev.samandar.qazotracker.navigation.Screen
import dev.samandar.work.workmanager.MidnightSchedulerHelper
import java.util.concurrent.TimeUnit
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    private val dashboardViewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        initMidnightScheduler()

        setContent {
            val isDarkMode by userPreferences.isDarkMode.collectAsState(initial = false)
            val isOnboardingCompleted by userPreferences.isOnboardingCompleted
                .collectAsState(initial = null)

            val dashboardState by dashboardViewModel.uiState.collectAsState()

            val snackbarHostState = remember { SnackbarHostState() }
            val haptic = LocalHapticFeedback.current
            var splashAnimFinished by remember { mutableStateOf(false) }

            val snackbarController = remember {
                SnackbarController { message ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    snackbarHostState.showSnackbar(message)
                }
            }

            SystemBarColorEffect(isDarkMode)

            QazoTrackerTheme(darkTheme = isDarkMode) {
                CompositionLocalProvider(LocalSnackbarController provides snackbarController) {
                    Box(modifier = Modifier.fillMaxSize()) {

                        val needsDashboardData = isOnboardingCompleted == true
                        val shouldShowSplash = isOnboardingCompleted == null
                                || !splashAnimFinished
                                || (needsDashboardData && dashboardState.isLoading)

                        if (shouldShowSplash) {
                            QazoSplashScreen(
                                onAnimationFinished = { splashAnimFinished = true }
                            )
                        } else {
                            val startDestination = if (isOnboardingCompleted == true) {
                                Screen.Dashboard
                            } else {
                                Screen.Onboarding
                            }
                            MainScreen(
                                startDestination = startDestination,
                                dashboardViewModel = dashboardViewModel,
                            )
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 64.dp),
                            snackbar = { AppSnackbar(data = it) }
                        )
                    }
                }
            }
        }
    }

    private fun initMidnightScheduler() {
        val delay = MidnightSchedulerHelper.calculateDelayToMidnight()
        val request = PeriodicWorkRequestBuilder<MidnightSyncWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "MidnightQazoSyncWork",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

@Composable
private fun SystemBarColorEffect(isDarkMode: Boolean) {
    val view = LocalView.current

    val statusBarColor = if (isDarkMode) {
        DarkBackground.toArgb()
    } else {
        LightBackground.toArgb()
    }

    // 2. NavigationBar uchun Surface ranglari
    val navigationBarColor = if (isDarkMode) {
        DarkSurface.toArgb()
    } else {
        LightSurface.toArgb()
    }

    SideEffect {
        val activity = view.context as Activity

        // System bar'larga tegishli ranglarni o'rnatish
        activity.window.statusBarColor = statusBarColor
        activity.window.navigationBarColor = navigationBarColor

        // Icon va soatlar ko'rinishi (Light mode bo'lsa qora, Dark mode bo'lsa oq ikonkalar)
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !isDarkMode
            isAppearanceLightNavigationBars = !isDarkMode
        }
    }
}