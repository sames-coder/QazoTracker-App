package dev.samandar.feature.dashboard.profile.screen

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.core.designsystem.component.TopBar
import dev.samandar.feature.dashboard.R
import dev.samandar.feature.dashboard.presentation.DashboardViewModel
import dev.samandar.feature.dashboard.profile.state.ProfileUiState
import kotlin.math.roundToInt


// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onDarkModeToggle: (Boolean) -> Unit,
    onDailyTargetUpdate: (Int) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    dashboardViewModel: DashboardViewModel = hiltViewModel(),
) {

    val uistate = dashboardViewModel.uiState.collectAsState()
    var showTargetDialog by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    val bajarildi = uistate.value.totalQazos - uistate.value.totalRemaining

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopBar(
                scrollValue = scroll.value,
                onBack = onBack,
                title = R.string.profile_title,
                subtitle = R.string.profile_subtitle,
            )
        }
    ) { padding ->
        CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(24.dp))

                // Avatar + isim + statistika
                AvatarSection(
                    name = state.userName,
                    email = state.userEmail,
                    totalQazo = uistate.value.totalRemaining,
                    completedQazo = bajarildi,
                    streakDays = uistate.value.streakDays,
                )

                Spacer(Modifier.height(28.dp))

                // ── Sozlamalar (ISHLAYDIGAN) ──────────────────────────────────
                SectionHeader(stringResource(R.string.profile_section_preferences))
                Spacer(Modifier.height(8.dp))
                SettingsCard {
                    SwitchSettingRow(
                        icon = Icons.Outlined.DarkMode,
                        iconBg = Color(0xFFE6F1FB),
                        iconTint = Color(0xFF185FA5),
                        title = stringResource(R.string.profile_dark_mode_title),
                        subtitle = if (state.isDarkMode)
                            stringResource(R.string.profile_dark_mode_active)
                        else
                            stringResource(R.string.profile_dark_mode_inactive),
                        checked = state.isDarkMode,
                        onCheckedChange = onDarkModeToggle,
                    )
                    RowDivider()
                    ActionSettingRow(
                        icon = Icons.Outlined.TrackChanges,
                        iconBg = Color(0xFFEAF3DE),
                        iconTint = Color(0xFF3B6D11),
                        title = stringResource(R.string.profile_daily_target_title),
                        subtitle = stringResource(
                            R.string.profile_daily_target_subtitle,
                            state.dailyTarget
                        ),
                        trailing = {
                            Text(
                                state.dailyTarget.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3B6D11),
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f),
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        onClick = { showTargetDialog = true },
                    )
                }

                Spacer(Modifier.height(20.dp))

                // ── Hisob (TEZDA) ─────────────────────────────────────────────
                SectionHeader(stringResource(R.string.profile_section_account))
                Spacer(Modifier.height(8.dp))
                SettingsCard {
                    ComingSoonRow(
                        icon = Icons.Outlined.Person,
                        iconBg = Color(0xFFEEEDFE),
                        iconTint = Color(0xFF534AB7),
                        title = stringResource(R.string.profile_edit_profile_title),
                        subtitle = stringResource(R.string.profile_edit_profile_subtitle),
                    )
                    RowDivider()
                    ComingSoonRow(
                        icon = Icons.Outlined.Notifications,
                        iconBg = Color(0xFFFAEEDA),
                        iconTint = Color(0xFF854F0B),
                        title = stringResource(R.string.profile_notifications_title),
                        subtitle = stringResource(R.string.profile_notifications_subtitle),
                    )
                    RowDivider()
                    ComingSoonRow(
                        icon = Icons.Outlined.Language,
                        iconBg = Color(0xFFE6F1FB),
                        iconTint = Color(0xFF185FA5),
                        title = stringResource(R.string.profile_language_title),
                        subtitle = stringResource(R.string.profile_language_subtitle),
                    )
                }

                Spacer(Modifier.height(20.dp))

                // ── Yordam (TEZDA) ────────────────────────────────────────────
                SectionHeader(stringResource(R.string.profile_section_support))
                Spacer(Modifier.height(8.dp))
                SettingsCard {
                    ComingSoonRow(
                        icon = Icons.Outlined.HelpOutline,
                        iconBg = Color(0xFFEAF3DE),
                        iconTint = Color(0xFF3B6D11),
                        title = stringResource(R.string.profile_faq_title),
                        subtitle = stringResource(R.string.profile_faq_subtitle),
                    )
                    RowDivider()
                    ComingSoonRow(
                        icon = Icons.Outlined.Info,
                        iconBg = Color(0xFFE6F1FB),
                        iconTint = Color(0xFF185FA5),
                        title = stringResource(R.string.profile_about_title),
                        subtitle = stringResource(R.string.profile_about_subtitle),
                    )
                }

                Spacer(Modifier.height(20.dp))

                // ── Chiqish (TEZDA) ───────────────────────────────────────────
                SettingsCard {
                    ComingSoonRow(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        iconBg = Color(0xFFFCEBEB),
                        iconTint = Color(0xFFA32D2D),
                        title = stringResource(R.string.profile_logout_title),
                        subtitle = stringResource(R.string.profile_logout_subtitle),
                        titleColor = Color(0xFFA32D2D),
                    )
                }

                Spacer(Modifier.height(32.dp))

                Text(
                    stringResource(R.string.profile_app_version),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.3f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showTargetDialog) {
        DailyTargetDialog(
            current = state.dailyTarget,
            onDismiss = { showTargetDialog = false },
            onConfirm = { onDailyTargetUpdate(it); showTargetDialog = false },
        )
    }
}

