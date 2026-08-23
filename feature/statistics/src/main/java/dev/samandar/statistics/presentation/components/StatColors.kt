package dev.samandar.statistics.presentation.components

import androidx.compose.ui.graphics.Color

/**
 * CalendarScreen uchun design token tizimi.
 * Barcha ranglar bir joyda — o'zgartirish oson, izchillik kafolatlangan.
 */
object StatColors {

    // ── Kun holati ranglari ───────────────────────────────────────────────────

    /** To'liq o'qilgan (6/6) — Zumrad yashil */
    val FullyRead        = Color(0xFF81BA33)

    /** Qisman o'qilgan (1–5) — Anbar sariq */
    val Partial          = Color(0xFFEF9D12)


    /** O'qilmagan (0) — Yoqut qizil */
    val NotRead          = Color(0xFFEC5151)


    // ── Progress gradient ─────────────────────────────────────────────────────

    val ProgressHigh     = Color(0xFF22C55E) // ≥ 80%
    val ProgressMid      = Color(0xFFF59E0B) // 40–79%
    val ProgressLow      = Color(0xFFEF4444) // < 40%

}