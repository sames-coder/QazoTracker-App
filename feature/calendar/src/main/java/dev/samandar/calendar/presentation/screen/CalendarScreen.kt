package dev.samandar.calendar.presentation.screen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import dev.samandar.calendar.R
import dev.samandar.calendar.presentation.CalendarIntent
import dev.samandar.calendar.presentation.DayDetailUiState
import dev.samandar.calendar.presentation.MarkResult
import dev.samandar.calendar.presentation.screen.yearSelector.YearSelectorRow
import dev.samandar.calendar.presentation.screen.yearlyStatsBanner.YearlyStatsBanner
import dev.samandar.calendar.presentation.viewmodel.CalendarViewModel
import dev.samandar.core.designsystem.component.TopBar
import dev.samandar.core.designsystem.component.snackbar.AppSnackbar
import dev.samandar.core.designsystem.motion.QazoScreenReveal
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onBack: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dayDetail by viewModel.dayDetail.collectAsStateWithLifecycle()

    val today = remember { LocalDate.now() }
    val listState = rememberLazyListState()
    val yearRowState = rememberLazyListState()
    val snackbar = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current

    // TopBar divider: birinchi item ko'rinmay qolgandan keyin paydo bo'ladi
    val dividerAlpha by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 80f).coerceIn(0f, 1f)
        }
    }
    val dividerAnim by animateFloatAsState(
        targetValue = dividerAlpha,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "divider",
    )

    // Snackbar events
    /*LaunchedEffect(Unit) {
        viewModel.event.collect { result ->
            when (result) {
                is MarkResult.Success ->
                    snackbar.showSnackbar("${result.type.displayNameUz} bajarildi ✓")

                is MarkResult.GapError ->
                    snackbar.showSnackbar(
                        message = "${result.type.displayNameUz} — avval oldingi kunlarni to'ldiring",
                        duration = SnackbarDuration.Long,
                    )
            }
        }
    }*/
    LaunchedEffect(Unit) {
        viewModel.event.collect { result ->
            when (result) {
                is MarkResult.Success ->
                    snackbar.showSnackbar("${result.type.displayNameUz} bajarildi ✓")

                is MarkResult.GapError -> {
                    val message = if (result.earliestGapDate != null) {
                        "${result.type.displayNameUz} — avval ${result.earliestGapDate.dayOfMonth}." +
                                "${result.earliestGapDate.monthValue}.${result.earliestGapDate.year} kunini to'ldiring"
                    } else {
                        "${result.type.displayNameUz} — avval oldingi kunlarni to'ldiring"
                    }
                    snackbar.showSnackbar(message = message, duration = SnackbarDuration.Long)
                }
            }
        }
    }

    var hasAppliedInitialPosition by rememberSaveable { mutableStateOf(false) }
    var displayedYear by rememberSaveable { mutableIntStateOf(0) }

    // Bootstrap paytida scroll hech qachon boshlanmaydi. Haqiqiy yil va data
    // kelgach bir marta statik joylashadi; faqat user yil almashtirsa animate qiladi.
    LaunchedEffect(state.isReady, state.selectedYear, state.minYear) {
        if (!state.isReady) return@LaunchedEffect

        val yearIdx = (state.selectedYear - state.minYear).coerceAtLeast(0)
        val yearRowTarget = (yearIdx - 2).coerceAtLeast(0)
        val monthTarget = if (state.selectedYear == today.year) {
            1 + today.monthValue
        } else {
            0
        }

        if (!hasAppliedInitialPosition) {
            yearRowState.scrollToItem(yearRowTarget)
            listState.scrollToItem(monthTarget)
            hasAppliedInitialPosition = true
        } else if (displayedYear != state.selectedYear) {
            yearRowState.animateScrollToItem(yearRowTarget)
            listState.animateScrollToItem(monthTarget)
        }
        displayedYear = state.selectedYear
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .padding(bottom = 0.dp),
                snackbar = { AppSnackbar(data = it) }
            )
                       },
        topBar = {
            Column {
                TopBar(
                    scrollValue = listState.firstVisibleItemScrollOffset,
                    onBack = onBack,
                    title = R.string.calendar_title,
                    subtitle = R.string.calendar_subtitle,
                )

                // Divider — scroll boshlanganda paydo bo'ladi
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .alpha(dividerAnim)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                )
            }
        },
    ) { padding ->
        CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
            if (!state.isReady) {
                CalendarLoadingPlaceholder(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                )
            } else {
                QazoScreenReveal(
                    index = 0,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 48.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {

                // ── STICKY: yil chips ─────────────────────────────────────────
                stickyHeader(key = "year_row") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(top = 4.dp, bottom = 12.dp),
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            YearSelectorRow(
                                selectedYear = state.selectedYear,
                                minYear = state.minYear,
                                startPrayingYear = state.startPrayingYear,   // ← YANGI parametr
                                rowState = yearRowState,
                                onYearSelected = { viewModel.onIntent(CalendarIntent.ChangeYear(it)) },
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f),
                                border = BorderStroke(
                                    width = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                ),
                            ) {
                                Box(
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 4.dp
                                    )
                                ) {
                                    CalendarLegend()
                                }
                            }
                        }

                    }

                }

                        // Yillik statistika ViewModelda hisoblanadi; Compose har
                        // recompositionda 365 kunni qayta filter qilmaydi.
                        item(key = "stats") {
                            YearlyStatsBanner(
                                summary = state.annualSummary,
                                selectedYear = state.selectedYear,
                            )
                        }
                        // ── 12 oy (scroll) ────────────────────────────────────
                        items(
                            count = 12,
                            key = { "month_${state.selectedYear}_${it + 1}" },
                        ) { i ->
                            MonthCard(
                                month = i + 1,
                                year = state.selectedYear,
                                days = state.groupedDays[i + 1].orEmpty(),
                                today = today,
                                onDayClick = { date ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.onIntent(CalendarIntent.SelectDate(date))
                                },
                            )
                        }
                    }
                }
            }
        }


        // ── Day Detail Sheet ──────────────────────────────────────────────
        when (val d = dayDetail) {
            is DayDetailUiState.Ready -> DayDetailsSheet(
                date = d.date,
                entity = d.entity,
                markableTypes = d.markableTypes,
                pendingType = d.pendingType,
                today = today,
                onDismiss = { viewModel.onIntent(CalendarIntent.DismissDetail) },
                onPrayerClick = { type ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.onIntent(CalendarIntent.MarkAsDone(type, d.date))
                },
            )

            is DayDetailUiState.Loading,
            DayDetailUiState.Idle,
                -> Unit
        }
    }
}

@Composable
private fun CalendarLoadingPlaceholder(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 2.dp,
        )
    }
}
