package dev.samandar.calendar.presentation.screen.yearSelector

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.calendar.presentation.screen.CalendarColors
import java.time.LocalDate


enum class YearBadgeStatus { QAZO, ADO, UPCOMING }


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun YearSelectorRow(
    selectedYear: Int,
    minYear: Int,
    startPrayingYear: Int,
    rowState: LazyListState,
    onYearSelected: (Int) -> Unit,
) {
    val currentYear = remember { LocalDate.now().year }
    val maxYear = remember { currentYear + 1 }
    val years = remember(minYear, maxYear) { (minYear..maxYear).toList() }

    LazyRow(
        state = rowState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        flingBehavior = rememberSnapFlingBehavior(lazyListState = rowState),
    ) {
        items(years, key = { it }) { year ->
            YearChip(
                year = year,
                isSelected = year == selectedYear,
                badgeStatus = resolveYearBadgeStatus(year, startPrayingYear, currentYear),
                onClick = { onYearSelected(year) },
            )
        }
    }
}


fun resolveYearBadgeStatus(
    year: Int,
    startPrayingYear: Int,
    currentYear: Int,
): YearBadgeStatus = when {
    year > currentYear -> YearBadgeStatus.UPCOMING
    year < startPrayingYear -> YearBadgeStatus.QAZO
    else -> YearBadgeStatus.ADO
}

@Composable
private fun YearChip(
    year: Int,
    isSelected: Boolean,
    badgeStatus: YearBadgeStatus,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "chip_scale",
    )

    val bgColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.surface,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "chip_bg",
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.surface,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "chip_border",
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected)
            Color.White
        else
            MaterialTheme.colorScheme.onSurface.copy(0.55f),
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "chip_text",
    )

    // ✅ 3 holatli dot rangi — har biri o'z semantik ma'nosiga ega
    val targetDotColor = when (badgeStatus) {
        YearBadgeStatus.QAZO -> CalendarColors.NotRead     // 🔴
        YearBadgeStatus.ADO -> CalendarColors.FullyRead   // 🟢
        YearBadgeStatus.UPCOMING -> CalendarColors.Future // ⚪️ neytral
    }
    val dotColor by animateColorAsState(
        targetValue = targetDotColor,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "chip_dot",
    )

    // ✅ Faqat TANLANGAN va faol (QAZO/ADO) chipda yengil "nafas olish" pulsi —
    // e'tiborni jalb qiladi, lekin diqqatni chalg'itmaydi. UPCOMING'da
    // pulslamaydi, chunki u hali "harakat kerak emas" degani.
    val infiniteTransition = rememberInfiniteTransition(label = "dot_pulse")
    val dotPulseAlpha by if (isSelected && badgeStatus != YearBadgeStatus.UPCOMING) {
        infiniteTransition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "dot_pulse_alpha",
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    Box(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(width = 0.5.dp, color = borderColor, shape = RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )

            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = dotPulseAlpha)),
            )
            Text(
                text = "$year",
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 15.sp,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
            )
        }
    }
}