// ── Avatar section ────────────────────────────────────────────────────────────

@Composable
private fun AvatarSection(
    name: String,
    email: String,
    totalQazo: Int,
    completedQazo: Int,
    streakDays: Int,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Avatar circle
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(0.1f)),
            contentAlignment = Alignment.Center,
        ) {
            if (name.isNotEmpty()) {
                Text(
                    text = name.first().uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = null,
                    tint = Color(0xFF185FA5),
                    modifier = Modifier.size(36.dp),
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Name
        if (name.isNotEmpty()) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        } else {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(0.08f),
            ) {
                Text(
                    text = stringResource(R.string.profile_complete_profile),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        if (email.isNotEmpty()) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f),
            )
        }

        Spacer(Modifier.height(16.dp))

        // Mini statistika
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(0.dp),
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.3f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatItem(
                    value = totalQazo.toString(),
                    label = stringResource(R.string.profile_stat_total),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                )
                VerticalDivider(
                    modifier = Modifier.height(32.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(0.5f),
                )
                StatItem(
                    value = completedQazo.toString(),
                    label = stringResource(R.string.profile_stat_completed),
                    valueColor = Color(0xFF3B6D11),
                )
                VerticalDivider(
                    modifier = Modifier.height(32.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(0.5f),
                )
                StatItem(
                    value = streakDays.toString(),
                    label = stringResource(R.string.profile_stat_streak),
                    valueColor = Color(0xFFFF8F00),
                )
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.55f),
            fontSize = 11.sp,
        )
    }
}

// ── Section header ────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.45f),
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 4.dp),
    )
}

// ── Settings card wrapper ─────────────────────────────────────────────────────

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.3f)),
    ) {
        Column(content = content)
    }
}

// ── Row divider ───────────────────────────────────────────────────────────────

@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(0.2f),
        thickness = 0.5.dp,
        modifier = Modifier.padding(start = 68.dp),
    )
}

// ── Icon box ──────────────────────────────────────────────────────────────────

@Composable
private fun SettingIconBox(icon: ImageVector, bg: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

// ── Switch row (ishlaydigan) ──────────────────────────────────────────────────

@Composable
private fun SwitchSettingRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingIconBox(icon = icon, bg = iconBg, tint = iconTint)
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.55f),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        )
    }
}

// ── Action row (ishlaydigan, trailing slot) ───────────────────────────────────

@Composable
private fun ActionSettingRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailing: @Composable RowScope.() -> Unit,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SettingIconBox(icon = icon, bg = iconBg, tint = iconTint)
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.55f),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
        }
    }
}

// ── Coming soon row ───────────────────────────────────────────────────────────

@Composable
private fun ComingSoonRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    titleColor: Color? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Icon xira
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg.copy(0.55f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconTint.copy(0.45f),
                modifier = Modifier.size(18.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = (titleColor ?: MaterialTheme.colorScheme.onSurface).copy(0.4f),
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.35f),
            )
        }
        // "Tez orada" chip
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.primary.copy(0.1f),
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.2f)),
        ) {
            Text(
                stringResource(R.string.profile_soon_chip),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary.copy(0.8f),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

// ── Daily target dialog ───────────────────────────────────────────────────────


@Composable
fun DailyTargetDialog(
    current: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var sliderValue by remember { mutableFloatStateOf(current.coerceIn(1, 50).toFloat()) }
    val view = LocalView.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 16.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.TrackChanges,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Text("Kunlik maqsad", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    "Har kuni qancha qazo namozini ado etishni maqsad qilasiz?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(40.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "${sliderValue.roundToInt()} mahal",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }

                Spacer(Modifier.height(32.dp))

                Slider(
                    value = sliderValue,
                    onValueChange = { newValue ->
                        if (newValue.roundToInt() != sliderValue.roundToInt()) {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        }
                        sliderValue = newValue
                    },
                    valueRange = 1f..50f,
                    steps = 48,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary.copy(0.3f),
                        inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
                        activeTickColor = MaterialTheme.colorScheme.primary,
                        inactiveTickColor = MaterialTheme.colorScheme.outlineVariant,
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(sliderValue.roundToInt()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Saqlash", fontWeight = FontWeight.Bold)
            }
        }
    )
}

