package ir.truelearn.digikala.feature.basket

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.component.ShopButton
import ir.truelearn.digikala.core.designsystem.component.ShopPrice
import ir.truelearn.digikala.core.designsystem.theme.*

@Composable
internal fun BuyProcessContinue(amount: Long, checkout: Boolean = false, onClick: () -> Unit) {
    val colors = LocalShopColors.current
    val title = stringResource(if (checkout) R.string.final_price else R.string.goods_total_price)
    val action = stringResource(if (checkout) R.string.checkout_pay else R.string.purchase_process)
    val summary: @Composable (Modifier) -> Unit = {
        Column(it, horizontalAlignment = Alignment.End) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = colors.muted)
            ShopPrice(commerceNumber(amount))
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(), color = colors.surface,
        border = BorderStroke(ShopDimensions.border, colors.border),
    ) {
        BoxWithConstraints(Modifier.padding(horizontal = ShopSpace.md, vertical = ShopSpace.sm)) {
            if (maxWidth < 335.dp || LocalDensity.current.fontScale > 1.25f) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                    summary(Modifier.fillMaxWidth())
                    ShopButton(action, onClick, Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShopButton(action, onClick, Modifier.weight(1f))
                    summary(Modifier.weight(1f))
                }
            }
        }
    }
}
