package ir.truelearn.digikala.data.source

import kotlinx.coroutines.CancellationException
import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.repository.CategoryRepository


enum class CatalogListingScope { Category, Subcategory }

class ProductByCategoryDataSource(
    private val repository: CategoryRepository,
    val categoryId: String,
    private val scope: CatalogListingScope? = null,
) : PagingSource<Int, StoreProduct>() {


    override fun getRefreshKey(state: PagingState<Int, StoreProduct>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: PagingSource.LoadParams<Int>): PagingSource.LoadResult<Int, StoreProduct> {
        return try {
            val nextPageNumber = params.key ?: 1

            val isSubcategory = scope?.let { it == CatalogListingScope.Subcategory }
                ?: categoryId.any(Char::isDigit)

            val response = if (isSubcategory) {
                repository.getProductBySubCategory(
                    pageNumber = nextPageNumber.toString(),
                    pageSize = "5",
                    subCategoryId = categoryId
                ).data
            } else {
                repository.getProductByCategory(
                    pageNumber = nextPageNumber.toString(),
                    pageSize = "5",
                    categoryName = categoryId
                ).data
            }


            PagingSource.LoadResult.Page(
                data = response ?: return LoadResult.Error(IllegalStateException("Invalid page response")),
                prevKey = if (nextPageNumber > 1) nextPageNumber - 1 else null,
                nextKey = if (response.isEmpty()) null else nextPageNumber + 1
            )

        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            PagingSource.LoadResult.Error(IllegalStateException("Unable to load page"))
        }
    }


}