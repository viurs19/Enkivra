package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ShifaLightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = PureSurface,
    primaryContainer = TealContainer,
    onPrimaryContainer = TealOnContainer,
    secondary = MintSecondary,
    onSecondary = PureSurface,
    secondaryContainer = MintContainer,
    onSecondaryContainer = MintOnContainer,
    tertiary = AmberWarning,
    onTertiary = PureSurface,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    error = CoralError,
    onError = PureSurface,
    errorContainer = CoralContainer,
    onErrorContainer = CoralOnContainer,
    background = IvoryBackground,
    onBackground = InkText,
    surface = PureSurface,
    onSurface = InkText,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = MutedSlate,
    outline = BorderHairline,
    outlineVariant = BorderHairline
)

private val ShifaDarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = DarkInk,
    secondary = TealPrimaryDark,
    onSecondary = TealOnPrimaryDark,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkInk,
    tertiary = AmberWarning,
    onTertiary = PureSurface,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkSurfaceVariant
)

val ShifaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShifaClinicTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ShifaDarkColorScheme else ShifaLightColorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ShifaShapes,
            content = content
        )
    }
}
