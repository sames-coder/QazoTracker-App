// presentation/screen/components/StreakCard.kt
package dev.samandar.statistics.presentation.screen.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.statistics.domain.model.StreakStats
import java.time.LocalDate

@Composable
fun StreakCard(
    stats: StreakStats,
    modifier: Modifier = Modifier,
) {
    val isAlive = stats.currentStreak > 0
    val primary = MaterialTheme.colorScheme.primary
    val neutral = MaterialTheme.colorScheme.outline

    val gradient = if (isAlive) {
        Brush.linearGradient(listOf(primary, lerp(primary, Color.Black, 0.25f)))
    } else {
        Brush.linearGradient(listOf(neutral.copy(0.7f), neutral.copy(0.5f)))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedContent(
                    targetState = stats.currentStreak,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(130)) },
                    label = "streak_count",
                ) { count ->
                    Text(
                        "$count kun",
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        fontSize = 18.sp,
                    )
                }
                Spacer(Modifier.width(5.dp))
                PulsingFlame(isActive = isAlive)

                Spacer(Modifier.weight(1f))

                Text(
                    streakSubtitle(stats),
                    color = Color.White.copy(0.8f),
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    maxLines = 1,
                    textAlign = TextAlign.End,
                )
            }

            Spacer(Modifier.height(10.dp))

            WeekDotsRow(currentStreak = stats.currentStreak, isStreakActive = stats.isStreakActive)
        }
    }
}

@Composable
private fun PulsingFlame(isActive: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "flame_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flame_scale",
    )
    Icon(
        imageVector = Icons.Filled.LocalFireDepartment,
        contentDescription = null,
        tint = if (isActive) Color(0xFFFFC169) else Color.White.copy(0.4f),
        modifier = Modifier
            .size(22.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
    )
}

@Composable
private fun WeekDotsRow(currentStreak: Int, isStreakActive: Boolean) {
    val dayLabels = listOf("Du", "Se", "Ch", "Pa", "Ju", "Sh", "Ya")
    val today = LocalDate.now()
    val todayIndex = today.dayOfWeek.value - 1

    val litDaysAgo = if (isStreakActive) currentStreak else (currentStreak - 1).coerceAtLeast(0)

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        dayLabels.forEachIndexed { index, label ->
            val daysBeforeToday = todayIndex - index
            val isFuture = daysBeforeToday < 0
            val isLit = !isFuture && daysBeforeToday < litDaysAgo
            val isToday = index == todayIndex

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    label,
                    color = if (isToday) Color.White else Color.White.copy(0.5f),
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 9.5.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .size(if (isToday) 7.dp else 5.5.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isLit -> Color.White
                                isFuture -> Color.White.copy(0.15f)
                                else -> Color.White.copy(0.28f)
                            }
                        )
                )
            }
        }
    }
}

private fun streakSubtitle(stats: StreakStats): String = when {
    stats.currentStreak == 0 -> "Bugun boshlang"
    stats.isAtRisk -> "Uzilmasin!"
    stats.isNewRecord -> "Yangi rekord"
    else -> "Davom eting"
}