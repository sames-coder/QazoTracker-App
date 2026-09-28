
package dev.samandar.qazotracker.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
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
import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable data object Onboarding : Screen
    @Serializable data object Dashboard : Screen
    @Serializable data object Stats : Screen
    @Serializable data object Calendar : Screen
    @Serializable data object Education : Screen
    @Serializable data object Profile : Screen
    @Serializable data class EducationDetail(val articleId: String)

    @Serializable data object Notification : Screen // Toza Type-Safe ko'rinishda qo'shildi

    @Serializable data object NamozVaqti : Screen // Toza Type-Safe ko'rinishda qo'shildi

}

// ─── Motion policy ────────────────────────────────────────────────────────────
// Tablar peer destination: qisqa fade-through. Stack screenlar: iOS-ga o'xshash
// gorizontal parallax. Faqat modal screenlar vertikal harakat qiladi.
private val PUSH_TWEEN = tween<IntOffset>(durationMillis = 320, easing = FastOutSlowInEasing)
private val PUSH_FADE  = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
private val POP_TWEEN = tween<IntOffset>(durationMillis = 280, easing = FastOutSlowInEasing)
private val POP_FADE   = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)

// BottomBar tab o'tishi — havo bilan, ammo screenlar siljimaydi.
private val TAB_ENTER = fadeIn(tween(220, easing = LinearOutSlowInEasing)) +
    scaleIn(tween(220, easing = LinearOutSlowInEasing), initialScale = 0.985f)
private val TAB_EXIT = fadeOut(tween(160, easing = FastOutLinearInEasing)) +
    scaleOut(tween(160, easing = FastOutLinearInEasing), targetScale = 1.01f)

// Stack push: o'ngdan kirish, oldingi sahifa chapga yengil parallax qiladi.
private val STACK_ENTER = slideInHorizontally(PUSH_TWEEN) { it / 9 } + fadeIn(PUSH_FADE)
private val STACK_EXIT = slideOutHorizontally(PUSH_TWEEN) { -it / 18 } + fadeOut(PUSH_FADE)

// Stack pop: push animatsiyasining aniq teskari yo'nalishi.
private val STACK_POP_ENTER = slideInHorizontally(POP_TWEEN) { -it / 18 } + fadeIn(POP_FADE)
private val STACK_POP_EXIT = slideOutHorizontally(POP_TWEEN) { it / 9 } + fadeOut(POP_FADE)

// Modal (EducationDetail): to'liq pastdan chiqadi/kiradi
private val MODAL_ENTER = slideInVertically(tween(400, easing = FastOutSlowInEasing)) { it }
private val MODAL_EXIT  = slideOutVertically(tween(350, easing = FastOutSlowInEasing)) { it }

// Onboarding → Dashboard: faqat fade (birinchi tajriba)
private val ONBOARD_EXIT = fadeOut(tween(350))

