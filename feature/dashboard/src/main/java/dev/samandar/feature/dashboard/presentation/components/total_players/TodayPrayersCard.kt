package dev.samandar.feature.dashboard.presentation.components.total_players

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.model.NamozType
import dev.samandar.feature.dashboard.R
import dev.samandar.feature.dashboard.presentation.TodayPrayerRowState
import dev.samandar.feature.dashboard.presentation.icon

/**
 * Har bir namoz vaqtiga mos tabiiy osmon rangi.
 *
 * DIQQAT: NamozType enum'ining haqiqiy case nomlarini bilmayman (masalan BOMDOD/FAJR,
 * XUFTON/ISHO kabi variant bo'lishi mumkin) — quyida eng keng tarqalgan 5 ta nomni
 * ishlatdim. Agar sizning enum'ingizda boshqa nomlash bo'lsa, shu `when` blokidagi
 * case nomlarinigina almashtirsangiz kifoya, qolgan qism o'zgarmaydi.
 */
fun NamozType.accentColor(): Color = when (this) {
    NamozType.BOMDOD -> Color(0xFFD9971E)   // tong - yumshoq oltin-sariq
    NamozType.PESHIN -> Color(0xFFF6C230)   // tush - yorqin sap-sariq
    NamozType.ASR -> Color(0xFFF8981D)      // asr - to'q sariq
    NamozType.SHOM -> Color(0xFFEF6F1A)     // shom - ko'k (twilight)
    NamozType.XUFTON -> Color(0xFF6C71FA)   // xufton - tungi to'q indigo
    NamozType.VITR -> Color(0xFF5256E0)     // vitr - tungi to'q indigo
}

@Composable
fun TodayPrayersCard(
    rows: List<TodayPrayerRowState>,
    onToggle: (NamozType, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    rakatProvider: (NamozType) -> Int,
) {
    val done = rows.count { it.isCompletedToday }
    val total = rows.size
    val allCompleted = done == total
    val hasUnfinished = done < total

    val context = LocalContext.current
    val statusText = context.resources.getQuantityString(
        R.plurals.dashboard_today_prayers_completion_status,
        total,
        total,
        done
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(id = R.string.dashboard_today_prayers_title),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )

            // Status Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (allCompleted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shadowElevation = if (allCompleted) 2.dp else 0.dp,
            ) {
                Text(
                    text = "$done / $total",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (allCompleted) Color.White
                    else MaterialTheme.colorScheme.primary
                )
            }
        }

        // --- Premium Hint (Eslatma) ---
        AnimatedVisibility(
            visible = hasUnfinished,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.info_ic),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Belgilanmagan namozlar qazo ro'yxatiga qo'shiladi. O'z vaqtida belgilashni unutmang.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        val chunked = rows.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            chunked.forEach { rowPair ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    rowPair.forEach { row ->
                        PremiumPrayerGridCard(
                            row = row,
                            onClick = { onToggle(row.namozType, !row.isCompletedToday) },
                            modifier = Modifier.weight(1f),
                            rakatProvider = rakatProvider
                        )
                    }
                    if (rowPair.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}


@Composable
private fun PremiumPrayerGridCard(
    row: TodayPrayerRowState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rakatProvider: (NamozType) -> Int,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val accent = row.namozType.accentColor()

    // ── 1. ANIMATSIYALAR ──────────────────────────────────────────────────────

    // Scale animatsiyasi (Spring bounce o'ta yumshoq)
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardScale_${row.namozType.name}"
    )

    // Soya balandligi (Elevation) animatsiyasi
    val elevation by animateDpAsState(
        targetValue = when {
            isPressed -> 2.dp
            row.isCompletedToday -> 8.dp
            row.isCurrentPrayer -> 7.dp
            else -> 5.dp
        },
        animationSpec = tween(durationMillis = 250),
        label = "cardElevation"
    )

    // Fon rangining silliq o'tishi
    val animatedBgColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.surface,
        animationSpec = tween(300),
        label = "bgColor"
    )

    // Chegara (Border) rangining animatsiyasi
    val animatedBorderColor by animateColorAsState(
        targetValue = when {
            row.isCompletedToday -> accent.copy(alpha = 0.25f)
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
        },
        animationSpec = tween(300),
        label = "borderColor"
    )

    // Premium Soyaning Rangi (Ambient va Spot)
    val shadowSpotColor = remember(row.isCompletedToday, row.isCurrentPrayer, accent) {
        when {
            row.isCompletedToday -> accent.copy(alpha = 0.25f)
            row.isCurrentPrayer -> accent.copy(alpha = 0.35f)
            else -> Color.Black.copy(alpha = 0.05f)
        }
    }

    // ── 2. CARD LAYOUT ────────────────────────────────────────────────────────
    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(18.dp),
                ambientColor = shadowSpotColor,
                spotColor = shadowSpotColor,
                clip = false
            )
            .clip(RoundedCornerShape(18.dp))
            .background(animatedBgColor)
            .border(
                width = if (row.isCurrentPrayer || row.isCompletedToday) 0.8.dp else 0.5.dp,
                color = animatedBorderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── ICON CONTAINER ─────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = if (row.isCompletedToday) 0.22f else 0.12f),
                            accent.copy(alpha = if (row.isCompletedToday) 0.12f else 0.04f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = row.namozType.icon()),
                contentDescription = null,
                tint = if (row.isCompletedToday) accent else accent.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )

            // Hozirgi namoz vaqti bo'lsa tepa burchakdagi puslovchi indicator
            if (row.isCurrentPrayer && !row.isCompletedToday) {
                CurrentPrayerPulse(
                    color = accent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // ── MATN QISMI ─────────────────────────────────────────────────────────
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.displayName,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 0.1.sp
            )
            Text(
                text = "${rakatProvider(row.namozType)} rakat",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            )
        }

        // ── CHECK CIRCLE ───────────────────────────────────────────────────────
        CheckCircle(
            isChecked = row.isCompletedToday,
            accent = accent
        )
    }
}

/** Hozirgi vaqtdagi namozni ko'rsatuvchi kichik, yumshoq pulsatsiyalanuvchi nuqta. */
@Composable
private fun CurrentPrayerPulse(color: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "currentPrayerPulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    Box(
        modifier = modifier
            .padding(2.dp)
            .size(8.dp)
            .clip(CircleShape)
            .background(Color.White)
            .padding(1.5.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = pulseAlpha))
    )
}

@Composable
private fun CheckCircle(isChecked: Boolean, accent: Color) {
    val bgColor by animateColorAsState(
        targetValue = if (isChecked) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(220),
        label = "checkBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isChecked) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f),
        animationSpec = tween(220),
        label = "checkBorder",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isChecked) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "checkIconScale",
    )

    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(width = 1.5.dp, color = borderColor, shape = RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .size(15.dp)
                .graphicsLayer { scaleX = iconScale; scaleY = iconScale },
        )
    }
}
