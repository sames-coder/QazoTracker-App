package dev.samandar.core.model

enum class NamozType(
    val displayNameUz: String,
    val displayNameAr: String,
    val order: Int // Kunlik tartib (0..5) -> Ekranlarda ketma-ket chiqarish uchun
) {
    BOMDOD("Bomdod", "الفجر", 0),
    PESHIN("Peshin", "الظهر", 1),
    ASR("Asr", "العصر", 2),
    SHOM("Shom", "المغرب", 3),
    XUFTON("Xufton", "العشاء", 4),
    VITR("Vitr", "الوتر", 5);

    companion object {
        fun fromOrder(order: Int): NamozType = entries.first { it.order == order }
    }
}