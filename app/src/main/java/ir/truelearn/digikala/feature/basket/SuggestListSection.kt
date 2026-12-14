package ir.truelearn.digikala.feature.basket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopButton
import ir.truelearn.digikala.core.designsystem.component.ShopButtonKind
import ir.truelearn.digikala.core.designsystem.component.ShopProductCard
import ir.truelearn.digikala.core.designsystem.component.ProductCardKind
import ir.truelearn.digikala.core.designsystem.component.shopPricedProduct
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.data.model.home.StoreProduct

@Composable
internal fun SuggestedProducts(
    products: List<StoreProduct>,
    onProduct: (String) -> Unit,
    onAdd: (StoreProduct) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
        items(products.distinctBy { it._id }, key = { it._id }) { item ->
            Column(Modifier.width(172.dp), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                ShopProductCard(
                    shopPricedProduct(item.name, item.price, item.discountPercent, item.image, null).copy(seller = item.seller),
                    kind = ProductCardKind.Vertical,
                    onOpen = { onProduct(item._id) },
                    modifier = Modifier.fillMaxWidth(),
                )
                ShopButton(
                    stringResource(R.string.add_to_basket), { onAdd(item) },
                    Modifier.fillMaxWidth(), ShopButtonKind.Outlined,
                )
            }
        }
    }
}
