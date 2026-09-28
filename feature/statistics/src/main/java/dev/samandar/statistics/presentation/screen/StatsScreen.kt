package dev.samandar.statistics.presentation.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.core.designsystem.component.TopBar
import dev.samandar.core.designsystem.motion.QazoScreenReveal
import dev.samandar.statistics.R
import dev.samandar.statistics.domain.model.DailyProgress
import dev.samandar.statistics.domain.model.DayStatus
import dev.samandar.statistics.domain.model.NamozTypeStat
import dev.samandar.statistics.domain.model.StreakStats
import dev.samandar.statistics.presentation.components.StatColors
import dev.samandar.statistics.presentation.screen.components.MonthlyQazoWaveCard
import dev.samandar.statistics.presentation.screen.components.NamozTypeBreakdownCard
import dev.samandar.statistics.presentation.screen.components.StreakCard
import dev.samandar.statistics.presentation.screen.components.WeeklyStatsCard
import dev.samandar.statistics.presentation.viewmodel.MonthlyQazoUiState
import dev.samandar.statistics.presentation.viewmodel.StatsViewModel
import dev.samandar.statistics.presentation.viewmodel.WeeklyStatsUiState

data class Badge(
    val id: String,
    val title: String,
    val emoji: String,
    val color: Color,
    val isUnlocked: Boolean,
    val progress: Float = 1f,
    val progressLabel: String = "",
)

