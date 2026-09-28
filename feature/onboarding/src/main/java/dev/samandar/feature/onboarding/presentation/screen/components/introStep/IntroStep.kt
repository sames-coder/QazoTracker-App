package dev.samandar.feature.onboarding.presentation.screen.components.introStep

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.designsystem.R

@Composable
fun IntroStep(
    isRestoring: Boolean,
    onStartNew: () -> Unit,
    onRestore: () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val primary = MaterialTheme.colorScheme.primary

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                    ),
                    center = Offset(0.5f, 0f),
                    radius = 1400f,
                )
            )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(72.dp))

            IntroReveal(visible, delay = 0) {
                PulsingLogo()
            }

            Spacer(Modifier.height(28.dp))

            IntroReveal(visible, delay = 160) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "QAZO TRACKER",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = primary,
                        letterSpacing = 2.2.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Qoldirilgan farz namozlaringiz uchun shaxsiy reja tuzing, uni kichik va davomli qadamlar bilan ado etib boring.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val features = listOf(
                    Triple(
                        R.drawable.calculator_ic,
                        "Aniq hisoblash",
                        "Qazo namozlar sonini avtomatik va xatosiz aniqlaymiz"
                    ),
                    Triple(
                        R.drawable.plan_ic,
                        "Moslashuvchan reja",
                        "Kuniga necha rakat o‘qishni o‘zingiz tanlaysiz"
                    ),
                    Triple(
                        R.drawable.monitoring_ic,
                        "Progress kuzatuvi",
                        "Qancha ado etganingizni va qolganini doim ko‘rib turing"
                    ),
                )
                features.forEachIndexed { index, (icon, title, subtitle) ->
                    IntroReveal(visible, delay = 340 + index * 110) {
                        PremiumFeatureitem(icon, title, subtitle)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            IntroReveal(visible, delay = 700) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onStartNew, enabled = !isRestoring, modifier = Modifier.fillMaxWidth()) {
                        Text("Yangi reja yaratish", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onRestore, enabled = !isRestoring, modifier = Modifier.fillMaxWidth()) {
                        if (isRestoring) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Backup tiklanmoqda…")
                        } else Text("Google Drive’dan tiklash")
                    }
                    Text(
                        "Avval QazoTracker backup yaratgan bo‘lsangiz, Google hisobingiz bilan kiring.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

/**
 * Logo with a soft breathing glow ring behind it — the small detail that
 * separates a "template" onboarding screen from a premium one.
 */
@Composable
private fun PulsingLogo() {
    val infinite = rememberInfiniteTransition(label = "logoGlow")
    val glowScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowScale",
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )

    val primary = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(120.dp)
                .scale(glowScale)
                .background(
                    Brush.radialGradient(
                        listOf(primary.copy(alpha = glowAlpha), Color.Transparent)
                    ),
                    CircleShape,
                )
        )
        Image(
            painterResource(R.drawable.islam),
            contentDescription = "Qazo Tracker belgisi",
            modifier = Modifier
                .size(80.dp)
                .shadow(
                    18.dp,
                    RoundedCornerShape(24.dp),
                    clip = false,
                    ambientColor = primary,
                    spotColor = primary
                )
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(primary, primary.copy(alpha = 0.82f))
                    )
                )
                .padding(1.dp),
        )
    }
}

@Composable
private fun IntroReveal(visible: Boolean, delay: Int, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(600, delayMillis = delay, easing = EaseOutCubic)) +
                slideInVertically(
                    animationSpec = tween(650, delayMillis = delay, easing = EaseOutCubic),
                    initialOffsetY = { it / 5 },
                ) +
                scaleIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                    initialScale = 0.92f,
                ),
    ) { content() }
}

@Composable
private fun PremiumFeatureitem(iconRes: Int, title: String, subtitle: String) {
    val primary = MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
        ),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(primary.copy(alpha = 0.18f), primary.copy(alpha = 0.06f))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(iconRes),
                    contentDescription = title,
                    modifier = Modifier.size(22.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(primary)
                )
            }

            Spacer(modifier = Modifier.padding(start = 14.dp))

            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                )
            }
        }
    }
}
