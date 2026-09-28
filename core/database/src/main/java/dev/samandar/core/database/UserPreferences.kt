package dev.samandar.core.database

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dev.samandar.core.model.UzbekRegion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore by preferencesDataStore(name = "qazo_tracker_preferences")

@Singleton
class UserPreferences @Inject constructor(
    private val context: Context,
) {

    companion object {
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("is_onboarding_completed")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_IS_MALE_KEY = booleanPreferencesKey("user_is_male")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_PHOTO_URL_KEY = stringPreferencesKey("user_photo_url")
        private val GOOGLE_DRIVE_CONNECTED_KEY = booleanPreferencesKey("google_drive_connected")
        private val DAILY_TARGET_KEY = intPreferencesKey("daily_target")
        private val IS_DARK_MODE_KEY = booleanPreferencesKey("is_dark_mode")
        private val LAST_SYNC_DATE_KEY = stringPreferencesKey("last_sync_date")

        // Onboarding sanalari — ISO-8601 ("yyyy-MM-dd") String sifatida saqlanadi.
        private val BIRTH_DATE_KEY = stringPreferencesKey("birth_date")
        private val BALOGHAT_DATE_KEY = stringPreferencesKey("baloghat_date")
        private val START_PRAYING_DATE_KEY = stringPreferencesKey("start_praying_date")
        private val LAST_VIEWED_YEAR_KEY = intPreferencesKey("last_viewed_year")

        private val LAST_SYNCED_BALOGHAT_KEY = stringPreferencesKey("last_synced_baloghat")
        private val LAST_SYNCED_START_PRAYING_KEY = stringPreferencesKey("last_synced_start_praying")

        // Step-3 (aniqlashtiruvchi savollar) natijalari.
        private val INTERRUPTION_DAYS_KEY = longPreferencesKey("interruption_days")
        private val PRE_APP_QAZO_DAYS_KEY = intPreferencesKey("pre_app_qazo_days")
        private val EXCUSED_PRAYER_DAYS_KEY = intPreferencesKey("excused_prayer_days")

        private val SELECTED_REGION_KEY = stringPreferencesKey("selected_region")

        // Fallback default sanalar — faqat hech narsa saqlanmagan holatda ishlatiladi
        private val DEFAULT_BIRTH_DATE = LocalDate.of(2000, 1, 1)
        private val DEFAULT_BALOGHAT_DATE = LocalDate.of(2012, 1, 1)
        private val DEFAULT_START_PRAYING_DATE = LocalDate.of(2012, 1, 1)
    }

    // ── READ (FLOWS) ──────────────────────────────────────────────────────────

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING_COMPLETED_KEY] ?: false }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME_KEY] ?: "Samandar" }
    val userEmail: Flow<String> = context.dataStore.data.map { it[USER_EMAIL_KEY] ?: "" }
    val userPhotoUrl: Flow<String> = context.dataStore.data.map { it[USER_PHOTO_URL_KEY] ?: "" }
    val isGoogleDriveConnected: Flow<Boolean> = context.dataStore.data.map { it[GOOGLE_DRIVE_CONNECTED_KEY] ?: false }
    val userIsMale: Flow<Boolean> = context.dataStore.data.map { it[USER_IS_MALE_KEY] ?: true }
    val dailyTarget: Flow<Int> = context.dataStore.data.map { it[DAILY_TARGET_KEY] ?: 3 }
    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { it[IS_DARK_MODE_KEY] ?: false }
    val lastSyncDate: Flow<String> = context.dataStore.data.map { it[LAST_SYNC_DATE_KEY] ?: "" }

    val birthDate: Flow<LocalDate> = context.dataStore.data.map { prefs ->
        prefs[BIRTH_DATE_KEY]?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: DEFAULT_BIRTH_DATE
    }
    val baloghatDate: Flow<LocalDate> = context.dataStore.data.map { prefs ->
        prefs[BALOGHAT_DATE_KEY]?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: DEFAULT_BALOGHAT_DATE
    }
    val startPrayingDate: Flow<LocalDate> = context.dataStore.data.map { prefs ->
        prefs[START_PRAYING_DATE_KEY]?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: DEFAULT_START_PRAYING_DATE
    }

    val lastViewedYearOrNull: Flow<Int?> = context.dataStore.data.map { it[LAST_VIEWED_YEAR_KEY] }

    val selectedRegion: Flow<UzbekRegion> = context.dataStore.data.map { prefs ->
        UzbekRegion.fromKey(prefs[SELECTED_REGION_KEY])
    }

    val lastSyncedDates: Flow<Pair<String?, String?>> = context.dataStore.data.map { prefs ->
        prefs[LAST_SYNCED_BALOGHAT_KEY] to prefs[LAST_SYNCED_START_PRAYING_KEY]
    }

    // Step-3 qiymatlari — hech narsa saqlanmagan bo'lsa hisobga ta'sir qilmaydi.
    val interruptionDays: Flow<Long> = context.dataStore.data.map { it[INTERRUPTION_DAYS_KEY] ?: 0L }
    val preAppQazoDays: Flow<Int> = context.dataStore.data.map { it[PRE_APP_QAZO_DAYS_KEY] ?: 0 }
    val excusedPrayerDays: Flow<Int> = context.dataStore.data.map { it[EXCUSED_PRAYER_DAYS_KEY] ?: 0 }

    // ── WRITE (MUTATIONS) ─────────────────────────────────────────────────────

    suspend fun saveOnboardingStatus(isCompleted: Boolean) {
        context.dataStore.edit { it[ONBOARDING_COMPLETED_KEY] = isCompleted }
    }

    /** Onboarding jarayonida barcha ma'lumotlarni bir vaqtning o'zida saqlash */
    suspend fun saveOnboardingData(
        name: String,
        isMale: Boolean,
        dailyTarget: Int,
        birthDate: LocalDate,
        baloghatDate: LocalDate,
        startPrayingDate: LocalDate,
        interruptionDays: Long = 0L,
        preAppQazoDays: Int = 0,
        excusedPrayerDays: Int = 0,
    ) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME_KEY] = name.trim()
            prefs[USER_IS_MALE_KEY] = isMale
            prefs[DAILY_TARGET_KEY] = dailyTarget
            prefs[BIRTH_DATE_KEY] = birthDate.toString()
            prefs[BALOGHAT_DATE_KEY] = baloghatDate.toString()
            prefs[START_PRAYING_DATE_KEY] = startPrayingDate.toString()
            prefs[INTERRUPTION_DAYS_KEY] = interruptionDays
            prefs[PRE_APP_QAZO_DAYS_KEY] = preAppQazoDays
            prefs[EXCUSED_PRAYER_DAYS_KEY] = excusedPrayerDays.coerceAtLeast(0)
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[IS_DARK_MODE_KEY] = enabled }
    }

    suspend fun setDailyTarget(newTarget: Int) {
        context.dataStore.edit { it[DAILY_TARGET_KEY] = newTarget }
    }

    suspend fun setUserName(newName: String) {
        context.dataStore.edit { it[USER_NAME_KEY] = newName.trim() }
    }

    suspend fun setUserEmail(email: String) {
        context.dataStore.edit { it[USER_EMAIL_KEY] = email.trim() }
    }

    suspend fun saveGoogleDriveAccount(email: String, photoUrl: String?) {
        context.dataStore.edit {
            it[USER_EMAIL_KEY] = email.trim()
            it[USER_PHOTO_URL_KEY] = photoUrl.orEmpty()
            it[GOOGLE_DRIVE_CONNECTED_KEY] = true
        }
    }

    suspend fun clearGoogleDriveAccount() {
        context.dataStore.edit {
            it.remove(USER_EMAIL_KEY)
            it.remove(USER_PHOTO_URL_KEY)
            it.remove(GOOGLE_DRIVE_CONNECTED_KEY)
        }
    }

    suspend fun setLastSyncDate(date: String) {
        context.dataStore.edit { it[LAST_SYNC_DATE_KEY] = date }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun saveUserProfile(name: String, isMale: Boolean, dailyTarget: Int) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME_KEY] = name.trim()
            prefs[USER_IS_MALE_KEY] = isMale
            prefs[DAILY_TARGET_KEY] = dailyTarget
        }
    }

    suspend fun saveLastViewedYear(year: Int) {
        context.dataStore.edit { it[LAST_VIEWED_YEAR_KEY] = year }
    }

    suspend fun setRegion(region: UzbekRegion) {
        context.dataStore.edit { it[SELECTED_REGION_KEY] = region.key }
    }

    suspend fun saveLastSyncedDates(baloghatDate: LocalDate, startPrayingDate: LocalDate) {
        context.dataStore.edit { prefs ->
            prefs[LAST_SYNCED_BALOGHAT_KEY] = baloghatDate.toString()
            prefs[LAST_SYNCED_START_PRAYING_KEY] = startPrayingDate.toString()
        }
    }

    /** Sozlamalar bo'limida step-3 qiymatlarini keyinroq tahrirlash uchun. */
    suspend fun saveQazoAdjustments(
        interruptionDays: Long,
        preAppQazoDays: Int,
        excusedPrayerDays: Int,
    ) {
        context.dataStore.edit { prefs ->
            prefs[INTERRUPTION_DAYS_KEY] = interruptionDays
            prefs[PRE_APP_QAZO_DAYS_KEY] = preAppQazoDays
            prefs[EXCUSED_PRAYER_DAYS_KEY] = excusedPrayerDays.coerceAtLeast(0)
        }
    }

    /**
     * Drive backup uchun ishlatiladigan, ilova mantiqiga tegishli sozlamalarning
     * transport modeli. OAuth access token kabi sirlar hech qachon saqlanmaydi.
     */
    suspend fun backupSnapshot(): PreferencesBackup = context.dataStore.data.map { prefs ->
        PreferencesBackup(
            onboardingCompleted = prefs[ONBOARDING_COMPLETED_KEY] ?: false,
            userName = prefs[USER_NAME_KEY] ?: "",
            userIsMale = prefs[USER_IS_MALE_KEY] ?: true,
            dailyTarget = prefs[DAILY_TARGET_KEY] ?: 3,
            darkMode = prefs[IS_DARK_MODE_KEY] ?: false,
            lastSyncDate = prefs[LAST_SYNC_DATE_KEY] ?: "",
            birthDate = prefs[BIRTH_DATE_KEY] ?: "",
            baloghatDate = prefs[BALOGHAT_DATE_KEY] ?: "",
            startPrayingDate = prefs[START_PRAYING_DATE_KEY] ?: "",
            lastViewedYear = prefs[LAST_VIEWED_YEAR_KEY],
            lastSyncedBaloghat = prefs[LAST_SYNCED_BALOGHAT_KEY] ?: "",
            lastSyncedStartPraying = prefs[LAST_SYNCED_START_PRAYING_KEY] ?: "",
            interruptionDays = prefs[INTERRUPTION_DAYS_KEY] ?: 0L,
            preAppQazoDays = prefs[PRE_APP_QAZO_DAYS_KEY] ?: 0,
            excusedPrayerDays = prefs[EXCUSED_PRAYER_DAYS_KEY] ?: 0,
            selectedRegion = prefs[SELECTED_REGION_KEY] ?: "",
        )
    }.first()

    suspend fun restoreFromBackup(snapshot: PreferencesBackup) {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED_KEY] = snapshot.onboardingCompleted
            prefs[USER_NAME_KEY] = snapshot.userName.trim()
            prefs[USER_IS_MALE_KEY] = snapshot.userIsMale
            prefs[DAILY_TARGET_KEY] = snapshot.dailyTarget.coerceAtLeast(1)
            prefs[IS_DARK_MODE_KEY] = snapshot.darkMode
            prefs[LAST_SYNC_DATE_KEY] = snapshot.lastSyncDate
            prefs[BIRTH_DATE_KEY] = snapshot.birthDate
            prefs[BALOGHAT_DATE_KEY] = snapshot.baloghatDate
            prefs[START_PRAYING_DATE_KEY] = snapshot.startPrayingDate
            snapshot.lastViewedYear?.let { prefs[LAST_VIEWED_YEAR_KEY] = it }
                ?: prefs.remove(LAST_VIEWED_YEAR_KEY)
            prefs[LAST_SYNCED_BALOGHAT_KEY] = snapshot.lastSyncedBaloghat
            prefs[LAST_SYNCED_START_PRAYING_KEY] = snapshot.lastSyncedStartPraying
            prefs[INTERRUPTION_DAYS_KEY] = snapshot.interruptionDays.coerceAtLeast(0)
            prefs[PRE_APP_QAZO_DAYS_KEY] = snapshot.preAppQazoDays.coerceAtLeast(0)
            prefs[EXCUSED_PRAYER_DAYS_KEY] = snapshot.excusedPrayerDays.coerceAtLeast(0)
            prefs[SELECTED_REGION_KEY] = snapshot.selectedRegion
        }
    }
}

data class PreferencesBackup(
    val onboardingCompleted: Boolean,
    val userName: String,
    val userIsMale: Boolean,
    val dailyTarget: Int,
    val darkMode: Boolean,
    val lastSyncDate: String,
    val birthDate: String,
    val baloghatDate: String,
    val startPrayingDate: String,
    val lastViewedYear: Int?,
    val lastSyncedBaloghat: String,
    val lastSyncedStartPraying: String,
    val interruptionDays: Long,
    val preAppQazoDays: Int,
    val excusedPrayerDays: Int,
    val selectedRegion: String,
)
