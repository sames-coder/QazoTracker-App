package dev.samandar.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = QazoColors.LightPrimary,
    onPrimary = QazoColors.LightOnPrimary,
    primaryContainer = QazoColors.LightPrimaryContainer,
    onPrimaryContainer = QazoColors.LightOnPrimaryContainer,
    secondary = QazoColors.LightSecondary,
    onSecondary = QazoColors.LightOnSecondary,
    secondaryContainer = QazoColors.LightSecondaryContainer,
    onSecondaryContainer = QazoColors.LightOnSecondaryContainer,
    tertiary = QazoColors.LightTertiary,
    onTertiary = QazoColors.LightOnTertiary,
    tertiaryContainer = QazoColors.LightTertiaryContainer,
    onTertiaryContainer = QazoColors.LightOnTertiaryContainer,
    background = QazoColors.LightBackground,
    onBackground = QazoColors.LightOnBackground,
    surface = QazoColors.LightSurface,
    onSurface = QazoColors.LightOnSurface,
    surfaceVariant = QazoColors.LightSurfaceVariant,
    onSurfaceVariant = QazoColors.LightOnSurfaceVariant,
    surfaceContainerLowest = QazoColors.LightSurface,
    surfaceContainerLow = QazoColors.LightSurfaceContainerLow,
    surfaceContainerHigh = QazoColors.LightSurfaceContainerHigh,
    outline = QazoColors.LightOutline,
    outlineVariant = QazoColors.LightOutlineVariant,
    inverseSurface = QazoColors.LightInverseSurface,
    inverseOnSurface = QazoColors.LightInverseOnSurface,
    inversePrimary = QazoColors.LightInversePrimary,
    error = QazoColors.Error,
)

private val DarkColorScheme = darkColorScheme(
    primary = QazoColors.DarkPrimary,
    onPrimary = QazoColors.DarkOnPrimary,
    primaryContainer = QazoColors.DarkPrimaryContainer,
    onPrimaryContainer = QazoColors.DarkOnPrimaryContainer,
    secondary = QazoColors.DarkSecondary,
    onSecondary = QazoColors.DarkOnSecondary,
    secondaryContainer = QazoColors.DarkSecondaryContainer,
    onSecondaryContainer = QazoColors.DarkOnSecondaryContainer,
    tertiary = QazoColors.DarkTertiary,
    onTertiary = QazoColors.DarkOnTertiary,
    tertiaryContainer = QazoColors.DarkTertiaryContainer,
    onTertiaryContainer = QazoColors.DarkOnTertiaryContainer,
    background = QazoColors.DarkBackground,
    onBackground = QazoColors.DarkOnBackground,
    surface = QazoColors.DarkSurface,
    onSurface = QazoColors.DarkOnSurface,
    surfaceVariant = QazoColors.DarkSurfaceVariant,
    onSurfaceVariant = QazoColors.DarkOnSurfaceVariant,
    surfaceContainerLowest = QazoColors.DarkBackground,
    surfaceContainerLow = QazoColors.DarkSurfaceContainerLow,
    surfaceContainerHigh = QazoColors.DarkSurfaceContainerHigh,
    outline = QazoColors.DarkOutline,
    outlineVariant = QazoColors.DarkOutlineVariant,
    inverseSurface = QazoColors.DarkInverseSurface,
    inverseOnSurface = QazoColors.DarkInverseOnSurface,
    inversePrimary = QazoColors.DarkInversePrimary,
    error = QazoColors.Error,
)

@Composable
fun QazoTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Wallpaper palette'i brand ranglarini buzmasligi uchun dynamic color qo'llanmaydi.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(colorScheme = colorScheme, typography = AppTypography, content = content)
}
