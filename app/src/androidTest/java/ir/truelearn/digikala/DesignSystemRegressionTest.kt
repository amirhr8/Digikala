package ir.truelearn.digikala

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.util.DigitHelper
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DesignSystemRegressionTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun busyButtonAnnouncesLoadingAndDisablesItsAction() {
        var clicks = 0
        compose.setContent {
            DigikalaTheme {
                Column {
                    ShopButton("Continue", { clicks++ })
                    ShopButton("Checking", { clicks++ }, loading = true)
                    ShopButton("Unavailable", { clicks++ }, enabled = false)
                }
            }
        }
        compose.onNodeWithText("Continue").assertIsEnabled().performClick()
        compose.onNodeWithText("Checking").assertIsNotEnabled()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, label(R.string.ds_loading)))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        compose.onNodeWithText("Unavailable").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun quantityBoundariesAndTouchSizeFollowRtl() {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DigikalaTheme {
                    var quantity by remember { mutableIntStateOf(1) }
                    QuantitySelector(quantity, { quantity = it }, minimum = 1, maximum = 2)
                }
            }
        }
        val decrease = compose.onNodeWithContentDescription(label(R.string.ds_decrease)).assertIsNotEnabled()
        val increase = compose.onNodeWithContentDescription(label(R.string.ds_increase)).assertIsEnabled()
        val plus = increase.getUnclippedBoundsInRoot()
        val minus = decrease.getUnclippedBoundsInRoot()
        assertTrue(plus.right - plus.left >= 48.dp && plus.bottom - plus.top >= 48.dp)
        assertTrue(plus.left < minus.left)
        increase.performClick().assertIsNotEnabled()
        decrease.assertIsEnabled().performClick().assertIsNotEnabled()
    }

    @Test
    fun darkRtlProductAtLargeFontSizeKeepsLongPriceAndOmitsUnknownMetadata() {
        val title = "هدفون سبک Studio 7"
        val amount = DigitHelper.digitByLocateAndSeparator("3000000000")
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(density.density, 1.5f),
            ) {
                DigikalaTheme(dark = true) {
                    ShopProductCard(ShopProduct(title, 3_000_000_000L), ProductCardKind.Horizontal, Modifier.width(280.dp))
                }
            }
        }
        compose.onNodeWithText(title).assertIsDisplayed()
        compose.onNodeWithText(amount, substring = true).assertIsDisplayed()
        compose.onNodeWithContentDescription(label(R.string.ds_favorite)).assertDoesNotExist()
        val expected = label(R.string.ds_price_with_unit, amount, label(R.string.ds_toman))
        compose.onAllNodes(hasText(expected)).assertCountEquals(1)
    }

    @Test
    fun feedbackRetryOnlyRunsOnClick() {
        var retries = 0
        compose.setContent {
            DigikalaTheme {
                ShopFeedback("Could not load products", kind = FeedbackKind.Error,
                    action = "Retry", onAction = { retries++ })
            }
        }
        compose.onNodeWithText("Could not load products").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, retries) }
        compose.onNodeWithText("Retry").assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun passwordFieldUsesPasswordSemantics() {
        compose.setContent {
            DigikalaTheme { ShopField("sample", {}, "Password", kind = ShopFieldKind.Password) }
        }
        compose.onNode(hasSetTextAction()).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
    }

    @Test
    fun checkboxLabelAndControlExposeOneAccessibleAction() {
        compose.setContent {
            DigikalaTheme {
                var checked by remember { mutableStateOf(false) }
                ShopSelection("Save preference", checked, { checked = it }, ShopSelectionKind.Checkbox)
            }
        }
        compose.onNodeWithText("Save preference").assertIsOff().performClick().assertIsOn()
    }

    private fun label(id: Int, vararg args: Any) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)
}
