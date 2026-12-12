package ir.truelearn.digikala.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import coil.compose.rememberAsyncImagePainter
import ir.truelearn.digikala.R

@Composable
internal fun productImagePainter(url: String?): Painter {
    val placeholder = painterResource(R.drawable.product_image_placeholder)
    return rememberAsyncImagePainter(
        model = url?.takeIf(String::isNotBlank),
        fallback = placeholder,
        error = placeholder,
    )
}
