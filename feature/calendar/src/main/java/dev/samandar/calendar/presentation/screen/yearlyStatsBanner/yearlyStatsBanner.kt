package dev.samandar.calendar.presentation.screen.yearlyStatsBanner

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.calendar.domain.model.CalendarDay
import dev.samandar.calendar.presentation.screen.CalendarColors
import dev.samandar.calendar.presentation.screen.progressColor
import dev.samandar.core.database.entity.QazoDayStatus
import java.time.LocalDate

// 🎨 RANG PALITRA

@Composable
fun YearlyStatsBanner(
    days: List<CalendarDay>,
    today: LocalDate,
    selectedYear: Int,
) {
    val pastDays = remember(days, today) {
        days.filter {
            !it.isPadding &&
                    !it.date.isAfter(today) &&
                    it.status != QazoDayStatus.NOT_APPLICABLE
        }
    }

    val total = pastDays.size.coerceAtLeast(1)
    val fullyRead = pastDays.count { it.status == QazoDayStatus.FULLY_READ }
    val partial = pastDays.count { it.status == QazoDayStatus.PARTIAL }
    val notRead = pastDays.count { it.status == QazoDayStatus.NOT_READ }

    // 📊 Foiz hisobni aniqlaymiz
    val pct = fullyRead.toFloat() / total
    val partialPct = partial.toFloat() / total
    val notReadPct = notRead.toFloat() / total

    // 🎭 Malumotlarga asoslanib background rangini tanlaymiz
    val backgroundColor = remember(fullyRead, partial, notRead) {
        when {
            fullyRead > total * 0.6f -> CalendarColors.FullyRead.copy(alpha = 0.1f)
            partial > total * 0.4f -> CalendarColors.Partial.copy(alpha = 0.1f)
            else -> CalendarColors.NotRead.copy(alpha = 0.1f)
        }
    }

    // 🌈 Dinamik gradient background
    val gradientBrush = remember(fullyRead, partial, notRead) {
        val colors = listOf(
            CalendarColors.FullyRead.copy(alpha = 0.12f * (fullyRead.toFloat() / total)),
            CalendarColors.Partial.copy(alpha = 0.10f * (partial.toFloat() / total)),
            CalendarColors.NotRead.copy(alpha = 0.08f * (notRead.toFloat() / total)),
        )
        Brush.linearGradient(colors = colors)
    }

    // ✨ Animatsiyalar
    val animPct by animateFloatAsState(
        targetValue = pct,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "yearly_progress",
    )

    val animBgColor by animateColorAsState(
        targetValue = backgroundColor,
        animationSpec = tween(600),
        label = "bg_color_animation"
    )

    val progressColorState = progressColor(pct)
    val animProgressColor by animateColorAsState(
        targetValue = progressColorState,
        animationSpec = tween(600),
        label = "progress_color_animation"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(brush = gradientBrush)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 📌 Header qismi - Sarlavha va yil
            HeaderSection(selectedYear)

            // 📈 Statistika pilllar
            StatisticsRow(
                fullyRead = fullyRead,
                partial = partial,
                notRead = notRead
            )

            // 🎯 Progress bar qismi
            ProgressSection(
                animPct = animPct,
                progressColor = animProgressColor,
                fullyRead = fullyRead,
                totalDays = pastDays.size,
                pct = pct
            )
        }
    }
}

@Composable
private fun HeaderSection(selectedYear: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Yillik natija",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(0.8f),
        )
        Text(
            text = "$selectedYear",
            color = MaterialTheme.colorScheme.onSurface.copy(0.8f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun StatisticsRow(
    fullyRead: Int,
    partial: Int,
    notRead: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatPill(
            value = fullyRead,
            label = "To'liq",
            color = CalendarColors.FullyRead,
            modifier = Modifier.weight(1f),
        )
        StatPill(
            value = partial,
            label = "Qisman",
            color = CalendarColors.Partial,
            modifier = Modifier.weight(1f),
        )
        StatPill(
            value = notRead,
            label = "O'qilmagan",
            color = CalendarColors.NotRead,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ProgressSection(
    animPct: Float,
    progressColor: Color,
    fullyRead: Int,
    totalDays: Int,
    pct: Float,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animPct)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                progressColor,
                                progressColor.copy(alpha = 0.8f)
                            )
                        )
                    ),
            )
        }

        // 📊 Statistika matn
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${(pct * 100).toInt()}%  o'qildi",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "$fullyRead / $totalDays kun",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun StatPill(
    modifier: Modifier = Modifier,
    value: Int,
    label: String,
    color: Color,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f))
            .border(
                width = 1.2.dp,
                color = color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(vertical = 8.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "$value",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                lineHeight = 20.sp,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = label,
                color = color.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}