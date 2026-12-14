package ir.truelearn.digikala.feature.checkout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ir.truelearn.digikala.core.designsystem.component.ShopButton
import ir.truelearn.digikala.core.designsystem.theme.LocalShopColors
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace
import ir.truelearn.digikala.feature.basket.CommercePanel

@Composable
internal fun DeliveryTimeBottomSheet(title: String, method: String, estimate: String, done: String, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(ShopSpace.md),
        verticalArrangement = Arrangement.spacedBy(ShopSpace.md),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        CommercePanel {
            Row(
                horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = LocalShopColors.current.success)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                    Text(method, style = MaterialTheme.typography.titleMedium)
                    Text(estimate, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        ShopButton(done, onDone, Modifier.fillMaxWidth())
    }
}
