package dev.samandar.core.database


import dev.samandar.core.database.entity.QazoEntity
import dev.samandar.core.model.QazoProgress

/**
 * Baza jadvalini (Entity) toza UI modeliga (QazoProgress) o'girish.
 * Bu funksiya orqali ma'lumotlar ekranlarga yetib boradi.
 */
fun QazoEntity.toModel(): QazoProgress = QazoProgress(
    namozType = this.namozType,
    totalNeeded = this.totalDays,
    totalDone = this.readDays,
    updatedAt = this.updatedAt,
    dailyTarget = this.dailyTarget,
    isTodayDone = this.isTodayDone
)

/**
 * Toza modelni (QazoProgress) qaytarib baza jadvaliga (Entity) o'girish.
 * Bu funksiya ma'lumotlarni bazaga saqlashda kerak bo'ladi.
 */
fun QazoProgress.toEntity(): QazoEntity = QazoEntity(
    namozType = this.namozType,
    totalDays = this.totalNeeded,
    readDays = this.totalDone,
    updatedAt = this.updatedAt,
    dailyTarget = this.dailyTarget,
    isTodayDone = this.isTodayDone
)



/**
 * Baza jadvallari ro'yxatini toza modellar ro'yxatiga o'giriuvchi extension.
 * Flow ichida List-larni oson o'girish uchun juda asqotadi.
 */
fun List<QazoEntity>.toModels(): List<QazoProgress> = map { it.toModel() }