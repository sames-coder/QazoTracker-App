package dev.samandar.feature.onboarding.presentation.screen.components.questionsStep

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.feature.onboarding.presentation.OnboardingEvent
import dev.samandar.feature.onboarding.presentation.OnboardingUiState

@Composable
fun QuestionsStep(state: OnboardingUiState, onEvent: (OnboardingEvent) -> Unit) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(32.dp))

        Text(
            text = "Aniqlashtiruvchi savollar",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Hisobingiz aniqroq bo‘lishi uchun quyidagi ma'lumotlarni to‘ldiring.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )

        Spacer(Modifier.height(28.dp))

        // ── UZILISHLAR DAVRI ─────────────────────────────────────────────────
        SectionHeader(icon = Icons.Rounded.HistoryToggleOff, title = "Uzilishlar davri")
        Spacer(Modifier.height(10.dp))
        InterruptionCard(state = state, onEvent = onEvent)

        Spacer(Modifier.height(24.dp))

        // ── ILOVADAN OLDIN O'QIB BO'LINGAN QAZOLAR ───────────────────────────
        SectionHeader(icon = Icons.Rounded.CalendarMonth, title = "Ilovadan oldingi hisobingiz")
        Spacer(Modifier.height(10.dp))
        PremiumStepperCard(
            label = "Taxminan nechta kunlik qazo allaqachon o‘qib bo‘lingan?",
            value = state.preAppQazoDays,
            unit = "kun",
            step = 1,
            range = 0..20000,
            onValueChange = { onEvent(OnboardingEvent.PreAppQazoDaysChanged(it)) },
        )

        // ── FAQAT AYOLLAR UCHUN ──────────────────────────────────────────────
        AnimatedVisibility(
            visible = !state.isMale,
            enter = fadeIn(tween(250)) + expandVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy)),
            exit = fadeOut(tween(150)) + shrinkVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy)),
        ) {
            Column {
                Spacer(Modifier.height(24.dp))
                SectionHeader(icon = Icons.Rounded.Spa, title = "Uzrli kunlar")
                Spacer(Modifier.height(10.dp))
                WomenSpecificCard(state = state, onEvent = onEvent)
            }
        }

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}


@Composable
private fun InterruptionCard(state: OnboardingUiState, onEvent: (OnboardingEvent) -> Unit) {
    PremiumCard {
        Column(Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Namozni boshlagandan so‘ng qandaydir uzilish bo‘lganmi?",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = state.hasInterruption,
                    onCheckedChange = { onEvent(OnboardingEvent.InterruptionToggled(it)) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }

            AnimatedVisibility(
                visible = state.hasInterruption,
                enter = fadeIn(tween(250)) + expandVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy)),
                exit = fadeOut(tween(150)) + shrinkVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy)),
            ) {
                Column {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CompactStepper(
                            label = "Yil",
                            value = state.interruptionYears,
                            range = 0..80,
                            onValueChange = {
                                onEvent(OnboardingEvent.InterruptionPeriodChanged(it, state.interruptionMonths))
                            },
                            modifier = Modifier.weight(1f),
                        )
                        CompactStepper(
                            label = "Oy",
                            value = state.interruptionMonths,
                            range = 0..11,
                            onValueChange = {
                                onEvent(OnboardingEvent.InterruptionPeriodChanged(state.interruptionYears, it))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WomenSpecificCard(state: OnboardingUiState, onEvent: (OnboardingEvent) -> Unit) {
    PremiumCard {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "Shar'iy uzr sababli namoz farz bo‘lmaydigan kunlar qazoga kiritilmaydi. Faqat qazo davringizga to‘g‘ri kelgan jami kunlarni kiriting.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                lineHeight = 18.sp,
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Qazo davrida jami nechta uzrli kun bo‘lgan?",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                StepperControl(
                    value = state.excusedPrayerDays,
                    unit = "kun",
                    step = 1,
                    range = 0..20000,
                    onValueChange = { onEvent(OnboardingEvent.ExcusedPrayerDaysChanged(it)) },
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Aniq sonini eslay olmasangiz, taxminiy — biroz ko‘proq tomonga — baho bering. Murakkab holatlarda ishonchli diniy manbaga murojaat qilishni tavsiya qilamiz.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        }
    }
}


@Composable
private fun PremiumStepperCard(
    label: String,
    value: Int,
    unit: String,
    step: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
) {
    PremiumCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            StepperControl(
                value = value,
                unit = unit,
                step = step,
                range = range,
                onValueChange = onValueChange,
            )
        }
    }
}

@Composable
private fun PremiumCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth(),
    ) { content() }
}

@Composable
private fun CompactStepper(
    label: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(6.dp))
        StepperControl(value = value, unit = null, step = 1, range = range, onValueChange = onValueChange)
    }
}

@Composable
private fun StepperControl(
    value: Int,
    unit: String?,
    step: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
) {
    val haptic = LocalHapticFeedback.current

    Row(verticalAlignment = Alignment.CenterVertically) {
        StepperButton(icon = Icons.Rounded.Remove, enabled = value > range.first) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onValueChange((value - step).coerceIn(range))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (unit != null) "$value $unit" else "$value",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 2.dp),
        )
        Spacer(Modifier.width(12.dp))
        StepperButton(icon = Icons.Rounded.Add, enabled = value < range.last) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onValueChange((value + step).coerceIn(range))
        }
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "stepperBtnScale",
    )

    Box(
        modifier = Modifier
            .size(32.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (enabled) 1f else 0.35f }
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                    )
                )
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
    }
}
