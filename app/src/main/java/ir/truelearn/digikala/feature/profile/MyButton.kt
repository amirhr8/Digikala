package ir.truelearn.digikala.feature.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ir.truelearn.digikala.core.designsystem.component.ShopButton
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace

@Composable
fun MyButton(text: String, onClick: () -> Unit) =
    ShopButton(text, onClick, Modifier.fillMaxWidth().padding(horizontal = ShopSpace.lg, vertical = ShopSpace.xs))
