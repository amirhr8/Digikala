package ir.truelearn.digikala

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.data.model.product_detail.*
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.product.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductDetailsRedesignTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun wrongProductShowsUnavailableAndCannotBeAdded() {
        render(ProductUiState(NetworkResult.Success("", ProductDetail(_id = "other", name = "Stale", price = 12L)),
            requestedId = "p"))
        compose.onNodeWithText("Stale").assertDoesNotExist()
        compose.onNodeWithText(label(R.string.add_to_basket)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.page_unavailable)).assertIsDisplayed()
    }

    @Test
    fun missingImageStillAllowsAddingAtTheExactDiscountedPrice() {
        var adds = 0
        render(state(ProductDetail(_id = "p", name = "Studio", price = 3_000_000_000L, discountPercent = 15)),
            onAdd = { adds++ })
        compose.onNodeWithContentDescription(label(R.string.pd_no_image)).assertIsDisplayed()
        compose.onNodeWithText("2,550,000,000", substring = true).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.add_to_basket)).assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, adds) }
    }

    @Test
    fun invalidPriceDoesNotEnablePurchase() {
        render(state(ProductDetail(_id = "p", name = "Studio", price = -1L)))
        compose.onNodeWithText(label(R.string.amount_unavailable)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.add_to_basket)).assertIsNotEnabled()
    }

    @Test
    fun loadingDoesNotExposeStalePurchasesAndErrorRetries() {
        var retries = 0
        render(ProductUiState(NetworkResult.Error("Fixture"), requestedId = "p"), onRetry = { retries++ })
        compose.onNodeWithText(label(R.string.add_to_basket)).assertDoesNotExist()
        compose.onNodeWithText(label(R.string.retry_request)).performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun galleryIndicatorFollowsSwipeAndVariantSelectionIsAccessible() {
        var selected: String? = null
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                DigikalaTheme {
                    androidx.compose.foundation.layout.Column {
                        ProductGallery(ProductDetail(imageSlider = listOf(SliderImage("one", "", "p"),
                            SliderImage("two", "", "p"))), { R.drawable.product_image_placeholder })
                        ProductVariants(listOf(ProductColor("navy", "Navy", "#112233"), ProductColor("rose", "Rose", "#CC8899")),
                            ProductColor("navy", "Navy", "#112233"), { selected = it })
                    }
                }
            }
        }
        compose.onAllNodesWithContentDescription(label(R.string.pd_image_page, 1, 2)).onFirst()
            .performTouchInput { swipeLeft() }
        compose.onAllNodesWithContentDescription(label(R.string.pd_image_page, 2, 2)).onFirst().assertIsDisplayed()
        compose.onNodeWithText("Navy").assertIsSelected()
        compose.onNodeWithText("Rose").performClick()
        compose.runOnIdle { assertEquals("rose", selected) }
    }

    private fun state(product: ProductDetail) = ProductUiState(NetworkResult.Success("", product), requestedId = "p")

    private fun render(state: ProductUiState, onAdd: () -> Unit = {}, onRetry: () -> Unit = {}) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                DigikalaTheme { ProductDetails(state, "p", PurchaseUi(0), FavoriteUi(false),
                    onBack = {}, onRetry = onRetry, onBasket = {}, onAdd = onAdd, onFavorite = {}, onShare = null,
                    onDescription = {}, onSpecs = {}, onHistory = {}, onReviews = {}, onWriteReview = {}, onRelated = {}) }
            }
        }
    }

    private fun label(id: Int, vararg args: Any) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)
}
