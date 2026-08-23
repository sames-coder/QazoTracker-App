package dev.samandar.feature.dashboard.presentation.components.qazoCard

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.feature.dashboard.presentation.QazoRowState

/**
 * Bugungi qazo rejaviy kartasi.
 *
 * @param completed       Bugun o'qilgan qazo soni
 * @param target          Kunlik qazo maqsadi
 * @param rows            Har bir namoz turi bo'yicha qazo holati
 * @param onPlusTriggered "+" tugmasi bosilganda callback
 * @param modifier        Modifier
 */
@Composable
fun QazoCard(
    completed: Int,
    target: Int,
    rows: List<QazoRowState>,
    onPlusTriggered: (QazoRowState) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 0f..1f orasidagi progress, target 0 bo'lsa — 0f
    val rawProgress = if (target > 0) (completed.toFloat() / target).coerceIn(0f, 1f) else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "qazoProgress",
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column {

            // ── Sarlavha: Maqsad + "XX/YY" ──
            QazoCardHeader(
                completed = completed,
                target = target,
            )

            // ── Progress bar ──
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .padding(horizontal = 20.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                strokeCap = StrokeCap.Round,
            )

            Spacer(Modifier.height(16.dp))

            // ── Ajratuvchi chiziq ──
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = 0.5.dp,
            )

            // ── Qazo qatorlari ──
            rows.forEachIndexed { index, row ->
                QazoRow(
                    row = row,
                    onPlusClick = { onPlusTriggered(row) },
                )

                // So'nggi elementdan keyin divider chizilmaydi
                if (index < rows.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// PRIVATE: Karta sarlavhasi
// ─────────────────────────────────────────────
@Composable
private fun QazoCardHeader(
    completed: Int,
    target: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Kunlik maqsad: $target mahal",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Bugungi jami qazo ko'rsatkichi",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            )
        }

        Text(
            text = "$completed / $target",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}