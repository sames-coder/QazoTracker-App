package dev.samandar.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.samandar.core.database.QazoDatabase
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.dao.QazoCalendarDao
import dev.samandar.core.database.dao.QazoDao
import dev.samandar.core.database.dao.QazoLogAndStreakDao
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providesQazoDatabase(@ApplicationContext context: Context): QazoDatabase{
        return Room.databaseBuilder(
            context,
            QazoDatabase::class.java,
            "qazo_database",
            )
            .fallbackToDestructiveMigration()
            .build()
    }


    @Provides
    @Singleton
    fun provideUserPreferences(
        @ApplicationContext context: Context  // ✅ shu yerga ham @ApplicationContext
    ): UserPreferences = UserPreferences(context)

    @Provides
    @Singleton
    fun providesQazoDao(db: QazoDatabase): QazoDao{
        return db.qazoDao()
    }

    @Provides
    @Singleton
    fun provideQazoCalendarDao(database: QazoDatabase): QazoCalendarDao {
        return database.qazoCalendarDao() // Room Database ichidagi mavjud abstract funksiya
    }

    @Provides
    @Singleton
    fun providesStreakDao(db: QazoDatabase): QazoLogAndStreakDao {
        return db.qazoLogAndStreakDao()
    }

}
