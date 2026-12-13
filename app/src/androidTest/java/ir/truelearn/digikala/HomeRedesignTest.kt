package ir.truelearn.digikala

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.data.model.home.AmazingItem
import ir.truelearn.digikala.data.model.home.MainCategory
import ir.truelearn.digikala.data.model.home.Slider
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.feature.home.HomeCategories
import ir.truelearn.digikala.feature.home.HomeCarousel
import ir.truelearn.digikala.feature.home.HomeOffers
import ir.truelearn.digikala.feature.home.HomeScreen
import ir.truelearn.digikala.feature.home.HomeUiState
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.navigation.StorefrontNavigation
import ir.truelearn.digikala.util.DigitHelper
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeRedesignTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun missingImageProductOpensWithTheBackendIdentifierAndShowsLongPrice() {
        var opened: String? = null
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                DigikalaTheme {
                    HomeOffers(R.string.home_amazing,
                        listOf(AmazingItem("p-7", "Reading lamp", "", 3_000_000_000L, 0, "")),
                        { opened = it }, { null })
                }
            }
        }
        compose.onNodeWithText("3,000,000,000", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Reading lamp").performClick()
        compose.runOnIdle { assertEquals("p-7", opened) }
    }

    @Test
    fun compactCardsReserveTheSameHeightWhenTheCurrencyWraps() {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                DigikalaTheme {
                    HomeOffers(R.string.home_amazing, listOf(
                        AmazingItem("p-7", "Reading lamp", "", 3_000_000_000L, 15, ""),
                        AmazingItem("p-8", "Headphones", "", 230_000L, 0, ""),
                    ), {}, { null })
                }
            }
        }
        val longPrice = compose.onNodeWithText("Reading lamp").getUnclippedBoundsInRoot()
        val shortPrice = compose.onNodeWithText("Headphones").getUnclippedBoundsInRoot()
        assertEquals(longPrice.bottom, shortPrice.bottom)
    }

    @Test
    fun categoriesFollowRtlAndEmitTheSelectedId() {
        var selected: String? = null
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DigikalaTheme {
                    HomeCategories(listOf(MainCategory("a", "Audio", ""), MainCategory("b", "Books", "")),
                        { null }, { selected = it })
                }
            }
        }
        val first = compose.onNodeWithText("Audio")
        val second = compose.onNodeWithText("Books")
        assertTrue(first.getUnclippedBoundsInRoot().left > second.getUnclippedBoundsInRoot().left)
        second.performClick()
        compose.runOnIdle { assertEquals("b", selected) }
    }

    @Test
    fun singleMissingBannerStaysVisibleWithoutClickAction() {
        compose.setContent {
            DigikalaTheme { HomeCarousel(listOf(Slider("s", "", "", "", 0)), { null }) }
        }
        compose.onNodeWithContentDescription(label(R.string.home_banner_position, 1, 1))
            .assertIsDisplayed().assertHasNoClickAction()
    }

    @Test
    fun startupSkeletonHasLoadingSemanticsAndSearchIsPassive() {
        compose.setContent { DigikalaTheme { HomeScreen(HomeUiState(), {}, {}, {}, {}) } }
        compose.onAllNodesWithContentDescription(label(R.string.ds_loading)).onFirst().assertIsDisplayed()
        compose.onNodeWithText(label(R.string.ds_search_storefront)).assertHasNoClickAction()
        compose.onNodeWithText(label(R.string.home_search_unavailable)).assertIsDisplayed()
    }

    @Test
    fun failedFeedExposesALocalizedRetryAction() {
        var retries = 0
        compose.setContent {
            DigikalaTheme { HomeScreen(terminalState(true), { retries++ }, {}, {}, {}) }
        }
        compose.onNodeWithText(label(R.string.home_load_error)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.retry_request)).performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun emptyFeedOmitsProductSections() {
        compose.setContent { DigikalaTheme { HomeScreen(terminalState(false), {}, {}, {}, {}) } }
        compose.onNodeWithText(label(R.string.home_empty)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.home_amazing)).assertDoesNotExist()
    }

    @Test
    fun partialFailureKeepsAvailableOffersAndAllowsRetry() {
        var retries = 0
        val available = AmazingItem("p-9", "Available product", "", 100_000L, 0, "")
        val state = terminalState(false).copy(
            amazingItems = NetworkResult.Success("", listOf(available)),
            mostVisitedItems = NetworkResult.Error(""),
        )
        compose.setContent { DigikalaTheme { HomeScreen(state, { retries++ }, {}, {}, {}) } }
        compose.onNodeWithText("Available product").assertIsDisplayed()
        compose.onNodeWithText(label(R.string.home_partial_error)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.retry_request)).performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun navigationSelectsExistingDestinationAndKeepsLocalizedOverflowBadge() {
        var route: String? = null
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DigikalaTheme {
                    Column(Modifier.height(120.dp)) { StorefrontNavigation(Screen.Home.route, 324) { route = it } }
                }
            }
        }
        val home = compose.onNodeWithText(label(R.string.home_nav_home)).assertIsSelected()
        val basket = compose.onNodeWithText(label(R.string.home_nav_basket)).assertIsNotSelected()
        assertTrue(home.getUnclippedBoundsInRoot().left > basket.getUnclippedBoundsInRoot().left)
        compose.onNodeWithText(DigitHelper.digitByLocate("99") + "+", useUnmergedTree = true).assertIsDisplayed()
        basket.performClick()
        compose.runOnIdle { assertEquals(Screen.Basket.route, route) }
    }

    private fun terminalState(failed: Boolean): HomeUiState {
        fun <T> state(): NetworkResult<List<T>> = if (failed) NetworkResult.Error("") else NetworkResult.Success("", emptyList())
        return HomeUiState(slider = state(), amazingItems = state(), superMarketItems = state(), banners = state(),
            categories = state(), centerBannerItems = state(), bestSellerItems = state(), mostVisitedItems = state(),
            mostFavoriteItems = state(), mostDiscountedItems = state())
    }

    private fun label(id: Int, vararg args: Any) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)
}
