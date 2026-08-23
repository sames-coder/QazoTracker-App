package dev.samandar.statistics.presentation.screen.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import dev.samandar.statistics.domain.model.DailyProgress
import dev.samandar.statistics.domain.model.DayStatus
import dev.samandar.statistics.presentation.viewmodel.WeeklyStatsUiState
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// Rang palitasi
// ─────────────────────────────────────────────────────────────────────────────

object StatColors {
    val FullyRead = Color(0xFF4CAF82)
    val Partial   = Color(0xFFFFB547)
    val NotRead   = Color(0xFFFF6B6B)
    val Future = Color(0xFFB4B2A9)
}

// ─────────────────────────────────────────────────────────────────────────────
// Asosiy karta
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun WeeklyStatsCard(
    uiState: WeeklyStatsUiState,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onCurrentWeek: () -> Unit,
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
            label = "weekly_card",
        ) { type ->
            when (type) {
                ContentType.LOADING -> SkeletonContent()
                ContentType.ERROR   -> ErrorContent(uiState.errorMessage.orEmpty(), onRetry)
                ContentType.SUCCESS -> uiState.weeklyStats?.let { s ->
                    SuccessContent(
                        dailyProgress    = s.dailyProgress,
                        completedCount   = s.completedDays,
                        missedCount      = s.missedDays,
                        weeklyPercentage = s.weeklyPercentage,
                        weekStart        = s.weekStart,
                        weekEnd          = s.weekEnd,
                        weekOffset       = uiState.weekOffset,
                        canGoForward     = uiState.canGoForward,
                        onPreviousWeek   = onPreviousWeek,
                        onNextWeek       = onNextWeek,
                        onCurrentWeek    = onCurrentWeek,
                    )
                }
            }
        }
    }
}

enum class ContentType { LOADING, ERROR, SUCCESS }

// ─────────────────────────────────────────────────────────────────────────────
// SUCCESS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SuccessContent(
    dailyProgress: List<DailyProgress>,
    completedCount: Int,
    missedCount: Int,
    weeklyPercentage: Int,
    weekStart: LocalDate,
    weekEnd: LocalDate,
    weekOffset: Int,
    canGoForward: Boolean,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onCurrentWeek: () -> Unit,
) {
    val animatedValues = dailyProgress.map { day ->
        val anim = remember(day.date) { Animatable(0f) }
        LaunchedEffect(day.date, day.progress) {
            anim.snapTo(0f)
            anim.animateTo(
                targetValue = day.progress,
                animationSpec = tween(650, easing = FastOutSlowInEasing),
            )
        }
        anim.value
    }

    Column(Modifier.padding(18.dp)) {

        // Header
        WeekHeader(
            weekStart    = weekStart,
            weekEnd      = weekEnd,
            weekOffset   = weekOffset,
            canGoForward = canGoForward,
            onPrevious   = onPreviousWeek,
            onNext       = onNextWeek,
            onCurrentWeek = onCurrentWeek,
        )

        Spacer(Modifier.height(12.dp))

        // 3 chip
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val pctColor = when {
                weeklyPercentage >= 80 -> StatColors.FullyRead
                weeklyPercentage >= 40 -> StatColors.Partial
                else -> StatColors.NotRead
            }
            StatChip("$weeklyPercentage%", "Faollik", pctColor, Modifier.weight(1f))
            StatChip(completedCount.toString(), "To'liq", StatColors.FullyRead, Modifier.weight(1f))
            StatChip(missedCount.toString(), "O'tkazildi", StatColors.NotRead, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))

        // Bar chart — bosib turilganda card balandligi o'zgarmaydi,
        // tooltip Popup orqali card ustida "suzib" chiqadi.
        BarChartSection(
            dailyProgress  = dailyProgress,
            animatedValues = animatedValues,
        )

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.5f), thickness = 0.5.dp)
        Spacer(Modifier.height(10.dp))

        // Legend
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendDot(StatColors.FullyRead, "To'liq")
            LegendDot(StatColors.Partial, "Qisman")
            LegendDot(StatColors.NotRead, "Bajarilmadi")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Header — hafta navigatsiya
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun WeekHeader(
    weekStart: LocalDate,
    weekEnd: LocalDate,
    weekOffset: Int,
    canGoForward: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCurrentWeek: () -> Unit,
) {
    val fmt = DateTimeFormatter.ofPattern("d MMM", Locale("uz"))
    val yearSuffix = if (weekStart.year != LocalDate.now().year) " ${weekStart.year}" else ""

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Haftalik statistika",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "${weekStart.format(fmt)} – ${weekEnd.format(fmt)}$yearSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                fontSize = 11.sp,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AnimatedVisibility(
                visible = weekOffset != 0,
                enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.75f, animationSpec = spring(Spring.DampingRatioMediumBouncy)),
                exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.75f),
            ) {
                NavBtn(
                    icon = Icons.Outlined.Refresh,
                    desc = "Joriy hafta",
                    enabled = true,
                    onClick = onCurrentWeek,
                    accent = true,
                )
            }
            NavBtn(Icons.Outlined.ChevronLeft, "O'tgan hafta", true, onPrevious)
            NavBtn(Icons.Outlined.ChevronRight, "Keyingi hafta", canGoForward, onNext)
        }
    }
}

