package dev.samandar.calendar.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.calendar.domain.model.CalendarDay
import dev.samandar.core.database.entity.QazoDayStatus
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private object Tokens {
    // Backgrounds
    val Surface = Color(0xFF111118)
    val Surface2 = Color(0xFF18181F)
    val Surface3 = Color(0xFF1E1E28)

    // Borders
    val Border = Color(0x0FFFFFFF)   // 6% white
    val Border2 = Color(0x1AFFFFFF)   // 10% white

    // Text
    val TextPrimary = Color(0xFFF0F0F8)
    val TextMuted = Color(0x8CF0F0F8)   // 55%
    val TextHint = Color(0x4DF0F0F8)   // 30%
}


@Composable
fun CalendarLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendDot(color = CalendarColors.FullyRead, label = "To'liq")
        LegendDivider()
        LegendDot(color = CalendarColors.Partial, label = "Qisman")
        LegendDivider()
        LegendDot(color = CalendarColors.NotRead, label = "O'qilmagan")
        LegendDivider()
        LegendDot(color = CalendarColors.Today, label = "Bugun")
        LegendDivider()
        LegendDot(color = CalendarColors.Future, label = "Kelgusi")
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(0.5f),
        )
    }
}

@Composable
private fun LegendDivider() {
    Box(
        modifier = Modifier
            .size(width = 1.dp, height = 9.dp)
            .background(Tokens.Border2),
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// OY KARTASI
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun MonthCard(
    month: Int,
    year: Int,
    days: List<CalendarDay>,
    today: LocalDate,
    onDayClick: (LocalDate) -> Unit,
) {
    val firstOfMonth = remember(year, month) { LocalDate.of(year, month, 1) }
    val isCurrentMonth = today.year == year && today.monthValue == month
    val isFutureMonth = firstOfMonth.isAfter(today.withDayOfMonth(1))

    val monthName = remember(year, month) {
        firstOfMonth.month
            .getDisplayName(TextStyle.FULL_STANDALONE, Locale("uz"))
            .replaceFirstChar { it.uppercase() }
    }

    val realDays = remember(days, today) {
        days.filter {
            !it.isPadding &&
                    !it.date.isAfter(today) &&
                    it.status != QazoDayStatus.NOT_APPLICABLE
        }
    }

    val total = realDays.size
    val fullyRead = realDays.count { it.status == QazoDayStatus.FULLY_READ }
    val monthPct = if (total > 0) fullyRead.toFloat() / total else 0f

    val animMonthPct by animateFloatAsState(
        targetValue = monthPct,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "month_ring_pct",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                width = if (isCurrentMonth) 1.dp else 0.5.dp,
                color = if (isCurrentMonth) CalendarColors.Today.copy(alpha = 0.35f) else Tokens.Border,
                shape = RoundedCornerShape(16.dp),
            )
            .padding(16.dp),
    ) {
        Column {

            MonthHeader(
                monthName = monthName,
                isCurrentMonth = isCurrentMonth,
                isFutureMonth = isFutureMonth,
                fullyRead = fullyRead,
                total = total,
                progressColor = progressColor(monthPct),
                animPct = animMonthPct,
            )

            Spacer(Modifier.height(12.dp))
            WeekDayHeader()
            Spacer(Modifier.height(4.dp))
            DaysGrid(days = days, today = today, onClick = onDayClick)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// OY SARLAVHASI
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MonthHeader(
    monthName: String,
    isCurrentMonth: Boolean,
    isFutureMonth: Boolean,
    fullyRead: Int,
    total: Int,
    progressColor: Color,
    animPct: Float,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Chap: oy nomi + badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = monthName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            )
            if (isCurrentMonth) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(CalendarColors.Today.copy(alpha = 0.12f))
                        .border(
                            width = 0.5.dp,
                            color = CalendarColors.Today.copy(alpha = 0.40f),
                            shape = RoundedCornerShape(5.dp),
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "JORIY",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CalendarColors.Today,
                        letterSpacing = 0.06.sp,
                    )
                }
            }
        }

        // O'ng: mini ring + raqam
        if (!isFutureMonth && total > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "$fullyRead/$total",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyMedium,
                )
                MiniRingProgress(
                    progress = animPct,
                    color = progressColor,
                    size = 22.dp,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// MINI DOIRA PROGRESS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MiniRingProgress(
    progress: Float,
    color: Color,
    size: Dp,
) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = this.size.minDimension * 0.14f
        val inset = stroke / 2f
        val arcSize = Size(
            width = this.size.width - stroke,
            height = this.size.height - stroke,
        )
        // Track
        drawArc(
            color = color.copy(alpha = 0.12f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
            topLeft = Offset(inset, inset),
            size = arcSize,
        )
        // Fill
        if (progress > 0f) {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
                topLeft = Offset(inset, inset),
                size = arcSize,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HAFTA KUNLARI SARLAVHASI
// ─────────────────────────────────────────────────────────────────────────────

private val WEEK_LABELS = listOf("Du", "Se", "Ch", "Pa", "Ju", "Sh", "Ya")

@Composable
fun WeekDayHeader() {
    Row(modifier = Modifier.fillMaxWidth()) {
        WEEK_LABELS.forEachIndexed { index, label ->
            val isSunday = index == 6
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                fontWeight = if (isSunday) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSunday)
                    CalendarColors.Sunday.copy(alpha = 0.60f)
                else
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                letterSpacing = 0.05.sp,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KUNLAR GRIDI
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun DaysGrid(
    days: List<CalendarDay>,
    today: LocalDate,
    onClick: (LocalDate) -> Unit,
) {
    val weeks = remember(days) { days.chunked(7) }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        weeks.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                week.forEach { day ->
                    Box(modifier = Modifier.weight(1f)) {
                        PremiumDayCell(day = day, today = today, onClick = onClick)
                    }
                }
                repeat(7 - week.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KUN KATAKCHASI — Premium DayCell
// ─────────────────────────────────────────────────────────────────────────────


@Composable
fun PremiumDayCell(
    day: CalendarDay,
    today: LocalDate,
    onClick: (LocalDate) -> Unit,
) {
    if (day.isPadding) {
        Spacer(modifier = Modifier.aspectRatio(1f))
        return
    }

    val haptic = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "cell_scale",
    )

    val isToday = day.date == today
    val isFuture = day.date.isAfter(today)
    // ✅ YANGI: balog'atdan oldingi kun — bosilmaydi, checklist ochilmaydi
    val isNotApplicable = day.status == QazoDayStatus.NOT_APPLICABLE

    val accentColor = when {
        isNotApplicable -> CalendarColors.NotApplicable   // ✅ eng yuqori ustuvorlik
        isToday -> CalendarColors.Today
        isFuture -> Color(0xFF94A3B8).copy(alpha = 0.35f)
        else -> when (day.status) {
            QazoDayStatus.FULLY_READ -> CalendarColors.FullyRead
            QazoDayStatus.PARTIAL -> CalendarColors.Partial
            QazoDayStatus.NOT_READ -> CalendarColors.NotRead
            QazoDayStatus.NOT_APPLICABLE -> CalendarColors.NotApplicable // unreachable, xavfsizlik uchun
        }
    }

    val bgAlpha = if (isToday) 0.01f else if (isNotApplicable) 0.01f else 0.01f
    val borderAlpha = when {
        isNotApplicable -> 0.10f   // ✅ juda xira border
        isToday -> 1.0f
        isFuture -> 0.12f
        else -> 0.35f
    }

    Box(
        modifier = Modifier
            .padding(2.dp)
            .aspectRatio(1f)
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = bgAlpha))
            .border(
                width = if (isToday) 1.5.dp else 0.5.dp,
                color = accentColor.copy(alpha = borderAlpha),
                shape = RoundedCornerShape(8.dp),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !isNotApplicable,   // ✅ bosib bo'lmaydi — checklist ochilmaydi
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                pressed = !pressed
                onClick(day.date)
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                color = if (isNotApplicable) accentColor.copy(alpha = 0.55f)
                else if (isFuture) accentColor
                else accentColor.copy(alpha = 0.90f + 0.10f),
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 12.sp,
                style = MaterialTheme.typography.bodyMedium,
            )

            AnimatedVisibility(
                visible = !isFuture && day.status == QazoDayStatus.FULLY_READ,
                enter = fadeIn(tween(150)) + scaleIn(tween(150)),
                exit = fadeOut(tween(100)) + scaleOut(tween(100)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(8.dp),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HELPER
// ─────────────────────────────────────────────────────────────────────────────

fun progressColor(pct: Float): Color = when {
    pct >= 0.8f -> CalendarColors.FullyRead
    pct >= 0.4f -> CalendarColors.Partial
    else -> CalendarColors.NotRead
}

// Canvas alias
@Composable
private fun Canvas(
    modifier: Modifier,
    onDraw: DrawScope.() -> Unit,
) = androidx.compose.foundation.Canvas(modifier = modifier, onDraw = onDraw)