package dev.samandar.core.designsystem.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * QazoTracker's shared motion language.
 *
 * Every spring intentionally uses [Spring.DampingRatioNoBouncy]. This gives controls and
 * screen changes a calm, direct stop instead of the elastic bounce that can feel distracting
 * in a prayer-focused product.
 */
object QazoMotion {
    /** Vertical distance used by [QazoScreenReveal] before content settles in place. */
    val ScreenRevealOffset = 20.dp

    /** Subtle scale used while a screen section enters. */
    const val ScreenRevealInitialScale = 0.985f

    /** Pressed scale for tappable cards and buttons. */
    const val PressedScale = 0.975f

    /** Delay between consecutive [QazoScreenReveal] items. */
    const val ScreenRevealStaggerMillis = 56L

    /** One-shot section reveal: relaxed and deliberately non-elastic. */
    val ScreenReveal: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    /** Short, tactile press response for cards and buttons. */
    val PressScale: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    /** Offset spec for navigation-like content movement. */
    val NavigationOffset: SpringSpec<Int> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    /** Fade timing paired with [NavigationOffset]. */
    val NavigationFadeIn: TweenSpec<Float> = tween(
        durationMillis = 240,
        easing = FastOutSlowInEasing,
    )

    /** Slightly faster fade-out keeps navigation responsive. */
    val NavigationFadeOut: TweenSpec<Float> = tween(
        durationMillis = 180,
        easing = FastOutSlowInEasing,
    )
}

/**
 * Reveals a screen section once, with a small upward settle and no bounce.
 *
 * [hasRevealed] is saveable, so returning to an existing destination or recreating the activity
 * does not replay an attention-seeking entrance animation.
 */
@Composable
fun QazoScreenReveal(
    index: Int = 0,
    visible: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var hasRevealed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(visible, hasRevealed, index) {
        if (visible && !hasRevealed) {
            delay(index.coerceAtLeast(0) * QazoMotion.ScreenRevealStaggerMillis)
            hasRevealed = true
        }
    }

    val progress by animateFloatAsState(
        targetValue = if (visible && hasRevealed) 1f else 0f,
        animationSpec = QazoMotion.ScreenReveal,
        label = "qazoScreenReveal",
    )
    val initialOffsetPx = with(LocalDensity.current) {
        QazoMotion.ScreenRevealOffset.toPx()
    }

    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * initialOffsetPx
            val scale = QazoMotion.ScreenRevealInitialScale +
                ((1f - QazoMotion.ScreenRevealInitialScale) * progress)
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}

/**
 * Applies the shared no-bounce press scale.
 *
 * Pass the same [interactionSource] to the clickable/toggleable modifier so this modifier can
 * observe the actual press lifecycle without installing a second pointer handler.
 */
fun Modifier.qazoPressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = QazoMotion.PressedScale,
): Modifier = composed {
    require(pressedScale in 0.9f..1f) {
        "pressedScale must be between 0.9f and 1f."
    }

    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = QazoMotion.PressScale,
        label = "qazoPressScale",
    )

    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Navigation-neutral transitions for screens that should feel like a single, calm stack.
 * The implementation intentionally has no Navigation dependency, so it can also be used with
 * AnimatedContent or AnimatedVisibility.
 */
