package ir.truelearn.digikala.feature.home

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopSearchHeader
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace

@Composable
fun SearchBarSection() {
    ShopSearchHeader(stringResource(R.string.ds_search_storefront), Modifier.padding(horizontal = ShopSpace.md, vertical = ShopSpace.xs))
}
