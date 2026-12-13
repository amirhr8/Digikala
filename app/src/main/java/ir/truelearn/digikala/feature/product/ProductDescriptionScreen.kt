package ir.truelearn.digikala.feature.product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopFeedback
import ir.truelearn.digikala.core.designsystem.component.ShopTopBar
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopDimensions
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace

@Composable
fun ProductDescriptionScreen(navController: NavHostController, description: String) =
    ProductDescriptionPage(description) { navController.popBackStack() }

@Composable
internal fun ProductDescriptionPage(description: String, onBack: () -> Unit) {
    ProductInformationFrame(stringResource(R.string.pd_description), onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = ShopSpace.md)) {
            if (description.isBlank()) ShopFeedback(stringResource(R.string.page_unavailable))
            else ProductDescriptionSummary(description, expanded = true)
        }
    }
}

@Composable
internal fun ProductInformationFrame(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = LocalShopColors.current.background) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ShopTopBar(title, onBack)
            Box(Modifier.widthIn(max = ShopDimensions.contentMax).fillMaxWidth().weight(1f)) { content() }
        }
    }
}
