package dev.samandar.feature.dashboard.presentation.components.qazoCard

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.model.NamozType
import dev.samandar.feature.dashboard.presentation.QazoRowState

// Tugagan holat uchun rang
private val DoneGreen = Color(0xFF1D9E75)

/**
 * Qazo ro'yxatidagi bitta namoz qatori.
 *
 * @param row         Namoz holati (turi, nomi, qolgan son)
 * @param onPlusClick "+" tugmasi bosilganda callback
 */
@Composable
fun QazoRow(
    row: QazoRowState,
    onPlusClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current

    // Namoz turiga mos emoji
    val emoji = when (row.namozType) {
        NamozType.BOMDOD -> "🌅"
        NamozType.PESHIN -> "☀️"
        NamozType.ASR    -> "🌤"
        NamozType.SHOM   -> "🌇"
        NamozType.XUFTON -> "🌙"
        NamozType.VITR   -> "✨"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {

        // ── Chap: Emoji + Ism + Qolgan son ──
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            // Emoji icon qutisi
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = emoji, fontSize = 22.sp)
            }

            Spacer(Modifier.width(14.dp))

            // Namoz nomi va qolgan son
            Column {
                Text(
                    text = row.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = if (row.remaining == 0) "✓ Tugadi"
                    else "%,d qoldi".format(row.remaining),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = if (row.remaining == 0) DoneGreen
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.50f),
                )
            }
        }

        // ── O'ng: Springli "+" tugmasi ──
        AddButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onPlusClick()
            }
        )
    }
}

// ─────────────────────────────────────────────
// PRIVATE: Elastik animatsiyali qo'shish tugmasi
// ─────────────────────────────────────────────
@Composable
private fun AddButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Bosilganda kichrayadi, qo'yib yuborilganda elastik qaytadi
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.86f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "addBtnScale",
    )

    Box(
        modifier = Modifier
            .size(44.dp)               // Apple HIG: minimal 44×44 dp touch target
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = "Qazo qo'shish",
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onPrimary,
        )
    }
}