package ir.truelearn.digikala.feature.product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.util.Constants.PRODUCT_COMMENTS

@Composable
fun AllProductCommentsScreen(
    viewModel: CommentViewModel = hiltViewModel(),
    navController: NavHostController,
    productId: String,
    commentsCount: String,
    pageName: String,
) {
    LaunchedEffect(viewModel, pageName, productId) { viewModel.selectComments(pageName == PRODUCT_COMMENTS, productId) }
    val comments = viewModel.comments.collectAsLazyPagingItems()
    val count = commentsCount.toLongOrNull()?.takeIf { it > 0 }
    val title = if (count != null) stringResource(R.string.pd_review_count, productDigits(count))
        else stringResource(if (pageName == PRODUCT_COMMENTS) R.string.pd_reviews else R.string.all_comments)
    ProductInformationFrame(title, { navController.popBackStack() }) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(ShopSpace.md),
            verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            items(comments.itemCount, key = comments.itemKey { it._id }) { index ->
                comments[index]?.let { ProductReviewCard(it) }
            }
            val refresh = comments.loadState.refresh
            val append = comments.loadState.append
            when {
                refresh is LoadState.Error || append is LoadState.Error -> item("error") {
                    ShopFeedback(stringResource(R.string.pd_reviews_error), kind = FeedbackKind.Error,
                        action = stringResource(R.string.retry_request), onAction = comments::retry)
                }
                refresh is LoadState.Loading || append is LoadState.Loading -> item("loading") {
                    Box(Modifier.fillMaxWidth().padding(ShopSpace.md), contentAlignment = Alignment.Center) { ShopLoading() }
                }
                comments.itemCount == 0 -> item("empty") { ShopFeedback(stringResource(R.string.pd_no_reviews)) }
            }
        }
    }
}
