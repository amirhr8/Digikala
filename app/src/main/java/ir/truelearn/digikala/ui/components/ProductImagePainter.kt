package ir.truelearn.digikala.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import ir.truelearn.digikala.core.designsystem.component.ShopProductPainter

@Composable
internal fun productImagePainter(url: String?): Painter = ShopProductPainter(url)
