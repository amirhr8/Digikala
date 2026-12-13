package ir.truelearn.digikala.feature.product

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.*
import ir.truelearn.digikala.core.designsystem.theme.*
import ir.truelearn.digikala.data.model.product_detail.Price
import ir.truelearn.digikala.util.DigitHelper

internal fun List<Price>?.usableHistory(): List<Price> =
    orEmpty().filterNotNull().filter { it.price >= 0 && !it.persianDate.isNullOrBlank() }

@Composable
fun ProductPriceChartScreen(navController: NavHostController, jsonString: String) {
    val prices = remember(jsonString) {
        runCatching { Gson().fromJson<List<Price>>(jsonString, object : TypeToken<List<Price>>() {}.type) }.getOrNull()
    }
    ProductPriceChartContent(navController, prices.orEmpty())
}

@Composable
internal fun ProductPriceChartContent(navController: NavHostController, priceList: List<Price>) =
    ProductHistoryScreen(priceList, { navController.popBackStack() })

@Composable
internal fun ProductHistoryScreen(prices: List<Price>, onBack: () -> Unit) {
    val observations = remember(prices) { prices.usableHistory().asReversed() }
    ProductInformationFrame(stringResource(R.string.price_chart), onBack) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(ShopSpace.md),
            verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            if (observations.isEmpty()) item {
                ShopFeedback(stringResource(R.string.pd_no_history))
            }
            if (observations.size == 1) item {
                Text(stringResource(R.string.pd_history_single), style = MaterialTheme.typography.bodyMedium)
            }
            if (observations.size > 1) item { PriceObservations(observations) }
            itemsIndexed(observations, key = { index, price -> "${price.persianDate}:$index" }) { _, price ->
                Surface(color = LocalShopColors.current.surface, shape = MaterialTheme.shapes.small) {
                    Row(Modifier.fillMaxWidth().padding(ShopSpace.sm),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                        Text(historyDate(price.persianDate), Modifier.weight(1f), color = LocalShopColors.current.muted)
                        ShopPrice(productDigits(price.price))
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceObservations(prices: List<Price>) {
    val colors = LocalShopColors.current
    val low = prices.minOf { it.price }
    val high = prices.maxOf { it.price }
    val range = high - low
    val description = stringResource(R.string.pd_history_chart, productDigits(low), productDigits(high))
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Surface(color = colors.surface, shape = MaterialTheme.shapes.medium) {
        Column(Modifier.fillMaxWidth().padding(ShopSpace.md), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            Text(description, style = MaterialTheme.typography.labelLarge)
            Canvas(Modifier.fillMaxWidth().height(116.dp).semantics { contentDescription = description }) {
                val inset = 6.dp.toPx()
                val height = size.height - inset * 2
                val width = size.width - inset * 2
                drawLine(colors.border, Offset(inset, inset), Offset(size.width - inset, inset))
                drawLine(colors.border, Offset(inset, size.height - inset), Offset(size.width - inset, size.height - inset))
                prices.forEachIndexed { index, price ->
                    val fraction = if (range == 0L) 0.5 else (price.price - low).toDouble() / range
                    val position = index.toFloat() / (prices.size - 1)
                    drawCircle(colors.action, 3.dp.toPx(),
                        Offset(inset + width * (if (rtl) 1f - position else position), inset + height * (1f - fraction.toFloat())))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(historyDate(prices.first().persianDate), style = MaterialTheme.typography.labelMedium)
                Text(historyDate(prices.last().persianDate), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
internal fun ProductHistorySummary(prices: List<Price>, onHistory: (() -> Unit)?) {
    Surface(Modifier.fillMaxWidth(), color = LocalShopColors.current.surface) {
        Column(Modifier.padding(ShopSpace.md), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
            ShopSectionHeader(stringResource(R.string.price_chart))
            Text(stringResource(R.string.pd_history_count, productDigits(prices.size.toLong())),
                color = LocalShopColors.current.muted, style = MaterialTheme.typography.bodyMedium)
            if (onHistory != null) ShopButton(stringResource(R.string.see_all), onHistory, kind = ShopButtonKind.Outlined)
        }
    }
}

@Composable
private fun historyDate(date: String): String =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) DigitHelper.digitByLocate(date) else date
