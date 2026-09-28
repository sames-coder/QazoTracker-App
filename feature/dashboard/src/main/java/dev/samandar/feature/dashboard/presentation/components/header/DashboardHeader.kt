package dev.samandar.feature.dashboard.presentation.components.header

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.designsystem.theme.LightSecondary
import dev.samandar.feature.dashboard.R



interface UserRepository {
    fun getUser(id: String): String
    fun saveUser(id: String, name: String)
    fun deleteUser(id: String)
}

class SqlUserRepository : UserRepository {
    override fun getUser(id: String) = "Baza: User $id"
    override fun saveUser(id: String, name: String) { /* Bazaga yozish */ }
    override fun deleteUser(id: String) { /* Bazadan o'chirish */ }
}


class LoggingUserRepository(
    private val delegate: UserRepository
) : UserRepository by delegate{

    override fun saveUser(id: String, name: String) {
        println("LOG: User saqlanmoqda: $id")
        delegate.saveUser(id, name)
    }
}



@Composable
fun DashboardHeader(
    userName: String,
    streakDays: Int,
    isStreakActive: Boolean,
    notificationCount: Int = 3,
    onAvatarClick: () -> Unit,
    onNotificationClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // ── CHAP: Avatar + Salomlashuv ──
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AvatarCircle(
                userName = userName,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAvatarClick()
                }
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

        // ── O'NG: Streak chip + Notification ──
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassmorphicStreakChip(
                streakDays = streakDays,
                isStreakActive = isStreakActive,
            )

            NotificationButton(
                count = notificationCount,
                onClick = onNotificationClick,
            )
        }
    }
}


@Composable
private fun AvatarCircle(
    userName: String,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.92f else 1f, label = "scale")

    // Eng optimali: Shadow va Backgroundni 'Surface' orqali berish
    Surface(
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = CircleShape,
        shadowElevation = 8.dp, // Soyani shu yerda beramiz, u qirqilmaydi
        color = Color.Transparent // Surface o'zini rangsiz qilamiz
    ) {
        // Asosiy kontent
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary,
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ─── Glassmorphic Streak Chip ─────────────────────────────────────────────────

@Composable
private fun GlassmorphicStreakChip(
    streakDays: Int,
    isStreakActive: Boolean,
) {
    val bgColor by animateColorAsState(
        targetValue = LightSecondary.copy(alpha = 0.10f),
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "streakBg",
    )

    val borderColor by animateColorAsState(
        targetValue = LightSecondary.copy(alpha = 0.20f),
        animationSpec = tween(380),
        label = "streakBorder",
    )

    // Glassmorphic effect: background + subtle border
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        // Flame icon (gradient circle background)
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = if (streakDays > 0) "🔥" else "💤", fontSize = 11.sp)
        }
        Spacer(Modifier.width(2.dp))
        Text(
            text = "$streakDays ${stringResource(id = R.string.dashboard_streak_suffix)}",
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = LightSecondary,
            letterSpacing = 0.2.sp,
        )
    }
}

// ─── Notification Bell ────────────────────────────────────────────────────────
@Composable
private fun NotificationButton(
    count: Int,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "bellScale",
    )
    Surface(
        modifier = Modifier
            .size(46.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = CircleShape,
        shadowElevation = 1.dp, // Juda mayin soya
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(id = R.string.dashboard_notifications_description),                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
