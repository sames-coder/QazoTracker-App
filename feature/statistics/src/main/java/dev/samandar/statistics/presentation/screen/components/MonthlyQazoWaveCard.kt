package dev.samandar.statistics.presentation.screen.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import dev.samandar.statistics.domain.model.DayStatus
import dev.samandar.statistics.domain.model.MonthlyDayProgress
import dev.samandar.statistics.presentation.viewmodel.MonthlyQazoUiState
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.hypot


@Composable
fun MonthlyQazoWaveCard(
    uiState: MonthlyQazoUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCurrentMonth: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.2f)),
    ) {
        AnimatedContent(
            targetState = when {
                uiState.isLoading -> ContentType.LOADING
                uiState.errorMessage != null -> ContentType.ERROR
                else -> ContentType.SUCCESS
            },
            transitionSpec = { fadeIn(tween(280)) togetherWith fadeOut(tween(180)) },
            label = "monthly_qazo_card",
        ) { type ->
            when (type) {
                ContentType.LOADING -> WaveSkeletonContent()
                ContentType.ERROR -> WaveErrorContent(uiState.errorMessage.orEmpty(), onRetry)
                ContentType.SUCCESS -> uiState.monthlyStats?.let { stats ->
                    MonthSuccessContent(
                        monthStart = stats.monthStart,
                        dailyProgress = stats.dailyProgress,
                        monthOffset = uiState.monthOffset,
                        canGoForward = uiState.canGoForward,
                        canGoBack = uiState.canGoBack,
                        isAtEarliestMonth = uiState.isAtFocusMonth,   // ✅ QO'SHILDI
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onCurrentMonth = onCurrentMonth,
                    )
                }
            }
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// SUCCESS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MonthSuccessContent(
    monthStart: LocalDate,
    dailyProgress: List<MonthlyDayProgress>,
    monthOffset: Int,
    canGoForward: Boolean,
    canGoBack: Boolean,
    isAtEarliestMonth: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCurrentMonth: () -> Unit,
) {
    Column(Modifier.padding(18.dp)) {

        MonthHeader(
            monthStart = monthStart,
            monthOffset = monthOffset,
            canGoForward = canGoForward,
            canGoBack = canGoBack,
            isAtEarliestMonth = isAtEarliestMonth,   // ✅ QO'SHILDI
            onPrevious = onPreviousMonth,
            onNext = onNextMonth,
            onCurrentMonth = onCurrentMonth,
        )

        Spacer(Modifier.height(16.dp))

        WaveChartSection(
            monthStart = monthStart,
            dailyProgress = dailyProgress,
        )

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(0.5f),
            thickness = 0.5.dp
        )
        Spacer(Modifier.height(10.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendDot(StatColors.FullyRead, "To'liq")
            LegendDot(StatColors.Partial, "Qisman")
            LegendDot(StatColors.NotRead, "Qazo")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Header — oy navigatsiya
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MonthHeader(
    monthStart: LocalDate,
    monthOffset: Int,
    canGoForward: Boolean,
    canGoBack: Boolean,
    isAtEarliestMonth: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCurrentMonth: () -> Unit,
) {
    val fmt = DateTimeFormatter.ofPattern("LLLL yyyy", Locale("uz"))

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                "Qazo statistika",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                monthStart.format(fmt).replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                fontSize = 11.sp,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NavBtn(Icons.Outlined.ChevronLeft, "O'tgan oy", canGoBack, onPrevious)

            NavBtn(Icons.Outlined.ChevronRight, "Keyingi oy", canGoForward, onNext)
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// Wave chart — draw-in animatsiya, area fill, press-and-hold tooltip
// ─────────────────────────────────────────────────────────────────────────────

private data class WavePoint(
    val day: MonthlyDayProgress,
    val xFraction: Float,
    val yFraction: Float,
    val color: Color,
)

// Status -> vertikal pozitsiya (0f = eng tepa, 1f = eng past).
// PARTIAL ataylab markazga (0.5f) emas, FULL tomonga yaqinlashtirilgan —
// qisman o'qilgan kun umuman o'qilmagandan yaxshiroq natija ekanini
// vizual ravishda ajratib ko'rsatish uchun.
private const val Y_FULL = 0.16f
private const val Y_PARTIAL = 0.38f
private const val Y_MISSED = 0.85f

private fun yFractionFor(status: DayStatus): Float = when (status) {
    DayStatus.FULL -> Y_FULL
    DayStatus.PARTIAL -> Y_PARTIAL
    DayStatus.MISSED -> Y_MISSED
    DayStatus.NONE -> Y_PARTIAL
}

private fun colorFor(status: DayStatus): Color = when (status) {
    DayStatus.FULL -> StatColors.FullyRead
    DayStatus.PARTIAL -> StatColors.Partial
    DayStatus.MISSED -> StatColors.NotRead
    DayStatus.NONE -> StatColors.Future
}

@Composable
private fun WaveChartSection(
    monthStart: LocalDate,
    dailyProgress: List<MonthlyDayProgress>,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val gapPx = with(density) { 10.dp.roundToPx() }
    val strokeWidthPx = with(density) { 2.dp.toPx() }
    val topPaddingPx = with(density) { 16.dp.toPx() }
    val bottomPaddingPx = with(density) { 12.dp.toPx() }

    val daysInMonth = remember(monthStart) { YearMonth.from(monthStart).lengthOfMonth() }
    val evaluableDays = remember(dailyProgress) {
        dailyProgress.filter { it.status != DayStatus.NONE }.sortedBy { it.date }
    }

    val points = remember(evaluableDays, daysInMonth) {
        evaluableDays.map { day ->
            val dayIndex = day.date.dayOfMonth - 1
            val xFraction = if (daysInMonth <= 1) 0f else dayIndex / (daysInMonth - 1f)
            WavePoint(
                day = day,
                xFraction = xFraction,
                yFraction = yFractionFor(day.status),
                color = colorFor(day.status),
            )
        }
    }

    val reveal = remember { Animatable(0f) }
    LaunchedEffect(points) {
        reveal.snapTo(0f)
        if (points.size > 1) {
            reveal.animateTo(
                1f,
                tween(durationMillis = 240 + points.size * 24, easing = FastOutSlowInEasing)
            )
        } else {
            reveal.snapTo(1f)
        }
    }

    var pressedIndex by remember { mutableIntStateOf(-1) }
    var activeIndex by remember { mutableIntStateOf(-1) }
    var canvasBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
    var canvasSizePx by remember { mutableStateOf(IntSize.Zero) }

    val tooltipAlpha = remember { Animatable(0f) }
    val tooltipScale = remember { Animatable(0.86f) }

    LaunchedEffect(pressedIndex) {
        if (pressedIndex != -1) {
            activeIndex = pressedIndex
            launch {
                tooltipScale.animateTo(
                    1f,
                    spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)
                )
            }
            tooltipAlpha.animateTo(1f, tween(130, easing = FastOutSlowInEasing))
        } else if (activeIndex != -1) {
            launch { tooltipScale.animateTo(0.86f, tween(110)) }
            tooltipAlpha.animateTo(0f, tween(110))
            activeIndex = -1
        }
    }
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .onGloballyPositioned { canvasBoundsInWindow = it.boundsInWindow() }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .onSizeChanged { canvasSizePx = it }
                .pointerInput(points, canvasSizePx) {
                    if (points.isEmpty()) return@pointerInput
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val chartH = (h - topPaddingPx - bottomPaddingPx).coerceAtLeast(1f)
                    val hitRadiusPx = with(density) { 22.dp.toPx() }

                    detectTapGestures(
                        onPress = { tapOffset ->
                            val nearestIndex = points.indices.minByOrNull { i ->
                                val px = points[i].xFraction * w
                                val py = topPaddingPx + points[i].yFraction * chartH
                                hypot((tapOffset.x - px).toDouble(), (tapOffset.y - py).toDouble())
                            }
                            val nearest = nearestIndex?.let { i ->
                                val px = points[i].xFraction * w
                                val py = topPaddingPx + points[i].yFraction * chartH
                                val dist = hypot(
                                    (tapOffset.x - px).toDouble(),
                                    (tapOffset.y - py).toDouble()
                                )
                                if (dist <= hitRadiusPx) i else null
                            }
                            if (nearest != null) {
                                pressedIndex = nearest
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                try {
                                    awaitRelease()
                                } finally {
                                    if (pressedIndex == nearest) pressedIndex = -1
                                }
                            }
                        }
                    )
                }
        ) {
            if (points.isEmpty()) return@Canvas

            val w = size.width
            val h = size.height
            val chartH = (h - topPaddingPx - bottomPaddingPx).coerceAtLeast(1f)

            fun px(p: WavePoint) = Offset(p.xFraction * w, topPaddingPx + p.yFraction * chartH)

            drawLine(
                color = Color.Gray.copy(alpha = 0.14f),
                start = Offset(0f, topPaddingPx + 0.5f * chartH),
                end = Offset(w, topPaddingPx + 0.5f * chartH),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 7f)),
            )

            val n = points.size
            val segmentCount = (n - 1).coerceAtLeast(0)
            val globalProgress = reveal.value * segmentCount
            val currentSegmentIndex =
                globalProgress.toInt().coerceIn(0, (segmentCount - 1).coerceAtLeast(0))
            val currentSegmentProgress = (globalProgress - currentSegmentIndex).coerceIn(0f, 1f)

            for (i in 0 until segmentCount) {
                val p0 = px(points[maxOf(i - 1, 0)])
                val p1 = px(points[i])
                val p2 = px(points[i + 1])
                val p3 = px(points[minOf(i + 2, n - 1)])

                // ✅ Tarang 6 → 8: yumshoqroq, lekin haddan tashqari "silliqlashtirib
                // yubormaydi" — har kunlik status hali ham aniq ko'rinadi.
                val cp1 = Offset(p1.x + (p2.x - p0.x) / 8f, p1.y + (p2.y - p0.y) / 8f)
                val cp2 = Offset(p2.x - (p3.x - p1.x) / 8f, p2.y - (p3.y - p1.y) / 8f)

                val segmentPath = Path().apply {
                    moveTo(p1.x, p1.y)
                    cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, p2.x, p2.y)
                }

                val show = when {
                    i < currentSegmentIndex -> 1f
                    i == currentSegmentIndex -> currentSegmentProgress
                    else -> 0f
                }
                if (show <= 0f) continue

                val measure = PathMeasure().apply { setPath(segmentPath, false) }
                val length = measure.length
                val partialPath = Path()
                measure.getSegment(0f, length * show, partialPath, true)

                // ✅ Har segment o'z kunining haqiqiy holat rangida — yashil/sariq/qizil
                val segmentColor = points[i + 1].color

                // ✅ Ingichka chiziq — 3dp → 2dp, yumshoq StrokeCap.Round bilan
                drawPath(
                    path = partialPath,
                    color = segmentColor,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                )

                if (show >= 1f) {
                    val areaPath = Path().apply {
                        addPath(segmentPath)
                        lineTo(p2.x, h)
                        lineTo(p1.x, h)
                        close()
                    }
                    // ✅ Gradient fill — tepada rangning o'zi, pastda shaffof
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(segmentColor.copy(alpha = 0.20f), Color.Transparent),
                            startY = 0f,
                            endY = h,
                        ),
                    )
                }
            }

            if (points.isNotEmpty() && points.last().xFraction < 1f) {
                val last = px(points.last())
                drawLine(
                    color = StatColors.Future.copy(alpha = 0.3f),
                    start = last,
                    end = Offset(w, last.y),
                    strokeWidth = strokeWidthPx * 0.6f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 6f)),
                )
            }

            points.forEachIndexed { i, p ->
                val visible = i <= currentSegmentIndex || segmentCount == 0
                if (!visible) return@forEachIndexed
                val center = px(p)
                val isLast = i == n - 1
                val isPressed = i == pressedIndex
                val radius = when {
                    isPressed -> 5.dp.toPx()
                    isLast -> 4.dp.toPx()
                    else -> 2.2.dp.toPx()
                }
                if (isLast || isPressed) {
                    drawCircle(color = surfaceColor, radius = radius + 2.dp.toPx(), center = center)
                }
                drawCircle(color = p.color, radius = radius, center = center)
            }
        }

        if (activeIndex in points.indices) {
            val bounds = canvasBoundsInWindow
            if (bounds != null && canvasSizePx.width > 0) {
                val point = points[activeIndex]
                val chartH =
                    (canvasSizePx.height - topPaddingPx - bottomPaddingPx).coerceAtLeast(1f)
                val anchorX = bounds.left + point.xFraction * canvasSizePx.width
                val anchorY = bounds.top + topPaddingPx + point.yFraction * chartH
                val anchorRect = Rect(anchorX - 4f, anchorY - 4f, anchorX + 4f, anchorY + 4f)

                Popup(
                    popupPositionProvider = remember(anchorRect) {
                        WaveTooltipPositionProvider(
                            anchorRect,
                            gapPx
                        )
                    },
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false,
                    ),
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            alpha = tooltipAlpha.value
                            scaleX = tooltipScale.value
                            scaleY = tooltipScale.value
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                    ) {
                        MonthDayTooltip(day = points[activeIndex].day)
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(4.dp))

    Row(Modifier.fillMaxWidth()) {
        val labelDays = (1..daysInMonth step 5).toList()
            .let { if (it.last() != daysInMonth) it + daysInMonth else it }
        labelDays.forEach { d ->
            val fraction = if (daysInMonth <= 1) 0f else (d - 1) / (daysInMonth - 1f)
            Text(
                d.toString(),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.38f),
                fontSize = 10.sp,
                textAlign = when {
                    fraction < 0.05f -> TextAlign.Start
                    fraction > 0.95f -> TextAlign.End
                    else -> TextAlign.Center
                },
            )
        }
    }
}

