package dev.samandar.feature.dashboard.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.feature.dashboard.R
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private object HeroTokens {
    // Fon — chuqurlik uchun uch nuqtali "mesh"
    val GreenDark = Color(0xFF66890D)
    val GreenMid = Color(0xFF6F950F)
    val GreenLight = Color(0xFF7BA510)

    // Ring
    val RingGlowStart = Color.White
    val RingGlowEnd = Color.White

    // Neytral qatlamlar
    val WhiteHigh = Color.White
    val WhiteMed = Color.White.copy(alpha = 0.72f)
    val WhiteLow = Color.White.copy(alpha = 0.46f)
    val WhiteThin = Color.White.copy(alpha = 0.16f)
    val WhiteGlass = Color.White.copy(alpha = 0.10f)
    val SheenTop = Color.White.copy(alpha = 0.10f)

    val CardRadius = 20.dp
    val CellRadius = 12.dp
    val ChipRadius = 10.dp

    val PaddingH = 16.dp
    val PaddingV = 14.dp
}

// ─────────────────────────────────────────────────────────────────────────────
// MODEL
// ─────────────────────────────────────────────────────────────────────────────

@Immutable
data class PrayerTimeItem(
    val key: String,
    val label: String,
    val time: String,
    val icon: ImageVector? = null,
    val iconRes: Int? = null,
)

// ─────────────────────────────────────────────────────────────────────────────
// HERO CARD
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun HeroCountdownCard(
    prayerName: String,
    countdown: String,
    currentPrayerProgress: Float,
    startTimeStr: String,
    endTimeStr: String,
    locationName: String,
    prayerTimes: List<PrayerTimeItem>,
    activePrayerKey: String,
    modifier: Modifier = Modifier,
    click: () -> Unit,
) {
    val defaultName = stringResource(id = R.string.dashboard_hero_default_prayer_name)
    val displayName = prayerName.ifBlank { defaultName }

    val animatedProgress by animateFloatAsState(
        targetValue = currentPrayerProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 80f),
        label = "heroProgress",
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 520f),
        label = "cardPressScale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(pressScale)
            .clip(RoundedCornerShape(HeroTokens.CardRadius))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = click,
            )
            .heroBackground(),
    ) {
        Image(
            painter = painterResource(id = R.drawable.mosque2),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.05f,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HeroTokens.PaddingH, vertical = HeroTokens.PaddingV),
        ) {
            HeroTopRow(locationName = locationName)

            Spacer(Modifier.height(12.dp))

            HeroMainRow(
                displayName = displayName,
                countdown = countdown,
                progress = animatedProgress,
            )

            Spacer(Modifier.height(14.dp))
            GradientDivider()
            Spacer(Modifier.height(10.dp))

            DailyPrayerTimesRow(
                items = prayerTimes,
                activeKey = activePrayerKey,
            )
        }
    }
}

/** Uch qatlamli "glass mesh" fon: asosiy radial + tepadan sheen highlight. */
private fun Modifier.heroBackground(): Modifier = this.drawWithCache {
    val base = Brush.radialGradient(
        colors = listOf(HeroTokens.GreenLight, HeroTokens.GreenMid, HeroTokens.GreenDark),
        center = Offset(size.width * 0.18f, size.height * 0.0f),
        radius = size.width * 1.25f,
    )
    val sheen = Brush.linearGradient(
        colors = listOf(HeroTokens.SheenTop, Color.Transparent),
        start = Offset(0f, 0f),
        end = Offset(0f, size.height * 0.5f),
    )
    onDrawBehind {
        drawRect(base)
        drawRect(sheen)
    }
}

@Composable
private fun HeroTopRow(locationName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(id = R.string.dashboard_hero_next_prayer_label),
            style = TextStyle(
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = HeroTokens.WhiteMed,
                letterSpacing = 1.sp,
            ),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = HeroTokens.WhiteMed,
                modifier = Modifier.size(9.dp),
            )
            Text(
                text = locationName,
                style = TextStyle(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HeroTokens.WhiteMed,
                    letterSpacing = 0.2.sp,
                ),
            )
        }
    }
}

@Composable
private fun HeroMainRow(
    displayName: String,
    countdown: String,
    progress: Float,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = displayName,
                transitionSpec = {
                    (slideInHorizontally(
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 300f),
                    ) { w -> (w * 0.25f).roundToInt() } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(150, easing = EaseOutCubic),
                            ) { w -> -(w * 0.15f).roundToInt() } + fadeOut(tween(120)))
                },
                label = "prayerName",
            ) { name ->
                Text(
                    text = name,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = HeroTokens.WhiteHigh,
                    style = MaterialTheme.typography.bodyMedium,
                    letterSpacing = (-0.2).sp,
                )
            }
            Spacer(Modifier.height(6.dp))
            CountdownChip(countdown = countdown)
        }

        Spacer(Modifier.size(10.dp))

        CircularProgressRing(
            progress = progress,
            size = 58.dp,
        )
    }
}

