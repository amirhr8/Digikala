package ir.truelearn.digikala.feature.orders

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.rememberPagerState
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.feature.profile.ProfileViewModel

@OptIn(ExperimentalPagerApi::class)
@Composable
fun TabLayoutScreen(navController: NavHostController, viewModel: ProfileViewModel = hiltViewModel()) {
    val token = LocalSession.current.token
    val orders by viewModel.orderItems.collectAsStateWithLifecycle()
    LaunchedEffect(token, viewModel) { viewModel.getUserOrders() }
    val orderList = if (token == null) emptyList() else orders.data.orEmpty()
    val pagerState = rememberPagerState()

    Column {
        TabLayoutTopAppBar(navController)
        Tabs(pagerState, orderList)
        TabsContent(pagerState, orderList)
    }
}
