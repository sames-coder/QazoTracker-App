package dev.samandar.core.designsystem.component.snackbar

import androidx.compose.runtime.staticCompositionLocalOf

fun interface SnackbarController {
    suspend fun show(message: String)
}

val LocalSnackbarController = staticCompositionLocalOf<SnackbarController> {
    error("SnackbarController not provided!")
}