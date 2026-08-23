package dev.samandar.network.dto

import com.google.gson.annotations.SerializedName

data class PrayerTimesResponse(
    @SerializedName("region") val region: String,
    @SerializedName("date") val date: String, // "2026-05-20"
    @SerializedName("times") val times: PrayerTimesDto
)

data class AladhanTimingsResponse(
    @SerializedName("data") val data: AladhanData,
)

data class AladhanData(
    @SerializedName("timings") val timings: AladhanTimings,
)

data class AladhanTimings(
    @SerializedName("Fajr") val fajr: String,
    @SerializedName("Sunrise") val sunrise: String,
    @SerializedName("Dhuhr") val dhuhr: String,
    @SerializedName("Asr") val asr: String,
    @SerializedName("Maghrib") val maghrib: String,
    @SerializedName("Isha") val isha: String,
)

/**
 * Aladhan vaqtlarni ba'zi hollarda "05:23 (+05)" ko'rinishida qaytaradi.
 * Shu "(+05)" qismini kesib tashlamasak, LocalTime.parse(..., "HH:mm")
 * ilovaning boshqa joylarida (GetCountdownUseCase) xatolik bilan yiqiladi.
 */
private fun String.cleanTime(): String = substringBefore(" ").trim()

fun AladhanTimingsResponse.toAppDto(): PrayerTimesDto = PrayerTimesDto(
    bomdod = data.timings.fajr.cleanTime(),
    quyosh = data.timings.sunrise.cleanTime(),
    peshin = data.timings.dhuhr.cleanTime(),
    asr    = data.timings.asr.cleanTime(),
    shom   = data.timings.maghrib.cleanTime(),
    xufton = data.timings.isha.cleanTime(),
)

data class PrayerTimesDto(
    val bomdod: String,
    val quyosh: String,
    val peshin: String,
    val asr: String,
    val shom: String,
    val xufton: String,
)