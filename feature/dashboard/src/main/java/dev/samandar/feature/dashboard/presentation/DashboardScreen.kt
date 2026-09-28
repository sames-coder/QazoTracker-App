package dev.samandar.feature.dashboard.presentation

import EstimatedFinishContent
import TotalQazoContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.samandar.core.designsystem.component.dialogs.PremiumDialog
import dev.samandar.core.designsystem.component.snackbar.LocalSnackbarController
import dev.samandar.core.designsystem.motion.QazoScreenReveal
import dev.samandar.feature.dashboard.presentation.components.HeroCountdownCard
import dev.samandar.feature.dashboard.presentation.components.MotivationCard
import dev.samandar.feature.dashboard.presentation.components.header.DashboardHeaderPremium
import dev.samandar.feature.dashboard.presentation.components.progress_chart.QazoCircularProgressCard
import dev.samandar.feature.dashboard.presentation.components.total_players.TodayPrayersCard
import kotlinx.coroutines.launch
import kotlin.math.min

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit = {},
    onNamozVaqtiClick: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        // Crossfade bu yerda ikki og'ir Dashboard daraxtini bir vaqtda compose
        // qilardi. State ichidagi cardlar o'z qiymatini silliq yangilaydi, shuning
        // uchun bitta daraxt jank xavfini sezilarli kamaytiradi.
        Box(modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding())) {
            DashboardContent(
                state = state,
                onProfileClick = onProfileClick,
                viewModel = viewModel,
                onNotificationClick = onNotificationClick,
                onNamozVaqtiClick = onNamozVaqtiClick,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalHazeMaterialsApi::class)
@Composable
private fun DashboardContent(
    state: DashboardUiState,
    onProfileClick: () -> Unit,
    onNamozVaqtiClick: () -> Unit,
    onNotificationClick: () -> Unit,
    viewModel: DashboardViewModel,
) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbarController.current

    val hazeState = remember { HazeState() }

    var showTotalQazoDialog by remember { mutableStateOf(false) }
    var showEstimatedFinishDialog by remember { mutableStateOf(false) }
    var contentVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { contentVisible = true }

    CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.07f),
                                MaterialTheme.colorScheme.background,
                                MaterialTheme.colorScheme.background,
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(horizontal = 20.dp)
                    .haze(hazeState)
            ) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                Spacer(Modifier.height(85.dp))


                DashboardReveal(visible = contentVisible, index = 0) {
                    HeroCountdownCard(
                        prayerName = state.nextPrayerName,
                        countdown = state.nextPrayerCountdown,
                        currentPrayerProgress = state.currentPrayerProgress,
                        startTimeStr = state.currentPrayerStart,
                        endTimeStr = state.nextPrayerEnd,
                        locationName = state.locationName,
                        prayerTimes = state.heroPrayerTimes,
                        activePrayerKey = state.activePrayerKey,
                        click = onNamozVaqtiClick,
                    )
                }

                Spacer(Modifier.height(16.dp))

                DashboardReveal(visible = contentVisible, index = 1) {
                    MotivationCard(completed = state.todayCompleted, target = state.dailyTarget)
                }

                Spacer(Modifier.height(14.dp))


                DashboardReveal(visible = contentVisible, index = 2) {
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
                        rakatProvider = viewModel::getRakatForType,
                    )
                }


                Spacer(Modifier.height(16.dp))

                DashboardReveal(visible = contentVisible, index = 3) {
                    QazoCircularProgressCard(
                        totalRemaining = state.totalRemaining,
                        totalRead = state.totalRead,
                        predictedDate = state.estimatedFinishYear,
                    )
                }
                Spacer(Modifier.height(16.dp))

            }
            BlurTopBar(
                scrollValue = scroll.value,
                userName = state.userName,
                streakDays = state.streakDays,
                isStreakActive = state.isStreakActive,
                onProfileClick = onProfileClick,
                onNotificationClick = { onNotificationClick() },
                modifier = Modifier
                    .hazeChild(
                        state = hazeState,
                        style = HazeStyle(
                            blurRadius = 40.dp,
                            tint = HazeTint(MaterialTheme.colorScheme.background.copy(0.5f)),
                            noiseFactor = 0.2f
                        )
                    )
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
private fun DashboardReveal(
    visible: Boolean,
    index: Int,
    content: @Composable () -> Unit,
) {
    QazoScreenReveal(
        index = index,
        visible = visible,
        content = content,
    )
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
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { this.alpha = alpha }
                .background(MaterialTheme.colorScheme.background.copy(0.8f))
        )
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
