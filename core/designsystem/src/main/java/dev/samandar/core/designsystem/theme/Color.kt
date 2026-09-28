package dev.samandar.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * QazoTracker brend palitrasi.
 *
 * Evergreen fon ibodatga mos sokin muhit yaratadi. Lime esa faqat foydalanuvchi
 * e'tiborini talab qiladigan progress, primary action va muhim cardlar uchun ishlatiladi.
 */
object QazoColors {
    // Day mode — warm ivory canvas with restrained evergreen accents.
    val LightPrimary = Color(0xFF7BA510)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFBDEFD4)
    val LightOnPrimaryContainer = Color(0xFF003824)

    val LightSecondary = Color(0xFFC18B19)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFFFEFC5)
    val LightOnSecondaryContainer = Color(0xFF251A00)

    val LightTertiary = Color(0xFF894C1B)
    val LightOnTertiary = Color(0xFFFFFFFF)
    val LightTertiaryContainer = Color(0xFFFFDCC7)
    val LightOnTertiaryContainer = Color(0xFF301400)

    val LightBackground = Color(0xFFF7F8F3)
    val LightOnBackground = Color(0xFF17201B)
    val LightSurface = Color(0xFFFDFDF9)
    val LightOnSurface = Color(0xFF17201B)
    val LightSurfaceVariant = Color(0xFFDDE7DE)
    val LightOnSurfaceVariant = Color(0xFF404A42)
    val LightSurfaceContainerLow = Color(0xFFFFFFFF)
    val LightSurfaceContainerHigh = Color(0xFFF0F4EF)
    val LightOutline = Color(0xFF707C73)
    val LightOutlineVariant = Color(0xFFC0CBC1)
    val LightInverseSurface = Color(0xFF27332C)
    val LightInverseOnSurface = Color(0xFFEDF3EC)
    val LightInversePrimary = Color(0xFF8DDBB3)

    // Night mode — deeper, lower-luminance version of the same branded experience.
    val DarkPrimary = Color(0xFF9CCB38)
    val DarkOnPrimary = Color(0xFF162700)
    val DarkPrimaryContainer = Color(0xFF4A6800)
    val DarkOnPrimaryContainer = Color(0xFFD8F4A7)

    val DarkSecondary = Color(0xFFB8D8C7)
    val DarkOnSecondary = Color(0xFF123127)
    val DarkSecondaryContainer = Color(0xFF25493B)
    val DarkOnSecondaryContainer = Color(0xFFD5EEDF)

    val DarkTertiary = Color(0xFFE7C77E)
    val DarkOnTertiary = Color(0xFF392900)
    val DarkTertiaryContainer = Color(0xFF5A480F)
    val DarkOnTertiaryContainer = Color(0xFFFFE9AF)

    val DarkBackground = Color(0xFF0D211B)
    val DarkOnBackground = Color(0xFFE8F1E9)
    val DarkSurface = Color(0xFF142E25)
    val DarkOnSurface = Color(0xFFE8F1E9)
    val DarkSurfaceVariant = Color(0xFF1C3A30)
    val DarkOnSurfaceVariant = Color(0xFFC5D8CB)
    val DarkSurfaceContainerLow = Color(0xFF11281F)
    val DarkSurfaceContainerHigh = Color(0xFF1B382E)
    val DarkOutline = Color(0xFF89A496)
    val DarkOutlineVariant = Color(0xFF29483C)
    val DarkInverseSurface = Color(0xFF1E4636)
    val DarkInverseOnSurface = Color(0xFFF0F7F1)
    val DarkInversePrimary = Color(0xFF9CCB38)

    val Success = Color(0xFF9CCB38)
    val Warning = Color(0xFFE7C77E)
    val Error = Color(0xFFFFB4AB)
}

// Legacy component compatibility. New code QazoColors semantic tokenlaridan foydalanadi.
val LightPrimary = QazoColors.LightPrimary
val LightOnPrimary = QazoColors.LightOnPrimary
val LightBackground = QazoColors.LightBackground
val LightSurface = QazoColors.LightSurface
val LightOnSurface = QazoColors.LightOnSurface
val LightSecondary = QazoColors.LightSecondary
val DarkPrimary = QazoColors.DarkPrimary
val DarkOnPrimary = QazoColors.DarkOnPrimary
val DarkBackground = QazoColors.DarkBackground
val DarkSurface = QazoColors.DarkSurface
val DarkOnSurface = QazoColors.DarkOnSurface
val DarkSecondary = QazoColors.DarkSecondary
