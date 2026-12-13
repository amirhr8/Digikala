package ir.truelearn.digikala

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import ir.truelearn.digikala.core.designsystem.theme.ShopDarkColors
import ir.truelearn.digikala.core.designsystem.theme.ShopLightColors
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignSystemContrastTest {
    @Test
    fun storefrontTextPairsMeetWcagAa() {
        for ((theme, colors) in listOf("light" to ShopLightColors, "dark" to ShopDarkColors)) {
            val pairs = mapOf(
                "body on background" to (colors.ink to colors.background),
                "body on surface" to (colors.ink to colors.surface),
                "secondary on card" to (colors.muted to colors.elevated),
                "secondary on promotional card" to (colors.muted to colors.promotion),
                "label on action" to (colors.onAction to colors.action),
                "label on pressed action" to (colors.onAction to colors.pressed),
                "label on discount" to (colors.onDiscount to colors.discount),
                "label on selection" to (colors.ink to colors.selected),
                "error on surface" to (colors.error to colors.surface),
            )
            for ((role, pair) in pairs) {
                val ratio = contrast(pair.first, pair.second)
                assertTrue("$theme $role has contrast $ratio", ratio >= 4.5f)
            }
        }
    }

    private fun contrast(first: Color, second: Color): Float {
        val a = first.luminance()
        val b = second.luminance()
        return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
    }
}
