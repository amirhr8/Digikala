package ir.truelearn.digikala.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Shapes
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme as StorefrontTheme
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopShapes

@Composable
fun DigikalaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    StorefrontTheme(darkTheme) {
        val tokens = LocalShopColors.current
        val base = if (darkTheme) darkColors() else lightColors()
        MaterialTheme(
            colors = base.copy(
                primary = tokens.action, primaryVariant = tokens.pressed, onPrimary = tokens.onAction,
                secondary = tokens.accent, onSecondary = tokens.background, secondaryVariant = tokens.accent,
                background = tokens.background, onBackground = tokens.ink, surface = tokens.surface,
                onSurface = tokens.ink, error = tokens.error, onError = tokens.onError,
            ),
            typography = Typography,
            shapes = Shapes(ShopShapes.small, ShopShapes.medium, ShopShapes.large),
            content = content,
        )
    }
}
