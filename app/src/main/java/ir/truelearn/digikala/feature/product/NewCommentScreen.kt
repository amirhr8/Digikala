package ir.truelearn.digikala.feature.product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.data.model.product_detail.NewComment
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.navigation.Screen

@Composable
fun NewCommentScreen(navController: NavController, productId: String, productName: String, imageUrl: String) {
    ProductInformationFrame(stringResource(R.string.your_comment), { navController.popBackStack() }) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(ShopSpace.md),
            verticalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
            if (productName.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
                    ShopProductImage(imageUrl, Modifier.size(ShopSpace.section))
                    Text(productName, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                }
            }
            CommentForm(navController, productId)
        }
    }
}

@Composable
fun CommentForm(navController: NavController, productId: String, viewModel: CommentViewModel = hiltViewModel()) {
    val session = LocalSession.current
    val token = session.token?.takeIf(String::isNotBlank)
    if (token == null) {
        ShopButton(stringResource(R.string.login_or_register), { navController.navigate(Screen.Profile.route) { launchSingleTop = true } })
        return
    }
    var score by rememberSaveable(productId) { mutableIntStateOf(0) }
    var title by rememberSaveable(productId) { mutableStateOf("") }
    var body by rememberSaveable(productId) { mutableStateOf("") }
    var validation by rememberSaveable(productId) { mutableStateOf<Int?>(null) }
    val submitting by viewModel.submitting.collectAsStateWithLifecycle()
    val result by viewModel.newCommentResult.collectAsStateWithLifecycle()
    LaunchedEffect(result) {
        if (result is NetworkResult.Success) navController.popBackStack()
    }
    Text(stringResource(R.string.pd_review_score, productDigits(score.toLong())), style = MaterialTheme.typography.titleMedium)
    Slider(score.toFloat(), { score = it.toInt() }, valueRange = 0f..5f, steps = 4, enabled = !submitting)
    ShopField(title, { title = it }, stringResource(R.string.comment_title), Modifier.fillMaxWidth(), enabled = !submitting)
    OutlinedTextField(body, { body = it }, Modifier.fillMaxWidth(), enabled = !submitting,
        label = { Text(stringResource(R.string.comment_text)) }, minLines = 4)
    if (result is NetworkResult.Error) ProductNotice(stringResource(R.string.pd_submit_error))
    validation?.let { ProductNotice(stringResource(it)) }
    ShopButton(stringResource(R.string.set_new_comment), {
        validation = when {
            title.isBlank() -> R.string.comment_title_null
            score !in 1..5 -> R.string.comment_star_null
            body.isBlank() -> R.string.comment_body_null
            else -> null
        }
        if (validation == null) {
            val name = session.name?.replace("-", "") ?: "کاربر بدون نام"
            viewModel.setNewComment(NewComment(token = token, productId = productId, star = score,
                title = title, description = body, userName = name))
        }
    }, Modifier.fillMaxWidth(), loading = submitting)
}