@Composable
fun NavBtn(
    icon: ImageVector,
    desc: String,
    enabled: Boolean,
    onClick: () -> Unit,
    accent: Boolean = false,
) {
    val haptic = LocalHapticFeedback.current
    val bg = when {
        accent  -> MaterialTheme.colorScheme.primary.copy(0.1f)
        enabled -> MaterialTheme.colorScheme.primary.copy(0.1f)
        else    -> Color.Transparent
    }
    val tint = when {
        accent  -> MaterialTheme.colorScheme.primary
        enabled -> MaterialTheme.colorScheme.primary
        else    -> MaterialTheme.colorScheme.onSurface.copy(0.2f)
    }

    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(bg)
            .then(
                if (enabled) Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    },
                ) else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, desc, tint = tint, modifier = Modifier.size(22.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Bar Chart — bosib turish (press & hold) bilan ishlaydigan, card balandligini
// o'zgartirmaydigan, Popup orqali "suzuvchi" tooltipli grafik.
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BarChartSection(
    dailyProgress: List<DailyProgress>,
    animatedValues: List<Float>,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val gapPx = with(density) { 10.dp.roundToPx() }

    // Qaysi tayoqcha hozir bosilgan holatda (barmoq bosib turibdi)
    var pressedIndex by remember { mutableIntStateOf(-1) }
    // Tooltip Popup composed bo'lib turadigan indeks — chiqish animatsiyasi
    // tugagunicha pressedIndex -1 bo'lsa ham shu qiymat saqlanadi.
    var activeIndex by remember { mutableIntStateOf(-1) }
    val barRects = remember(dailyProgress.size) { arrayOfNulls<Rect>(dailyProgress.size) }

    val tooltipAlpha = remember { Animatable(0f) }
    val tooltipScale = remember { Animatable(0.86f) }

    LaunchedEffect(pressedIndex) {
        if (pressedIndex != -1) {
            activeIndex = pressedIndex
            launch {
                tooltipScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                )
            }
            tooltipAlpha.animateTo(1f, tween(130, easing = FastOutSlowInEasing))
        } else if (activeIndex != -1) {
            launch { tooltipScale.animateTo(0.86f, tween(110)) }
            tooltipAlpha.animateTo(0f, tween(110))
            activeIndex = -1
        }
    }

    Column {
        // Bars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            dailyProgress.forEachIndexed { i, day ->
                val isPressed = pressedIndex == i
                val color = dayColor(day.status, MaterialTheme.colorScheme.outlineVariant.copy(0.25f))

                val scale by animateFloatAsState(
                    targetValue = if (isPressed) 0.92f else 1f,
                    animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                    label = "scale_$i",
                )
                val elevation by animateFloatAsState(
                    targetValue = if (isPressed) 6f else 0f,
                    animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                    label = "elev_$i",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .onGloballyPositioned { coords -> barRects[i] = coords.boundsInWindow() },
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    val h = animatedValues[i].coerceAtLeast(if (day.status == DayStatus.NONE) 0.03f else 0.04f)

                    // Bar
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .fillMaxHeight(h)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                transformOrigin = TransformOrigin(0.5f, 1f)
                            }
                            .shadow(
                                elevation = elevation.dp,
                                shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp),
                                ambientColor = color.copy(0.35f),
                                spotColor = color.copy(0.35f),
                            )
                            .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(
                                if (isPressed)
                                    Brush.verticalGradient(listOf(color, color.copy(0.65f)))
                                else
                                    Brush.verticalGradient(listOf(color.copy(0.8f), color.copy(0.5f)))
                            )
                            .pointerInput(i) {
                                detectTapGestures(
                                    onPress = {
                                        pressedIndex = i
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        try {
                                            awaitRelease()
                                        } finally {
                                            if (pressedIndex == i) pressedIndex = -1
                                        }
                                    }
                                )
                            },
                    )

                    // Bosilgan holat indikatori
                    if (isPressed) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-7).dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Day labels
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            dailyProgress.forEachIndexed { i, day ->
                val isActive = pressedIndex == i
                Text(
                    day.dayLabel,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    color = if (isActive)
                        dayColor(day.status, MaterialTheme.colorScheme.primary)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(0.38f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                )
            }
        }
    }

    // Tooltip — card layoutidan tashqarida, alohida Popup oynasida "suzadi".
    // Shu sababli card balandligi hech qachon o'zgarmaydi.
    if (activeIndex in dailyProgress.indices) {
        val rect = barRects.getOrNull(activeIndex)
        if (rect != null) {
            Popup(
                popupPositionProvider = remember(rect) { TooltipPositionProvider(rect, gapPx) },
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
                    DayTooltip(day = dailyProgress[activeIndex])
                }
            }
        }
    }
}

