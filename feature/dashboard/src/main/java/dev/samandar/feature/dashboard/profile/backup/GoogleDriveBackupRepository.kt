package dev.samandar.feature.dashboard.profile.backup

import androidx.room.withTransaction
import dev.samandar.core.database.PreferencesBackup
import dev.samandar.core.database.QazoDatabase
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.database.entity.QazoEntity
import dev.samandar.core.database.entity.QazoLogEntity
import dev.samandar.core.database.entity.StreakEntity
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Foydalanuvchining qazo ma'lumotlarini Google Drive appDataFolder'iga saqlaydi.
 * Bu papka foydalanuvchining oddiy Drive fayllari orasida ko'rinmaydi va faqat
 * QazoTracker berilgan OAuth ruxsati bilan unga kira oladi.
 */
@Singleton
class GoogleDriveBackupRepository @Inject constructor(
    private val database: QazoDatabase,
    private val userPreferences: UserPreferences,
) {
    suspend fun upload(accessToken: String): Result<Unit> = runCatching {
        val payload = withContext(Dispatchers.IO) { createSnapshot().toString() }
        withContext(Dispatchers.IO) {
            val existingId = findBackupFileId(accessToken)
            if (existingId == null) createFile(accessToken, payload) else updateFile(accessToken, existingId, payload)
        }
    }

    suspend fun restore(accessToken: String): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val id = findBackupFileId(accessToken) ?: error("Drive'da tiklash uchun backup topilmadi.")
            val snapshot = request("https://www.googleapis.com/drive/v3/files/$id?alt=media", accessToken, "GET")
            applySnapshot(JSONObject(snapshot))
        }
    }

    private suspend fun createSnapshot(): JSONObject {
        val qazos = database.qazoDao().getAllQazos()
        val calendar = database.qazoCalendarDao().getAllCalendarDays()
        val logs = database.qazoLogAndStreakDao().getAllLogs()
        val streak = database.qazoLogAndStreakDao().getStreak()
        val prefs = userPreferences.backupSnapshot()
        return JSONObject().apply {
            put("formatVersion", FORMAT_VERSION)
            put("createdAt", Instant.now().toString())
            put("preferences", prefs.toJson())
            put("qazos", JSONArray().also { array -> qazos.forEach { array.put(it.toJson()) } })
            put("calendar", JSONArray().also { array -> calendar.forEach { array.put(it.toJson()) } })
            put("logs", JSONArray().also { array -> logs.forEach { array.put(it.toJson()) } })
            put("streak", streak?.toJson())
        }
    }

    private suspend fun applySnapshot(root: JSONObject) {
        require(root.optInt("formatVersion") == FORMAT_VERSION) { "Backup formati qo'llab-quvvatlanmaydi." }
        val preferences = root.getJSONObject("preferences").toPreferencesBackup()
        val qazos = root.getJSONArray("qazos").mapObjects { it.toQazo() }
        val calendar = root.getJSONArray("calendar").mapObjects { it.toCalendar() }
        val logs = root.getJSONArray("logs").mapObjects { it.toLog() }
        val streak = root.optJSONObject("streak")?.toStreak()

        database.withTransaction {
            database.qazoLogAndStreakDao().clearLogs()
            database.qazoLogAndStreakDao().clearStreak()
            database.qazoCalendarDao().clearAll()
            database.qazoDao().clearAll()
            database.qazoDao().insertQazoList(qazos)
            database.qazoCalendarDao().insertCalendarDaysForce(calendar)
            database.qazoLogAndStreakDao().insertLogs(logs)
            if (streak != null) database.qazoLogAndStreakDao().updateStreak(streak)
            userPreferences.restoreFromBackup(preferences)
        }
    }

    private fun findBackupFileId(token: String): String? {
        val query = "https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&q=name%3D%27$FILE_NAME%27&fields=files(id)"
        val response = JSONObject(request(query, token, "GET"))
        return response.optJSONArray("files")?.optJSONObject(0)?.optString("id")?.takeIf { it.isNotBlank() }
    }

    private fun createFile(token: String, payload: String) {
        val metadata = JSONObject().put("name", FILE_NAME).put("parents", JSONArray().put("appDataFolder"))
        multipartRequest("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart", token, "POST", metadata, payload)
    }

    private fun updateFile(token: String, id: String, payload: String) {
        request("https://www.googleapis.com/upload/drive/v3/files/$id?uploadType=media", token, "PATCH", payload, "application/json")
    }

    private fun request(url: String, token: String, method: String, body: String? = null, contentType: String? = null): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/json")
            body?.let {
                doOutput = true
                setRequestProperty("Content-Type", contentType ?: "application/json")
                outputStream.bufferedWriter().use { writer -> writer.write(it) }
            }
        }
        return connection.readResponse()
    }

    private fun multipartRequest(url: String, token: String, method: String, metadata: JSONObject, payload: String) {
        val boundary = "qazotracker_${System.currentTimeMillis()}"
        val body = buildString {
            append("--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n")
            append(metadata).append("\r\n--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n")
            append(payload).append("\r\n--$boundary--")
        }
        request(url, token, method, body, "multipart/related; boundary=$boundary")
    }

    private fun HttpURLConnection.readResponse(): String {
        val stream = if (responseCode in 200..299) inputStream else errorStream
        val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        check(responseCode in 200..299) { "Google Drive xatosi ($responseCode): $text" }
        disconnect()
        return text
    }

    private fun PreferencesBackup.toJson() = JSONObject().apply {
        put("onboardingCompleted", onboardingCompleted); put("userName", userName); put("userIsMale", userIsMale)
        put("dailyTarget", dailyTarget); put("darkMode", darkMode); put("lastSyncDate", lastSyncDate)
        put("birthDate", birthDate); put("baloghatDate", baloghatDate); put("startPrayingDate", startPrayingDate)
        put("lastViewedYear", lastViewedYear); put("lastSyncedBaloghat", lastSyncedBaloghat)
        put("lastSyncedStartPraying", lastSyncedStartPraying); put("interruptionDays", interruptionDays)
        put("preAppQazoDays", preAppQazoDays); put("excusedPrayerDays", excusedPrayerDays); put("selectedRegion", selectedRegion)
    }
    private fun QazoEntity.toJson() = JSONObject().put("type", namozType.name).put("total", totalDays).put("read", readDays).put("daily", dailyTarget).put("today", isTodayDone).put("updated", updatedAt)
    private fun QazoCalendarEntity.toJson() = JSONObject().put("date", qazoDate).put("bomdod", bomdod).put("peshin", peshin).put("asr", asr).put("shom", shom).put("xufton", xufton).put("vitr", vitr).put("count", readCount)
    private fun QazoLogEntity.toJson() = JSONObject().put("id", id).put("type", namozType.name).put("amount", amount).put("date", logDate).put("target", targetQazoDate).put("created", createdAt)
    private fun StreakEntity.toJson() = JSONObject().put("current", currentStreak).put("longest", longest_streak).put("date", lastCompletedDate).put("active", isStreakActive)
    private fun JSONObject.toPreferencesBackup() = PreferencesBackup(optBoolean("onboardingCompleted"), optString("userName"), optBoolean("userIsMale", true), optInt("dailyTarget", 3), optBoolean("darkMode"), optString("lastSyncDate"), optString("birthDate"), optString("baloghatDate"), optString("startPrayingDate"), if (isNull("lastViewedYear")) null else optInt("lastViewedYear"), optString("lastSyncedBaloghat"), optString("lastSyncedStartPraying"), optLong("interruptionDays"), optInt("preAppQazoDays"), optInt("excusedPrayerDays"), optString("selectedRegion"))
    private fun JSONObject.toQazo() = QazoEntity(NamozType.valueOf(getString("type")), optInt("total"), optInt("read"), optInt("daily", 1), optBoolean("today"), optLong("updated"))
    private fun JSONObject.toCalendar() = QazoCalendarEntity(getString("date"), optInt("bomdod"), optInt("peshin"), optInt("asr"), optInt("shom"), optInt("xufton"), optInt("vitr"), optInt("count"))
    private fun JSONObject.toLog() = QazoLogEntity(optLong("id"), NamozType.valueOf(getString("type")), optInt("amount"), getString("date"), getString("target"), optLong("created"))
    private fun JSONObject.toStreak() = StreakEntity(currentStreak = optInt("current"), longest_streak = optInt("longest"), lastCompletedDate = optString("date"), isStreakActive = optBoolean("active"))
    private fun <T> JSONArray.mapObjects(mapper: (JSONObject) -> T): List<T> = List(length()) { mapper(getJSONObject(it)) }

    private companion object { const val FILE_NAME = "qazotracker-backup.json"; const val FORMAT_VERSION = 1 }
}
