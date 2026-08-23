package dev.samandar.feature.dashboard.presentation.components.header

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.designsystem.theme.LightSecondary
import dev.samandar.feature.dashboard.R

@Composable
fun DashboardHeaderPremium(
    userName: String,
    streakDays: Int,
    isStreakActive: Boolean,
    notificationCount: Int = 3,
    onSettingsClick: () -> Unit,
    onNotificationClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val subtitleText = rememberRotatingSubtitle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 20.dp,
            )
            .padding(top = 6.dp, bottom = 3.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top, // ← YECHIM #4: ikkalasi ham yuqoridan boshlanadi, optik markaz to'g'ri chiqadi
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Image(
                    painter = painterResource(id = dev.samandar.core.designsystem.R.drawable.islam),
                    contentDescription = null,
                    modifier = Modifier
                        .size(46.dp)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(14.dp),
                            clip = false
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )

                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = stringResource(
                            id = R.string.dashboard_greeting,
                            userName,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        letterSpacing = 0.1.sp,
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassmorphicStreakChip(streakDays, isStreakActive)
                NotificationButton(notificationCount, onNotificationClick)
                SettingsButton(onSettingsClick)
            }
        }

        Spacer(Modifier.height(6.dp))

        PremiumSubtitleBadge(
            subtitleText = subtitleText
        )
    }
}


@Composable
fun PremiumSubtitleBadge(
    subtitleText: String,
    modifier: Modifier = Modifier,
) {
    // Matn o'zgarganda silliq animatsiya bilan almashadi
    AnimatedContent(
        targetState = subtitleText,
        transitionSpec = {
            (fadeIn() + slideInVertically { height -> -height / 2 })
                .togetherWith(fadeOut() + slideOutVertically { height -> height / 2 })
        },
        label = "SubtitleAnimation"
    ) { text ->
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                )
                .border(
                    width = 0.5.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 12.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Premium chaqnash (Sparkle) ikonkalari
            Icon(
                painter = painterResource(id = R.drawable.ic_sparkle), // Loyihangizdagi yulduzcha/sparkle SVG
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )

            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                letterSpacing = 0.2.sp,
                maxLines = 1, // 👈 Marquee ishlashi uchun 1-qatorda bo'lishi shart
                modifier = Modifier.basicMarquee(
                    iterations = Int.MAX_VALUE, // Cheksiz harakatlanadi
                    repeatDelayMillis = 2000,    // Har bir aylanib bo'lgach 2 soniya to'xtab turadi
                    velocity = 30.dp            // Harakatlanish tezligi (yumshoq va o'qishga qulay)
                )
            )
        }
    }
}

@Composable
private fun rememberRotatingSubtitle(): String {
    val subtitles = stringArrayResource(id = R.array.dashboard_subtitles)
    if (subtitles.isEmpty()) return ""

    // Har safar Composable birinchi marta chizilganda yangi random indeks tanlaydi
    return remember { subtitles.random() }
}

@Composable
private fun GlassmorphicStreakChip(streakDays: Int, isStreakActive: Boolean) {
    val bgColor by animateColorAsState(
        targetValue = LightSecondary.copy(alpha = 0.08f),
        animationSpec = tween(380, easing = FastOutSlowInEasing),
        label = "streakBg",
    )
    val borderColor by animateColorAsState(
        targetValue = LightSecondary.copy(alpha = 0.20f),
        animationSpec = tween(380),
        label = "streakBorder",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isStreakActive) LightSecondary
        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
        animationSpec = tween(380),
        label = "streakIconTint",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(17.dp))
            .padding(horizontal = 12.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalFireDepartment,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$streakDays",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = LightSecondary,
        )
    }
}

@Composable
private fun NotificationButton(count: Int, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessHigh),
        label = "bellScale",
    )

    Surface(
        modifier = Modifier
            .size(38.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = CircleShape,
        shadowElevation = 0.dp,
        color = MaterialTheme.colorScheme.surface.copy(0.8f),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.notification_ic),
                contentDescription = stringResource(R.string.dashboard_notifications_description),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.8f),
                modifier = Modifier.size(23.dp),
            )
        }
    }
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessHigh),
        label = "settingsScale",
    )

    Surface(
        modifier = Modifier
            .size(38.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = CircleShape,
        shadowElevation = 0.dp,
        color = MaterialTheme.colorScheme.surface.copy(0.8f),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.setting_ic),
                contentDescription = stringResource(R.string.dashboard_settings_description),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.8f),
                modifier = Modifier.size(23.dp),
            )
        }
    }
}