package ir.truelearn.digikala

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.paging.*
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ir.truelearn.digikala.core.designsystem.theme.DigikalaTheme
import ir.truelearn.digikala.data.model.category.Sub
import ir.truelearn.digikala.data.model.category.SubCategory
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.data.source.CatalogListingScope
import ir.truelearn.digikala.feature.category.CatalogListing
import ir.truelearn.digikala.feature.category.CategoryBrowse
import ir.truelearn.digikala.feature.category.CategoryUiState
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicInteger

@RunWith(AndroidJUnit4::class)
class CatalogRedesignTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun primarySelectionSurvivesRestorationAndSubcategorySendsExactId() {
        val restore = StateRestorationTester(compose)
        val empty = emptyList<Sub>()
        val groups = SubCategory(empty, listOf(Sub("studio", 12, "", "Studio equipment")),
            listOf(Sub("phone", 9, "", "Phone accessories")), empty, empty, empty, empty, empty, empty, empty, empty)
        var picked: Pair<String, CatalogListingScope>? = null
        restore.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DigikalaTheme { CategoryBrowse(CategoryUiState(NetworkResult.Success("", groups)), {},
                    { id, scope, _, _ -> picked = id to scope }) }
            }
        }
        val digital = compose.onNode(hasText(label(R.string.digital_goods)) and hasClickAction())
        val mobile = compose.onNode(hasText(label(R.string.mobile)) and hasClickAction())
        digital.assertIsSelected()
        assertTrue(digital.getUnclippedBoundsInRoot().left > mobile.getUnclippedBoundsInRoot().left)
        mobile.performClick().assertIsSelected()
        restore.emulateSavedInstanceStateRestore()
        mobile.assertIsSelected()
        compose.onNodeWithText("Phone accessories").performClick()
        compose.runOnIdle { assertEquals("phone" to CatalogListingScope.Subcategory, picked) }
        compose.onNodeWithText(label(R.string.see_all)).performClick()
        compose.runOnIdle { assertEquals("mobile" to CatalogListingScope.Category, picked) }
    }

    @Test
    fun categoryFailureOffersRetry() {
        var retries = 0
        compose.setContent {
            DigikalaTheme { CategoryBrowse(CategoryUiState(NetworkResult.Error("fixture")), { retries++ },
                { _, _, _, _ -> }) }
        }
        compose.onNodeWithText(label(R.string.catalog_category_error)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.retry_request)).performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun listingKeepsLongPriceAndClicksProductWithMissingMedia() {
        val items = flowOf(PagingData.from(listOf(product("p-7", "Reading lamp", 3_000_000_000L))))
        var picked: String? = null
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                DigikalaTheme { CatalogListing("Fixtures", items.collectAsLazyPagingItems(), {}, { picked = it }) }
            }
        }
        compose.onNodeWithText("3,000,000,000", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Reading lamp").performClick()
        compose.runOnIdle { assertEquals("p-7", picked) }
    }

    @Test
    fun emptyListingDoesNotShowProductOrCompletionMessage() {
        val completed = LoadState.NotLoading(true)
        val items = flowOf(PagingData.from(emptyList<StoreProduct>(),
            sourceLoadStates = LoadStates(completed, completed, completed)))
        compose.setContent {
            DigikalaTheme { CatalogListing("Fixtures", items.collectAsLazyPagingItems(), {}, {}) }
        }
        compose.onNodeWithText(label(R.string.catalog_empty_products)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.catalog_end)).assertDoesNotExist()
    }

    @Test
    fun firstLoadShowsSkeletonInsteadOfEmptyMessage() {
        val items = flowOf(PagingData.from(emptyList<StoreProduct>(), sourceLoadStates = LoadStates(
            refresh = LoadState.Loading, prepend = LoadState.NotLoading(true), append = LoadState.NotLoading(true))))
        compose.setContent {
            DigikalaTheme { CatalogListing("Fixtures", items.collectAsLazyPagingItems(), {}, {}) }
        }
        compose.onNodeWithContentDescription(label(R.string.ds_loading)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.catalog_empty_products)).assertDoesNotExist()
    }

    @Test
    fun appendRetryPreservesExistingRowsAndRecovers() {
        val attempts = AtomicInteger()
        val items = Pager(PagingConfig(pageSize = 2, initialLoadSize = 2, prefetchDistance = 1)) {
            object : PagingSource<Int, StoreProduct>() {
                override fun getRefreshKey(state: PagingState<Int, StoreProduct>): Int? = null
                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, StoreProduct> =
                    when {
                        params is LoadParams.Refresh -> LoadResult.Page(
                            listOf(product("p-1", "First product"), product("p-2", "Second product")), null, 2)
                        attempts.incrementAndGet() == 1 -> LoadResult.Error(IllegalStateException("Fixture"))
                        else -> LoadResult.Page(listOf(product("p-3", "Recovered product")), 1, null)
                    }
            }
        }.flow
        compose.setContent {
            DigikalaTheme { CatalogListing("Fixtures", items.collectAsLazyPagingItems(), {}, {}) }
        }
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(label(R.string.catalog_append_error)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("First product").assertIsDisplayed()
        compose.onNodeWithText(label(R.string.retry_request)).performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Recovered product").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("First product").assertIsDisplayed()
        assertEquals(2, attempts.get())
    }

    private fun product(id: String, title: String, price: Long = 1_000L) =
        StoreProduct(id, title, "", price, 0, "", 0.0)

    private fun label(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
