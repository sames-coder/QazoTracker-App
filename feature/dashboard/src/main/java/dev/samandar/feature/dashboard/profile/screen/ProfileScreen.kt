package dev.samandar.feature.dashboard.profile.screen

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
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.core.designsystem.component.TopBar
import dev.samandar.core.designsystem.motion.QazoScreenReveal
import dev.samandar.feature.dashboard.R
import dev.samandar.feature.dashboard.presentation.DashboardViewModel
import dev.samandar.feature.dashboard.profile.state.ProfileUiState
import coil.compose.AsyncImage


// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onDarkModeToggle: (Boolean) -> Unit,
    onDailyTargetUpdate: (Int) -> Unit,
    onProfileUpdate: (String, Boolean) -> Unit,
    onGoogleDriveConnect: () -> Unit,
    onGoogleDriveBackup: () -> Unit,
    onGoogleDriveRestore: () -> Unit,
    onDismissBackupMessage: () -> Unit,
    onLogout: () -> Unit,
    onRestartOnboarding: () -> Unit,
    onBack: () -> Unit,
    dashboardViewModel: DashboardViewModel = hiltViewModel(),
) {

    val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    var showRestoreConfirmation by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }
    var showRestartConfirmation by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf<ProfileSheet?>(null) }
    val scroll = rememberScrollState()

    val bajarildi = dashboardState.totalQazos - dashboardState.totalRemaining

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
                QazoScreenReveal(index = 0) {
                    AvatarSection(
                        name = state.userName,
                        email = state.userEmail,
                        photoUrl = state.userPhotoUrl,
                        totalQazo = dashboardState.totalRemaining,
                        completedQazo = bajarildi,
                        streakDays = dashboardState.streakDays,
                    )
                }

                Spacer(Modifier.height(20.dp))

                QazoScreenReveal(index = 1) {
                    GoogleDriveCard(
                        state = state,
                        onConnect = onGoogleDriveConnect,
                        onBackup = onGoogleDriveBackup,
                        onRestore = { showRestoreConfirmation = true },
                    )
                }

                Spacer(Modifier.height(28.dp))

                // ── Sozlamalar (ISHLAYDIGAN) ──────────────────────────────────
                QazoScreenReveal(index = 2) {
                    Column {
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
                            DailyTargetSettingRow(
                                target = state.dailyTarget,
                                onTargetChange = onDailyTargetUpdate,
                            )
                            RowDivider()
                            ActionSettingRow(
                                icon = Icons.Outlined.RestartAlt,
                                iconBg = Color(0xFFFCEBEB),
                                iconTint = Color(0xFFA32D2D),
                                title = "Ilovani qayta sozlash",
                                subtitle = "Lokal reja va profilni tozalab, onboardingga qaytish",
                                trailing = { Icon(Icons.Outlined.ChevronRight, null, tint = Color(0xFFA32D2D).copy(alpha = 0.65f)) },
                                onClick = { showRestartConfirmation = true },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Hisob (TEZDA) ─────────────────────────────────────────────
                QazoScreenReveal(index = 3) {
                    Column {
                        SectionHeader(stringResource(R.string.profile_section_account))
                        Spacer(Modifier.height(8.dp))
                        SettingsCard {
                            ActionSettingRow(
                                icon = Icons.Outlined.Person,
                                iconBg = Color(0xFFEEEDFE),
                                iconTint = Color(0xFF534AB7),
                                title = stringResource(R.string.profile_edit_profile_title),
                                subtitle = "${state.userName} · ${if (state.userIsMale) "Erkak" else "Ayol"}",
                                trailing = {
                                    Icon(
                                        Icons.Outlined.ChevronRight,
                                        null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.45f),
                                    )
                                },
                                onClick = { activeSheet = ProfileSheet.EDIT },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Yordam (TEZDA) ────────────────────────────────────────────
                QazoScreenReveal(index = 4) {
                    Column {
                        SectionHeader(stringResource(R.string.profile_section_support))
                        Spacer(Modifier.height(8.dp))
                        SettingsCard {
                            ActionSettingRow(
                                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                                iconBg = Color(0xFFEAF3DE),
                                iconTint = Color(0xFF3B6D11),
                                title = stringResource(R.string.profile_faq_title),
                                subtitle = stringResource(R.string.profile_faq_subtitle),
                                trailing = {
                                    Icon(
                                        Icons.Outlined.ChevronRight,
                                        null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.45f),
                                    )
                                },
                                onClick = { activeSheet = ProfileSheet.HELP },
                            )
                            RowDivider()
                            ActionSettingRow(
                                icon = Icons.Outlined.Info,
                                iconBg = Color(0xFFE6F1FB),
                                iconTint = Color(0xFF185FA5),
                                title = stringResource(R.string.profile_about_title),
                                subtitle = stringResource(R.string.profile_about_subtitle),
                                trailing = {
                                    Icon(
                                        Icons.Outlined.ChevronRight,
                                        null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.45f),
                                    )
                                },
                                onClick = { activeSheet = ProfileSheet.ABOUT },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Google hisobidan chiqish ───────────────────────────────────
                SettingsCard {
                    ActionSettingRow(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        iconBg = Color(0xFFFCEBEB),
                        iconTint = Color(0xFFA32D2D),
                        title = if (state.isGoogleDriveConnected) "Google hisobini uzish" else "Google hisobi ulanmagan",
                        subtitle = if (state.isGoogleDriveConnected) "Drive ruxsatini olib tashlash; lokal ma'lumotlar saqlanadi" else "Backup uchun avval Google Drive ulang",
                        trailing = { Icon(Icons.Outlined.ChevronRight, null, tint = Color(0xFFA32D2D).copy(alpha = 0.65f)) },
                        onClick = if (state.isGoogleDriveConnected) {
                            { showLogoutConfirmation = true }
                        } else onGoogleDriveConnect,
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

    if (showRestoreConfirmation) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmation = false },
            title = { Text("Backup tiklansinmi?") },
            text = { Text("Joriy qazo balansi, kalendar va tarix Drive'dagi backup bilan almashtiriladi. Bu amalni ortga qaytarib bo'lmaydi.") },
            dismissButton = { Button(onClick = { showRestoreConfirmation = false }) { Text("Bekor qilish") } },
            confirmButton = {
                Button(onClick = { showRestoreConfirmation = false; onGoogleDriveRestore() }) { Text("Tiklash") }
            },
        )
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            title = { Text("Google hisobidan chiqilsinmi?") },
            text = { Text("Google Drive backup ruxsati ushbu qurilmadan uziladi. Lokal qazo ma'lumotlaringiz o‘chirilmaydi.") },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { showLogoutConfirmation = false }) { Text("Bekor qilish") } },
            confirmButton = {
                Button(onClick = { showLogoutConfirmation = false; onLogout() }) { Text("Hisobni uzish") }
            },
        )
    }

    if (showRestartConfirmation) {
        AlertDialog(
            onDismissRequest = { showRestartConfirmation = false },
            title = { Text("Ilovani qayta sozlaysizmi?") },
            text = { Text("Profil, qazo balansi, kalendar va tarix shu qurilmadan o‘chiriladi. Google Drive’dagi oldingi backup o‘chmaydi; kerak bo‘lsa onboardingdan tiklashingiz mumkin.") },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { showRestartConfirmation = false }) { Text("Bekor qilish") } },
            confirmButton = { Button(onClick = { showRestartConfirmation = false; onRestartOnboarding() }) { Text("Davom etish") } },
        )
    }

    state.backupMessage?.let { message ->
        AlertDialog(
            onDismissRequest = onDismissBackupMessage,
            title = { Text("Google Drive") },
            text = { Text(message) },
            confirmButton = { Button(onClick = onDismissBackupMessage) { Text("Tushunarli") } },
        )
    }

    activeSheet?.let { sheet ->
        ProfileBottomSheet(
            sheet = sheet,
            state = state,
            onDismiss = { activeSheet = null },
            onSaveProfile = { name, isMale -> onProfileUpdate(name, isMale); activeSheet = null },
        )
    }
}

private enum class ProfileSheet { EDIT, HELP, ABOUT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileBottomSheet(
    sheet: ProfileSheet,
    state: ProfileUiState,
    onDismiss: () -> Unit,
    onSaveProfile: (String, Boolean) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        when (sheet) {
            ProfileSheet.EDIT -> EditProfileContent(state, onDismiss, onSaveProfile)
            ProfileSheet.HELP -> HelpContent(onDismiss)
            ProfileSheet.ABOUT -> AboutContent(state, onDismiss)
        }
    }
}

@Composable
private fun EditProfileContent(state: ProfileUiState, onDismiss: () -> Unit, onSave: (String, Boolean) -> Unit) {
    var name by remember(state.userName) { mutableStateOf(state.userName.takeUnless { it == "Foydalanuvchi" }.orEmpty()) }
    var isMale by remember(state.userIsMale) { mutableStateOf(state.userIsMale) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp)) {
        Text("Profilni tahrirlash", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Bu ma'lumotlar faqat qurilmangiz va tanlagan backupingizda saqlanadi.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ismingiz") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(18.dp))
        Text("Jins", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = isMale, onClick = { isMale = true }, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
            Text("Erkak", modifier = Modifier.padding(end = 20.dp))
            RadioButton(selected = !isMale, onClick = { isMale = false }, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
            Text("Ayol")
        }
        Spacer(Modifier.height(18.dp))
        Button(onClick = { onSave(name.trim(), isMale) }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Saqlash") }
        Spacer(Modifier.height(8.dp))
        androidx.compose.material3.TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Bekor qilish") }
    }
}

@Composable
private fun HelpContent(onDismiss: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp)) {
        Text("Yordam va savollar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        HelpItem("Qazo soni nimani anglatadi?", "Bu ilova kiritilgan sanalar va siz belgilagan uzrli kunlar asosida taxminiy reja tuzadi. Aniq fiqhiy holatlarda ishonchli mahalliy olimdan so‘rang.")
        HelpItem("Backup qanday ishlaydi?", "Backup qazo balansi, kalendar, tarix va asosiy sozlamalarni Google Drive’dagi QazoTracker’ga xos yopiq papkaga saqlaydi.")
        HelpItem("Tiklashdan oldin nima qilish kerak?", "Tiklash joriy ma’lumotni almashtiradi. Avval mavjud ma’lumot uchun yangi backup yarating.")
        HelpItem("Ma’lumotlarim ko‘rinadimi?", "Drive backup oddiy fayllar ro‘yxatida ko‘rinmaydigan appDataFolder’da saqlanadi va unga faqat QazoTracker ruxsati bilan kiriladi.")
        androidx.compose.material3.TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Yopish") }
    }
}

@Composable
private fun HelpItem(question: String, answer: String) {
    Column(Modifier.padding(vertical = 10.dp)) {
        Text(question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AboutContent(state: ProfileUiState, onDismiss: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp)) {
        Text("QazoTracker haqida", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text("QazoTracker — qazo namozlarini tartibli rejalash va davomiylikni kuzatish uchun yaratilgan shaxsiy yordamchi.", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(18.dp))
        Text("Versiya", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(state.appVersion, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))
        Text("Muhim eslatma", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Ilova fiqhiy fatvo o‘rnini bosmaydi. Shaxsiy holatingizdagi qazo hukmlari uchun malakali olimga murojaat qiling.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.material3.TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End).padding(top = 12.dp)) { Text("Yopish") }
    }
}

// ── Avatar section ────────────────────────────────────────────────────────────

@Composable
private fun AvatarSection(
    name: String,
    email: String,
    photoUrl: String,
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
            if (photoUrl.isNotBlank()) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Google profil rasmi",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (name.isNotEmpty()) {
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
private fun GoogleDriveCard(
    state: ProfileUiState,
    onConnect: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
) {
    val cardColor = MaterialTheme.colorScheme.inverseSurface
    val onCard = MaterialTheme.colorScheme.inverseOnSurface
    val cardAccent = MaterialTheme.colorScheme.inversePrimary
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Column(Modifier.padding(18.dp).animateContentSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("G", color = onCard, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Google Drive", color = onCard, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (state.isGoogleDriveConnected) "Backup himoyasi faol" else "Ma'lumotlaringizni xavfsiz saqlang",
                        color = onCard.copy(alpha = 0.72f), style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (state.isBackupInProgress) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = cardAccent)
                }
            }
            Spacer(Modifier.height(16.dp))
            if (!state.isGoogleDriveConnected) {
                Text("Google hisobingizni ulang — qazo hisobingiz, kalendar va tarixingiz qurilma almashganda ham saqlanadi.", color = onCard.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                Button(onClick = onConnect, modifier = Modifier.fillMaxWidth(), enabled = !state.isBackupInProgress) { Text("Google Drive ulash") }
            } else {
                Text("Ma'lumotlaringiz Drive’dagi faqat QazoTracker foydalana oladigan ajratilgan joyga saqlanadi.", color = onCard.copy(alpha = 0.76f), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onBackup, enabled = !state.isBackupInProgress, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.CloudUpload, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Backup")
                    }
                    OutlinedButton(onClick = onRestore, enabled = !state.isBackupInProgress, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, onCard.copy(0.55f))) {
                        Icon(Icons.Outlined.CloudDownload, null, tint = onCard, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Restore", color = onCard)
                    }
                }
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

/** Kunlik rejani bir qarashda ko‘rish va ikki tegishda o‘zgartirish uchun inline control. */
@Composable
private fun DailyTargetSettingRow(
    target: Int,
    onTargetChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingIconBox(Icons.Outlined.TrackChanges, Color(0xFFEAF3DE), Color(0xFF3B6D11))
        Column(Modifier.weight(1f)) {
            Text("Kunlik namoz rejasi", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("Har kuni ado etiladigan qazo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.55f))
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFEAF3DE),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp)) {
                TargetButton(Icons.Outlined.Remove, enabled = target > 1) { onTargetChange(target - 1) }
                Text("$target", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF3B6D11), modifier = Modifier.padding(horizontal = 8.dp))
                TargetButton(Icons.Outlined.Add, enabled = target < 50) { onTargetChange(target + 1) }
            }
        }
    }
}

@Composable
private fun TargetButton(icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = Color.White.copy(alpha = if (enabled) 0.9f else 0.45f),
        modifier = Modifier.size(28.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF3B6D11).copy(alpha = if (enabled) 1f else 0.35f))
        }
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