/**
 * Bosilgan nuqta tepasida markazlashtirib tooltipni joylashtiradi.
 * Ekran chetiga chiqib ketmasligi uchun clamp qilinadi, tepada joy
 * yetmasa nuqta ostiga tushadi.
 */
private class WaveTooltipPositionProvider(
    private val anchorRect: Rect,
    private val gapPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val anchorCenterX = anchorRect.center.x.toInt()
        val maxX = (windowSize.width - popupContentSize.width - gapPx).coerceAtLeast(gapPx)
        val x = (anchorCenterX - popupContentSize.width / 2).coerceIn(gapPx, maxX)

        var y = anchorRect.top.toInt() - popupContentSize.height - gapPx
        if (y < gapPx) {
            y = anchorRect.bottom.toInt() + gapPx
        }
        return IntOffset(x, y)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tooltip
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MonthDayTooltip(day: MonthlyDayProgress) {
    val fmt = DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("uz"))
    val accent = colorFor(day.status)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier
                .widthIn(max = 226.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(14.dp),
                    ambientColor = accent.copy(0.25f),
                    spotColor = accent.copy(0.3f),
                ),
            shape = RoundedCornerShape(14.dp),
            color = surfaceColor,
            border = BorderStroke(0.5.dp, accent.copy(0.22f)),
        ) {
            Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        day.date.format(fmt),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                    )
                    val label = when (day.status) {
                        DayStatus.FULL -> "To'liq ✓"
                        DayStatus.PARTIAL -> "Qisman"
                        DayStatus.MISSED -> "Qazo"
                        DayStatus.NONE -> "Kelajak"
                    }
                    Surface(shape = RoundedCornerShape(20.dp), color = accent.copy(0.1f)) {
                        Text(
                            label,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                        )
                    }
                }

                Spacer(Modifier.height(5.dp))
                Text(
                    "${day.readCount} / ${day.totalCount} namoz bajarildi",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.7f),
                    fontSize = 11.sp,
                )

                if (day.readNamozNames.isNotEmpty() || day.missedNamozNames.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (day.readNamozNames.isNotEmpty()) {
                            TooltipNamozList(
                                label = "O'qildi",
                                names = day.readNamozNames,
                                color = StatColors.FullyRead,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (day.missedNamozNames.isNotEmpty()) {
                            TooltipNamozList(
                                label = "O'qilmadi",
                                names = day.missedNamozNames,
                                color = StatColors.NotRead,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        Canvas(modifier = Modifier.size(width = 12.dp, height = 6.dp)) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2f, size.height)
                close()
            }
            drawPath(path, color = surfaceColor)
        }
    }
}