data class StatsUiState(
    val earnedBadges: Int = 4,
    val totalBadges: Int = 12,
    val nextBadge: Badge? = null,
    val allBadges: List<Badge> = emptyList(),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StatsRoute(
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val monthlyUiState by viewModel.monthlyUiState.collectAsStateWithLifecycle()
    val namozTypeStats by viewModel.namozTypeStats.collectAsStateWithLifecycle()
    val streakStats by viewModel.streakStats.collectAsStateWithLifecycle()
    val estimatedFinishDate by viewModel.estimatedFinishDate.collectAsStateWithLifecycle()



    StatsScreen(
        uiState = uiState,
        monthlyUiState = monthlyUiState,
        namozTypeStats = namozTypeStats,
        streakStats = streakStats,
        estimatedFinishDate = estimatedFinishDate,
        onBack = onBack,
        onPreviousWeek = viewModel::goToPreviousWeek,
        onNextWeek = viewModel::goToNextWeek,
        onCurrentWeek = viewModel::goToCurrentWeek,
        onRetry = viewModel::retryWeekly,
        onPreviousMonth = viewModel::goToPreviousMonth,
        onNextMonth = viewModel::goToNextMonth,
        onCurrentMonth = viewModel::goToFocusMonth,
        onRetryMonthly = viewModel::retryMonthly,
        modifier = modifier,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StatsScreen(
    uiState: WeeklyStatsUiState,
    monthlyUiState: MonthlyQazoUiState,
    namozTypeStats: List<NamozTypeStat>,
    streakStats: StreakStats,
    estimatedFinishDate: String,
    onBack: (() -> Unit)? = null,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onCurrentWeek: () -> Unit,
    onRetry: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCurrentMonth: () -> Unit,
    onRetryMonthly: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopBar(
                scrollValue = scroll.value,
                onBack = onBack,
                title = R.string.stats_title,
                subtitle = R.string.stats_subtitle,
            )
        },
    ) { padding ->
        CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(16.dp))

                QazoScreenReveal(index = 0) {
                    StreakCard(stats = streakStats)
                }

                Spacer(Modifier.height(16.dp))


                // ── Haftalik statistika kartasi ───────────────────────────
                QazoScreenReveal(index = 1) {
                    WeeklyStatsCard(
                        uiState = uiState,
                        onPreviousWeek = onPreviousWeek,
                        onNextWeek = onNextWeek,
                        onCurrentWeek = onCurrentWeek,
                        onRetry = onRetry,
                    )
                }
                Spacer(Modifier.height(16.dp))

                QazoScreenReveal(index = 2) {
                    MonthlyQazoWaveCard(
                        uiState = monthlyUiState,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onCurrentMonth = onCurrentMonth,
                        onRetry = onRetryMonthly,
                    )
                }
                Spacer(Modifier.height(16.dp))


                if (namozTypeStats.isNotEmpty()) {
                    QazoScreenReveal(index = 3) {
                        NamozTypeBreakdownCard(
                            stats = namozTypeStats,
                            estimatedFinishDate = estimatedFinishDate,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────
// ProfessionalStatsCard — endi real ma'lumot bilan ishlaydi (Loading / Error / Success)
// ─────────────────────────────────────────────────────────────────────────

@Composable
fun ProfessionalStatsCard(
    uiState: WeeklyStatsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.3f)),
    ) {
        AnimatedContent(
            targetState = when {
                uiState.isLoading -> StatsCardContentType.LOADING
                uiState.errorMessage != null -> StatsCardContentType.ERROR
                else -> StatsCardContentType.SUCCESS
            },
            label = "stats_card_content",
        ) { contentType ->
            when (contentType) {
                StatsCardContentType.LOADING -> StatsCardSkeleton()
                StatsCardContentType.ERROR -> StatsCardError(
                    message = uiState.errorMessage.orEmpty(),
                    onRetry = onRetry,
                )

                StatsCardContentType.SUCCESS -> uiState.weeklyStats?.let { stats ->
                    StatsCardContent(
                        dailyProgress = stats.dailyProgress,
                        completedCount = stats.completedDays,
                        missedCount = stats.missedDays,
                        weeklyPercentage = stats.weeklyPercentage,
                    )
                }
            }
        }
    }
}

private enum class StatsCardContentType { LOADING, ERROR, SUCCESS }

@Composable
private fun StatsCardContent(
    dailyProgress: List<DailyProgress>,
    completedCount: Int,
    missedCount: Int,
    weeklyPercentage: Int,
) {
    val animatedValues = dailyProgress.map { day ->
        val anim = remember(day.date) { Animatable(0f) }
        LaunchedEffect(day.date, day.progress) {
            anim.animateTo(
                targetValue = day.progress,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
            )
        }
        anim.value
    }

    Column(Modifier.padding(20.dp)) {

        // Header
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    "Haftalik statistika",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Faollik: $weeklyPercentage%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBadge(
                    count = completedCount,
                    label = "bajarildi",
                    bgColor = StatColors.FullyRead.copy(0.1f),
                    countColor = StatColors.FullyRead,
                    labelColor = StatColors.FullyRead
                )
                StatBadge(
                    count = missedCount,
                    label = "o'tkazildi",
                    bgColor = StatColors.NotRead.copy(0.1f),
                    countColor = StatColors.NotRead,
                    labelColor = StatColors.NotRead
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Bar chart
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            dailyProgress.forEachIndexed { i, day ->
                val barColor = when (day.status) {
                    DayStatus.FULL -> StatColors.FullyRead
                    DayStatus.PARTIAL -> StatColors.Partial
                    DayStatus.MISSED -> StatColors.NotRead
                    DayStatus.NONE -> MaterialTheme.colorScheme.outlineVariant.copy(0.3f)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Kelajakdagi kunlar uchun minimal "placeholder" bar ko'rsatiladi (0 balandlik chalkash ko'rinmasin).
                    val minHeightFraction =
                        if (day.status == DayStatus.NONE) 0.04f else animatedValues[i]
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .fillMaxHeight(minHeightFraction.coerceAtLeast(0.04f))
                            .clip(
                                RoundedCornerShape(
                                    topStart = 6.dp, topEnd = 6.dp,
                                    bottomStart = 3.dp, bottomEnd = 3.dp
                                )
                            )
                            .background(barColor)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Day labels — bugungi kun bold qilib ajratiladi
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            dailyProgress.forEach { day ->
                val isToday = day.status != DayStatus.NONE &&
                        day.date == dailyProgress.first { it.status != DayStatus.NONE || it == dailyProgress.last() }.date
                Text(
                    day.dayLabel,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.45f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(0.2f),
            thickness = 0.5.dp
        )
        Spacer(Modifier.height(10.dp))

        // Legend
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendItem(color = StatColors.FullyRead, label = "To'liq")
            ChartLegendItem(color = StatColors.Partial, label = "Qisman")
            ChartLegendItem(color = StatColors.NotRead, label = "Bajarilmadi")
            Spacer(Modifier.weight(1f))
            Text(
                "Bu hafta",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun StatsCardSkeleton() {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    val skeletonColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha * 0.5f)

    Column(Modifier.padding(20.dp)) {
        Box(
            Modifier
                .width(150.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(skeletonColor)
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .width(90.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(skeletonColor)
        )
        Spacer(Modifier.height(24.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(100.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            repeat(7) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(0.3f + (it % 3) * 0.2f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(skeletonColor)
                )
            }
        }
    }
}

@Composable
private fun StatsCardError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(28.dp)
        )
        Text(
            "Statistikani yuklab bo'lmadi",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (message.isNotBlank()) {
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        TextButton(onClick = onRetry) {
            Text("Qayta urinish")
        }
    }
}

// ── Yordamchi composable-lar ──

@Composable
private fun StatBadge(
    count: Int,
    label: String,
    bgColor: Color,
    countColor: Color,
    labelColor: Color,
) {
    Surface(shape = RoundedCornerShape(8.dp), color = bgColor) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = countColor,
                fontSize = 18.sp
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.65f),
            fontSize = 11.sp
        )
    }
}
