package dev.samandar.calendar.presentation.screen

import androidx.compose.ui.graphics.Color

/**
 * CalendarScreen uchun design token tizimi.
 * Barcha ranglar bir joyda — o'zgartirish oson, izchillik kafolatlangan.
 */
object CalendarColors {

    // ── Kun holati ranglari ───────────────────────────────────────────────────

    /** To'liq o'qilgan (6/6) — Zumrad yashil */
    val FullyRead        = Color(0xFF81BA33)
    val FullyReadSurface = Color(0xFF22C55E).copy(alpha = 0.12f)
    val FullyReadBorder  = Color(0xFF22C55E).copy(alpha = 0.60f)

    /** Qisman o'qilgan (1–5) — Anbar sariq */
    val Partial          = Color(0xFFEF9D12)
    val PartialSurface   = Color(0xFFF59E0B).copy(alpha = 0.12f)
    val PartialBorder    = Color(0xFFF59E0B).copy(alpha = 0.60f)

    /** O'qilmagan (0) — Yoqut qizil */
    val NotRead          = Color(0xFFEC5151)
    val NotReadSurface   = Color(0xFFEF4444).copy(alpha = 0.12f)
    val NotReadBorder    = Color(0xFFEF4444).copy(alpha = 0.60f)

    val NotApplicable = Color(0xFF4A4A52).copy(alpha = 0.5f)

    /** Kelgusi kunlar — Neytral */
    val Future           = Color(0xFF94A3B8)
    val FutureSurface    = Color(0xFF94A3B8).copy(alpha = 0.06f)
    val FutureBorder     = Color(0xFF94A3B8).copy(alpha = 0.20f)

    /** Bugungi kun — Feruza (accent) */
    val Today            = Color(0xFF0EA5E9)
    val TodaySurface     = Color(0xFF0EA5E9).copy(alpha = 0.15f)
    val TodayBorder      = Color(0xFF0EA5E9)

    // ── Progress gradient ─────────────────────────────────────────────────────

    val ProgressHigh     = Color(0xFF22C55E) // ≥ 80%
    val ProgressMid      = Color(0xFFF59E0B) // 40–79%
    val ProgressLow      = Color(0xFFEF4444) // < 40%

    // ── Yakshanba rangi ───────────────────────────────────────────────────────
    val Sunday           = Color(0xFFFF6B6B)
}