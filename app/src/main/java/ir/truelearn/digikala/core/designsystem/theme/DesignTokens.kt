package ir.truelearn.digikala.core.designsystem.theme

import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ShopColors(
    val brand: Color,
    val action: Color,
    val pressed: Color,
    val onAction: Color,
    val accent: Color,
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val ink: Color,
    val muted: Color,
    val disabled: Color,
    val disabledSurface: Color,
    val border: Color,
    val outline: Color,
    val discount: Color,
    val onDiscount: Color,
    val promotion: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val onError: Color,
    val info: Color,
    val skeleton: Color,
    val selected: Color,
)

val ShopLightColors = ShopColors(
    brand = Color(0xFFEF4056), action = Color(0xFFBD2445), pressed = Color(0xFF9D1734),
    onAction = Color.White, accent = Color(0xFF137B87), background = Color(0xFFF7F5F5),
    surface = Color.White, elevated = Color(0xFFFDFCFC), ink = Color(0xFF23253F),
    muted = Color(0xFF575A6D), disabled = Color(0xFF6D6876), disabledSurface = Color(0xFFF0EDF0),
    border = Color(0xFFE1DCE1), outline = Color(0xFF817781), discount = Color(0xFFAD2344),
    onDiscount = Color.White, promotion = Color(0xFFFFEDF1), success = Color(0xFF206638),
    warning = Color(0xFF805612), error = Color(0xFFB42330), onError = Color.White,
    info = Color(0xFF155E75), skeleton = Color(0xFFE6E0E5), selected = Color(0xFFFCE4EB),
)

val ShopDarkColors = ShopColors(
    brand = Color(0xFFFF7890), action = Color(0xFFFF8FA3), pressed = Color(0xFFFFAABD),
    onAction = Color(0xFF421026), accent = Color(0xFF7ED7DF), background = Color(0xFF17151B),
    surface = Color(0xFF211E27), elevated = Color(0xFF2C2733), ink = Color(0xFFF4EDF5),
    muted = Color(0xFFC9BECE), disabled = Color(0xFFB9ADBE), disabledSurface = Color(0xFF38313F),
    border = Color(0xFF514858), outline = Color(0xFFA398A8), discount = Color(0xFFFF8FA3),
    onDiscount = Color(0xFF421026), promotion = Color(0xFF452638), success = Color(0xFF9FDBA6),
    warning = Color(0xFFFFCF85), error = Color(0xFFFFB4B7), onError = Color(0xFF570F20),
    info = Color(0xFF9DD9F0), skeleton = Color(0xFF473D4C), selected = Color(0xFF592B41),
)

internal val LocalShopColors = staticCompositionLocalOf { ShopLightColors }

object ShopSpace {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val section = 48.dp
}

object ShopDimensions {
    val touch = 48.dp
    val icon = 24.dp
    val thumbnail = 88.dp
    val search = 56.dp
    val border = 1.dp
    val productGridMin = 148.dp
    val contentMax = 840.dp
}

object ShopMotion {
    const val selectionMillis = 140
    const val appearanceMillis = 200
}

internal val ShopShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)