@Composable
private fun TooltipNamozList(
    label: String,
    names: List<String>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(0.75f),
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
        )
        Spacer(Modifier.height(4.dp))
        names.forEach { name ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 1.5.dp),
            ) {
                Box(Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(color.copy(0.6f)))
                Spacer(Modifier.width(5.dp))
                Text(
                    name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.75f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Legend
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(color))
        Spacer(Modifier.width(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
            fontSize = 11.sp,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Skeleton
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WaveSkeletonContent() {
    val transition = rememberInfiniteTransition(label = "sk")
    val alpha by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            tween(700, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "sk_a",
    )
    val sh = MaterialTheme.colorScheme.outlineVariant.copy(alpha * 0.45f)

    Column(Modifier.padding(18.dp)) {
        Box(Modifier
            .width(160.dp)
            .height(15.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(sh))
        Spacer(Modifier.height(5.dp))
        Box(Modifier
            .width(90.dp)
            .height(11.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(sh))
        Spacer(Modifier.height(20.dp))
        Box(Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(sh))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Error
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WaveErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Outlined.ErrorOutline,
            null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(28.dp),
        )
        Text(
            "Statistikani yuklab bo'lmadi",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (message.isNotBlank()) {
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        TextButton(onClick = onRetry) { Text("Qayta urinish") }
    }
}
