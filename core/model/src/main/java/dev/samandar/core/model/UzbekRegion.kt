package dev.samandar.core.model


/**
 * O'zbekiston viloyatlari / respublikasi.
 * Barcha hudud bir xil vaqt mintaqasida (Asia/Tashkent), lekin geografik
 * joylashuvi farqli bo'lgani uchun quyosh/namoz vaqtlari bir-biridan farq qiladi.
 *
 * `key` — DataStore'da saqlash uchun barqaror identifikator (nomini o'zgartirsangiz ham
 * eski foydalanuvchilarning tanlovi buzilmasligi uchun enum name'dan alohida saqlaymiz).
 */
enum class UzbekRegion(
    val key: String,
    val displayName: String,
    val latitude: Double,
    val longitude: Double,
) {
    TOSHKENT_SHAHAR("toshkent_shahar", "Toshkent", 41.2995, 69.2401),
    TOSHKENT_VILOYATI("toshkent_viloyati", "Toshkent viloyati", 41.0167, 69.3417),
    ANDIJON("andijon", "Andijon", 40.7821, 72.3442),
    BUXORO("buxoro", "Buxoro", 39.7747, 64.4286),
    FARGONA("fargona", "Farg'ona", 40.3864, 71.7864),
    JIZZAX("jizzax", "Jizzax", 40.1158, 67.8422),
    NAMANGAN("namangan", "Namangan", 40.9983, 71.6726),
    NAVOIY("navoiy", "Navoiy", 40.1030, 65.3686),
    QASHQADARYO("qashqadaryo", "Qashqadaryo", 38.8606, 65.7891),
    QORAQALPOGISTON("qoraqalpogiston", "Qoraqalpog'iston", 42.4531, 59.6103),
    SAMARQAND("samarqand", "Samarqand", 39.6270, 66.9749),
    SIRDARYO("sirdaryo", "Sirdaryo", 40.4897, 68.7842),
    SURXONDARYO("surxondaryo", "Surxondaryo", 37.2242, 67.2783),
    XORAZM("xorazm", "Xorazm", 41.5506, 60.6317);

    companion object {
        val DEFAULT = TOSHKENT_SHAHAR

        fun fromKey(key: String?): UzbekRegion =
            entries.find { it.key == key } ?: DEFAULT
    }
}