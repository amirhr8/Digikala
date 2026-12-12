package ir.truelearn.digikala.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

@Composable
fun DigikalaTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (dark) ShopDarkColors else ShopLightColors
    val scheme = remember(dark) {
        val base = if (dark) darkColorScheme() else lightColorScheme()
        base.copy(
            primary = c.action, onPrimary = c.onAction, primaryContainer = c.selected, onPrimaryContainer = c.ink,
            inversePrimary = if (dark) ShopLightColors.action else ShopDarkColors.action,
            secondary = c.accent, onSecondary = c.background, secondaryContainer = c.selected,
            onSecondaryContainer = c.ink, tertiary = c.info, onTertiary = c.background,
            tertiaryContainer = c.promotion, onTertiaryContainer = c.ink, background = c.background,
            onBackground = c.ink, surface = c.surface, onSurface = c.ink, surfaceVariant = c.elevated,
            onSurfaceVariant = c.muted, outline = c.outline, outlineVariant = c.border,
            surfaceTint = c.surface, surfaceContainer = c.elevated, surfaceContainerHigh = c.elevated,
            surfaceContainerHighest = c.elevated, surfaceContainerLow = c.background,
            surfaceContainerLowest = c.surface, surfaceBright = c.surface, surfaceDim = c.elevated,
            error = c.error, onError = c.onError, errorContainer = c.promotion, onErrorContainer = c.ink,
            inverseSurface = c.ink, inverseOnSurface = c.surface,
        )
    }
    CompositionLocalProvider(LocalShopColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = ShopTypography, shapes = ShopShapes, content = content)
    }
}
