package ir.truelearn.digikala.feature.product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import com.google.gson.JsonParser
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopFeedback
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace

@Composable
fun ProductTechnicalFeaturesScreen(navController: NavHostController, jsonString: String) {
    val values = remember(jsonString) {
        runCatching { JsonParser.parseString(jsonString).asJsonObject.productSpecs() }.getOrDefault(emptyList())
    }
    ProductInformationFrame(stringResource(R.string.technical_specifications), { navController.popBackStack() }) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = ShopSpace.md)) {
            if (values.isEmpty()) ShopFeedback(stringResource(R.string.page_unavailable))
            else ProductSpecifications(values)
        }
    }
}
