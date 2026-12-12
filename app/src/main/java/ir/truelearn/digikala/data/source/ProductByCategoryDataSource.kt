package ir.truelearn.digikala.data.source

import kotlinx.coroutines.CancellationException
import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.truelearn.digikala.data.model.home.StoreProduct
import ir.truelearn.digikala.data.model.product_detail.Comment
import ir.truelearn.digikala.repository.CategoryRepository


class ProductByCategoryDataSource(
    private val repository: CategoryRepository,
    val categoryId: String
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

            val containsNumber = categoryId.any { it.isDigit() }

            val response = if (containsNumber) {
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