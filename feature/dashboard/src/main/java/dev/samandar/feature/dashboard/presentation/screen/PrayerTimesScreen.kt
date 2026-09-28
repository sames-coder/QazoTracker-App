package dev.samandar.feature.dashboard.presentation.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.core.designsystem.component.TopBar
import dev.samandar.core.designsystem.motion.QazoScreenReveal
import dev.samandar.core.model.NamozType
import dev.samandar.feature.dashboard.presentation.components.RegionSelectorSheet
import dev.samandar.feature.prayertimes.presentation.PrayerTimeRowUi
import dev.samandar.feature.prayertimes.presentation.PrayerTimesViewModel
import java.time.LocalDate
import dev.samandar.feature.dashboard.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    viewModel: PrayerTimesViewModel = hiltViewModel(),
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isToday = state.selectedDate == LocalDate.now()

    val scroll = rememberScrollState()


    Scaffold(
        topBar = {
            TopBar(
                scrollValue = scroll.value,
                onBack = onBack,
                title = R.string.title_namozvaqti,
                subtitle = R.string.subtitlenamozvaqti,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            QazoScreenReveal(index = 0) {
                RegionChip(
                    regionName = state.region.displayName,
                    onClick = viewModel::onOpenRegionSheet,
                )
            }

            Spacer(Modifier.height(14.dp))

            QazoScreenReveal(index = 1) {
                DateNavigatorCard(
                    weekDayAndGregorianText = state.weekDayAndGregorianText,
                    hijriDateText = state.hijriDateText,
                    onPrevDay = { viewModel.onDateChange(-1) },
                    onNextDay = { viewModel.onDateChange(1) },
                )
            }

            Spacer(Modifier.height(16.dp))

            QazoScreenReveal(index = 2, modifier = Modifier.weight(1f)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.rows, key = { it.label }) { row ->
                        PrayerTimeRow(row = row, onToggleReminder = { enabled ->
                            viewModel.onToggleReminder(row, enabled)
                        })
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                }
            }
        }
    }

    if (state.showRegionSheet) {
        RegionSelectorSheet(
            regions = state.availableRegions,
            selectedRegion = state.region,
            onSelect = viewModel::onRegionSelected,
            onDismiss = viewModel::onDismissRegionSheet,
        )
    }
}

private fun daysUntilToday(from: LocalDate): Long =
    java.time.temporal.ChronoUnit.DAYS.between(from, LocalDate.now())

// ── Hudud chipi ─────────────────────────────────────────────────────────────
@Composable
private fun RegionChip(
    regionName: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.055f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = regionName,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

// ── Sana navigatori — ixcham karta, gradient fon ─────────────────────────────
@Composable
private fun DateNavigatorCard(
    weekDayAndGregorianText: String,
    hijriDateText: String,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavCircleButton(icon = Icons.Rounded.ChevronLeft, contentDescription = "Oldingi kun", onClick = onPrevDay)

            AnimatedContent(
                targetState = weekDayAndGregorianText to hijriDateText,
                transitionSpec = {
                    (slideInHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        initialOffsetX = { it / 10 },
                    ) + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(
                            animationSpec = tween(180, easing = FastOutSlowInEasing),
                            targetOffsetX = { -it / 14 },
                        ) + fadeOut(tween(140)))
                },
                label = "prayer_date_change",
            ) { (gregorianDate, hijriDate) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    Text(
                        text = gregorianDate,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (hijriDate.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = hijriDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            NavCircleButton(icon = Icons.Rounded.ChevronRight, contentDescription = "Keyingi kun", onClick = onNextDay)
        }
    }
}

@Composable
private fun NavCircleButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(40.dp),
    ) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = contentDescription,tint = Color.White)
        }
    }
}

// ── Har bir namoz vaqti qatori — premium karta ko'rinishida ─────────────────
@Composable
private fun PrayerTimeRow(
    row: PrayerTimeRowUi,
    onToggleReminder: (Boolean) -> Unit,
) {
    val icon = row.namozIcon()
    val isDimmed = row.isPassed && !row.isCurrent

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (row.isCurrent)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon = icon, active = row.isCurrent)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (row.isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (isDimmed)
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.onSurface,
                    )
                    if (row.isCurrent) {
                        Text(
                            text = "Hozir",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = row.time,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (row.isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (row.isCurrent) MaterialTheme.colorScheme.primary
                    else if (isDimmed) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.width(8.dp))

                // "Quyosh" qatorida eslatma bo'lmaydi (namoz emas).
                if (row.namozType != null) {
                    IconButton(onClick = { onToggleReminder(!row.isReminderOn) }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (row.isReminderOn) Icons.Rounded.NotificationsActive
                            else Icons.Rounded.NotificationsNone,
                            contentDescription = "Eslatma",
                            tint = if (row.isReminderOn) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    Spacer(Modifier.size(36.dp))
                }
            }
        }
    }
}

@Composable
private fun IconBadge(icon: Int, active: Boolean) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(
                if (active) Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    )
                ) else Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surface,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.8f),
            modifier = Modifier.size(19.dp),
        )
    }
}

/** Har bir qator uchun kontekstga mos ikonka — vizual ravshanlik uchun. */
private fun PrayerTimeRowUi.namozIcon(): Int = when (namozType) {
    NamozType.BOMDOD -> R.drawable.bomdod_ic
    null              -> R.drawable.peshin2_ic
    NamozType.PESHIN -> R.drawable.peshin2_ic
    NamozType.ASR -> R.drawable.asr2_ic
    NamozType.SHOM -> R.drawable.shom2_ic
    NamozType.XUFTON -> R.drawable.hufton2_ic
    NamozType.VITR -> R.drawable.vitr2_ic
}





class User(val name: String, val age: Int)
