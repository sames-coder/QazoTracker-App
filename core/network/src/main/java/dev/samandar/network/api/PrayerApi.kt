package dev.samandar.network.api

import dev.samandar.network.dto.AladhanTimingsResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PrayerApi {
    @GET("v1/timingsByCity/{date}")
    suspend fun getTimingsByCity(
        @Path("date") date: String,              // masalan "26-07-2026"
        @Query("city") city: String,              // masalan "Tashkent"
        @Query("country") country: String = "Uzbekistan",
        @Query("method") method: Int = 99,
        @Query("methodSettings") methodSettings: String? = "18,0,17",
        @Query("tune") tune: String? = null,      // masalan "2,0,0,3,0,-4,0,0,0"
    ): AladhanTimingsResponse
}