package dev.samandar.qazotracker.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import dev.samandar.calendar.presentation.screen.CalendarScreen
import dev.samandar.calendar.presentation.viewmodel.CalendarViewModel
import dev.samandar.education.presentation.ArticleDetailScreen
import dev.samandar.education.presentation.EducationScreen
import dev.samandar.education.presentation.EducationViewModel
import dev.samandar.feature.dashboard.presentation.DashboardScreen
import dev.samandar.feature.dashboard.presentation.DashboardViewModel
import dev.samandar.feature.dashboard.presentation.components.header.NotificationScreen
import dev.samandar.feature.dashboard.presentation.components.header.NotificationViewModel
import dev.samandar.feature.dashboard.presentation.screen.PrayerTimesScreen
import dev.samandar.feature.dashboard.profile.screen.ProfileScreen
import dev.samandar.feature.dashboard.profile.screen.ProfileViewModel
import dev.samandar.feature.onboarding.presentation.OnboardingViewModel
import dev.samandar.feature.onboarding.presentation.screen.OnboardingScreen
import dev.samandar.feature.prayertimes.presentation.PrayerTimesViewModel
import dev.samandar.statistics.presentation.screen.StatsRoute

/** Registers app destinations; route models and motion policy stay outside this file. */
internal fun NavGraphBuilder.addAppDestinations(
    navController: NavHostController,
    dashboardViewModel: DashboardViewModel,
) {
    onboardingDestination(navController)
    dashboardDestination(navController, dashboardViewModel)
    prayerTimesDestination(navController)
    tabDestinations(navController)
    profileDestination(navController)
    educationDetailDestination(navController)
    notificationDestination(navController)
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabEnterTransition(): EnterTransition =
    AppNavigationTransitions.tabEnter(
        fromRoute = initialState.destination.route,
        toRoute = targetState.destination.route,
    )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabExitTransition(): ExitTransition =
    AppNavigationTransitions.tabExit(
        fromRoute = initialState.destination.route,
        toRoute = targetState.destination.route,
    )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabPopEnterTransition(): EnterTransition =
    AppNavigationTransitions.tabPopEnter(
        fromRoute = initialState.destination.route,
        toRoute = targetState.destination.route,
    )

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabPopExitTransition(): ExitTransition =
    AppNavigationTransitions.tabPopExit(
        fromRoute = initialState.destination.route,
        toRoute = targetState.destination.route,
    )

private fun NavGraphBuilder.onboardingDestination(navController: NavHostController) {
    composable<Screen.Onboarding> {
        val viewModel: OnboardingViewModel = hiltViewModel()
        val authorizationLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult(),
        ) { result -> viewModel.handleGoogleAuthorization(result.data) }
        val googleSignInLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
        ) { result -> viewModel.handleGoogleSignIn(result.data) }

        LaunchedEffect(viewModel) {
            viewModel.authorizationIntent.collect { intent -> authorizationLauncher.launch(intent) }
        }
        LaunchedEffect(viewModel) {
            viewModel.googleSignInIntent.collect { intent -> googleSignInLauncher.launch(intent) }
        }

        OnboardingScreen(
            viewModel = viewModel,
            onNavigateToMain = {
                navController.navigate(Screen.Dashboard) {
                    popUpTo(Screen.Onboarding) { inclusive = true }
                }
            },
        )
    }
}

private fun NavGraphBuilder.dashboardDestination(
    navController: NavHostController,
    dashboardViewModel: DashboardViewModel,
) {
    composable<Screen.Dashboard>(
        enterTransition = { tabEnterTransition() },
        exitTransition = { tabExitTransition() },
        popEnterTransition = { tabPopEnterTransition() },
        popExitTransition = { tabPopExitTransition() },
    ) {
        DashboardScreen(
            viewModel = dashboardViewModel,
            onProfileClick = { navController.navigate(Screen.Profile) },
            onNotificationClick = { navController.navigate(Screen.Notification) },
            onNamozVaqtiClick = { navController.navigate(Screen.NamozVaqti) },
        )
    }
}

