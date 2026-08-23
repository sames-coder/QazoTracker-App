package dev.samandar.calendar.presentation.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val dayDetail by viewModel.dayDetail.collectAsState()

    val today = remember { LocalDate.now() }
    val listState = rememberLazyListState()
    val yearRowState = rememberLazyListState()
    val snackbar = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current

    // Subtitle fade: birinchi item scroll bo'la boshlaganda yo'qoladi
    val subtitleAlpha by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 0f
            else (1f - listState.firstVisibleItemScrollOffset / 60f).coerceIn(0f, 1f)
        }
    }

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

    // Yil o'zgarganda scroll
    LaunchedEffect(state.selectedYear, state.minYear) {
        val yearIdx = (state.selectedYear - state.minYear).coerceAtLeast(0)
        yearRowState.animateScrollToItem((yearIdx - 2).coerceAtLeast(0))
        // LazyColumn item indekslari:
        // 0 = stickyHeader (year chips)
        // 1 = statistika banner
        // 2 = legend
        // 3..14 = 12 oy
        if (state.selectedYear == today.year) {
            listState.animateScrollToItem(index = 2 + today.monthValue)
        } else {
            listState.scrollToItem(0)
        }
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

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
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

                // ── Yillik statistika (scroll) ────────────────────────────────
                item(key = "stats") {
                    AnimatedContent(
                        targetState = state.selectedYear,
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                        label = "stats_anim",
                    ) { year ->
                        YearlyStatsBanner(
                            days = state.groupedDays.values.flatten(),
                            today = today,
                            selectedYear = year,
                        )
                    }
                }
                // ── 12 oy (scroll) ────────────────────────────────────────────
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