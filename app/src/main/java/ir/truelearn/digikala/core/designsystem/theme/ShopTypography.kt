package ir.truelearn.digikala.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ir.truelearn.digikala.R

internal val ShopFont = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private fun role(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = ShopFont, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = 0.sp)

internal val ShopTypography = Typography(
    displayLarge = role(40, 56, FontWeight.Bold),
    displayMedium = role(34, 48, FontWeight.Bold),
    displaySmall = role(28, 40, FontWeight.Bold),
    headlineLarge = role(26, 38, FontWeight.Bold),
    headlineMedium = role(23, 34, FontWeight.Bold),
    headlineSmall = role(20, 30, FontWeight.Bold),
    titleLarge = role(18, 28, FontWeight.Bold),
    titleMedium = role(15, 24, FontWeight.Medium),
    titleSmall = role(13, 21, FontWeight.Medium),
    bodyLarge = role(16, 26),
    bodyMedium = role(14, 23),
    bodySmall = role(12, 20),
    labelLarge = role(14, 22, FontWeight.Bold),
    labelMedium = role(12, 19, FontWeight.Medium),
    labelSmall = role(11, 18, FontWeight.Medium),
)