/**
 * Tooltipni bosilgan tayoqcha tepasida markazlashtirib joylashtiradi.
 * Ekran chetiga chiqib ketmasligi uchun X bo'yicha clamp qilinadi,
 * tepada joy yetmasa tayoqcha ostiga tushiriladi.
 */
private class TooltipPositionProvider(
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
            // Tepada joy yetmasa — tayoqcha ostida ko'rsatamiz
            y = anchorRect.bottom.toInt() + gapPx
        }
        return IntOffset(x, y)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tooltip — ixcham, premium, o'z soyasi va ko'rsatkichi bilan
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DayTooltip(day: DailyProgress) {
    val fmt = DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("uz"))
    val accent = dayColor(day.status, MaterialTheme.colorScheme.outline)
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

                // Sana + status pill — bitta row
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
                    StatusPill(day.status, accent)
                }

                if (day.status == DayStatus.NONE) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Kelajak kun",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                        fontSize = 11.sp,
                    )
                } else {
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
                                NamozList(
                                    label = "O'qildi",
                                    names = day.readNamozNames,
                                    color = StatColors.FullyRead,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (day.missedNamozNames.isNotEmpty()) {
                                NamozList(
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
        }

        // Ko'rsatkich uchburchak — tooltipni tayoqchaga "bog'laydi"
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
private fun StatusPill(status: DayStatus, color: Color) {
    val label = when (status) {
        DayStatus.FULL    -> "To'liq ✓"
        DayStatus.PARTIAL -> "Qisman"
        DayStatus.MISSED  -> "O'tkazildi"
        DayStatus.NONE    -> "Kelajak"
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(0.1f),
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
        )
    }
}

@Composable
private fun NamozList(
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
                Box(
                    Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(color.copy(0.6f))
                )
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
// Stat Chip
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StatChip(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(0.08f),
    ) {
        Column(
            Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = color,
                fontSize = 18.sp,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(0.65f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Legend
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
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
private fun SkeletonContent() {
    val transition = rememberInfiniteTransition(label = "sk")
    val alpha by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sk_a",
    )
    val sh = MaterialTheme.colorScheme.outlineVariant.copy(alpha * 0.45f)

    Column(Modifier.padding(18.dp)) {
        Sk(160.dp, 15.dp, sh)
        Spacer(Modifier.height(5.dp))
        Sk(90.dp, 11.dp, sh)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { Sk(modifier = Modifier.weight(1f), h = 52.dp, color = sh, r = 10.dp) }
        }
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth().height(100.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            listOf(0.6f, 0.88f, 0.42f, 0.72f, 1f, 0.55f, 0.3f).forEach { frac ->
                Sk(modifier = Modifier.weight(1f).fillMaxHeight(frac), h = 4.dp, color = sh, r = 6.dp)
            }
        }
    }
}

@Composable
private fun Sk(
    w: Dp? = null,
    h: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    r: Dp = 7.dp,
) {
    Box(
        modifier = modifier
            .then(if (w != null) Modifier.width(w) else Modifier)
            .height(h)
            .clip(RoundedCornerShape(r))
            .background(color),
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Error
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(26.dp),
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

// ─────────────────────────────────────────────────────────────────────────────
// Helpers
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun dayColor(status: DayStatus, fallback: Color): Color = when (status) {
    DayStatus.FULL    -> StatColors.FullyRead
    DayStatus.PARTIAL -> StatColors.Partial
    DayStatus.MISSED  -> StatColors.NotRead
    DayStatus.NONE    -> fallback
}