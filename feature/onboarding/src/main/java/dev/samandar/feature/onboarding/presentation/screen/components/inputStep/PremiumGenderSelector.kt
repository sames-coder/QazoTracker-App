package dev.samandar.feature.onboarding.presentation.screen.components.inputStep

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.designsystem.R


@Composable
fun PremiumGenderSelector(isMale: Boolean, onSelect: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp) // Apple standartlariga mos ixcham masofa
    ) {
        PremiumGenderCard(
            label = "Erkak",
            icon = R.drawable.man4,
            selected = isMale,
            onClick = { onSelect(true) },
            modifier = Modifier.weight(1f)
        )
        PremiumGenderCard(
            label = "Ayol",
            icon = R.drawable.woman2,
            selected = !isMale,
            onClick = { onSelect(false) },
            modifier = Modifier.weight(1f)
        )
    }
}




@Composable
private fun PremiumGenderCard(
    label: String,
    icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // 🚀 iOS uslubidagi fizik prujina (Spring) animatsiyasi
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f, // Tugma bir marta "squish" bo'lib joyiga qaytadi
            stiffness = Spring.StiffnessMedium
        ),
        label = "genderScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isPressed) 0.7f else 1f,
        animationSpec = tween(100),
        label = "genderAlpha"
    )

    // 🎨 Fon rangining silliq o'tishi (Dinamik Material 3 palitrasi)
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(0.1f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        },
        animationSpec = tween(250),
        label = "genderBg"
    )

    // 🖌️ Ichki kontent (Matn va Ikonka) rangining silliq erishi
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        },
        animationSpec = tween(200),
        label = "genderContent"
    )

    // ✨ Tanlangan element atrofidagi juda nafis chegara liniyasi
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(200),
        label = "genderBorder"
    )

    Box(
        modifier = modifier
            .height(50.dp) // Kapsula ko'rinishi uchun ixcham va standart balandlik
            .graphicsLayer { // 🚀 GPU orqali rendering — qotish butunlay nolga tenglashtirildi
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clip(CircleShape) // Apple uslubidagi to'liq silliq kapsula (Pill-shape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress) // iOS klaviatura bosilishidek mayin vibro
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                letterSpacing = 0.3.sp
            )
        }
    }
}