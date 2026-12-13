package ir.truelearn.digikala.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.*

@Composable
fun ShopSearchHeader(label: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val surface = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Surface(surface.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = LocalShopColors.current.elevated) {
        Row(
            Modifier.heightIn(min = ShopDimensions.search).padding(horizontal = ShopSpace.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ShopSpace.sm),
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = LocalShopColors.current.accent)
            Text(label, maxLines = 2, overflow = TextOverflow.Ellipsis, color = LocalShopColors.current.muted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (onBack != null) ShopIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.ds_back), onBack)
        },
        windowInsets = WindowInsets(0, 0, 0, 0),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = LocalShopColors.current.surface),
        actions = actions,
    )
}

data class ShopNavigationEntry(val id: String, val label: String, val icon: Painter, val badge: String? = null)

@Composable
fun ShopNavigationBar(entries: List<ShopNavigationEntry>, selected: String, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = LocalShopColors.current.surface, windowInsets = WindowInsets(0, 0, 0, 0)) {
        entries.forEach { entry ->
            ShopNavigationItem(entry, selected == entry.id, { onSelect(entry.id) })
        }
    }
}

@Composable
fun RowScope.ShopNavigationItem(entry: ShopNavigationEntry, selected: Boolean, onClick: () -> Unit) {
    val c = LocalShopColors.current
    NavigationBarItem(
        selected = selected, onClick = onClick,
        icon = {
            ShopBadge(entry.badge) { Icon(entry.icon, contentDescription = null, modifier = Modifier.size(ShopDimensions.icon)) }
        },
        label = { Text(entry.label, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = c.action, selectedTextColor = c.action,
            unselectedIconColor = c.muted, unselectedTextColor = c.muted, indicatorColor = c.selected,
        ),
    )
}

@Composable
fun ShopBadge(label: String?, content: @Composable () -> Unit) {
    BadgedBox(badge = { if (!label.isNullOrBlank()) Badge { Text(label) } }, content = { content() })
}

@Composable
fun ShopSectionHeader(title: String, modifier: Modifier = Modifier, action: @Composable (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs)) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        action?.invoke()
    }
}

@Composable
fun ShopTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    if (selected !in labels.indices) return
    val colors = LocalShopColors.current
    ScrollableTabRow(selected, edgePadding = ShopSpace.xs) {
        labels.forEachIndexed { index, label ->
            Tab(
                selected = index == selected,
                onClick = { onSelect(index) },
                text = { Text(label) },
                selectedContentColor = colors.action,
                unselectedContentColor = colors.muted,
            )
        }
    }
}
