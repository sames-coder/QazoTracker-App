package dev.samandar.feature.dashboard.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.feature.dashboard.R

private val AmberBg = Color(0xFFFFFBEB)
private val AmberBorder = Color(0xFFFDE68A).copy(alpha = 0.50f)
private val AmberIconGrad1 = Color(0xFFFBBF24)  // amber-400
private val AmberIconGrad2 = Color(0xFFF97316)  // orange-500
private val AmberTitle = Color(0xFF92400E)   // amber-900
private val AmberSubtext = Color(0xFFB45309).copy(alpha = 0.90f) // amber-700

@Composable
fun MotivationCard(
    completed: Int,
    target: Int,
    message: String = stringResource(id = R.string.dashboard_motivation_default_message),
    modifier: Modifier = Modifier,
) {
    val congrats = stringResource(id = R.string.dashboard_motivation_congrats)
    val keepGoing = stringResource(id = R.string.dashboard_motivation_keep_going)
    val overachieverMsg = stringResource(
        id = R.string.dashboard_motivation_overachiever_message,
        (completed - target)
    )

    val isAchieved = completed >= target && target > 0
    val isOverachiever = completed > target

    AnimatedVisibility(
        visible = isAchieved,
        enter = fadeIn() + expandVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        ),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(AmberBg)
                .border(
                    width = 1.dp,
                    color = AmberBorder,
                    shape = RoundedCornerShape(12.dp),
                )
                // Ixchamlashtirilgan, kamroq "og'ir" dekorativ nur — burchakda kichik va xira
                .drawWithCache {
                    onDrawWithContent {
                        drawContent()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AmberIconGrad1.copy(alpha = 0.14f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width - 14.dp.toPx(), 14.dp.toPx()),
                                radius = size.width * 0.28f,
                            ),
                            center = Offset(size.width - 14.dp.toPx(), 14.dp.toPx()),
                            radius = size.width * 0.28f,
                        )
                    }
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // ── Gradient icon dairasi — kichraytirildi (54dp -> 38dp) ──
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(AmberIconGrad1, AmberIconGrad2)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isOverachiever) "🎉" else "🎯",
                        fontSize = 17.sp,
                    )
                }

                Spacer(Modifier.width(12.dp))

                // ── Matn bloki — bitta qatorga moslashtirilgan, kompakt ──
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOverachiever) congrats else keepGoing,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = if (isOverachiever) overachieverMsg else message,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AmberSubtext,
                        lineHeight = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}