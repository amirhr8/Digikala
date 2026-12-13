package ir.truelearn.digikala.feature.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopButton
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace

@Composable
fun LoadingButton() {
    ShopButton(
        stringResource(R.string.ds_loading), {}, Modifier.fillMaxWidth().padding(horizontal = ShopSpace.lg, vertical = ShopSpace.xs),
        loading = true,
    )
}
