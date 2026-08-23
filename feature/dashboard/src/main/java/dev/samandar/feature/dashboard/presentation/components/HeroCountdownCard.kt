package dev.samandar.feature.dashboard.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOutCubic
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

// ─────────────────────────────────────────────────────────────────────────────
// RANG PALETTE
// ─────────────────────────────────────────────────────────────────────────────

private val GreenDark  = Color(0xFF557610)
private val GreenMid   = Color(0xFF7BA517)
private val GreenLight = Color(0xFF8DBF1E)

// Ring uchun ikki xil accent — sweep gradientda ishlatiladi (Apple Activity
// ring uslubi: bir uchi to'q, ikkinchi uchi ochroq, "energiya oqimi" hissi)
private val RingAccentStart = Color(0xFFE7F5B8)
private val RingAccentEnd   = Color(0xFFFFFFFF)

private val WhiteHigh = Color.White
private val WhiteMed  = Color.White.copy(alpha = 0.70f)
private val WhiteLow  = Color.White.copy(alpha = 0.44f)
private val WhiteThin = Color.White.copy(alpha = 0.14f)
private val WhiteGlass = Color.White.copy(alpha = 0.09f)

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
// HERO CARD — PREMIUM v7
//
// v6 → v7: ring butunlay qayta ishlab chiqildi + fon va pastki qatorga
// chuqurlik qo'shildi:
//
//  1) RING — endi "soxta glow" qatlamlari yo'q (ular tartibsiz ko'rinardi).
//     O'rniga: bitta toza sweep-gradient arc (ikki tonli — och sarg'ish-
//     yashildan oqqa), progress boshida va oxirida kichik "dot cap" bilan —
//     bu Apple Watch Activity Ring'ning imzoviy detali.
//
//  2) FON — endi tekis linear-gradient emas, radial vignette qo'shildi:
//     markazi ozgina yorqinroq, chetlari to'qroq — bu kartaga tabiiy
//     yorug'lik-soya hissi beradi, flat ko'rinishni yo'qotadi.
//
//  3) TAYMER endi "glass chip" fonida — raqamlar shunchaki fon ustida
//     emas, nozik ajratilgan konteynerda, bu ularni vizual ravishda
//     kartaning "diqqat markazi" sifatida belgilaydi.
//
//  4) PASTKI 6 KATAKCHA — active holat endi OQ FON + TO'Q YASHIL MATN
//     (inversiya) — bu ancha yuqori kontrast va "tanlangan" hissini beradi,
//     oldingi versiyadagi oq-ustida-oq past-kontrast muammosini tuzatdi.
//
//  5) Barcha o'lchamlar va spacing qayta muvozanatlandi — kamroq elementlar
//     ko'proq "havo" bilan, bu premium hissini kuchaytiradi.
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
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 80f),
        label = "heroProgress",
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
        label = "cardPressScale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(pressScale)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = click,
            )
            .drawWithCache {
                val radial = Brush.radialGradient(
                    colors = listOf(GreenMid, GreenDark),
                    center = Offset(this.size.width * 0.22f, this.size.height * 0.05f),
                    radius = this.size.width * 1.15f,
                )
                onDrawBehind { drawRect(radial) }
            },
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
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {

            // ── 1. "Keyingi namoz" chapda, mintaqa o'ng tarafda ──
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
                        color = WhiteMed,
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
                        tint = WhiteMed,
                        modifier = Modifier.size(9.dp),
                    )
                    Text(
                        text = locationName,
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WhiteMed,
                            letterSpacing = 0.2.sp,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // ── 2. NOM + RING + TAYMER ──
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
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f),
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
                            color = WhiteHigh,
                            style = MaterialTheme.typography.bodyMedium,
                            letterSpacing = (-0.2).sp,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    CountdownChip(countdown = countdown)
                }

                Spacer(Modifier.size(10.dp))

                CircularProgressRing(
                    progress = animatedProgress,
                    size = 58.dp,
                )
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(WhiteThin),
            )

            Spacer(Modifier.height(9.dp))

            // ── 3. KUNLIK 6 VAQT QATORI ──
            DailyPrayerTimesRow(
                items = prayerTimes,
                activeKey = activePrayerKey,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// TAYMER — "glass chip" konteynerida, flip-clock nuqta ajratkichlar bilan
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CountdownChip(countdown: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.05f))
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(10.dp))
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
                            color = WhiteHigh,
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-0.5).sp,
                        ),
                    )
                }
            }
            if (partIndex < parts.lastIndex) {
                DotSeparator()
            }
        }
    }
}

@Composable
private fun DotSeparator() {
    Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(WhiteLow))
        Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(WhiteLow))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PROGRESS RING — toza, Apple Activity Ring uslubidagi sweep-arc + dot cap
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
                val radius = (this.size.minDimension / 2f) - strokeW
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val sweepAngle = 360f * progress

                val sweepBrush = Brush.sweepGradient(
                    colors = listOf(RingAccentStart, RingAccentEnd, RingAccentEnd),
                    center = center,
                )

                // Progress arkasining oxiridagi kichik yorqin nuqta — Apple
                // Activity Ring'ning imzoviy "energiya boshi" detali.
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
                        drawArc(
                            brush = sweepBrush,
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )

                        // Faqat progress 3% dan katta bo'lganda dot ko'rinadi
                        // (juda boshida ikkita cap bir-birining ustiga tushmasin)
                        if (progress > 0.03f && progress < 0.995f) {
                            drawCircle(
                                color = WhiteHigh,
                                radius = strokeW * 0.62f,
                                center = dotCenter,
                            )
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = percentage,
            transitionSpec = {
                (slideInVertically(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 250f),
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
                    color = WhiteHigh,
                    fontFeatureSettings = "tnum",
                ),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PASTKI QATOR — active holatda YUQORI KONTRAST (oq fon + to'q matn)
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
            val isActive = item.key == activeKey
            PrayerTimeCell(
                item = item,
                isActive = isActive,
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
    val activeTextColor = Color.White

    val bgColor by animateFloatAsState(
        targetValue = if (isActive) 0.15f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 220f),
        label = "cellActiveProgress",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .drawWithCache {
                onDrawBehind {
                    // Faol (0f→1f) va nofaol fon orasida silliq interpolatsiya
                    drawRect(WhiteGlass.copy(alpha = WhiteGlass.alpha * (1f - bgColor)))
                    if (bgColor > 0f) {
                        drawRect(WhiteHigh.copy(alpha = bgColor))
                    }
                }
            }
            .border(
                width = 0.5.dp,
                color = Color.White.copy(alpha = if (isActive) 0.3f else 0.07f),
                shape = RoundedCornerShape(10.dp),
            )
            .padding(vertical = 7.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val tint = if (isActive) activeTextColor else WhiteMed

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
                color = if (isActive) activeTextColor else WhiteMed,
            ),
        )

        Spacer(Modifier.height(1.dp))

        Text(
            text = item.time,
            style = TextStyle(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) activeTextColor else WhiteLow,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}