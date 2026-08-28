
package dev.samandar.qazotracker.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import dev.samandar.statistics.presentation.screen.StatsScreen
import dev.samandar.statistics.presentation.screen.StatsUiState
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

// ─── Animatsiya konstantalari ─────────────────────────────────────────────────
private val TAB_SPRING = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

private val PUSH_TWEEN = tween<IntOffset>(durationMillis = 320, easing = FastOutSlowInEasing)
private val PUSH_FADE  = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
private val POP_TWEEN  = tween<IntOffset>(durationMillis = 280, easing = FastOutSlowInEasing)
private val POP_FADE   = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)

// BottomBar tab o'tishi — CrossFade
private val TAB_ENTER = fadeIn(tween(200, easing = LinearOutSlowInEasing))
private val TAB_EXIT  = fadeOut(tween(150, easing = FastOutLinearInEasing))

// Stack push: pastdan yuqoriga + fade in
private val STACK_ENTER = slideInVertically(PUSH_TWEEN) { it / 12 } + fadeIn(PUSH_FADE)
private val STACK_EXIT  = fadeOut(PUSH_FADE)

// Stack pop: pastga + fade out
private val STACK_POP_ENTER = fadeIn(POP_FADE)
private val STACK_POP_EXIT  = slideOutVertically(POP_TWEEN) { it / 12 } + fadeOut(POP_FADE)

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
        // Global default — BottomBar tab o'tishlari uchun CrossFade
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
            enterTransition = { STACK_ENTER },
            exitTransition  = { STACK_EXIT  },
            popEnterTransition  = { STACK_POP_ENTER },
            popExitTransition   = { STACK_POP_EXIT  }
        ) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                onProfileClick = {
                    navController.navigate(Screen.Profile)
                },
                navController = navController,
                onNotificationClick = {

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
            enterTransition = { STACK_ENTER },
            exitTransition  = { STACK_EXIT  },
            popEnterTransition  = { STACK_POP_ENTER },
            popExitTransition   = { STACK_POP_EXIT  }
        ) {
            StatsRoute(
                onBack = { navController.popBackStack() }
            )
        }

        // ── CALENDAR (BottomBar tab) ──────────────────────────────────────────
        composable<Screen.Calendar>(
            enterTransition = { STACK_ENTER },
            exitTransition  = { STACK_EXIT  },
            popEnterTransition  = { STACK_POP_ENTER },
            popExitTransition   = { STACK_POP_EXIT  }
        ) {
            val CalendarViewModel: CalendarViewModel = hiltViewModel()
            CalendarScreen(
                viewModel = CalendarViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // ── EDUCATION (BottomBar tab) ─────────────────────────────────────────
        composable<Screen.Education>(
            enterTransition = { STACK_ENTER },
            exitTransition  = { STACK_EXIT  },
            popEnterTransition  = { STACK_POP_ENTER },
            popExitTransition   = { STACK_POP_EXIT  }
        ) {
            val viewModel: EducationViewModel = hiltViewModel()
            val articles by viewModel.state.collectAsStateWithLifecycle()
            EducationScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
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
            ProfileScreen(
                state = state,
                onDarkModeToggle = { viewModel.toggleDarkMode(it) },
                onDailyTargetUpdate = { viewModel.updateDailyTarget(it) },
                onLogout = {},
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
            // 1. Argumentni xavfsiz olamiz
            val args = backStackEntry.toRoute<Screen.EducationDetail>()

            // 2. O'sha ekranga tegishli ViewModel'ni hilt orqali chaqiramiz
            val viewModel: EducationViewModel = hiltViewModel()

            // 3. ViewModel'dagi funksiya orqali kerakli maqolani kuzatib boramiz
            val article by viewModel.getArticleById(args.articleId).collectAsStateWithLifecycle()

            // 4. UI qismini chizamiz (Masalan, article null bo'lmasa uning ma'lumotlarini ko'rsatamiz)
            article?.let { currentArticle ->
                // EducationDetailScreen(article = currentArticle)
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