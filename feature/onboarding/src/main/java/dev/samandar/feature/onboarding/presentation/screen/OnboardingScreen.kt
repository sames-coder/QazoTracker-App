package dev.samandar.feature.onboarding.presentation.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.feature.onboarding.presentation.OnboardingEvent
import dev.samandar.feature.onboarding.presentation.OnboardingViewModel
import dev.samandar.feature.onboarding.presentation.screen.components.inputStep.InputsStep
import dev.samandar.feature.onboarding.presentation.screen.components.introStep.IntroStep
import dev.samandar.feature.onboarding.presentation.screen.components.questionsStep.QuestionsStep
import dev.samandar.feature.onboarding.presentation.screen.components.resultStep.ResultStep
import java.time.LocalDate

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onNavigateToMain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.isSaveSuccess) {
        if (state.isSaveSuccess) {
            onNavigateToMain()
        }
    }
    LaunchedEffect(state.saveError) {
        state.saveError?.let { snackbarHostState.showSnackbar(it) }
    }
    state.restoreDialog?.let { dialog ->
        AlertDialog(
            onDismissRequest = viewModel::dismissRestoreDialog,
            title = { Text(dialog.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
            text = { Text(dialog.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = viewModel::dismissRestoreDialog) {
                    Text("Hozircha emas")
                }
            },
            confirmButton = {
                Button(onClick = viewModel::restoreFromGoogleDrive) {
                    Text(if (dialog.canTryAnotherAccount) "Boshqa hisobni tanlash" else "Qayta urinish")
                }
            },
        )
    }
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { focusManager.clearFocus() }, // Bo'sh joy bosilganda klaviatura yopiladi
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (state.currentStep > 1) {
            OnboardingBottomBar(
                currentStep = state.currentStep,
                totalSteps = state.totalSteps,
                isLoading = state.isLoading,
                onNext = {
                    focusManager.clearFocus()
                    viewModel.onEvent(OnboardingEvent.NextStepClicked)
                },
                onBack = {
                    focusManager.clearFocus()
                    viewModel.onEvent(OnboardingEvent.PreviousStepClicked)
                },
                onFinish = {
                    focusManager.clearFocus()
                    viewModel.onEvent(OnboardingEvent.CompleteOnboarding)
                }
            )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Intro (1-qadam)da progress ko'rsatkichi ortiqcha — faqat 2-4 qadamda ko'rsatiladi
            if (state.currentStep > 1) {
                PremiumProgressTracker(
                    currentStep = state.currentStep - 1,
                    totalSteps = state.totalSteps - 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }

            AnimatedContent(
                targetState = state.currentStep,
                label = "StepTransition",
                transitionSpec = {
                    val springSpec = spring<IntOffset>(
                        stiffness = Spring.StiffnessLow,
                        dampingRatio = Spring.DampingRatioNoBouncy
                    )

                    if (targetState > initialState) {
                        (slideInHorizontally(springSpec) { it / 2 } + fadeIn(tween(300)))
                            .togetherWith(slideOutHorizontally(springSpec) { -it / 2 } + fadeOut(
                                tween(300)
                            ))
                    } else {
                        (slideInHorizontally(springSpec) { -it / 2 } + fadeIn(tween(300)))
                            .togetherWith(slideOutHorizontally(springSpec) { it / 2 } + fadeOut(
                                tween(300)
                            ))
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) { step ->
                when (step) {
                    1 -> IntroStep(
                        isRestoring = state.isDriveRestoreInProgress,
                        onStartNew = { viewModel.onEvent(OnboardingEvent.NextStepClicked) },
                        onRestore = viewModel::restoreFromGoogleDrive,
                    )
                    2 -> InputsStep(
                        state = state,
                        onEvent = viewModel::onEvent,
                        isError = state.nameError != null
                    )
                    3 -> QuestionsStep(state = state, onEvent = viewModel::onEvent)
                    4 -> ResultStep(state = state)
                }
            }
        }
    }
}


@Composable
fun PremiumProgressTracker(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier,
) {
    // 🎛️ Hisoblash mantig'i: Umumiy chiziq foizi (Masalan: 3 tadan 1-bosqich = 33%)
    val targetProgress = currentStep.toFloat() / totalSteps.toFloat()

    // 🚀 GPU Friendly silliq to'lish animatsiyasi (Prujinali fizik harakat)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "lineProgress"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp) // Yozuv va chiziq o'rtasidagi premium masofa
    ) {
        // ── YUQORI SATELLITE PANEL (Yozuvlar qismi) ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$currentStep - BOSQICH",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.5.sp
            )

            Text(
                text = "$currentStep / $totalSteps",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                letterSpacing = 0.5.sp
            )
        }

        // ── APPLE STYLE SEAMLESS PROGRESS LINE (Yaxlit silliq chiziq) ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}


private val UZ_MONTHS = listOf(
    "Yanvar", "Fevral", "Mart", "Aprel", "May", "Iyun",
    "Iyul", "Avgust", "Sentabr", "Oktabr", "Noyabr", "Dekabr",
)
fun LocalDate.toUzText(): String = "$dayOfMonth-${UZ_MONTHS[monthValue - 1]}, $year"
fun LocalDate.toUtcMillis(): Long =
    this.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
fun Long.toLocalDateUtc(): LocalDate =
    java.time.Instant.ofEpochMilli(this).atZone(java.time.ZoneOffset.UTC).toLocalDate()


@Composable
fun OnboardingBottomBar(
    currentStep: Int,
    totalSteps: Int,
    isLoading: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val isLastStep = currentStep == totalSteps

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .padding(
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── ORQAGA TUGMASI ──
            androidx.compose.animation.AnimatedVisibility(
                visible = currentStep > 1,
                enter = fadeIn(tween(300)) + expandHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    expandFrom = Alignment.Start
                ),
                exit = fadeOut(tween(200)) + shrinkHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    shrinkTowards = Alignment.Start
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    val scale by animateFloatAsState(
                        targetValue = if (isPressed) 0.85f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "backScale"
                    )
                    val alpha by animateFloatAsState(
                        targetValue = if (isPressed) 0.6f else 1f,
                        animationSpec = tween(150),
                        label = "backAlpha"
                    )

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            }
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onBackground.copy(0.05f))
                            .clickable(
                                enabled = !isLoading,
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "Orqaga",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }
            }

            // ── ASOSIY TUGMA ──
            val nextInteraction = remember { MutableInteractionSource() }
            val nextPressed by nextInteraction.collectIsPressedAsState()

            val nextScale by animateFloatAsState(
                targetValue = if (nextPressed) 0.94f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "nextScale"
            )
            val nextAlpha by animateFloatAsState(
                targetValue = if (nextPressed) 0.7f else 1f,
                animationSpec = tween(150),
                label = "nextAlpha"
            )
            val bgColor by animateColorAsState(
                targetValue = if (isLoading) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                animationSpec = tween(300),
                label = "bgColor"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .graphicsLayer {
                        scaleX = nextScale
                        scaleY = nextScale
                        this.alpha = nextAlpha
                    }
                    .clip(CircleShape)
                    .background(bgColor)
                    .clickable(
                        enabled = !isLoading,
                        interactionSource = nextInteraction,
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isLastStep) onFinish() else onNext()
                    },
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = when {
                        isLoading -> 0
                        isLastStep -> 2
                        else -> 1
                    },
                    transitionSpec = {
                        if (targetState == 0) {
                            (fadeIn(tween(250)) + scaleIn(initialScale = 0.8f)) togetherWith
                                    (fadeOut(tween(250)) + scaleOut(targetScale = 0.8f))
                        } else {
                            (slideInVertically(
                                spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                )
                            ) { it / 2 } + fadeIn(tween(250))) togetherWith
                                    (slideOutVertically(
                                        spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow,
                                        )
                                    ) { -it / 2 } + fadeOut(tween(250)))
                        }
                    },
                    label = "ButtonContent"
                ) { buttonState ->
                    when (buttonState) {
                        0 -> CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.5.dp
                        )

                        1 -> Text(
                            text = "Davom etish",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )

                        2 -> Text(
                            text = "Boshlash",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }
    }
}
