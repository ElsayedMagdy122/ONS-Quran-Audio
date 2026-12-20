package dev.sayed.uns.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class UNSColors(
    val brand: Brand,
    val surfaces: Surfaces,
    val system: UNSSystem,
    val warning: UNSWarning,
    val gradients: Gradients
)

@Immutable
data class Brand(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
)

@Immutable
data class Gradients(
    val primary: List<Color>,
    val logo: List<Color>,
)

@Immutable
data class Surfaces(
    val surface: Color,
    val onSurface: Color,
    val surfaceContainer: Color,
    val onSurfaceContainer: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val statusBarShadow: Color,
    val outlineVariant: Color,
    val onSurfaceAt1: Color,
    val onSurfaceAt2: Color,
    val onSurfaceAt3: Color,
    val onSurfaceAt4: Color,
    val onSurfaceAt5: Color,
    val overlay: Color,
    val horizontalImageOverlay: Color
)

@Immutable
data class UNSSystem(
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val onWarningContainer: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val dropShadow: Color,
    val defaultImageBackground: Color
)

@Immutable
data class UNSWarning(
    val warning: Color,
    val onWarning: Color
)

val LocalUNSColors = staticCompositionLocalOf { lightThemeColors }
