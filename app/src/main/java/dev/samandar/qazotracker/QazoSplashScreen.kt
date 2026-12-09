package dev.samandar.qazotracker

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SplashMinimumVisibleMillis = 850L

/**
 * Compose splash with a single, lifecycle-safe completion contract.
 *
 * The brand entrance always gets a short, calm moment. The screen does not fade
 * out until both the minimum duration has passed and [isAppReady] is true, so a
 * slow initial Room/DataStore read never produces an empty flash.
 */
@Composable
fun QazoSplashScreen(
    isAppReady: Boolean,
    onFinished: () -> Unit,
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val primary = MaterialTheme.colorScheme.primary
    val background = MaterialTheme.colorScheme.background

    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.92f) }
    val translateY = remember { Animatable(16f) }
    var minimumDurationReached by remember { mutableStateOf(false) }
    var exitStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                )
            }
            launch {
                translateY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            launch {
                delay(SplashMinimumVisibleMillis)
                minimumDurationReached = true
            }
        }
    }

    LaunchedEffect(isAppReady, minimumDurationReached) {
        if (isAppReady && minimumDurationReached && !exitStarted) {
            exitStarted = true
            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(220, easing = FastOutLinearInEasing),
            )
            currentOnFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.10f),
                        background,
                        background,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alpha.value)
                .scale(scale.value)
                .offset(y = translateY.value.dp),
        ) {
            PremiumLogoIcon(primary = primary, iconRes = R.drawable.islam)
            Spacer(Modifier.height(30.dp))

            Text(
                text = "Qazo Tracker",
                color = primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp,
                style = MaterialTheme.typography.titleLarge,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Namozlaringizga sodiq hamrohingiz",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f),
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(52.dp))
            SequentialDots(dotColor = primary)
        }

        StudioSignature(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .alpha(alpha.value),
        )
    }
}

@Composable
private fun PremiumLogoIcon(
    primary: Color,
    @DrawableRes iconRes: Int,
) {
    Image(
        painter = painterResource(id = iconRes),
        contentDescription = null,
        modifier = Modifier
            .size(68.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(18.dp),
                clip = false,
            )
            .clip(RoundedCornerShape(18.dp))
            .background(primary),
    )
}

@Composable
private fun StudioSignature(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.20f)),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "FINLOGIX STUDIO",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.50f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 3.5.sp,
        )
    }
}

@Composable
private fun SequentialDots(dotColor: Color) {
    val transition = rememberInfiniteTransition(label = "splash_dots")

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            val dotScale by transition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 600,
                        delayMillis = index * 200,
                        easing = FastOutSlowInEasing,
                    ),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
                ),
                label = "splash_dot_scale_$index",
            )
            val dotAlpha by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 0.9f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 600,
                        delayMillis = index * 200,
                        easing = FastOutSlowInEasing,
                    ),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
                ),
                label = "splash_dot_alpha_$index",
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .scale(dotScale)
                    .alpha(dotAlpha)
                    .background(dotColor, CircleShape),
            )
        }
    }
}
