package ir.truelearn.digikala

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.data.source.CatalogListingScope
import ir.truelearn.digikala.data.source.ProductByCategoryDataSource
import ir.truelearn.digikala.navigation.catalogListingRoute
import ir.truelearn.digikala.repository.CategoryRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

class CatalogPagingScopeTest {
    @Test
    fun explicitAlphabeticSubcategoryKeepsExistingWireParametersAndEndsOnEmptyPage() = runTest {
        val repository = mock(CategoryRepository::class.java)
        val item = StoreProduct("p", "Fixture", "", 4_000L, 0, "", 0.0)
        `when`(repository.getProductBySubCategory("studio", "5", "1")).thenReturn(NetworkResult.Success("", listOf(item)))
        `when`(repository.getProductBySubCategory("studio", "5", "2")).thenReturn(NetworkResult.Success("", emptyList()))
        val source = ProductByCategoryDataSource(repository, "studio", CatalogListingScope.Subcategory)

        val first = source.load(LoadParams.Refresh(null, 15, false)) as LoadResult.Page
        val last = source.load(LoadParams.Append(2, 5, false)) as LoadResult.Page
        assertEquals(listOf(item), first.data)
        assertEquals(2, first.nextKey)
        assertEquals(1, last.prevKey)
        assertNull(last.nextKey)
    }

    @Test
    fun legacyAndExplicitCategoryStillCallTheirExistingEndpoints() = runTest {
        val repository = mock(CategoryRepository::class.java)
        `when`(repository.getProductByCategory("digital", "5", "1")).thenReturn(NetworkResult.Success("", emptyList()))
        `when`(repository.getProductBySubCategory("123", "5", "1")).thenReturn(NetworkResult.Success("", emptyList()))
        ProductByCategoryDataSource(repository, "digital", CatalogListingScope.Category).load(LoadParams.Refresh(null, 15, false))
        ProductByCategoryDataSource(repository, "123").load(LoadParams.Refresh(null, 15, false))
        verify(repository).getProductByCategory("digital", "5", "1")
        verify(repository).getProductBySubCategory("123", "5", "1")
    }

    @Test
    fun listingRouteEncodesIdentifierAndTitleIndependently() {
        assertEquals(
            "sub_category_screen/office%2Fstudio?scope=Subcategory&title=Home%20%26%20Studio&count=12",
            catalogListingRoute("office/studio", CatalogListingScope.Subcategory, "Home & Studio", 12),
        )
    }
}
