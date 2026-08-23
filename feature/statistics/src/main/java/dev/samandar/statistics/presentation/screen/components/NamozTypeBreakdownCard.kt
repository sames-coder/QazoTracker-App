// presentation/screen/components/NamozTypeBreakdownCard.kt
package dev.samandar.statistics.presentation.screen.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.model.NamozType
import dev.samandar.statistics.domain.model.NamozTypeStat
import java.time.LocalDate

@Composable
fun NamozTypeBreakdownCard(
    stats: List<NamozTypeStat>,
    modifier: Modifier = Modifier,
    estimatedFinishDate: String,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.2f)),
    ) {
        Column(Modifier.padding(18.dp)) {

            NamozHeader(stats = stats)

            Spacer(Modifier.height(14.dp))

            val totalRemaining = stats.sumOf { it.remaining }
            val closedCount = stats.count { it.remaining == 0 }
            // ✅ Eng sekin (eng ko'p qolgan) turga qarab umumiy yakunlanish tezligi baholanadi:
            // kuniga o'rtacha bittadan namoz o'qilsa, eng ko'p qolgan tur cheklovchi omil bo'ladi.
            val maxRemaining = stats.maxOfOrNull { it.remaining } ?: 0
            val estimatedFinishYear = if (maxRemaining > 0) {
                LocalDate.now().plusDays(maxRemaining.toLong()).year
            } else {
                LocalDate.now().year
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatChipMini(
                    value = totalRemaining.toString(),
                    label = "Jami qazo",
                    color = StatColors.NotRead,
                    modifier = Modifier.weight(1f),
                )
                StatChipMini(
                    value = estimatedFinishDate,
                    label = "Taxminiy tugash",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                StatChipMini(
                    value = "$closedCount/${stats.size}",
                    label = "Yopilgan",
                    color = StatColors.FullyRead,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                stats.forEach { stat ->
                    NamozTypeRow(stat = stat)
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(0.5f), thickness = 0.5.dp)
            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegendDot(StatColors.FullyRead, "Yopilgan")
                LegendDot(StatColors.Partial, "Jarayonda")
                LegendDot(StatColors.NotRead, "Boshlanmagan")
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Header
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun NamozHeader(stats: List<NamozTypeStat>) {
    val allClosed = stats.isNotEmpty() && stats.all { it.remaining == 0 }

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Namozlar bo'yicha tahlil",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "Har bir namoz turi bo'yicha progress",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                fontSize = 11.sp,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Mini chip
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StatChipMini(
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
            Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = color,
                fontSize = 16.sp,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(0.65f),
                fontSize = 9.5.sp,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Row — endi FOIZ asosida progress (remaining emas!)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun NamozTypeRow(stat: NamozTypeStat) {
    val color = colorForPercent(stat.percentComplete)
    val barFraction = remember { Animatable(0f) }

    LaunchedEffect(stat.percentComplete) {
        barFraction.animateTo(
            targetValue = stat.percentComplete,
            animationSpec = tween(700, easing = FastOutSlowInEasing),
        )
    }

    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    stat.type.toUzbekLabel(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${(stat.percentComplete * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    fontSize = 13.sp,
                )
                Text(
                    "  ·  ${stat.remaining} ta qoldi",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                    fontSize = 10.5.sp,
                )
            }
        }

        Spacer(Modifier.height(7.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.outlineVariant.copy(0.18f))
        ) {
            val fraction = barFraction.value.coerceIn(0f, 1f)
            if (fraction > 0f) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(color.copy(0.75f), color)))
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
// Helpers
// ─────────────────────────────────────────────────────────────────────────────

private fun colorForPercent(percent: Float): Color = when {
    percent >= 1f -> StatColors.FullyRead
    percent >= 0.01f -> StatColors.Partial
    else -> StatColors.NotRead
}

private fun NamozType.toUzbekLabel(): String = when (this) {
    NamozType.BOMDOD -> "Bomdod"
    NamozType.PESHIN -> "Peshin"
    NamozType.ASR -> "Asr"
    NamozType.SHOM -> "Shom"
    NamozType.XUFTON -> "Xufton"
    NamozType.VITR -> "Vitr"
}