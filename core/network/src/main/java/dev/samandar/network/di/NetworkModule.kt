package dev.samandar.network.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.network.api.PrayerApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("dashboard_client")
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY // API so'rovlarni to'liq logda ko'rsatadi
            })
            .build()
    }

    @Provides
    @Singleton
    fun providePrayerApi (@Named("dashboard_client") okHttpClient: OkHttpClient): PrayerApi {
        return Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/") // 👈 Haqiqiy rasmiy yoki shaxsiy API manzilingiz
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()) // 🔥 GSON Converter shu yerda ulanadi
            .build()
            .create(PrayerApi::class.java)
    }
}