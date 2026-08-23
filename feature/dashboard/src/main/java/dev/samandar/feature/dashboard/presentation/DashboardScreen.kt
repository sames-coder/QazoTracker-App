package dev.samandar.feature.dashboard.presentation

import EstimatedFinishContent
import TotalQazoContent
import android.annotation.SuppressLint
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import dev.samandar.core.designsystem.component.dialogs.PremiumDialog
import dev.samandar.core.designsystem.component.snackbar.LocalSnackbarController
import dev.samandar.core.model.NamozType
import dev.samandar.feature.dashboard.presentation.components.HeroCountdownCard
import dev.samandar.feature.dashboard.presentation.components.MotivationCard
import dev.samandar.feature.dashboard.presentation.components.header.DashboardHeaderPremium
import dev.samandar.feature.dashboard.presentation.components.progress_chart.QazoCircularProgressCard
import dev.samandar.feature.dashboard.presentation.components.total_players.TodayPrayersCard
import kotlinx.coroutines.launch
import kotlin.math.min

@SuppressLint("UnusedCrossfadeTargetStateParameter")
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    navController: NavHostController,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit = {},
    onNamozVaqtiClick: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Crossfade(
            targetState = state.isLoading,
            label = "loadingTransition",
            modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
        ) {
            DashboardContent(
                state = state,
                snackbarHostState = snackbarHostState,
                onMarkDone = { type -> viewModel.onMarkDone(type) },
                onUndo = { type -> viewModel.onUndo(type) },
                onProfileClick = onProfileClick,
                viewModel = viewModel,
                onNotificationClick = {
                    onNotificationClick()
                },
                onNamozVaqtiClick = onNamozVaqtiClick
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DashboardContent(
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    onMarkDone: (NamozType) -> Unit,
    onUndo: (NamozType) -> Unit,
    onProfileClick: () -> Unit,
    onNamozVaqtiClick: () -> Unit,
    onNotificationClick: () -> Unit,
    viewModel: DashboardViewModel,
) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbarController.current

    var showTotalQazoDialog by remember { mutableStateOf(false) }
    var showEstimatedFinishDialog by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
        Box(modifier = Modifier.fillMaxSize()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                Spacer(Modifier.height(85.dp))

                HeroCountdownCard(
                    prayerName = state.nextPrayerName,
                    countdown = state.nextPrayerCountdown,
                    currentPrayerProgress = state.currentPrayerProgress,
                    startTimeStr = state.currentPrayerStart,
                    endTimeStr = state.nextPrayerEnd,
                    locationName = state.locationName,
                    prayerTimes = state.heroPrayerTimes,
                    activePrayerKey = state.activePrayerKey,
                    click = { onNamozVaqtiClick() },
                )

                Spacer(Modifier.height(16.dp))

                MotivationCard(
                    completed = state.todayCompleted,
                    target = state.dailyTarget,
                )

                /*Spacer(Modifier.height(14.dp))


                DashboardStatsRow(
                    totalQazo = state.totalRemaining,
                    remainingDays = state.estimatedFinishYear,
                    onTotalClick = {
                        //showTotalQazoDialog = true
                    },
                    onFinishClick = {
                        //showEstimatedFinishDialog = true
                    }
                )
*/
                Spacer(Modifier.height(14.dp))

                TodayPrayersCard(
                    rows = state.todayPrayerRows,
                    onToggle = { type, completed ->
                        viewModel.onToggleTodayPrayer(type, completed)

                        scope.launch {
                            val message = if (completed) {
                                "Bugungi ${type.displayNameUz} namozi ado etildi"
                            } else {
                                "Bugungi ${type.displayNameUz} namozi bekor qilindi"
                            }
                            snackbar.show(message)
                        }
                    },
                    rakatProvider = { type -> viewModel.getRakatForType(type) }
                )


                Spacer(Modifier.height(16.dp))

                QazoCircularProgressCard(
                    totalRemaining = state.totalRemaining,
                    totalRead = state.totalRead,
                    predictedDate = state.estimatedFinishYear
                )
                Spacer(Modifier.height(16.dp))

            }
            BlurTopBar(
                scrollValue = scroll.value,
                userName = state.userName,
                streakDays = state.streakDays,
                isStreakActive = state.isStreakActive,
                onProfileClick = onProfileClick,
                onNotificationClick = { onNotificationClick() }
            )
        }
    }

    if (showTotalQazoDialog) {
        PremiumDialog(
            show = showTotalQazoDialog,
            onDismiss = { showTotalQazoDialog = false },
            title = "Qazo namozlari"
        ) {
            TotalQazoContent(qazoRows = state.qazoRows)
        }
    }
    if (showEstimatedFinishDialog) {
        PremiumDialog(
            show = showEstimatedFinishDialog,
            onDismiss = { showEstimatedFinishDialog = false },
            title = "Bashorat"
        ) {
            EstimatedFinishContent(
                finishYear = state.estimatedFinishYear,
                dailyTarget = state.dailyTarget
            )
        }
    }
}


@Composable
fun BlurTopBar(
    scrollValue: Int,
    userName: String,
    streakDays: Int,
    isStreakActive: Boolean,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val alpha = min(scrollValue.toFloat() / 120f, 1f)

    Box(
        modifier = modifier
            .statusBarsPadding()
            .fillMaxWidth()

    ) {
        // Scroll bo'lganda sekin-asta quyuqlashuvchi effekt (ixtiyoriy)
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { this.alpha = alpha }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                        )
                    )
                )
        )

        // Topbar Kontenti
        DashboardHeaderPremium(
            userName = userName,
            streakDays = streakDays,
            isStreakActive = isStreakActive,
            onNotificationClick = onNotificationClick,
            onSettingsClick = onProfileClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Shishasimon (Glassmorphism) effekt beruvchi Modifier
 */

fun Modifier.glassmorphism(
    backgroundColor: Color = Color(0xFF1E293B),
    backgroundAlpha: Float = 0.40f,
    blurRadius: Dp = 16.dp,
): Modifier = this
    .blur(
        radius = blurRadius,
        edgeTreatment = BlurredEdgeTreatment.Rectangle
    )
    // 3. Shaffof fon rangi
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                backgroundColor.copy(alpha = backgroundAlpha + 0.10f),
                backgroundColor.copy(alpha = backgroundAlpha),
            )
        )
    )
