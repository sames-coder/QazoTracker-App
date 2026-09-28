package dev.samandar.feature.onboarding.presentation.screen.components.inputStep

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.feature.onboarding.presentation.OnboardingEvent
import dev.samandar.feature.onboarding.presentation.OnboardingUiState
import java.time.LocalDate


@Composable
fun InputsStep(state: OnboardingUiState, onEvent: (OnboardingEvent) -> Unit, isError: Boolean) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    var showBirthSheet by remember { mutableStateOf(false) }
    var showBaloghatSheet by remember { mutableStateOf(false) }
    var showPrayingSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Spacer(Modifier.height(20.dp))

        Text(
            text = "Shaxsiy rejangiz",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Bir necha sodda ma'lumot bilan sizga mos, sokin reja tuzamiz.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
        )

        Spacer(Modifier.height(28.dp))
        SectionTitle("Ismingiz")
        PremiumTextField(
            value = state.name,
            onValueChange = { onEvent(OnboardingEvent.NameChanged(it)) },
            placeholder = "Ismni kiriting",
            isError = state.nameError != null,
            errorText = state.nameError,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            onDone = { focusManager.clearFocus() },
        )

        Spacer(Modifier.height(24.dp))

        SectionTitle("Jinsingiz")
        PremiumGenderSelector(
            isMale = state.isMale,
            onSelect = {
                focusManager.clearFocus()
                onEvent(OnboardingEvent.GenderSelected(it))
            },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Hisob Hanafiy mazhabi asosida. Balog'at sanasiga ilk alomatni kiriting; aniq eslanmasa, ehtiyotkor taxmin yoki ishonchli olim maslahati afzal.",
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Spacer(Modifier.height(32.dp))

        // ── SANALAR ──
        SectionTitle("Sana ma'lumotlari")

        val hasAnyError = state.birthDateError != null ||
                state.baloghatDateError != null ||
                state.startPrayingDateError != null

        val animatedCardBorderColor by animateColorAsState(
            targetValue = if (hasAnyError) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else Color.Transparent,
            animationSpec = tween(250),
            label = "cardBorderColor",
        )

        // ⚠️ BU YERDAGI QAYTA E'LONLAR OLIB TASHLANDI — endi funksiya boshidagi
        // showBirthSheet/showBaloghatSheet/showPrayingSheet ishlatiladi

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, animatedCardBorderColor, RoundedCornerShape(24.dp)),
            elevation = CardDefaults.cardElevation(0.dp),
        ) {
            Column {
                PremiumDateRow(
                    label = "Tug'ilgan sana",
                    date = state.birthDate,
                    isError = state.birthDateError != null,
                    onClick = { showBirthSheet = true },
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                PremiumDateRow(
                    label = "Balog'at sanasi",
                    date = state.baloghatDate,
                    subtitle = "Ilk balog'at alomati sanasi",
                    isError = state.baloghatDateError != null,
                    onClick = { showBaloghatSheet = true },
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                PremiumDateRow(
                    label = "Namoz boshlagan sana",
                    date = state.startPrayingDate,
                    isError = state.startPrayingDateError != null,
                    onClick = { showPrayingSheet = true },
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Balog'atda namoz farz bo'ladi. Bu sana yoshi emas, esingizdagi ilk balog'at alomati sanasidir; mazkur hisob taxminiy yo'l-yo'riq bo'lib, fatvo o'rnini bosmaydi.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Spacer(Modifier.height(24.dp))

        // ── KUNLIK MAQSAD (o'zgarishsiz — sizning kodingizdagi kabi) ──
        val haptic = LocalHapticFeedback.current
        val targetOptions = remember { listOf(1, 2, 3) }
        val selectedTargetIndex = remember(state.dailyTarget) {
            targetOptions.indexOf(state.dailyTarget).coerceAtLeast(0)
        }
        val targetPillProgress = remember { Animatable(selectedTargetIndex.toFloat()) }

        LaunchedEffect(selectedTargetIndex) {
            targetPillProgress.animateTo(
                targetValue = selectedTargetIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }

        Text(
            text = "Kunlik reja (har bir namoz turi uchun)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                .padding(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(1f / 3f)
                    .fillMaxHeight()
                    .graphicsLayer { translationX = targetPillProgress.value * size.width }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
            Row(modifier = Modifier.fillMaxSize()) {
                targetOptions.forEachIndexed { index, targetValue ->
                    val isSelected = state.dailyTarget == targetValue
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val scale by animateFloatAsState(
                        targetValue = if (isPressed) 0.94f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "targetPillPress",
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(150),
                        label = "targetTextColor",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clip(CircleShape)
                            .clickable(interactionSource = interactionSource, indication = null) {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onEvent(OnboardingEvent.DailyTargetChanged(targetValue))
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$targetValue mahal",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = textColor,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Spacer(Modifier.height(40.dp))
    }

    val today = LocalDate.now()

    if (showBirthSheet) {
        PremiumDatePickerSheet(
            title = "Tug'ilgan sanani tanlang",
            initialDate = state.birthDate ?: LocalDate.of(1995, 1, 1),
            minDate = LocalDate.of(1930, 1, 1),
            maxDate = today.minusYears(5),
            onDismiss = { showBirthSheet = false },
            onDateSelected = { onEvent(OnboardingEvent.BirthDateChanged(it)) },
        )
    }
    if (showBaloghatSheet) {
        PremiumDatePickerSheet(
            title = "Balog'at sanasini tanlang",
            initialDate = state.baloghatDate ?: state.birthDate ?: today,
            minDate = state.birthDate ?: LocalDate.of(1940, 1, 1),
            maxDate = today,
            onDismiss = { showBaloghatSheet = false },
            onDateSelected = { onEvent(OnboardingEvent.BaloghatDateChanged(it)) },
        )
    }
    if (showPrayingSheet) {
        PremiumDatePickerSheet(
            title = "Namoz boshlagan sanani tanlang",
            initialDate = state.startPrayingDate ?: state.baloghatDate ?: today,
            minDate = state.baloghatDate ?: LocalDate.of(1940, 1, 1),
            maxDate = today,
            onDismiss = { showPrayingSheet = false },
            onDateSelected = { onEvent(OnboardingEvent.StartPrayingDateChanged(it)) },
        )
    }
}