private fun NavGraphBuilder.prayerTimesDestination(navController: NavHostController) {
    composable<Screen.NamozVaqti> {
        PrayerTimesScreen(
            viewModel = hiltViewModel<PrayerTimesViewModel>(),
            onBack = { navController.popBackStack() },
        )
    }
}

private fun NavGraphBuilder.tabDestinations(navController: NavHostController) {
    composable<Screen.Stats>(
        enterTransition = { tabEnterTransition() },
        exitTransition = { tabExitTransition() },
        popEnterTransition = { tabPopEnterTransition() },
        popExitTransition = { tabPopExitTransition() },
    ) {
        StatsRoute()
    }

    composable<Screen.Calendar>(
        enterTransition = { tabEnterTransition() },
        exitTransition = { tabExitTransition() },
        popEnterTransition = { tabPopEnterTransition() },
        popExitTransition = { tabPopExitTransition() },
    ) {
        CalendarScreen(viewModel = hiltViewModel<CalendarViewModel>())
    }

    composable<Screen.Education>(
        enterTransition = { tabEnterTransition() },
        exitTransition = { tabExitTransition() },
        popEnterTransition = { tabPopEnterTransition() },
        popExitTransition = { tabPopExitTransition() },
    ) {
        EducationScreen(
            onNavigateToDetail = { articleId ->
                navController.navigate(Screen.EducationDetail(articleId))
            },
        )
    }
}

private fun NavGraphBuilder.profileDestination(navController: NavHostController) {
    composable<Screen.Profile> {
        val viewModel: ProfileViewModel = hiltViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val authorizationLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult(),
        ) { result -> viewModel.handleGoogleAuthorization(result.data) }
        val googleSignInLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
        ) { result -> viewModel.handleGoogleSignIn(result.data) }

        LaunchedEffect(viewModel) {
            viewModel.authorizationIntent.collect { intent -> authorizationLauncher.launch(intent) }
        }
        LaunchedEffect(viewModel) {
            viewModel.googleSignInIntent.collect { intent -> googleSignInLauncher.launch(intent) }
        }
        LaunchedEffect(viewModel) {
            viewModel.restartOnboarding.collect {
                navController.navigate(Screen.Onboarding) {
                    popUpTo(Screen.Dashboard) { inclusive = true }
                }
            }
        }

        ProfileScreen(
            state = state,
            onDarkModeToggle = viewModel::toggleDarkMode,
            onDailyTargetUpdate = viewModel::updateDailyTarget,
            onProfileUpdate = viewModel::updateProfile,
            onGoogleDriveConnect = viewModel::connectGoogleDrive,
            onGoogleDriveBackup = viewModel::createGoogleDriveBackup,
            onGoogleDriveRestore = viewModel::restoreGoogleDriveBackup,
            onDismissBackupMessage = viewModel::dismissBackupMessage,
            onLogout = viewModel::disconnectGoogleDrive,
            onRestartOnboarding = viewModel::restartOnboarding,
            onBack = { navController.popBackStack() },
        )
    }
}

private fun NavGraphBuilder.educationDetailDestination(navController: NavHostController) {
    composable<Screen.EducationDetail> { backStackEntry ->
        val args = backStackEntry.toRoute<Screen.EducationDetail>()
        val parentEntry = remember(backStackEntry) {
            navController.getBackStackEntry(Screen.Education)
        }
        val viewModel: EducationViewModel = hiltViewModel(parentEntry)
        val article by viewModel.getArticleById(args.articleId).collectAsStateWithLifecycle()

        article?.let { currentArticle ->
            ArticleDetailScreen(
                article = currentArticle,
                onBackClick = { navController.popBackStack() },
            )
        }
    }
}

private fun NavGraphBuilder.notificationDestination(navController: NavHostController) {
    composable<Screen.Notification> {
        val viewModel: NotificationViewModel = hiltViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        NotificationScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
            onEvent = viewModel::onEvent,
        )
    }
}
