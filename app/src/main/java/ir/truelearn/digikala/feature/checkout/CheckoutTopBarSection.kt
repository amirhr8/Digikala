package ir.truelearn.digikala.feature.checkout

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopTopBar

@Composable
fun CheckoutTopBarSection(navController: NavHostController) {
    ShopTopBar(stringResource(R.string.address_and_time), onBack = { navController.popBackStack() })
}
