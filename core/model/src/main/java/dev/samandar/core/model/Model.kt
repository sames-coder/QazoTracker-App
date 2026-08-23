package dev.samandar.core.model

fun UzbekRegion.toAladhanCityName(): String = when (name.uppercase()) {
    "TOSHKENT", "TASHKENT"                     -> "Tashkent"
    "SAMARQAND", "SAMARKAND"                   -> "Samarkand"
    "BUXORO", "BUKHARA"                        -> "Bukhara"
    "ANDIJON", "ANDIJAN"                       -> "Andijan"
    "FARGONA", "FERGANA"                       -> "Fergana"
    "NAMANGAN"                                 -> "Namangan"
    "QASHQADARYO", "KASHKADARYA"                -> "Qarshi"
    "SURXONDARYO", "SURKHANDARYA"                -> "Termez"
    "JIZZAX", "JIZZAKH"                        -> "Jizzakh"
    "SIRDARYO", "SYRDARYA"                      -> "Gulistan"
    "NAVOIY", "NAVOI"                           -> "Navoi"
    "XORAZM", "KHOREZM"                         -> "Urgench"
    "QORAQALPOGISTON", "KARAKALPAKSTAN"          -> "Nukus"
    else                                        -> "Tashkent"
}