// ─── NavHost ─────────────────────────────────────────────────────────────────
@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Any,
    modifier: Modifier = Modifier,
    dashboardViewModel: DashboardViewModel
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        // Global default — BottomBar tab o'tishlari uchun fade-through.
        enterTransition = { TAB_ENTER },
        exitTransition  = { TAB_EXIT  },
        popEnterTransition  = { TAB_ENTER },
        popExitTransition   = { TAB_EXIT  }
    ) {

        // ── ONBOARDING ────────────────────────────────────────────────────────
        composable<Screen.Onboarding>(
            enterTransition = { fadeIn(tween(400)) },
            exitTransition  = { ONBOARD_EXIT },
            popEnterTransition  = { fadeIn(tween(400)) },
            popExitTransition   = { ONBOARD_EXIT }
        ) {
            val viewModel: OnboardingViewModel = hiltViewModel()
            val authorizationLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartIntentSenderForResult(),
            ) { result -> viewModel.handleGoogleAuthorization(result.data) }
            val googleSignInLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) { result -> viewModel.handleGoogleSignIn(result.data) }
            LaunchedEffect(viewModel) {
                viewModel.authorizationIntent.collect { authorizationLauncher.launch(it) }
            }
            LaunchedEffect(viewModel) {
                viewModel.googleSignInIntent.collect { googleSignInLauncher.launch(it) }
            }
            OnboardingScreen(
                viewModel = viewModel,
                onNavigateToMain = {
                    navController.navigate(Screen.Dashboard) {
                        popUpTo(Screen.Onboarding) { inclusive = true }
                    }
                }
            )
        }

        // ── DASHBOARD (BottomBar root) ────────────────────────────────────────
        composable<Screen.Dashboard>(
            enterTransition = { TAB_ENTER },
            exitTransition = { TAB_EXIT },
            popEnterTransition = { TAB_ENTER },
            popExitTransition = { TAB_EXIT },
        ) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                onProfileClick = {
                    navController.navigate(Screen.Profile)
                },
                onNotificationClick = {
                    navController.navigate(Screen.Notification)
                },
                onNamozVaqtiClick = {
                    navController.navigate(Screen.NamozVaqti)
                }
            )
        }

        composable<Screen.NamozVaqti>(
            enterTransition = { STACK_ENTER },
            exitTransition  = { STACK_EXIT  },
            popEnterTransition  = { STACK_POP_ENTER },
            popExitTransition   = { STACK_POP_EXIT  }
        ) {
            val viewModel: PrayerTimesViewModel = hiltViewModel()
            PrayerTimesScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )

        }


        // ── STATS (BottomBar tab) ─────────────────────────────────────────────
        composable<Screen.Stats>(
            enterTransition = { TAB_ENTER },
            exitTransition = { TAB_EXIT },
            popEnterTransition = { TAB_ENTER },
            popExitTransition = { TAB_EXIT },
        ) {
            StatsRoute()
        }

        // ── CALENDAR (BottomBar tab) ──────────────────────────────────────────
        composable<Screen.Calendar>(
            enterTransition = { TAB_ENTER },
            exitTransition = { TAB_EXIT },
            popEnterTransition = { TAB_ENTER },
            popExitTransition = { TAB_EXIT },
        ) {
            val CalendarViewModel: CalendarViewModel = hiltViewModel()
            CalendarScreen(
                viewModel = CalendarViewModel,
            )
        }

        // ── EDUCATION (BottomBar tab) ─────────────────────────────────────────
        composable<Screen.Education>(
            enterTransition = { TAB_ENTER },
            exitTransition = { TAB_EXIT },
            popEnterTransition = { TAB_ENTER },
            popExitTransition = { TAB_EXIT },
        ) {
            val viewModel: EducationViewModel = hiltViewModel()
            EducationScreen(
                onNavigateToDetail = { articleId ->
                    navController.navigate(Screen.EducationDetail(articleId))
                }
            )
        }

        // ── PROFILE (Stack screen — Dashboard dan ochiladi) ───────────────────
        composable<Screen.Profile>(
            enterTransition = { STACK_ENTER },
            exitTransition  = { STACK_EXIT  },
            popEnterTransition  = { STACK_POP_ENTER },
            popExitTransition   = { STACK_POP_EXIT  }
        ) {
            val viewModel: ProfileViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val authorizationLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartIntentSenderForResult(),
            ) { result -> viewModel.handleGoogleAuthorization(result.data) }
            val googleSignInLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) { result -> viewModel.handleGoogleSignIn(result.data) }
            LaunchedEffect(viewModel) {
                viewModel.authorizationIntent.collect { authorizationLauncher.launch(it) }
            }
            LaunchedEffect(viewModel) {
                viewModel.googleSignInIntent.collect { googleSignInLauncher.launch(it) }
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
                onDarkModeToggle = { viewModel.toggleDarkMode(it) },
                onDailyTargetUpdate = { viewModel.updateDailyTarget(it) },
                onProfileUpdate = viewModel::updateProfile,
                onGoogleDriveConnect = viewModel::connectGoogleDrive,
                onGoogleDriveBackup = viewModel::createGoogleDriveBackup,
                onGoogleDriveRestore = viewModel::restoreGoogleDriveBackup,
                onDismissBackupMessage = viewModel::dismissBackupMessage,
                onLogout = viewModel::disconnectGoogleDrive,
                onRestartOnboarding = viewModel::restartOnboarding,
                onBack = { navController.popBackStack() }
            )
        }

        // ── EDUCATION DETAIL (Modal stack) ────────────────────────────────────
        composable<Screen.EducationDetail>(
            enterTransition = { MODAL_ENTER },
            exitTransition  = { MODAL_EXIT  },
            popEnterTransition  = { fadeIn(tween(250)) },
            popExitTransition   = { MODAL_EXIT }
        ) { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EducationDetail>()

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Education)
            }
            val viewModel: EducationViewModel = hiltViewModel(parentEntry)

            val article by viewModel.getArticleById(args.articleId).collectAsStateWithLifecycle()

            article?.let { currentArticle ->
                ArticleDetailScreen(article = currentArticle, onBackClick = { navController.popBackStack() })
            }
        }


        composable<Screen.Notification>(
            enterTransition = { STACK_ENTER },
            exitTransition  = { STACK_EXIT  },
            popEnterTransition  = { STACK_POP_ENTER },
            popExitTransition   = { STACK_POP_EXIT  }
        ) {
            val viewModel: NotificationViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            NotificationScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onEvent = { event -> viewModel.onEvent(event) } // Hamma eventlar bitta lambda orqali ketadi
            )
        }
    }
}
