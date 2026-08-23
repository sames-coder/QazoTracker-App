package dev.samandar.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.samandar.core.database.dao.QazoCalendarDao
import dev.samandar.core.database.dao.QazoDao
import dev.samandar.core.database.dao.QazoLogAndStreakDao
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.database.entity.QazoEntity
import dev.samandar.core.database.entity.QazoLogEntity
import dev.samandar.core.database.entity.StreakEntity

@Database(
    entities = [
        QazoEntity::class,
        QazoLogEntity::class,
        StreakEntity::class,
        QazoCalendarEntity::class // 1. Bu yerda ::class qolib ketgan edi, to'g'rilandi
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class) // Konverterni ulab qo'ydik
abstract class QazoDatabase : RoomDatabase() {

    // Asosiy balans va kunlik checklist uchun DAO
    abstract fun qazoDao(): QazoDao

    // Kalendar kuni va strategik qidiruv (ASC/DESC) uchun DAO
    abstract fun qazoCalendarDao(): QazoCalendarDao

    // 2. Nomlanishi to'g'rilandi: Log va Streak tranzaksiyalari uchun DAO
    abstract fun qazoLogAndStreakDao(): QazoLogAndStreakDao
}