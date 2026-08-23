package dev.samandar.core.designsystem.component


import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.model.QazoProgress

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QazoCard(
    qazoProgress: QazoProgress,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Progress bar silliq to'lishi uchun animatsiya o'rnatamiz
    val animatedProgress by animateFloatAsState(
        targetValue = qazoProgress.progressPercent / 100f,
        label = "ProgressAnimation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // ── TEPPA QISMI: Namoz nomlari va Tugmalar ─────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Namoz nomlari yozuvi
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = qazoProgress.namozType.displayNameUz,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = qazoProgress.namozType.displayNameAr,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    // Hisob-kitob: O'qilgani / Jami
                    Text(
                        text = "${qazoProgress.totalDone} / ${qazoProgress.totalNeeded} kun",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                // Tugmalar bloki
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Kamaytirish (-1) tugmasi
                    FilledIconButton(
                        onClick = onDecrement,
                        enabled = qazoProgress.totalDone > 0, // 0 dan pastga tushib ketmasligi kerak
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Kamaytirish"
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Oshirish (+1) tugmasi
                    FilledIconButton(
                        onClick = onIncrement,
                        enabled = qazoProgress.remainingNumber > 0, // Qazo tugasa bosilmasligi kerak
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .width(56.dp)
                            .height(56.dp) // +1 ko'proq bosilgani uchun kattaroq chiroyli hajm
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Oshirish"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── PAZKI QISMI: Chiroyli Progress bar va Foiz ko'rsatkichi ─────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    strokeCap = StrokeCap.Round // Progress bar chetlari yumaloq, chiroyli shaklda bo'ladi
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${qazoProgress.progressPercent.toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}