package dev.samandar.core.database

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dev.samandar.core.model.UzbekRegion
import kotlinx.coroutines.flow.Flow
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
        private val DAILY_TARGET_KEY = intPreferencesKey("daily_target")
        private val IS_DARK_MODE_KEY = booleanPreferencesKey("is_dark_mode")
        private val LAST_SYNC_DATE_KEY = stringPreferencesKey("last_sync_date")

        // Onboarding sanalari — ISO-8601 ("yyyy-MM-dd") String sifatida saqlanadi.
        // LocalDate.toString() aynan shu formatni beradi, LocalDate.parse() bilan
        // to'g'ridan-to'g'ri o'qiladi — qo'shimcha formatter shart emas.
        private val BIRTH_DATE_KEY = stringPreferencesKey("birth_date")
        private val BALOGHAT_DATE_KEY = stringPreferencesKey("baloghat_date")
        private val START_PRAYING_DATE_KEY = stringPreferencesKey("start_praying_date")
        private val LAST_VIEWED_YEAR_KEY = intPreferencesKey("last_viewed_year")

        private val LAST_SYNCED_BALOGHAT_KEY = stringPreferencesKey("last_synced_baloghat")
        private val LAST_SYNCED_START_PRAYING_KEY = stringPreferencesKey("last_synced_start_praying")




        private val SELECTED_REGION_KEY = stringPreferencesKey("selected_region")

        // Fallback default sanalar — faqat hech narsa saqlanmagan holatda ishlatiladi
        private val DEFAULT_BIRTH_DATE = LocalDate.of(2000, 1, 1)
        private val DEFAULT_BALOGHAT_DATE = LocalDate.of(2012, 1, 1)
        private val DEFAULT_START_PRAYING_DATE = LocalDate.of(2012, 1, 1)
    }

    // ── READ (FLOWS) ──────────────────────────────────────────────────────────

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING_COMPLETED_KEY] ?: false }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME_KEY] ?: "Samandar" }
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
    ) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME_KEY] = name.trim()
            prefs[USER_IS_MALE_KEY] = isMale
            prefs[DAILY_TARGET_KEY] = dailyTarget
            prefs[BIRTH_DATE_KEY] = birthDate.toString()
            prefs[BALOGHAT_DATE_KEY] = baloghatDate.toString()
            prefs[START_PRAYING_DATE_KEY] = startPrayingDate.toString()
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
}