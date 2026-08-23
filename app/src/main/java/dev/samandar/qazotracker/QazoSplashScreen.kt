package dev.samandar.qazotracker

import android.app.Activity
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QazoSplashScreen(onAnimationFinished: () -> Unit) {



    val primary = MaterialTheme.colorScheme.primary
    val background = MaterialTheme.colorScheme.background
    val onPrimary = Color.White

    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.82f) }
    val translateY = remember { Animatable(20f) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.coroutineScope {
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
                )
            }
            launch {
                translateY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }

        delay(2000)

        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 380, easing = FastOutLinearInEasing)
        )
        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                // Yuqorida to'q primary, pastga qarab background rangiga singib ketadi
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to primary,
                        0.45f to primary.copy(alpha = 0.95f),
                        0.72f to primary.copy(alpha = 0.6f),
                        0.88f to primary.copy(alpha = 0.15f),
                        1.00f to primary.copy(0.1f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Asosiy kontent
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alpha.value)
                .scale(scale.value)
                .offset(y = translateY.value.dp)
        ) {
            // ── Premium Logo ──────────────────────────────────────────────────
            PremiumLogoIcon(
                primary = primary,
                onPrimary = onPrimary,
                size = 130.dp,
                iconRes = R.drawable.islam  // ← shu yerga o'z iconingizni qo'ying
            )
            Spacer(Modifier.height(36.dp))

            // ── Sarlavha ──────────────────────────────────────────────────────
            Text(
                text = "Qazo Tracker",
                color = onPrimary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp,
                style = MaterialTheme.typography.titleLarge,
            )

            Spacer(Modifier.height(8.dp))

            // ── Tagline ───────────────────────────────────────────────────────
            Text(
                text = "Namozlaringizga sodiq hamrohingiz",
                color = onPrimary.copy(alpha = 0.5f),
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(52.dp))

            // ── Yuklanish indikatori ──────────────────────────────────────────
            SequentialDots(dotColor = onPrimary)
        }

        // ── Footer ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha.value)
                .padding(bottom = 40.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(1.dp)
                        .background(Color.Black.copy(0.25f))
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "FINLOGIX STUDIO",
                    color = Color.Black.copy(0.5f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.5.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Premium logo: oy belgisi + tashqi halqa + nuqtalar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PremiumLogoIcon(
    primary: Color,
    onPrimary: Color,
    size: Dp,
    @DrawableRes iconRes: Int  // ← custom icon
) {
    val ringRotation by rememberInfiniteTransition(label = "ring")
        .animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing)
            ),
            label = "ringRot"
        )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size)
    ) {
        // Tashqi aylanuvchi halqa + nuqtalar
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = this.size.width / 2f - 4.dp.toPx()

            drawCircle(
                color = onPrimary.copy(alpha = 0.18f),
                radius = radius,
                style = Stroke(width = 0.8.dp.toPx())
            )

            val dotAngles = listOf(0f, 120f, 240f)
            dotAngles.forEach { baseAngle ->
                val angle = Math.toRadians((baseAngle + ringRotation).toDouble())
                val dotX = center.x + radius * kotlin.math.cos(angle).toFloat()
                val dotY = center.y + radius * kotlin.math.sin(angle).toFloat()
                drawCircle(
                    color = onPrimary.copy(alpha = 0.70f),
                    radius = 2.5.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        onPrimary.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 0.7f
                ),
                radius = radius * 0.7f,
                center = center
            )
        }

        // Ichki doira + custom icon
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size * 0.62f)
                .clip(CircleShape)
                .background(onPrimary.copy(alpha = 0.12f))
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier
                    .size(size * 0.36f)
                    .alpha(0.92f),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Ketma-ket pulslovchi nuqtalar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SequentialDots(dotColor: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val dotScale by infiniteTransition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 600,
                        delayMillis = index * 200,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dotScale$index"
            )
            val dotAlpha by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 0.9f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 600,
                        delayMillis = index * 200,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dotAlpha$index"
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .scale(dotScale)
                    .alpha(dotAlpha)
                    .background(dotColor, CircleShape)
            )
        }
    }
}