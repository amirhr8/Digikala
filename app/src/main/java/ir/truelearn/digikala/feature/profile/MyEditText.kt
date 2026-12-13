package ir.truelearn.digikala.feature.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.truelearn.digikala.core.designsystem.component.ShopField
import ir.truelearn.digikala.core.designsystem.component.ShopFieldKind
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace

@Composable
fun MyEditText(
    value: String,
    placeholder: String,
    kind: ShopFieldKind = ShopFieldKind.Text,
    onValueChange: (String) -> Unit,
) {
    ShopField(
        value, onValueChange, placeholder, Modifier.fillMaxWidth().padding(horizontal = ShopSpace.lg, vertical = ShopSpace.xs),
        kind = kind,
    )
}
