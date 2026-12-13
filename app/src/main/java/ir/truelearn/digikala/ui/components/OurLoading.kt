package ir.truelearn.digikala.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import ir.truelearn.digikala.core.designsystem.component.ShopLoading
import ir.truelearn.digikala.core.designsystem.theme.ShopSpace

@Composable
fun OurLoading(height: Dp = ShopSpace.section * 2, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().heightIn(min = height), contentAlignment = Alignment.Center) {
        ShopLoading(showLabel = false)
    }
}
