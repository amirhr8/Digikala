package ir.truelearn.digikala.data.source

import kotlinx.coroutines.CancellationException
import androidx.paging.PagingSource
import androidx.paging.PagingState
import ir.truelearn.digikala.data.model.product_detail.Comment
import ir.truelearn.digikala.repository.CommentRepository
import ir.truelearn.digikala.repository.ProductDetailRepository

class ProductCommentsDataSource(
    private val repository: CommentRepository,
    val productId: String
) : PagingSource<Int, Comment>() {

    override fun getRefreshKey(state: PagingState<Int, Comment>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Comment> {
        return try {
            val nextPageNumber = params.key ?: 1
            val response = repository.getAllProductComments(
                pageNumber = nextPageNumber.toString(),
                pageSize = "5",
                id = productId
            ).data

            LoadResult.Page(
                data = response ?: return LoadResult.Error(IllegalStateException("Invalid page response")),
                prevKey = if (nextPageNumber > 1) nextPageNumber - 1 else null,
                nextKey = if (response.isEmpty()) null else nextPageNumber + 1
            )

        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            LoadResult.Error(IllegalStateException("Unable to load page"))
        }
    }


}