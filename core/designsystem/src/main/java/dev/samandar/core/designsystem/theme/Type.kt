package dev.samandar.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.sp

val AppTypography = Typography(
    // ── DISPLAY SYSTEM (Katta raqamlar va Neon ko'rinishlar uchun) ──

    // Asosiy ekran bosh sahifasidagi ulkan hisob raqami uchun (Masalan: "1425 kun qazo")
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black, // Maksimal darajada qalin va jiddiy
        fontSize = 64.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1.5).sp // Raqamlar bir-biriga yaqin va premium turishi uchun
    ),
    // Onboarding natija qismidagi yoki haftalik umumiy tahlildagi raqamlar uchun
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 44.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1).sp
    ),

    // ── HEADLINE SYSTEM (Ekranning eng yuqori jozibador sarlavhalari) ──

    // Onboarding "Ma'lumotlarni kiriting" sarlavhasi yoki islomiy chiroyli iqtiboslar uchun
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif, // 🔥 Apple kabi premium Serif (Klassik) tekstura
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),

    // ── TITLE SYSTEM (Karta sarlavhalari va Sozlamalar) ──

    // Bosh sahifadagi "Bugungi reja" yoki Karta sarlavhalari uchun
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    // Kalendardagi oylar yoki namoz kartasining ichidagi sarlavhalar uchun
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),

    // ── BODY SYSTEM (Matnlar va Namoz nomlari uchun) ──

    // Kartochka ichidagi namoz nomlari uchun (Bomdod, Peshin, Asr...)
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Cursive,
        fontWeight = FontWeight.Bold, // Namoz nomlari aniq ajralib turishi uchun SemiBold
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.2.sp
    ),
    // 🗒️ SIZ SO'RAGAN QIYSHAYGAN (ITALIC) TEXTURA:
    // Hadislar, chiroyli ma'noli eslatmalar yoki iqtibos matnlari uchun mutloq ideal
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Serif, // Klasik va nozik ko'rinish
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Italic, // 🔥 Kuchli qiyshaygan tekstura effekti
        fontSize = 14.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),

    // ── LABEL SYSTEM (Kichik ma'lumotlar va Tugmalar) ──

    // Premium Tugmalar ichidagi yozuvlar uchun (Davom etish, Saqlash...)
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold, // Tugma yozuvi qat'iy va premium bo'lishi uchun
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp
    ),
    // "Erkaklar uchun balog'at 15 yosh" kabi qo'shimcha kichik tushuntirish yozuvlari uchun
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    // Karta ichidagi kichik sanalar yoki juda mayda qo'shimcha eslatmalar uchun qiyshaygan variant
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Italic, // 🔥 Kichik qiyshaygan tekstura
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)