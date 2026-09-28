package dev.samandar.feature.dashboard.presentation.components

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.model.NamozType
import dev.samandar.feature.dashboard.R
import dev.samandar.feature.dashboard.presentation.TodayPrayerRowState
import dev.samandar.feature.dashboard.presentation.components.total_players.accentColor

data class PrayerOption(
    val type: NamozType,
    val name: String,
    val nameUz: String,
    val icon: Int,
)

private val prayerOptions = listOf(
    PrayerOption(NamozType.BOMDOD, "Fajr", "Bomdod", R.drawable.bomdod_ic),
    PrayerOption(NamozType.PESHIN, "Dhuhr", "Peshin", R.drawable.peshin2_ic),
    PrayerOption(NamozType.ASR, "Asr", "Asr", R.drawable.asr2_ic),
    PrayerOption(NamozType.SHOM, "Maghrib", "Shom", R.drawable.shom2_ic),
    PrayerOption(NamozType.XUFTON, "Isha", "Xufton", R.drawable.hufton2_ic),
    PrayerOption(NamozType.VITR, "Witr", "Vitr", R.drawable.vitr2_ic),
)

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQazoBottomSheet(
    onDismiss: () -> Unit,
    onSave: (Map<NamozType, Int>) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current

    val selectedQazos = remember { mutableStateMapOf<NamozType, Int>() }
    val totalSelected = selectedQazos.values.sumOf { it }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(
                    bottom = WindowInsets.navigationBars
                        .asPaddingValues()
                        .calculateBottomPadding() + 20.dp
                ),
        ) {
            // ─── 1. SARLAVHA QISMI ───
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.dashboard_bottom_sheet_title),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.dashboard_bottom_sheet_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Yopish",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.8f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Qazo eng qadimgi kundan boshlab qo'shiladi",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            val chunked = prayerOptions.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                chunked.forEach { rowPair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        rowPair.forEach { option ->
                            val currentCount = selectedQazos[option.type]
                            val isSelected = currentCount != null

                            GlobalStylePrayerCard(
                                option = option,
                                count = currentCount ?: 0,
                                isSelected = isSelected,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (isSelected) {
                                        selectedQazos.remove(option.type)
                                    } else {
                                        selectedQazos[option.type] = 1
                                    }
                                },
                                onCountChange = { newCount ->
                                    selectedQazos[option.type] = newCount
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowPair.size < 2) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // ─── 4. SAQLASH TUGMASI ───
            SaveButton(
                totalSelected = totalSelected,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    val resultMap = selectedQazos.toMap()
                    onSave(resultMap)
                    onDismiss()
                },
            )
        }
    }
}

// ─── PREMIUM VIZUAL KARTA (TIQILINCHSIZ, TOZA VA ERKIN INTERFEYS) ───
@Composable
fun GlobalStylePrayerCard(
    option: PrayerOption,
    count: Int,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Har karta o'zining namoz turiga mos rangda - endi to'g'ridan-to'g'ri `option`dan olinadi
    val accent = option.type.accentColor()

    val animatedHeight by animateDpAsState(
        targetValue = if (isSelected) 170.dp else 115.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 300f),
        label = "cardHeightAnim"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        label = "cardBorderColor"
    )

    val bgColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        label = "cardBgColor"
    )

    val iconBgBrush =
        Brush.linearGradient(listOf(accent.copy(alpha = 0.1f), accent.copy(alpha = 0.06f)))
    val iconTint by animateColorAsState(
        targetValue = accent.copy(alpha = 0.8f),
        label = "iconTint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "checkIconScale",
    )

    Column(
        modifier = modifier
            .height(animatedHeight)
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(20.dp))
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Transparent,
                clip = false,
            )
            .clickable(
                onClick = onToggle,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBgBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = option.icon),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = iconTint,
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .border(width = 1.5.dp, color = borderColor, shape = RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { scaleX = iconScale; scaleY = iconScale },
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = option.nameUz,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = option.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(animationSpec = spring(stiffness = 250f)),
            exit = fadeOut()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f))
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MiniCounterButton(icon = Icons.Outlined.Remove) {
                            if (count > 1) onCountChange(count - 1)
                            else onToggle()
                        }

                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(32.dp),
                            textAlign = TextAlign.Center
                        )

                        MiniCounterButton(icon = Icons.Outlined.Add, isPrimary = true, tint = MaterialTheme.colorScheme.primary) {
                            onCountChange(count + 1)
                        }
                    }
                }
            }
        }
    }
}

// ─── KICHIK PRESDENAL TUGMA ───
@Composable
private fun MiniCounterButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPrimary: Boolean = false,
    tint: Color = Color.Unspecified,
    onClick: () -> Unit,
) {
    val bg = if (isPrimary) {
        if (tint != Color.Unspecified) tint else MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isPrimary) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

// ─── TASDIQLASH TUGMASI ───
@Composable
fun SaveButton(
    totalSelected: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        label = "saveBtnScale"
    )
    val isEnabled = totalSelected > 0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (isEnabled) 1f else 0.5f
            }
            .shadow(
                elevation = if (isEnabled) 8.dp else 0.dp,
                shape = CircleShape,
                spotColor = MaterialTheme.colorScheme.primary
            )
            .background(
                color = if (isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = CircleShape
            )
            .clip(CircleShape)
            .clickable(
                enabled = isEnabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = if (isEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = 0.4f
                ),
            )
            val context = LocalContext.current
            val buttonText = if (totalSelected > 0) {
                context.resources.getQuantityString(
                    R.plurals.dashboard_bottom_sheet_add_prayers_count,
                    totalSelected,
                    totalSelected
                )
            } else {
                stringResource(id = R.string.dashboard_bottom_sheet_add_prayers_empty)
            }
            Text(
                text = buttonText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = 0.6f
                ),
            )
        }
    }
}