/** Yuqori va pastki bo'lim orasidagi chekka bilan shaffoflanuvchi ajratkich. */
@Composable
private fun GradientDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .drawWithCache {
                val brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        HeroTokens.WhiteThin,
                        Color.Transparent,
                    ),
                )
                onDrawBehind { drawRect(brush) }
            },
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// TAYMER CHIP
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CountdownChip(countdown: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(HeroTokens.ChipRadius))
            .background(Color.Black.copy(alpha = 0.06f))
            .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(HeroTokens.ChipRadius))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val parts = countdown.split(":")
        parts.forEachIndexed { partIndex, part ->
            part.forEach { digit ->
                AnimatedContent(
                    targetState = digit,
                    transitionSpec = {
                        val easing = CubicBezierEasing(0.25f, 1.0f, 0.5f, 1.0f)
                        slideInVertically(animationSpec = tween(200, easing = easing)) { h ->
                            (h * 0.3f).roundToInt()
                        } + fadeIn(tween(140)) togetherWith
                                slideOutVertically(animationSpec = tween(200, easing = easing)) { h ->
                                    -(h * 0.3f).roundToInt()
                                } + fadeOut(tween(140))
                    },
                    label = "digit_$partIndex",
                ) { d ->
                    Text(
                        text = d.toString(),
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HeroTokens.WhiteHigh,
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-0.5).sp,
                        ),
                    )
                }
            }
            if (partIndex < parts.lastIndex) DotSeparator()
        }
    }
}

@Composable
private fun DotSeparator() {
    Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(HeroTokens.WhiteLow))
        Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(HeroTokens.WhiteLow))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PROGRESS RING — Apple Activity Ring uslubi: track + glow + sweep arc + dot cap
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CircularProgressRing(
    progress: Float,
    size: Dp,
) {
    val percentage = (progress * 100).roundToInt()

    Box(
        modifier = Modifier
            .size(size)
            .drawWithCache {
                val strokeW = 4.dp.toPx()
                val glowStrokeW = strokeW * 2.2f
                val radius = (this.size.minDimension / 2f) - strokeW
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val sweepAngle = 360f * progress

                val sweepBrush = Brush.sweepGradient(
                    colors = listOf(HeroTokens.RingGlowStart, HeroTokens.RingGlowEnd, HeroTokens.RingGlowEnd),
                    center = center,
                )

                val endAngleRad = Math.toRadians((-90f + sweepAngle).toDouble())
                val dotCenter = Offset(
                    x = center.x + radius * cos(endAngleRad).toFloat(),
                    y = center.y + radius * sin(endAngleRad).toFloat(),
                )

                onDrawWithContent {
                    drawContent()

                    // Orqa fon track — nozik, past kontrast
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.08f),
                        radius = radius,
                        style = Stroke(width = strokeW),
                    )

                    if (sweepAngle > 0.5f) {
                        // Yumshoq "glow" — asosiy arkning orqasida kengroq va shaffofroq nusxa
                        drawArc(
                            brush = sweepBrush,
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            alpha = 0.35f,
                            style = Stroke(width = glowStrokeW, cap = StrokeCap.Round),
                        )

                        drawArc(
                            brush = sweepBrush,
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = percentage,
            transitionSpec = {
                (slideInVertically(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 250f),
                ) { h -> h / 2 } + fadeIn(tween(180))) togetherWith
                        (slideOutVertically(
                            animationSpec = tween(120, easing = EaseOutCubic),
                        ) { h -> -h / 2 } + fadeOut(tween(100)))
            },
            label = "ringPercentage",
        ) { pct ->
            Text(
                text = "$pct%",
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = HeroTokens.WhiteHigh,
                    fontFeatureSettings = "tnum",
                ),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PASTKI QATOR — faol katak "ko'tarilgan" (elevated) holatda ko'rinadi
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DailyPrayerTimesRow(
    items: List<PrayerTimeItem>,
    activeKey: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEach { item ->
            PrayerTimeCell(
                item = item,
                isActive = item.key == activeKey,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PrayerTimeCell(
    item: PrayerTimeItem,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeProgress by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 220f),
        label = "cellActiveProgress",
    )
    val cellScale by animateFloatAsState(
        targetValue = if (isActive) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 260f),
        label = "cellScale",
    )

    Column(
        modifier = modifier
            .scale(cellScale)
            .clip(RoundedCornerShape(HeroTokens.CellRadius))
            .drawWithCache {
                onDrawBehind {
                    drawRect(HeroTokens.WhiteGlass.copy(alpha = HeroTokens.WhiteGlass.alpha * (1f - activeProgress)))
                    if (activeProgress > 0f) {
                        drawRect(HeroTokens.WhiteHigh.copy(alpha = 0.18f * activeProgress))
                    }
                }
            }
            .border(
                width = 0.5.dp,
                color = Color.White.copy(alpha = if (isActive) 0.32f else 0.07f),
                shape = RoundedCornerShape(HeroTokens.CellRadius),
            )
            .padding(vertical = 7.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val tint = if (isActive) HeroTokens.WhiteHigh else HeroTokens.WhiteMed

        when {
            item.icon != null -> Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp),
            )
            item.iconRes != null -> Icon(
                painter = painterResource(id = item.iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp),
            )
        }

        Spacer(Modifier.height(3.dp))

        Text(
            text = item.label,
            style = TextStyle(
                fontSize = 8.5.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) HeroTokens.WhiteHigh else HeroTokens.WhiteMed,
            ),
        )

        Spacer(Modifier.height(1.dp))

        Text(
            text = item.time,
            style = TextStyle(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) HeroTokens.WhiteHigh else HeroTokens.WhiteLow,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}
