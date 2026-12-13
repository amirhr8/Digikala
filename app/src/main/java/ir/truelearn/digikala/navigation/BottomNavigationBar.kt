package ir.truelearn.digikala.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopNavigationBar
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import ir.truelearn.digikala.core.designsystem.component.ShopNavigationEntry
import ir.truelearn.digikala.feature.basket.BasketViewModel
import ir.truelearn.digikala.util.DigitHelper

@Composable
fun BottomNavigationBar(
    navController: NavController,
    onItemClick: (String) -> Unit,
    viewModel: BasketViewModel = hiltViewModel(),
) {
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: return
    if (route !in setOf(Screen.Home.route, Screen.Category.route, Screen.Basket.route, Screen.Profile.route)) return
    val count by viewModel.currentCartItemsCount.collectAsStateWithLifecycle(0)
    StorefrontNavigation(route, count, onItemClick)
}

@Composable
internal fun StorefrontNavigation(route: String, count: Int, onItemClick: (String) -> Unit) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val badge = count.takeIf { it > 0 }?.let {
        val digits = it.coerceAtMost(99).toString()
        val localized = if (rtl) DigitHelper.digitByLocate(digits) else digits
        if (it > 99) "$localized+" else localized
    }
    ShopNavigationBar(listOf(
        ShopNavigationEntry(Screen.Home.route, stringResource(R.string.home_nav_home), painterResource(R.drawable.home_outline)),
        ShopNavigationEntry(Screen.Category.route, stringResource(R.string.home_nav_categories), painterResource(R.drawable.category_outline)),
        ShopNavigationEntry(Screen.Basket.route, stringResource(R.string.home_nav_basket), painterResource(R.drawable.cart_outline), badge),
        ShopNavigationEntry(Screen.Profile.route, stringResource(R.string.home_nav_account), painterResource(R.drawable.user_outline)),
    ), route, onItemClick)
}
