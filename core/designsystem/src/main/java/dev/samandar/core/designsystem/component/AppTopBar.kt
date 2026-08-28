package dev.samandar.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import dev.samandar.core.designsystem.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

data class TopBarAction(
    val icon: ImageVector,
    val contentDescription: String? = null,
    val onClick: () -> Unit,
    val badge: Int? = null,
)

@Composable
fun TopBar(
    scrollValue: Int,
    onBack: () -> Unit,
    title: Int,
    subtitle: Int,
) {
    val alpha = min(scrollValue.toFloat() / 120f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()

    ) {
       Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { this.alpha = alpha }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.9f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
                        )
                    )
                )
        )
        AppTopBar(
            title = stringResource(title),
            subtitle = stringResource(subtitle),
            onBack = onBack,
            showDivider = false // Shisha effektiga moslab divider o'chiriladi
        )
    }
}


@Composable
fun PremiumBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isEnabled by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Bosilish (scale) animatsiyasi
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.82f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "back_button_scale"
    )

    // Bosilganda soya biroz "botadi" — chuqurlik hissi beradi
    val shadowElevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 10.dp,
        animationSpec = tween(150),
        label = "back_button_shadow"
    )

    Box(
        modifier = modifier
            .size(40.dp)
            .scale(scale)
            .shadow(
                elevation = shadowElevation,
                shape = CircleShape,
                ambientColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                enabled = isEnabled
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                isEnabled = false
                onClick()
                scope.launch {
                    delay(400)
                    isEnabled = true
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.back),
            contentDescription = "Back",
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        )
    }
}
// ─────────────────────────────────────────────────────────────────────────────
//  PremiumActionButton — Badge qo'llab-quvvatlovchi action tugma
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PremiumActionButton(action: TopBarAction) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "action_scale"
    )
    val bgAlpha by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(120),
        label = "action_bg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(end = 4.dp)
            .size(36.dp)
            .scale(scale)
            .clip(RoundedCornerShape(10.dp))
            .background(
                MaterialTheme.colorScheme.onBackground.copy(alpha = bgAlpha * 0.08f)
            )
    ) {
        IconButton(
            onClick = action.onClick,
            modifier = Modifier.size(36.dp),
            interactionSource = interactionSource
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.contentDescription,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        // Badge
        action.badge?.let { count ->
            val badgeMod = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 4.dp)

            if (count == 0) {
                // Dot badge
                Box(
                    modifier = badgeMod
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error)
                )
            } else {
                Badge(
                    modifier = badgeMod,
                    containerColor = MaterialTheme.colorScheme.error
                ) {
                    Text(
                        text = if (count > 99) "99+" else count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AppTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: List<TopBarAction> = emptyList(),
    showDivider: Boolean = true,
    scrolled: Boolean = false,
    titleContent: @Composable (() -> Unit)? = null,
    navigationIcon: @Composable (() -> Unit)? = null,
) {
    val shadowElevation by animateDpAsState(
        targetValue = if (scrolled) 6.dp else 0.dp,
        animationSpec = tween(durationMillis = 280),
        label = "topbar_shadow"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = shadowElevation,
                spotColor = MaterialTheme.colorScheme.onBackground.copy(0.06f)
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (subtitle != null) 68.dp else 56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Navigation Icon (chapda)
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .padding(start = 12.dp), // Chapdan kichikroq joy tashlash uchun
                contentAlignment = Alignment.Center
            ) {
                if (navigationIcon != null) {
                    navigationIcon()
                } else if (onBack != null) {
                    PremiumBackButton(onClick = onBack)
                }
            }

            // 2. Title (o'rtada)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (titleContent != null) {
                    titleContent()
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        AnimatedVisibility(
                            visible = !subtitle.isNullOrBlank(),
                            enter = fadeIn(tween(220)) + slideInVertically { -it / 2 },
                            exit = fadeOut(tween(180))
                        ) {
                            if (!subtitle.isNullOrBlank()) {
                                Spacer(Modifier.height(1.dp))
                                Text(
                                    text = subtitle!!,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Actions (o'ngda)
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    actions.forEach { action ->
                        PremiumActionButton(action)
                    }
                }
            }
        }

        // 4. Divider
        if (showDivider) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                thickness = 0.5.dp
            )
        }
    }
}

