package ir.truelearn.digikala.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.core.designsystem.theme.*

enum class CategoryKind { Shortcut, Circle, Grid, Subcategory }

@Composable
fun ShopCategoryIcon(icon: Painter) {
    Surface(Modifier.size(ShopDimensions.touch), shape = CircleShape, color = LocalShopColors.current.selected) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(ShopDimensions.icon), tint = LocalShopColors.current.action)
        }
    }
}

@Composable
fun ShopCategory(label: String, icon: Painter, kind: CategoryKind, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = LocalShopColors.current
    val vertical = kind == CategoryKind.Circle || kind == CategoryKind.Grid
    Surface(
        onClick, modifier.heightIn(min = ShopDimensions.touch), shape = MaterialTheme.shapes.medium,
        color = if (kind == CategoryKind.Grid) c.elevated else c.surface,
        border = if (kind == CategoryKind.Circle) null else BorderStroke(ShopDimensions.border, c.border),
    ) {
        if (vertical) {
            Column(Modifier.padding(ShopSpace.sm), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
                ShopCategoryIcon(icon)
                Text(label, style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Row(Modifier.padding(ShopSpace.xs), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm)) {
                ShopCategoryIcon(icon)
                Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                if (kind == CategoryKind.Subcategory) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.muted)
            }
        }
    }
}
