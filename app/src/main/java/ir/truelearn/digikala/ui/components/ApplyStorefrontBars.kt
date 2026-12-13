package ir.truelearn.digikala.ui.components

import android.os.Build
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors

@Composable
@Suppress("DEPRECATION")
fun ApplyStorefrontBars(window: Window, splash: Boolean = false) {
    val colors = LocalShopColors.current
    val status = when {
        splash -> colors.action
        Build.VERSION.SDK_INT < 23 -> Color.Black
        else -> colors.surface
    }
    val navigation = if (Build.VERSION.SDK_INT >= 26) colors.surface else Color.Black
    SideEffect {
        window.statusBarColor = status.toArgb()
        window.navigationBarColor = navigation.toArgb()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = status.luminance() > 0.18f
            isAppearanceLightNavigationBars = navigation.luminance() > 0.18f
        }
    }
}
