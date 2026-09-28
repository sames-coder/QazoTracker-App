package dev.samandar.feature.dashboard.presentation.components.progress_chart

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.feature.dashboard.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class WeekDayData(
    val label: String,
    val completed: Int,
    val total: Int,
    val isToday: Boolean = false,
)

private val defaultWeek = listOf(
    WeekDayData("Mon", 4, 6),
    WeekDayData("Tue", 6, 6),
    WeekDayData("Wed", 5, 6),
    WeekDayData("Thu", 6, 6),
    WeekDayData("Fri", 3, 6),
    WeekDayData("Sat", 5, 6),
    WeekDayData("Sun", 4, 6, isToday = true),
)

@Composable
fun DailyProgressChart(
    todayCompleted: Int = 4,
    todayTotal: Int = 6,
    weekData: List<WeekDayData> = defaultWeek,
    modifier: Modifier = Modifier,
) {
    val weeklyTotal = weekData.sumOf { it.completed }
    val weeklyMax = weekData.sumOf { it.total }
    val weeklyPct = if (weeklyMax > 0) (weeklyTotal * 100 / weeklyMax) else 0

    val todayProgress by animateFloatAsState(
        targetValue = if (todayTotal > 0) todayCompleted.toFloat() / todayTotal else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 60f),
        label = "todayProgress",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // ── Sarlavha satri ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(stringResource(id = R.string.dashboard_chart_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(stringResource(id = R.string.dashboard_chart_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(text = stringResource(id = R.string.dashboard_chart_weekly_percent, weeklyPct), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── GAUGE (Layoutni buzmaydi) ──
        Box(
            modifier = Modifier.fillMaxWidth().height(70.dp), // Aniq balandlik
            contentAlignment = Alignment.Center
        ) {
            SemiCircleGauge(
                progress = todayProgress,
                completed = todayCompleted,
                total = todayTotal,
                modifier = Modifier.size(140.dp, 70.dp)
            )
        }

        Spacer(Modifier.height(74.dp))

        // ── Haftalik bar chart ──
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            Text(stringResource(id = R.string.dashboard_chart_this_week), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.outline)
        }

        Spacer(Modifier.height(16.dp))

        WeeklyBars(weekData = weekData)

        Spacer(Modifier.height(24.dp))

        // ── Stats ──
        StatsRow(weeklyTotal = weeklyTotal, weeklyPct = weeklyPct)
    }
}

// ─── Semi-circular Gauge ─────────────────────────────────────────────────────

@Composable
fun SemiCircleGauge(
    progress: Float,
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    // Layoutni butunlay boshqacha yondashuv bilan quramiz
    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f) // Kengligi balandligidan 2 barobar ko'p (yarim doira uchun mukammal)
        ) {
            val strokeWidth = size.minDimension * 0.15f
            val radius = (size.width / 2f) - (strokeWidth / 2f)
            val center = Offset(size.width / 2f, size.height) // Pastki o'rta nuqta

            // Track (Orqa fon)
            drawArc(
                color = trackColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Progress
            drawArc(
                color = primary,
                startAngle = 180f,
                sweepAngle = 180f * progress,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Matnni yoyning ichki qismiga aniq joylashtirish
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 28.dp)
        ) {
            Text(
                text = "$completed/$total",
                style = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = stringResource(
                    id = R.string.dashboard_chart_today,
                    stringResource(id = R.string.dashboard_chart_today)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}
// ─── Haftalik Bar Chart ───────────────────────────────────────────────────────

@Composable
private fun WeeklyBars(weekData: List<WeekDayData>) {
    val primary = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        weekData.forEach { day ->
            val pct = if (day.total > 0) day.completed.toFloat() / day.total else 0f
            val animPct by animateFloatAsState(
                targetValue = pct,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 60f),
                label = "bar_${day.label}",
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f),
            ) {
                // Bar
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(72.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)
                        ),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animPct)
                            .clip(CircleShape)
                            .background(
                                if (day.isToday)
                                    Brush.verticalGradient(
                                        listOf(primary, primary.copy(alpha = 0.65f)),
                                    )
                                else
                                    Brush.verticalGradient(
                                        listOf(primary.copy(alpha = 0.55f), primary.copy(alpha = 0.35f)),
                                    )
                            ),
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = day.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (day.isToday) primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f),
                    fontSize = 10.sp,
                )

                if (day.isToday) {
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(primary),
                    )
                }
            }
        }
    }
}

// ─── Stats Row ────────────────────────────────────────────────────────────────

@Composable
private fun StatsRow(
    weeklyTotal: Int,
    weeklyPct: Int,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
            .padding(vertical = 14.dp, horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatItem(value = weeklyTotal.toString(), label = "Completed")
            StatDivider()
            StatItem(
                value = "$weeklyPct%",
                label = "Success Rate",
                isPrimary = true,
            )
            StatDivider()
            StatItem(value = "7", label = "Day Streak")
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, isPrimary: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (isPrimary) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .size(width = 1.dp, height = 32.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f)),
    )
}

// ─── fillMaxHeight extension (Box uchun) ─────────────────────────────────────
private fun Modifier.fillMaxHeight(fraction: Float): Modifier =
    this.then(
        Modifier.height(72.dp * fraction)
    )
